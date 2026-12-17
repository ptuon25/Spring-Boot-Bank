package com.tuon.tbank.service.transaction;

import com.tuon.tbank.entity.account.Account;
import com.tuon.tbank.entity.transaction.Transfer;
import com.tuon.tbank.enums.account.AccountStatus;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import com.tuon.tbank.exception.serviceException.BusinessException;
import com.tuon.tbank.exception.serviceException.DatabaseException;
import com.tuon.tbank.exception.serviceException.InsufficientBalanceException;
import com.tuon.tbank.exception.serviceException.ResourceNotFoundException;
import com.tuon.tbank.repository.transaction.TransferRepository;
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
 * Service class for managing transfer transactions between accounts.
 *
 * <p>This service provides methods to register, retrieve, and manage transfer transactions.</p>
 *
 * <p>It handles the business logic related to transfers, including validation of account status,
 * balance checks, and recording failed transfers.</p>
 */
@Slf4j
@Service
public class TransferService {

    private final TransferRepository transferRepository;
    private final AccountService accountService;
    private final Clock clock;
    private final TransactionTemplate transactionTemplate;

    /**
     * Constructs a new TransferService with the specified dependencies.
     *
     * @param transferRepository the repository for managing transfer transactions
     * @param accountService the service for managing accounts
     * @param clock the clock used for timestamping transactions
     * @param transactionTemplate the transaction template for managing database transactions
     */
    public TransferService(TransferRepository transferRepository, AccountService accountService, Clock clock, TransactionTemplate transactionTemplate) {
        this.transferRepository = transferRepository;
        this.accountService = accountService;
        this.clock = clock;
        this.transactionTemplate = transactionTemplate;
    }

