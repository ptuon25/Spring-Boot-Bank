package com.tuon.tbank.service.account;

import com.tuon.tbank.dto.account.SavingsYieldProcessingResponse;
import com.tuon.tbank.dto.account.SavingsYieldResponse;
import com.tuon.tbank.entity.account.InterestRateConfiguration;
import com.tuon.tbank.entity.account.SavingsAccount;
import com.tuon.tbank.entity.account.SavingsYield;
import com.tuon.tbank.enums.account.AccountStatus;
import com.tuon.tbank.exception.serviceException.BusinessException;
import com.tuon.tbank.exception.serviceException.ResourceNotFoundException;
import com.tuon.tbank.repository.account.SavingsAccountRepository;
import com.tuon.tbank.repository.account.SavingsYieldRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;


/**
 * Service class for managing savings yield operations.
 *
 * <p>This service is responsible for handling the business logic related to savings yield calculations and management.</p>
 */
@Slf4j
@Service
public class SavingsYieldService {

    private final SavingsYieldRepository savingsYieldRepository;
    private final SavingsAccountRepository savingsAccountRepository;
    private final InterestRateService interestRateService;
    private final Clock clock;
    private final TransactionTemplate transactionTemplate;


    private static final ZoneId BANK_ZONE = ZoneId.of("America/Sao_Paulo");

    private enum YieldResult {PROCESSED, SKIPPED}

    private static final int BATCH_SIZE = 100;

