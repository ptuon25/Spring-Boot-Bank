package com.tuon.tbank.service.transaction;

import com.tuon.tbank.entity.account.Account;
import com.tuon.tbank.entity.transaction.Withdrawal;
import com.tuon.tbank.enums.account.AccountStatus;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import com.tuon.tbank.exception.serviceException.BusinessException;
import com.tuon.tbank.exception.serviceException.DatabaseException;
import com.tuon.tbank.exception.serviceException.InsufficientBalanceException;
import com.tuon.tbank.exception.serviceException.ResourceNotFoundException;
import com.tuon.tbank.repository.transaction.WithdrawalRepository;
import com.tuon.tbank.service.account.AccountService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing withdrawal transactions.
 *
 * <p>This service provides methods to perform operations related to withdrawal transactions,
 * including retrieving all withdrawals, finding withdrawals by ID and account ID, and
 * performing business logic related to withdrawals.</p>
 */
@Slf4j
@Service
public class WithdrawalService {

    private final WithdrawalRepository withdrawalRepository;
    private final AccountService accountService;
    private final Clock clock;
    private final TransactionTemplate transactionTemplate;

    /**
     * Constructs a WithdrawalService with the specified dependencies.
     *
     * @param withdrawalRepository the repository for managing withdrawal transactions
     * @param accountService       the service for managing accounts
     * @param clock                the clock used for timestamping transactions
     * @param transactionTemplate  the template for managing transactions
     */
    public WithdrawalService(WithdrawalRepository withdrawalRepository, AccountService accountService, Clock clock, TransactionTemplate transactionTemplate) {
        this.withdrawalRepository = withdrawalRepository;
        this.accountService = accountService;
        this.clock = clock;
        this.transactionTemplate = transactionTemplate;
    }

    /**
     * Retrieves all withdrawal transactions from the database.
     *
     * @return a list of all withdrawal transactions
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Withdrawal> getAllWithdrawals() {
        return withdrawalRepository.findAll();
    }

    /**
     * Retrieves a withdrawal transaction by its ID.
     *
     * @param id the unique identifier of the withdrawal transaction
     * @return the withdrawal transaction with the specified ID
     * @throws BusinessException if the provided ID is null or less than or equal to zero
     * @throws ResourceNotFoundException if no withdrawal transaction is found with the specified ID
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public Withdrawal getWithdrawalById (Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("Invalid withdrawal ID: " + id);
        }
        Optional<Withdrawal> withdrawal = withdrawalRepository.findById(id);
        return withdrawal.orElseThrow(() -> new ResourceNotFoundException("Withdrawal not found with ID: " + id));
    }

    /**
     * Retrieves a withdrawal transaction by its ID and the ID of the source account.
     *
     * @param id the unique identifier of the withdrawal transaction
     * @param accountId the unique identifier of the source account
     * @return the withdrawal transaction with the specified ID and source account ID
     * @throws BusinessException if the provided ID or account ID is null or less than or equal to zero
     * @throws ResourceNotFoundException if no withdrawal transaction is found with the specified ID and source account ID
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public Withdrawal getWithdrawalsByIdAndSourceAccountId (Long id, Long accountId) {
        if (id == null || id <= 0) {
            throw new BusinessException("Invalid withdrawal ID: " + id);
        }
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Invalid account ID: " + accountId);
        }
        Optional<Withdrawal> withdrawal = withdrawalRepository.findByIdAndSourceAccountId(id, accountId);
        return withdrawal.orElseThrow(() -> new ResourceNotFoundException("Withdrawal not found with ID: " + id + " and Account ID: " + accountId));
    }

    /**
     * Retrieves all withdrawal transactions associated with a specific source account ID.
     *
     * @param accountId the unique identifier of the source account
     * @return a list of withdrawal transactions associated with the specified source account ID
     * @throws BusinessException if the provided account ID is null or less than or equal to zero
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Withdrawal> getWithdrawalsBySourceAccountId(Long accountId) {
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Invalid account ID: " + accountId);
        }
        return withdrawalRepository.findBySourceAccountId(accountId);
    }

    /**
     * Retrieves a list of withdrawal transactions with the specified amount and source account ID.
     *
     * @param amount the amount of the withdrawal transaction
     * @param accountId the unique identifier of the source account
     * @return a list of withdrawal transactions with the specified amount and source account ID
     * @throws BusinessException if the provided amount is null or less than or equal to zero, or if the account ID is null or less than or equal to zero
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Withdrawal> getWithdrawalsByAmountAndSourceAccountId (BigDecimal amount, Long accountId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Invalid withdrawal amount: " + amount);
        }
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Invalid account ID: " + accountId);
        }
        return withdrawalRepository.findByAmountAndSourceAccountId(amount.setScale(2, RoundingMode.HALF_UP), accountId);
    }

    /**
     * Retrieves a list of withdrawal transactions with the specified status and source account ID.
     *
     * @param status the status of the withdrawal transactions to search for
     * @param accountId the unique identifier of the source account
     * @return a list of withdrawal transactions with the specified status and source account ID
     * @throws BusinessException if the provided status is null or invalid, or if the account ID is null or less than or equal to zero
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Withdrawal> getWithdrawalsByStatusAndSourceAccountId (TransactionStatus status, Long accountId) {
        if (status == null) {
            throw new BusinessException("Transaction status must not be null.");
        }
        if (status != TransactionStatus.PENDING && status != TransactionStatus.COMPLETED && status != TransactionStatus.FAILED && status != TransactionStatus.CANCELED) {
            throw new BusinessException("Invalid transaction status: " + status);
        }
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID must be a positive number.");
        }
        return withdrawalRepository.findByStatusAndSourceAccountId(status, accountId);
    }

    /**
     * Retrieves a list of withdrawal transactions with timestamps between the specified values and associated with the specified source account IDs.
     *
     * @param startTimestamp the start timestamp for the search range
     * @param endTimestamp the end timestamp for the search range
     * @param accountId the unique identifier of the source account
     * @return a list of withdrawal transactions with timestamps between the specified values and associated with the specified source account IDs
     * @throws BusinessException if the provided timestamps are null or invalid, or if the account ID is null or less than or equal to zero
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Withdrawal> getWithdrawalsByTimestampBetweenAndSourceAccountId (LocalDateTime startTimestamp, LocalDateTime endTimestamp, Long accountId) {
        if (startTimestamp == null || endTimestamp == null) {
            throw new BusinessException("Start timestamp and end timestamp must not be null.");
        }
        if (startTimestamp.isAfter(endTimestamp)) {
            throw new BusinessException("Start timestamp must be before end timestamp.");
        }
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID must be a positive number.");
        }
        return withdrawalRepository.findByTimestampBetweenAndSourceAccountId(startTimestamp, endTimestamp, accountId);
    }

    /**
     * Processes a withdrawal transaction for the specified source account ID, account number, and amount.
     *
     * @param sourceAccountId the unique identifier of the source account
     * @param sourceAccountNumber the account number of the source account
     * @param amount the amount to be withdrawn
     * @return the processed withdrawal transaction
     * @throws BusinessException if any of the provided parameters are invalid or if the withdrawal cannot be processed
     */
    @PreAuthorize("@transactionAuthorization.canOperateAccount(#sourceAccountId, authentication)")
    public Withdrawal registerWithdrawal (Long sourceAccountId, String sourceAccountNumber, BigDecimal amount) {
        try {
            Withdrawal withdrawal = transactionTemplate.execute(status ->
                    executeWithdrawal(sourceAccountId, sourceAccountNumber, amount));
            if (withdrawal.getAmount().compareTo(new BigDecimal("10000.00")) > 0) {
                log.warn("Completed withdrawal exceeding the value of R$10000,00: {} for account ID: {}, transaction ID: {}",
                        withdrawal.getAmount(), sourceAccountId, withdrawal.getId());
            }
            return withdrawal;
        } catch (RuntimeException e) {
            recordFailedWithdrawal(sourceAccountId, amount, failureReason(e));
            throw e;
        }
    }