    /**
     * Retrieves all transfer transactions.
     *
     * @return a list of all transfer transactions
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transfer> getAllTransfers () {
        return transferRepository.findAll();
    }

    /**
     * Retrieves a transfer transaction by its unique identifier.
     *
     * @param id the unique identifier of the transfer transaction
     * @return the transfer transaction with the specified ID
     * @throws BusinessException if the provided ID is null or not a positive number
     * @throws ResourceNotFoundException if no transfer transaction is found with the specified ID
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public Transfer getTransferById (Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("Transfer ID must be a positive number.");
        }
        Optional<Transfer> transferOptional = transferRepository.findById(id);
        return transferOptional.orElseThrow(() -> new ResourceNotFoundException("Transfer not found with ID: " + id));
    }

    /**
     * Retrieves a transfer transaction by its unique identifier and the source account ID.
     *
     * @param id the unique identifier of the transfer transaction
     * @param accountId the unique identifier of the source account
     * @return the transfer transaction with the specified ID and source account ID
     * @throws BusinessException if the provided ID or account ID is null or not a positive number
     * @throws ResourceNotFoundException if no transfer transaction is found with the specified ID and source account ID
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public Transfer getTransferByIdAndSourceAccountId (Long id, Long accountId) {
        if (id == null || id <= 0) {
            throw new BusinessException("Transfer ID must be a positive number.");
        }
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID must be a positive number.");
        }
        Optional<Transfer> transferOptional = transferRepository.findByIdAndSourceAccountId(id, accountId);
        return transferOptional.orElseThrow(() -> new ResourceNotFoundException("Transfer not found with ID: " + id + " and Source Account ID: " + accountId));
    }

    /**
     * Retrieves a transfer transaction by its unique identifier and the destination account ID.
     *
     * @param id the unique identifier of the transfer transaction
     * @param accountId the unique identifier of the destination account
     * @return the transfer transaction with the specified ID and destination account ID
     * @throws BusinessException if the provided ID or account ID is null or not a positive number
     * @throws ResourceNotFoundException if no transfer transaction is found with the specified ID and destination account ID
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public Transfer getTransferByIdAndDestinationAccountId (Long id, Long accountId) {
        if (id == null || id <= 0) {
            throw new BusinessException("Transfer ID must be a positive number.");
        }
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID must be a positive number.");
        }
        Optional<Transfer> transferOptional = transferRepository.findByIdAndDestinationAccountId(id, accountId);
        return transferOptional.orElseThrow(() -> new ResourceNotFoundException("Transfer not found with ID: " + id + " and Destination Account ID: " + accountId));
    }

    /**
     * Retrieves a transfer transaction by its unique identifier, source account ID, and destination account ID.
     *
     * @param id the unique identifier of the transfer transaction
     * @param sourceAccountId the unique identifier of the source account
     * @param destinationAccountId the unique identifier of the destination account
     * @return the transfer transaction with the specified ID, source account ID, and destination account ID
     * @throws BusinessException if any of the provided IDs are null or not positive numbers
     * @throws ResourceNotFoundException if no transfer transaction is found with the specified IDs
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public Transfer getTransferByIdAndSourceAccountIdAndDestinationAccountId (Long id, Long sourceAccountId, Long destinationAccountId) {
        if (id == null || id <= 0) {
            throw new BusinessException("Transfer ID must be a positive number.");
        }
        if (sourceAccountId == null || sourceAccountId <= 0) {
            throw new BusinessException("Source Account ID must be a positive number.");
        }
        if (destinationAccountId == null || destinationAccountId <= 0) {
            throw new BusinessException("Destination Account ID must be a positive number.");
        }
        Optional<Transfer> transferOptional = transferRepository.findByIdAndSourceAccountIdAndDestinationAccountId(id, sourceAccountId, destinationAccountId);
        return transferOptional.orElseThrow(() -> new ResourceNotFoundException("Transfer not found with ID: " + id + " and Source Account ID: " + sourceAccountId + " and Destination Account ID: " + destinationAccountId));
    }

    /**
     * Retrieves all transfer transactions initiated from the specified source account ID.
     *
     * @param sourceAccountId the unique identifier of the source account
     * @return a list of transfer transactions initiated from the specified source account ID
     * @throws BusinessException if the provided source account ID is null or not a positive number
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transfer> getTransfersBySourceAccountId (Long sourceAccountId) {
        if (sourceAccountId == null || sourceAccountId <= 0) {
            throw new BusinessException("Source Account ID must be a positive number.");
        }
        return transferRepository.findBySourceAccountId(sourceAccountId);
    }

    /**
     * Retrieves all transfer transactions initiated to the specified destination account ID.
     *
     * @param destinationAccountId the unique identifier of the destination account
     * @return a list of transfer transactions initiated to the specified destination account ID
     * @throws BusinessException if the provided destination account ID is null or not a positive number
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transfer> getTransfersByDestinationAccountId (Long destinationAccountId) {
        if (destinationAccountId == null || destinationAccountId <= 0) {
            throw new BusinessException("Destination Account ID must be a positive number.");
        }
        return transferRepository.findByDestinationAccountId(destinationAccountId);
    }

    /**
     * Retrieves all transfer transactions initiated from the specified source account ID and directed to the specified destination account ID.
     *
     * @param sourceAccountId the unique identifier of the source account
     * @param destinationAccountId the unique identifier of the destination account
     * @return a list of transfer transactions initiated from the specified source account ID and directed to the specified destination account ID
     * @throws BusinessException if either of the provided account IDs is null or not a positive number
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transfer> getTransfersBySourceAccountIdAndDestinationAccountId (Long sourceAccountId, Long destinationAccountId) {
        if (sourceAccountId == null || sourceAccountId <= 0) {
            throw new BusinessException("Source Account ID must be a positive number.");
        }
        if (destinationAccountId == null || destinationAccountId <= 0) {
            throw new BusinessException("Destination Account ID must be a positive number.");
        }
        return transferRepository.findBySourceAccountIdAndDestinationAccountId(sourceAccountId, destinationAccountId);
    }

    /**
     * Retrieves all transfer transactions with the specified amount and initiated from the specified source account ID.
     *
     * @param amount the amount of the transfer transactions
     * @param sourceAccountId the unique identifier of the source account
     * @return a list of transfer transactions with the specified amount and initiated from the specified source account ID
     * @throws BusinessException if the provided amount is null or not a positive number, or if the source account ID is null or not a positive number
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transfer> getTransfersByAmountAndSourceAccountId (BigDecimal amount, Long sourceAccountId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Amount must be a positive number.");
        }
        if (sourceAccountId == null || sourceAccountId <= 0) {
            throw new BusinessException("Source Account ID must be a positive number.");
        }
        return transferRepository.findByAmountAndSourceAccountId(amount, sourceAccountId);
    }

    /**
     * Retrieves all transfer transactions with the specified amount and directed to the specified destination account ID.
     *
     * @param amount the amount of the transfer transactions
     * @param destinationAccountId the unique identifier of the destination account
     * @return a list of transfer transactions with the specified amount and directed to the specified destination account ID
     * @throws BusinessException if the provided amount is null or not a positive number, or if the destination account ID is null or not a positive number
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transfer> getTransfersByAmountAndDestinationAccountId (BigDecimal amount, Long destinationAccountId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Amount must be a positive number.");
        }
        if (destinationAccountId == null || destinationAccountId <= 0) {
            throw new BusinessException("Destination Account ID must be a positive number.");
        }
        return transferRepository.findByAmountAndDestinationAccountId(amount, destinationAccountId);
    }

    /**
     * Retrieves all transfer transactions initiated from the specified source account ID and directed to the specified destination account ID.
     *
     * @param sourceAccountId the unique identifier of the source account
     * @param destinationAccountId the unique identifier of the destination account
     * @return a list of transfer transactions initiated from the specified source account ID and directed to the specified destination account ID
     * @throws BusinessException if either of the provided account IDs is null or not a positive number
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transfer> getTransfersByAmountAndSourceAccountIdAndDestinationAccountId (BigDecimal amount, Long sourceAccountId, Long destinationAccountId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Amount must be a positive number.");
        }
        if (sourceAccountId == null || sourceAccountId <= 0) {
            throw new BusinessException("Source Account ID must be a positive number.");
        }
        if (destinationAccountId == null || destinationAccountId <= 0) {
            throw new BusinessException("Destination Account ID must be a positive number.");
        }
        return transferRepository.findByAmountAndSourceAccountIdAndDestinationAccountId(amount, sourceAccountId, destinationAccountId);
    }

    /**
     * Retrieves all transfer transactions with the specified status and initiated from the specified source account ID.
     *
     * @param status the status of the transfer transactions
     * @param sourceAccountId the unique identifier of the source account
     * @return a list of transfer transactions with the specified status and initiated from the specified source account ID
     * @throws BusinessException if the provided status is null or invalid, or if the source account ID is null or not a positive number
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transfer> getTransfersByStatusAndSourceAccountId (TransactionStatus status, Long sourceAccountId) {
        if (status == null) {
            throw new BusinessException("Transaction status must not be null.");
        }
        if (status != TransactionStatus.PENDING && status != TransactionStatus.COMPLETED && status != TransactionStatus.FAILED && status != TransactionStatus.CANCELED) {
            throw new BusinessException("Invalid transaction status: " + status);
        }
        if (sourceAccountId == null || sourceAccountId <= 0) {
            throw new BusinessException("Source Account ID must be a positive number.");
        }
        return transferRepository.findByStatusAndSourceAccountId(status, sourceAccountId);
    }

    /**
     * Retrieves all transfer transactions with the specified status and directed to the specified destination account ID.
     *
     * @param status the status of the transfer transactions
     * @param destinationAccountId the unique identifier of the destination account
     * @return a list of transfer transactions with the specified status and directed to the specified destination account ID
     * @throws BusinessException if the provided status is null or invalid, or if the destination account ID is null or not a positive number
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transfer> getTransfersByStatusAndDestinationAccountId (TransactionStatus status, Long destinationAccountId) {
        if (status == null) {
            throw new BusinessException("Transaction status must not be null.");
        }
        if (status != TransactionStatus.PENDING && status != TransactionStatus.COMPLETED && status != TransactionStatus.FAILED && status != TransactionStatus.CANCELED) {
            throw new BusinessException("Invalid transaction status: " + status);
        }
        if (destinationAccountId == null || destinationAccountId <= 0) {
            throw new BusinessException("Destination Account ID must be a positive number.");
        }
        return transferRepository.findByStatusAndDestinationAccountId(status, destinationAccountId);
    }

    /**
     * Retrieves all transfer transactions with the specified status, initiated from the specified source account ID, and directed to the specified destination account ID.
     *
     * @param status the status of the transfer transactions
     * @param sourceAccountId the unique identifier of the source account
     * @param destinationAccountId the unique identifier of the destination account
     * @return a list of transfer transactions with the specified status, initiated from the specified source account ID, and directed to the specified destination account ID
     * @throws BusinessException if the provided status is null or invalid, or if either of the provided account IDs is null or not a positive number
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transfer> getTransfersByStatusAndSourceAccountIdAndDestinationAccountId (TransactionStatus status, Long sourceAccountId, Long destinationAccountId) {
        if (status == null) {
            throw new BusinessException("Transaction status must not be null.");
        }
        if (status != TransactionStatus.PENDING && status != TransactionStatus.COMPLETED && status != TransactionStatus.FAILED && status != TransactionStatus.CANCELED) {
            throw new BusinessException("Invalid transaction status: " + status);
        }
        if (sourceAccountId == null || sourceAccountId <= 0) {
            throw new BusinessException("Source Account ID must be a positive number.");
        }
        if (destinationAccountId == null || destinationAccountId <= 0) {
            throw new BusinessException("Destination Account ID must be a positive number.");
        }
        return transferRepository.findByStatusAndSourceAccountIdAndDestinationAccountId(status, sourceAccountId, destinationAccountId);
    }

    /**
     * Retrieves all transfer transactions initiated from the specified source account ID within the specified timestamp range.
     *
     * @param startTimestamp the start timestamp of the range
     * @param endTimestamp the end timestamp of the range
     * @param sourceAccountId the unique identifier of the source account
     * @return a list of transfer transactions initiated from the specified source account ID within the specified timestamp range
     * @throws BusinessException if either of the provided timestamps is null or if the start timestamp is after the end timestamp, or if the source account ID is null or not a positive number
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transfer> getTransfersByTimestampAndSourceAccountId (LocalDateTime startTimestamp, LocalDateTime endTimestamp, Long sourceAccountId) {
        if (startTimestamp == null || endTimestamp == null) {
            throw new BusinessException("Start timestamp and end timestamp must not be null.");
        }
        if (startTimestamp.isAfter(endTimestamp)) {
            throw new BusinessException("Start timestamp must be before end timestamp.");
        }
        if (sourceAccountId == null || sourceAccountId <= 0) {
            throw new BusinessException("Source Account ID must be a positive number.");
        }
        return transferRepository.findByTimestampBetweenAndSourceAccountId(startTimestamp, endTimestamp, sourceAccountId);
    }

    /**
     * Retrieves all transfer transactions directed to the specified destination account ID within the specified timestamp range.
     *
     * @param startTimestamp the start timestamp of the range
     * @param endTimestamp the end timestamp of the range
     * @param destinationAccountId the unique identifier of the destination account
     * @return a list of transfer transactions directed to the specified destination account ID within the specified timestamp range
     * @throws BusinessException if either of the provided timestamps is null or if the start timestamp is after the end timestamp, or if the destination account ID is null or not a positive number
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transfer> getTransfersByTimestampAndDestinationAccountId (LocalDateTime startTimestamp, LocalDateTime endTimestamp, Long destinationAccountId) {
        if (startTimestamp == null || endTimestamp == null) {
            throw new BusinessException("Start timestamp and end timestamp must not be null.");
        }
        if (startTimestamp.isAfter(endTimestamp)) {
            throw new BusinessException("Start timestamp must be before end timestamp.");
        }
        if (destinationAccountId == null || destinationAccountId <= 0) {
            throw new BusinessException("Destination Account ID must be a positive number.");
        }
        return transferRepository.findByTimestampBetweenAndDestinationAccountId(startTimestamp, endTimestamp, destinationAccountId);
    }

    /**
     * Retrieves all transfer transactions initiated from the specified source account ID and directed to the specified destination account ID within the specified timestamp range.
     *
     * @param startTimestamp the start timestamp of the range
     * @param endTimestamp the end timestamp of the range
     * @param sourceAccountId the unique identifier of the source account
     * @param destinationAccountId the unique identifier of the destination account
     * @return a list of transfer transactions initiated from the specified source account ID and directed to the specified destination account ID within the specified timestamp range
     * @throws BusinessException if either of the provided timestamps is null or if the start timestamp is after the end timestamp, or if either of the provided account IDs is null or not a positive number
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transfer> getTransfersByTimestampAndSourceAccountIdAndDestinationAccountId (LocalDateTime startTimestamp, LocalDateTime endTimestamp, Long sourceAccountId, Long destinationAccountId) {
        if (startTimestamp == null || endTimestamp == null) {
            throw new BusinessException("Start timestamp and end timestamp must not be null.");
        }
        if (startTimestamp.isAfter(endTimestamp)) {
            throw new BusinessException("Start timestamp must be before end timestamp.");
        }
        if (sourceAccountId == null || sourceAccountId <= 0) {
            throw new BusinessException("Source Account ID must be a positive number.");
        }
        if (destinationAccountId == null || destinationAccountId <= 0) {
            throw new BusinessException("Destination Account ID must be a positive number.");
        }
        return transferRepository.findByTimestampBetweenAndSourceAccountIdAndDestinationAccountId(startTimestamp, endTimestamp, sourceAccountId, destinationAccountId);
    }

    /**
     * Registers a transfer transaction between two accounts.
     *
     * @param sourceAccountId the unique identifier of the source account
     * @param sourceAccountNumber the account number of the source account
     * @param destinationAccountId the unique identifier of the destination account
     * @param destinationAccountNumber the account number of the destination account
     * @param amount the amount to be transferred
     * @return the registered transfer transaction
     * @throws BusinessException if any validation fails during the transfer process
     * @throws InsufficientBalanceException if the source account has insufficient balance for the transfer
     * @throws DatabaseException if there is a database constraint violation during the transfer process
     */
    @PreAuthorize("@transactionAuthorization.canOperateAccount(#sourceAccountId, authentication)")
    public Transfer registerTransfer (Long sourceAccountId, String sourceAccountNumber, Long destinationAccountId, String destinationAccountNumber,
                                      BigDecimal amount) {
        try {
            Transfer transfer = transactionTemplate.execute(status -> executeTransfer(sourceAccountId, sourceAccountNumber, destinationAccountId, destinationAccountNumber, amount));
            if (transfer.getAmount().compareTo(new BigDecimal("10000.00")) > 0) {
                log.warn("Completed transfer exceeding the value of R$10000,00: {}, from account ID:{} -> to account ID: {}", transfer.getAmount(),
                        sourceAccountId, destinationAccountId);
            }
            return transfer;
        } catch (RuntimeException e) {
            recordFailedTransfer(sourceAccountId, destinationAccountId, amount, failureReason(e));
            throw e;
        }
    }

