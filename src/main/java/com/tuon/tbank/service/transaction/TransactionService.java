package com.tuon.tbank.service.transaction;

import com.tuon.tbank.entity.transaction.Transaction;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import com.tuon.tbank.exception.serviceException.BusinessException;
import com.tuon.tbank.exception.serviceException.ResourceNotFoundException;
import com.tuon.tbank.repository.transaction.TransactionRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing transactions, providing business logic and operations related to transaction management.
 *
 * <p>This service provides methods for retrieving transactions based on various criteria, such as ID, timestamp range, and status.</p>
 */
@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    /**
     * Constructs an instance of {@link TransactionService} with the specified {@link TransactionRepository}.
     *
     * @param transactionRepository the repository for accessing transaction data
     */
    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /**
     * Retrieves all transactions from the database.
     *
     * @return a list of all transactions
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    /**
     * Retrieves a transaction by its unique identifier.
     *
     * @param id the unique identifier of the transaction
     * @return the transaction with the specified ID
     * @throws BusinessException if the ID is null or not positive
     * @throws ResourceNotFoundException if no transaction is found with the specified ID
     */
    @Cacheable(cacheNames = "transactions", key = "#id")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public Transaction getTransactionById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("Transaction ID must be a positive number.");
        }
        Optional<Transaction> transaction = transactionRepository.findById(id);
        return transaction.orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
    }

    /**
     * Retrieves transactions that occurred within the specified timestamp range.
     *
     * @param startDate the start of the timestamp range
     * @param endDate   the end of the timestamp range
     * @return a list of transactions that occurred within the specified range
     * @throws BusinessException if either date is null or if the start date is after the end date
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transaction> getTransactionsByTimestampRange(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate == null || endDate == null) {
            throw new BusinessException("Start date and end date must not be null.");
        }
        if (startDate.isAfter(endDate)) {
            throw new BusinessException("Start date must be before end date.");
        }
        return transactionRepository.findByTimestampBetween(startDate, endDate);
    }

    /**
     * Retrieves transactions by their status.
     *
     * @param status the status of the transactions to retrieve
     * @return a list of transactions with the specified status
     * @throws BusinessException if the status is null or invalid
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transaction> getTransactionsByStatus(TransactionStatus status) {
        if (status == null) {
            throw new BusinessException("Transaction status must not be null.");
        }
        if (status != TransactionStatus.PENDING && status != TransactionStatus.COMPLETED && status != TransactionStatus.FAILED
                && status != TransactionStatus.REVERSED && status != TransactionStatus.CANCELED) {
            throw new BusinessException("Invalid transaction status: " + status);
        }
        return transactionRepository.findByStatus(status);
    }

    /**
     * Retrieves all pending transactions.
     *
     * @return a list of all pending transactions
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transaction> getAllPendingTransactions() {
        return transactionRepository.findByStatus(TransactionStatus.PENDING);
    }

    /**
     * Retrieves all completed transactions.
     *
     * @return a list of all completed transactions
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transaction> getAllCompletedTransactions() {
        return transactionRepository.findByStatus(TransactionStatus.COMPLETED);
    }

    /**
     * Retrieves all failed transactions.
     *
     * @return a list of all failed transactions
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transaction> getAllFailedTransactions() {
        return transactionRepository.findByStatus(TransactionStatus.FAILED);
    }

    /**
     * Retrieves all reversed transactions.
     *
     * @return a list of all reversed transactions
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transaction> getAllReversedTransactions() {
        return transactionRepository.findByStatus(TransactionStatus.REVERSED);
    }

    /**
     * Retrieves all canceled transactions.
     *
     * @return a list of all canceled transactions
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<Transaction> getAllCanceledTransactions() {
        return transactionRepository.findByStatus(TransactionStatus.CANCELED);
    }

    /**
     * Checks if a transaction exists with the specified amount.
     *
     * @param amount the amount of the transaction to check
     * @throws BusinessException if the amount is null or not positive
     * @throws ResourceNotFoundException if no transaction is found with the specified amount
     */
    @PreAuthorize("@accountAuthorization.canAdministerAccount(authentication)")
    public void checkIfTransactionExistsByAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Transaction amount must be a positive number.");
        }
        boolean exists = transactionRepository.existsByAmount(amount);
        if (!exists) {
            throw new ResourceNotFoundException("Transaction not found with amount: " + amount);
        }
    }

    /**
     * Checks if a transaction exists with the specified amount and a different ID.
     *
     * @param amount the amount of the transaction to check
     * @param id     the ID of the transaction to exclude from the check
     * @throws BusinessException if the amount is null or not positive, or if the ID is null or not positive
     * @throws ResourceNotFoundException if no transaction is found with the specified amount and a different ID
     */
    @PreAuthorize("@accountAuthorization.canAdministerAccount(authentication)")
    public void checkIfTransactionExistsByAmountAndIdNot(BigDecimal amount, Long id) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Transaction amount must be a positive number.");
        }
        if (id == null || id <= 0) {
            throw new BusinessException("Transaction ID must be a positive number.");
        }
        boolean exists = transactionRepository.existsByAmountAndIdNot(amount, id);
        if (!exists) {
            throw new ResourceNotFoundException("Transaction not found with amount: " + amount + " and ID not equal to: " + id);
        }
    }
}