    /**
     * Constructs a new {@code SavingsYieldService} with the specified dependencies.
     *
     * @param savingsYieldRepository   the repository for managing savings yield records
     * @param savingsAccountRepository the repository for managing savings accounts
     * @param interestRateService      the service for retrieving interest rate configurations
     * @param clock                    the clock used for time-related operations
     * @param transactionManager       the transaction manager for handling database transactions
     */
    public SavingsYieldService(SavingsYieldRepository savingsYieldRepository,
                               SavingsAccountRepository savingsAccountRepository,
                               InterestRateService interestRateService,
                               Clock clock,
                               PlatformTransactionManager transactionManager) {
        this.savingsYieldRepository = savingsYieldRepository;
        this.savingsAccountRepository = savingsAccountRepository;
        this.interestRateService = interestRateService;
        this.clock = clock;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /**
     * Retrieves a list of savings yield records for a specific savings account.
     *
     * <p>This method checks if the account exists and is not deleted, then fetches the associated
     * savings yield records ordered by reference month in descending order.</p>
     *
     * @param accountId the unique identifier of the savings account
     * @return a list of {@link SavingsYieldResponse} objects representing the savings yields
     * @throws BusinessException         if the account ID is null or zero
     * @throws ResourceNotFoundException if the savings account does not exist or is deleted
     */
    @Transactional(readOnly = true)
    @PreAuthorize("@accountAuthorization.canAccessSavingsAccount(#accountId, authentication)")
    public List<SavingsYieldResponse> getYieldsByAccountId(Long accountId) {
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID cannot be null or zero");
        }
        if (!savingsAccountRepository.existsByIdAndDeletedFalse(accountId)) {
            throw new ResourceNotFoundException("Savings account not found with id: " + accountId);
        }
        return savingsYieldRepository
                .findBySavingsAccountIdOrderByReferenceMonthDesc(accountId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Counts the number of savings yield records for a specific reference month.
     *
     * <p>This method validates the reference month and retrieves the count of savings yield records
     * associated with that month.</p>
     *
     * @param referenceMonth the {@link YearMonth} for which to count the savings yields
     * @return the count of savings yield records for the specified reference month
     * @throws BusinessException if the reference month is null
     */
    @Transactional(readOnly = true)
    @PreAuthorize("accountAuthorization.canAccessSavingsAccount(#accountId, authentication)")
    public long countYieldsByReferenceMonth(YearMonth referenceMonth) {
        if (referenceMonth == null) {
            throw new BusinessException("Reference year-month cannot be null");
        }

        return savingsYieldRepository.countByReferenceMonth(referenceMonth.atDay(1));
    }

    /**
     * Processes the savings yield for all eligible accounts for a given reference month.
     *
     * <p>This method validates the reference month, retrieves the applicable interest rate,
     * and processes each eligible savings account in batches. It tracks the number of processed,
     * ignored, and failed accounts, returning a summary response.</p>
     *
     * <p>The method processes the savings yield in batches to avoid memory issues with large datasets.</p>
     *
     * <p>Configuration:</p>
     * <ul>
     *   <li>Batch size: {@value BATCH_SIZE}</li>
     * </ul>
     *
     * @param referenceMonth the {@link YearMonth} for which to process the savings yield
     * @return a {@link SavingsYieldProcessingResponse} summarizing the processing results
     * @throws BusinessException if the reference month is invalid or if no interest rate configuration is found
     */
    public SavingsYieldProcessingResponse processMonth(YearMonth referenceMonth) {
        validateReferenceMonth(referenceMonth);

        LocalDate referenceDate = referenceMonth.atDay(1);
        InterestRateConfiguration rate = interestRateService.getInterestRateConfigurationByEffectiveDate(referenceDate);
        if (rate == null) {
            throw new BusinessException(
                    "No interest rate configuration found for the reference month: " + referenceMonth);
        }

        BigDecimal monthlyRate = rate.getInterestRate();
        if (monthlyRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(
                    "Interest rate must be greater than zero for the reference month: " + referenceMonth);
        }

        int processedCount = 0;
        int ignoredCount = 0;
        int failedCount = 0;
        long lastId = 0L;

        Pageable pageable = PageRequest.of(0, BATCH_SIZE);
        log.info("Starting savings yield processing for {}", referenceMonth);
        while (true) {
            List<Long> eligibleAccountIds = savingsAccountRepository.findEligibleIdsForYield(lastId, referenceDate, pageable);

            if (eligibleAccountIds.isEmpty()) {
                break;
            }

            for (Long accountId : eligibleAccountIds) {
                try {
                    YieldResult result = processAccount(accountId, referenceMonth, monthlyRate);
                    if (result == YieldResult.PROCESSED) {
                        processedCount++;
                    } else {
                        ignoredCount++;
                    }
                } catch (DataIntegrityViolationException d) {
                    failedCount++;
                    log.error("Failed to process yield for savings account {} due to data integrity violation", accountId, d);
                } catch (ObjectOptimisticLockingFailureException o) {
                    failedCount++;
                    log.error("Failed to process yield for savings account {} due to optimistic locking", accountId, o);
                } catch (Exception e) {
                    failedCount++;
                    log.error("Unexpected error while processing yield for savings account {}", accountId, e);
                }
                log.info("Processed savings account {}", accountId);
                lastId = accountId;
            }
        }

        log.info("Savings yield processing completed for {}: processed={}, ignored={}, failed={}",
                referenceMonth, processedCount, ignoredCount, failedCount);

        return new SavingsYieldProcessingResponse(
                referenceDate,
                monthlyRate,
                processedCount,
                ignoredCount,
                failedCount);
    }

    /**
     * Processes the savings yield for the previous month.
     *
     * @return a {@link SavingsYieldProcessingResponse} with the results of the processing
     */
    public SavingsYieldProcessingResponse processPreviousMonth () {
        YearMonth previousMonth = currentMonth().minusMonths(1);
        return processMonth(previousMonth);
    }

    // AUXILIARY

    /**
     * Converts a {@link SavingsYield} entity to a {@link SavingsYieldResponse} DTO.
     *
     * @param savingsYield the {@link SavingsYield} entity to convert
     * @return a {@link SavingsYieldResponse} representing the savings yield data
     */
    private SavingsYieldResponse toResponse(SavingsYield savingsYield) {
        return new SavingsYieldResponse(
                savingsYield.getId(),
                savingsYield.getSavingsAccount().getId(),
                savingsYield.getReferenceMonth(),
                savingsYield.getAppliedRate(),
                savingsYield.getBaseBalance(),
                savingsYield.getAmount(),
                savingsYield.getProcessedAt());
    }

    /**
     * Retrieves the current month based on the bank's time zone.
     *
     * @return the current {@link YearMonth} in the bank's time zone
     */
    private YearMonth currentMonth() {
        return YearMonth.now(clock.withZone(BANK_ZONE));
    }

    /**
     * Validates the provided reference month.
     *
     * <p>This method checks if the reference month is null or in the future, throwing a
     * {@link BusinessException} if either condition is met.</p>
     *
     * @param referenceMonth the {@link YearMonth} to validate
     * @throws BusinessException if the reference month is null or not before the current month
     */
    private void validateReferenceMonth(YearMonth referenceMonth) {
        if (referenceMonth == null) {
            throw new BusinessException("Reference year-month cannot be null");
        }
        if (!referenceMonth.isBefore(currentMonth())) {
            throw new BusinessException("Reference year-month must be a month that has already ended");
        }
    }

    /**
     * Processes the yield for a specific savings account for a given month and interest rate.
     *
     * <p>This method checks if the account is active, has a positive balance, and has not already been processed
     * for the specified month. If all conditions are met, it calculates the yield, creates a new {@link SavingsYield}
     * record, and saves it to the repository.</p>
     *
     * @param accountId the unique identifier of the savings account
     * @param month     the {@link YearMonth} for which to process the yield
     * @param rate      the interest rate to apply for yield calculation
     * @return a {@link YieldResult} indicating whether the yield was processed or skipped
     */
    private YieldResult processAccount(Long accountId, YearMonth month, BigDecimal rate) {
        return transactionTemplate.execute(status -> {
            SavingsAccount account = savingsAccountRepository.findByIdAndDeletedFalse(accountId).orElseThrow(() -> new BusinessException("Account not found"));
            if (account == null) {
                return YieldResult.SKIPPED;
            }
            boolean notActive = account.getStatus() != AccountStatus.ACTIVE;
            boolean noBalance = account.getBalance().compareTo(BigDecimal.ZERO) <= 0;
            boolean alreadyProcessed = savingsYieldRepository
                    .existsBySavingsAccountIdAndReferenceMonth(accountId, month.atDay(1));
            if (notActive || noBalance || alreadyProcessed) {
                return YieldResult.SKIPPED;
            }
            BigDecimal baseBalance = account.getBalance();
            BigDecimal amount = account.applyYield(rate);
            SavingsYield savingsYield = new SavingsYield(account, month, rate, baseBalance, amount, LocalDateTime.now(clock.withZone(BANK_ZONE)));
            savingsYieldRepository.saveAndFlush(savingsYield);
            return YieldResult.PROCESSED;
        });
    }

}