    // AUXILIARY

    /**
     * Executes the transfer transaction between two accounts.
     *
     * @param sourceAccountId the unique identifier of the source account
     * @param sourceAccountNumber the account number of the source account
     * @param destinationAccountId the unique identifier of the destination account
     * @param destinationAccountNumber the account number of the destination account
     * @param amount the amount to be transferred
     * @return the executed transfer transaction
     * @throws BusinessException if any validation fails during the transfer process
     * @throws InsufficientBalanceException if the source account has insufficient balance for the transfer
     * @throws DatabaseException if there is a database constraint violation during the transfer process
     */
    private Transfer executeTransfer (Long sourceAccountId, String sourceAccountNumber,  Long destinationAccountId, String destinationAccountNumber,
                                      BigDecimal amount) {
        if (sourceAccountId == null || sourceAccountId <= 0) {
            throw new BusinessException("Source Account ID must be a positive number.");
        }
        if (sourceAccountNumber == null || sourceAccountNumber.isEmpty()) {
            throw new BusinessException("Source Account Number must not be null or empty.");
        }
        if (destinationAccountId == null || destinationAccountId <= 0) {
            throw new BusinessException("Destination Account ID must be a positive number.");
        }
        if (destinationAccountNumber == null || destinationAccountNumber.isEmpty()) {
            throw new BusinessException("Destination Account Number must not be null or empty.");
        }
        if (amount == null) {
            throw new BusinessException("Transfer amount must not be null.");
        }

        BigDecimal roundedAmount = amount.setScale(2, RoundingMode.HALF_EVEN);
        if (roundedAmount.signum() <= 0) {
            throw new BusinessException("Deposit amount must be greater than zero.");
        }
        if (roundedAmount.compareTo(new BigDecimal("10000.00")) > 0) {
            log.warn("Attempted transfer exceeding the value of R$10000,00: {}, from account ID:{} -> to account ID: {}", roundedAmount, sourceAccountId, destinationAccountId);
        }

        Account sourceAccount = accountService.getAccountById(sourceAccountId);
        Account destinationAccount = accountService.getAccountById(destinationAccountId);
        if (!sourceAccount.getAccountNumber().equals(sourceAccountNumber.trim())) {
            throw new BusinessException("The provided account ID and source account number do not match.");
        }
        if (sourceAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException("Source account must be ACTIVE.");
        }
        if (sourceAccount.getBalance().compareTo(roundedAmount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance for transfer. Available balance: " + sourceAccount.getBalance() + ", requested withdrawal amount: " + roundedAmount);
        }
        if (!destinationAccount.getAccountNumber().equals(destinationAccountNumber.trim())) {
            throw new BusinessException("The provided account ID and destination account number do not match.");
        }
        if (destinationAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException("Destination account must be ACTIVE.");
        }

        Transfer transfer = new Transfer(null, roundedAmount, LocalDateTime.now(clock), TransactionStatus.PENDING, sourceAccount, destinationAccount);
        sourceAccount.debit(roundedAmount);
        destinationAccount.credit(roundedAmount);
        transfer.markAsCompleted();
        try {
            return transferRepository.saveAndFlush(transfer);
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Could not process deposit due to a database constraint.");
        }

    }

    private void recordFailedTransfer (Long sourceAccountId, Long destinationAccountId, BigDecimal amount, String reason) {
        try{
            transactionTemplate.executeWithoutResult(status -> {
                Account sourceAccount = accountService.getAccountById(sourceAccountId);
                Account destinationAccount = accountService.getAccountById(destinationAccountId);
                BigDecimal recordedAmount = amount == null ? null : amount.setScale(2, RoundingMode.HALF_EVEN);
                Transfer failed = new Transfer(null, recordedAmount, LocalDateTime.now(clock), TransactionStatus.PENDING, sourceAccount, destinationAccount);
                failed.markAsFailed(reason);
                transferRepository.saveAndFlush(failed);
            });
        } catch (ResourceNotFoundException e) {
            log.error("Could not find the account for the failed transfer: sourceAccountId={}, destinationAccountId={}", sourceAccountId, destinationAccountId, e);
        } catch (RuntimeException e) {
            log.error("Could not record the failed transfer for sourceAccountId={} and destinationAccountId={}", sourceAccountId, destinationAccountId, e);
        }
    }

    /**
     * Determines the failure reason for a transfer transaction based on the exception thrown.
     *
     * @param e the exception that caused the failure
     * @return a string describing the reason for the failure
     */
    private String failureReason(RuntimeException e) {
        if ((e instanceof BusinessException || e instanceof ResourceNotFoundException)
                && e.getMessage() != null) {
            return e.getMessage();
        }
        return "Unexpected error while processing the transfer.";
    }

}