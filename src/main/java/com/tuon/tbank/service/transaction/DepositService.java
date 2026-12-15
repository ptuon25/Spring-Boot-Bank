package com.tuon.tbank.service.transaction;

import com.tuon.tbank.entity.account.Account;
import com.tuon.tbank.entity.transaction.Deposit;
import com.tuon.tbank.enums.account.AccountStatus;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import com.tuon.tbank.exception.serviceException.BusinessException;
import com.tuon.tbank.exception.serviceException.DatabaseException;
import com.tuon.tbank.exception.serviceException.ResourceNotFoundException;
import com.tuon.tbank.repository.transaction.DepositRepository;
import com.tuon.tbank.service.account.AccountService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing deposit transactions, providing business logic and operations related to deposit management.
 *
 * <p>This service provides methods for retrieving deposits based on various criteria, as well as registering new deposits.</p>
 */
@Slf4j
@Service
public class DepositService {

    private final DepositRepository depositRepository;
    private final AccountService accountService;
    private final Clock clock;
    private final TransactionTemplate transactionTemplate;

    /**
     * Constructs an instance of {@link DepositService} with the specified dependencies.
     *
     * @param depositRepository the repository for accessing deposit data
     * @param accountService    the service for managing accounts
     * @param clock             the clock used for timestamping transactions
     * @param transactionManager the transaction manager for handling database transactions
     */
    public DepositService(DepositRepository depositRepository,
                          AccountService accountService,
                          Clock clock,
                          PlatformTransactionManager transactionManager) {
        this.depositRepository = depositRepository;
        this.accountService = accountService;
        this.clock = clock;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /**
     * Retrieves all deposit transactions from the database.
     *
     * <p>This method can only be called by users with the appropriate permissions.</p>
     *
     * @return a list of all deposits
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Deposit> getAllDeposits() {
        return depositRepository.findAll();
    }

    /**
     * Retrieves a deposit transaction by its unique identifier.
     *
     * <p>This method can only be called by users with the appropriate permissions.</p>
     *
     * @param id the unique identifier of the deposit
     * @return the deposit with the specified ID
     * @throws BusinessException if the ID is null or not positive
     * @throws ResourceNotFoundException if no deposit is found with the specified ID
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public Deposit getDepositById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("Deposit ID must be a positive number.");
        }
        Optional<Deposit> deposit = depositRepository.findById(id);
        return deposit.orElseThrow(() -> new ResourceNotFoundException("Deposit not found with id: " + id));
    }

    /**
     * Retrieves a deposit transaction by its unique identifier and the destination account ID.
     *
     * <p>This method can only be called by users with the appropriate permissions.</p>
     *
     * @param id        the unique identifier of the deposit
     * @param accountId the unique identifier of the destination account
     * @return the deposit with the specified ID and destination account ID
     * @throws BusinessException if either ID is null or not positive
     * @throws ResourceNotFoundException if no deposit is found with the specified ID and destination account ID
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public Deposit getDepositByIdAndDestinationAccountId(Long id, Long accountId) {
        if (id == null || id <= 0) {
            throw new BusinessException("Deposit ID must be a positive number.");
        }
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID must be a positive number.");
        }
        Optional<Deposit> deposit = depositRepository.findByIdAndDestinationAccountId(id, accountId);
        return deposit.orElseThrow(() -> new ResourceNotFoundException("Deposit not found with id: " + id + " and destination account id: " + accountId));
    }

    /**
     * Retrieves all deposit transactions for a specific destination account.
     *
     * <p>This method can only be called by users with the appropriate permissions.</p>
     *
     * @param accountId the unique identifier of the destination account
     * @return a list of deposits for the specified destination account
     * @throws BusinessException if the account ID is null or not positive
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Deposit> getDepositByDestinationAccount(Long accountId) {
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID must be a positive number.");
        }
        return depositRepository.findByDestinationAccountId(accountId);
    }

    /**
     * Retrieves all deposit transactions for a specific destination account and amount.
     *
     * <p>This method can only be called by users with the appropriate permissions.</p>
     *
     * @param amount    the amount of the deposit
     * @param accountId the unique identifier of the destination account
     * @return a list of deposits for the specified destination account and amount
     * @throws BusinessException if the amount is null or not positive, or if the account ID is null or not positive
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Deposit> getDepositByAmountAndDestinationAccountId(BigDecimal amount, Long accountId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Amount must be a positive number and higher than zero.");
        }
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID must be a positive number.");
        }
        return depositRepository.findByAmountAndDestinationAccountId(amount.setScale(2, RoundingMode.HALF_UP), accountId);
    }

    /**
     * Retrieves all deposit transactions for a specific destination account and status.
     *
     * <p>This method can only be called by users with the appropriate permissions.</p>
     *
     * @param status    the status of the deposit
     * @param accountId the unique identifier of the destination account
     * @return a list of deposits for the specified destination account and status
     * @throws BusinessException if the status is null or invalid, or if the account ID is null or not positive
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Deposit> getDepositByStatusAndDestinationAccountId(TransactionStatus status, Long accountId) {
        if (status == null) {
            throw new BusinessException("Transaction status must not be null.");
        }
        if (status != TransactionStatus.PENDING && status != TransactionStatus.COMPLETED && status != TransactionStatus.FAILED && status != TransactionStatus.CANCELED) {
            throw new BusinessException("Invalid transaction status: " + status);
        }
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID must be a positive number.");
        }
        return depositRepository.findByStatusAndDestinationAccountId(status, accountId);
    }

    /**
     * Retrieves all deposit transactions for a specific destination account within a given timestamp range.
     *
     * <p>This method can only be called by users with the appropriate permissions.</p>
     *
     * @param startTimestamp the start of the timestamp range
     * @param endTimestamp   the end of the timestamp range
     * @param accountId      the unique identifier of the destination account
     * @return a list of deposits for the specified destination account within the given timestamp range
     * @throws BusinessException if either timestamp is null, if the start timestamp is after the end timestamp, or if the account ID is null or not positive
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Deposit> getDepositByTimestampBetweenAndDestinationAccountId(LocalDateTime startTimestamp, LocalDateTime endTimestamp, Long accountId) {
        if (startTimestamp == null || endTimestamp == null) {
            throw new BusinessException("Start timestamp and end timestamp must not be null.");
        }
        if (startTimestamp.isAfter(endTimestamp)) {
            throw new BusinessException("Start timestamp must be before end timestamp.");
        }
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID must be a positive number.");
        }
        return depositRepository.findByTimestampBetweenAndDestinationAccountId(startTimestamp, endTimestamp, accountId);
    }

    /**
     * Registers a new deposit transaction for a specific destination account.
     *
     * <p>This method can only be called by users with the appropriate permissions.</p>
     *
     * @param destinationAccountId     the unique identifier of the destination account
     * @param destinationAccountNumber the account number of the destination account
     * @param amount                   the amount to be deposited
     * @return the registered deposit transaction
     * @throws BusinessException if any of the parameters are invalid or if the deposit cannot be processed
     */
    @PreAuthorize("@transactionAuthorization.canOperateAccount(#destinationAccountId, authentication)")
    public Deposit registerDeposit(Long destinationAccountId, String destinationAccountNumber, BigDecimal amount) {
        try {
            Deposit deposit = transactionTemplate.execute(status ->
                    executeDeposit(destinationAccountId, destinationAccountNumber, amount));
            if (deposit.getAmount().compareTo(new BigDecimal("10000.00")) > 0) {
                log.warn("Completed deposit exceeding the value of R$10000,00: {} for account ID: {}, transaction ID: {}",
                        deposit.getAmount(), destinationAccountId, deposit.getId());
            }
            return deposit;
        } catch (RuntimeException e) {
            recordFailedDeposit(destinationAccountId, amount, failureReason(e));
            throw e;
        }
    }

    // AUXILIARY

    /**
     * Executes the deposit transaction by validating the input parameters, checking account status, and saving the deposit.
     *
     * @param accountId     the unique identifier of the destination account
     * @param accountNumber the account number of the destination account
     * @param amount        the amount to be deposited
     * @return the executed deposit transaction
     * @throws BusinessException if any of the parameters are invalid or if the deposit cannot be processed
     */
    private Deposit executeDeposit(Long accountId, String accountNumber, BigDecimal amount) {
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Destination account ID must be a positive number.");
        }
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new BusinessException("Destination account number must not be null or blank.");
        }
        if (amount == null) {
            throw new BusinessException("Deposit amount must not be null.");
        }
        BigDecimal roundedAmount = amount.setScale(2, RoundingMode.HALF_EVEN);
        if (roundedAmount.signum() <= 0) {
            throw new BusinessException("Deposit amount must be greater than zero.");
        }
        if (roundedAmount.compareTo(new BigDecimal("10000.00")) > 0) {
            log.warn("Attempted deposit exceeding the value of R$10000,00: {} for account ID: {}", roundedAmount, accountId);
        }