    // AUXILIARY

    /**
     * Executes a withdrawal transaction for the specified account ID, account number, and amount.
     *
     * @param accountId the unique identifier of the source account
     * @param accountNumber the account number of the source account
     * @param amount the amount to be withdrawn
     * @return the executed withdrawal transaction
     * @throws BusinessException if any of the provided parameters are invalid or if the withdrawal cannot be processed
     */
    private Withdrawal executeWithdrawal (Long accountId, String accountNumber, BigDecimal amount) {
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Source account ID must be a positive number.");
        }
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new BusinessException("Source account number must not be null or blank.");
        }
        if (amount == null) {
            throw new BusinessException("Withdrawal amount must not be null.");
        }
        BigDecimal roundedAmount = amount.setScale(2, RoundingMode.HALF_EVEN);
        if (roundedAmount.signum() <= 0) {
            throw new BusinessException("Deposit amount must be greater than zero.");
        }
        if (roundedAmount.compareTo(new BigDecimal("10000.00")) > 0) {
            log.warn("Attempted withdrawal exceeding the value of R$10000,00: {} for account ID: {}", roundedAmount, accountId);
        }

        Account account = accountService.getAccountById(accountId);
        if (!account.getAccountNumber().equals(accountNumber.trim())) {
            throw new BusinessException("The provided account ID and account number do not match.");
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException("Destination account must be ACTIVE.");
        }
        if (account.getBalance().compareTo(roundedAmount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance for withdrawal. Available balance: " + account.getBalance() + ", requested withdrawal amount: " + roundedAmount);
        }

        Withdrawal withdrawal = new Withdrawal(null, roundedAmount, LocalDateTime.now(clock), TransactionStatus.PENDING, account);
        account.debit(roundedAmount);
        withdrawal.markAsCompleted();
        try{
            return withdrawalRepository.saveAndFlush(withdrawal);
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Could not process deposit due to a database constraint.");
        }
    }

    /**
     * Records a failed withdrawal transaction for the specified account ID, amount, and reason.
     *
     * @param accountId the unique identifier of the source account
     * @param amount the amount of the failed withdrawal transaction
     * @param reason the reason for the failure
     */
    private void recordFailedWithdrawal (Long accountId, BigDecimal amount, String reason) {
        try {
            transactionTemplate.executeWithoutResult(status -> {
                Account account = accountService.getAccountById(accountId);
                BigDecimal recordedAmount = amount == null ? null : amount.setScale(2, RoundingMode.HALF_EVEN);
                Withdrawal failed = new Withdrawal(null, recordedAmount, LocalDateTime.now(clock), TransactionStatus.PENDING, account);
                failed.markAsFailed(reason);
                withdrawalRepository.saveAndFlush(failed);
            });
        } catch (ResourceNotFoundException e) {
            log.error("Could not find the account for the failed withdrawal: {}", accountId, e);
        } catch (RuntimeException e) {
            log.error("Could not record the failed withdrawal for account {}", accountId, e);
        }
    }

    /**
     * Determines the failure reason for a withdrawal transaction based on the exception thrown.
     *
     * @param e the exception that caused the failure
     * @return a string describing the reason for the failure
     */
    private String failureReason(RuntimeException e) {
        if ((e instanceof BusinessException || e instanceof ResourceNotFoundException)
                && e.getMessage() != null) {
            return e.getMessage();
        }
        return "Unexpected error while processing the withdrawal.";
    }

}