        Account account = accountService.getAccountById(accountId);
        if (!account.getAccountNumber().equals(accountNumber.trim())) {
            throw new BusinessException("The provided account ID and account number do not match.");
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException("Destination account must be ACTIVE.");
        }

        Deposit deposit = new Deposit(null, roundedAmount, LocalDateTime.now(clock),
                TransactionStatus.PENDING, account);
        account.credit(roundedAmount);
        deposit.markAsCompleted();
        try {
            return depositRepository.saveAndFlush(deposit);
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Could not process deposit due to a database constraint.");
        }
    }

    /**
     * Records a failed deposit transaction in the database for auditing purposes.
     *
     * @param accountId the unique identifier of the destination account
     * @param amount    the amount that was attempted to be deposited
     * @param reason    the reason for the failure
     */
    private void recordFailedDeposit(Long accountId, BigDecimal amount, String reason) {
        try {
            transactionTemplate.executeWithoutResult(status -> {
                Account account = accountService.getAccountById(accountId);
                BigDecimal recordedAmount = amount == null ? null : amount.setScale(2, RoundingMode.HALF_EVEN);
                Deposit failed = new Deposit(null, recordedAmount, LocalDateTime.now(clock),
                        TransactionStatus.PENDING, account);
                failed.markAsFailed(reason);
                depositRepository.saveAndFlush(failed);
            });
        } catch (ResourceNotFoundException e) {
            // account does not exist, so there is nothing to link the record to
        } catch (RuntimeException e) {
            log.error("Could not record the failed deposit for account {}", accountId, e);
        }
    }

    /**
     * Determines the failure reason for a deposit transaction based on the exception thrown.
     *
     * @param e the exception that caused the failure
     * @return a string describing the reason for the failure
     */
    private String failureReason(RuntimeException e) {
        if ((e instanceof BusinessException || e instanceof ResourceNotFoundException)
                && e.getMessage() != null) {
            return e.getMessage();
        }
        return "Unexpected error while processing the deposit.";
    }
}
