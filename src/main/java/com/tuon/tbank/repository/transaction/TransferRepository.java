package com.tuon.tbank.repository.transaction;

import com.tuon.tbank.entity.transaction.Transfer;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Provides the data access operations for the {@link Transfer} entity, providing persistence operations
 * and database queries.
 *
 * <p>Extends {@link JpaRepository}, inheriting standard CRUD operations, such as
 * saving, retrieving by ID, and deleting records.</p>
 */
public interface TransferRepository extends JpaRepository<Transfer, Long> {

    /**
     * Retrieves a transfer transaction by its ID and the ID of the source account.
     *
     * @param id the unique identifier of the transfer transaction
     * @param accountId the unique identifier of the source account
     * @return an Optional containing the transfer transaction if found, or empty if not found
     */
    Optional<Transfer> findByIdAndSourceAccountId (Long id, Long accountId);

    /**
     * Retrieves a transfer transaction by its ID and the ID of the destination account.
     *
     * @param id the unique identifier of the transfer transaction
     * @param accountId the unique identifier of the destination account
     * @return an Optional containing the transfer transaction if found, or empty if not found
     */
    Optional<Transfer> findByIdAndDestinationAccountId (Long id, Long accountId);

    /**
     * Retrieves a transfer transaction by its ID, the ID of the source account, and the ID of the destination account.
     *
     * @param id the unique identifier of the transfer transaction
     * @param sourceAccountId the unique identifier of the source account
     * @param destinationAccountId the unique identifier of the destination account
     * @return an Optional containing the transfer transaction if found, or empty if not found
     */
    Optional<Transfer> findByIdAndSourceAccountIdAndDestinationAccountId (Long id, Long sourceAccountId, Long destinationAccountId);

    /**
     * Retrieves all transfer transactions for a given source account.
     *
     * @param accountId the unique identifier of the source account
     * @return a List of transfer transactions for the given source account
     */
    List<Transfer> findBySourceAccountId (Long accountId);

    /**
     * Retrieves all transfer transactions for a given destination account.
     *
     * @param accountId the unique identifier of the destination account
     * @return a List of transfer transactions for the given destination account
     */
    List<Transfer> findByDestinationAccountId (Long accountId);

    /**
     * Retrieves all transfer transactions for a given source account and destination account.
     *
     * @param sourceAccountId the unique identifier of the source account
     * @param destinationAccountId the unique identifier of the destination account
     * @return a List of transfer transactions for the given source account and destination account
     */
    List<Transfer> findBySourceAccountIdAndDestinationAccountId (Long sourceAccountId, Long destinationAccountId);

    /**
     * Retrieves a list of transfer transactions with the specified amount and source account ID.
     *
     * @param amount the amount of the transfer transaction
     * @param accountId the unique identifier of the source account
     * @return a list of transfer transactions with the specified amount and source account ID
     */
    List<Transfer> findByAmountAndSourceAccountId (BigDecimal amount, Long accountId);

    /**
     * Retrieves a list of transfer transactions with the specified amount and destination account ID.
     *
     * @param amount the amount of the transfer transaction
     * @param accountId the unique identifier of the destination account
     * @return a list of transfer transactions with the specified amount and destination account ID
     */
    List<Transfer> findByAmountAndDestinationAccountId (BigDecimal amount, Long accountId);

    /**
     * Retrieves a list of transfer transactions with the specified amount, source account ID, and destination account ID.
     *
     * @param amount the amount of the transfer transaction
     * @param sourceAccountId the unique identifier of the source account
     * @param destinationAccountId the unique identifier of the destination account
     * @return a list of transfer transactions with the specified amount, source account ID, and destination account ID
     */
    List<Transfer> findByAmountAndSourceAccountIdAndDestinationAccountId (BigDecimal amount, Long sourceAccountId, Long destinationAccountId);

    /**
     * Retrieves a list of transfer transactions with the specified status and source account ID.
     *
     * @param status the status of the transfer transactions to search for
     * @param accountId the unique identifier of the source account
     * @return a list of transfer transactions with the specified status and source account ID
     */
    List<Transfer> findByStatusAndSourceAccountId (TransactionStatus status, Long accountId);

    /**
     * Retrieves a list of transfer transactions with the specified status and destination account ID.
     *
     * @param status the status of the transfer transactions to search for
     * @param accountId the unique identifier of the destination account
     * @return a list of transfer transactions with the specified status and destination account ID
     */
    List<Transfer> findByStatusAndDestinationAccountId (TransactionStatus status, Long accountId);

    /**
     * Retrieves a list of transfer transactions with the specified status, source account ID, and destination account ID.
     *
     * @param status the status of the transfer transactions to search for
     * @param sourceAccountId the unique identifier of the source account
     * @param destinationAccountId the unique identifier of the destination account
     * @return a list of transfer transactions with the specified status, source account ID, and destination account ID
     */
    List<Transfer> findByStatusAndSourceAccountIdAndDestinationAccountId (TransactionStatus status, Long sourceAccountId, Long destinationAccountId);

    /**
     * Retrieves a list of transfer transactions with timestamps between the specified values and associated with the specified source account IDs.
     *
     * @param timestampAfter the start timestamp for the search range
     * @param timestampBefore the end timestamp for the search range
     * @param accountId the unique identifier of the source account
     * @return a list of transfer transactions with timestamps between the specified values and associated with the specified source account IDs
     */
    List<Transfer> findByTimestampBetweenAndSourceAccountId (LocalDateTime timestampAfter, LocalDateTime timestampBefore, Long accountId);

    /**
     * Retrieves a list of transfer transactions with timestamps between the specified values and associated with the specified destination account IDs.
     *
     * @param timestampAfter the start timestamp for the search range
     * @param timestampBefore the end timestamp for the search range
     * @param accountId the unique identifier of the destination account
     * @return a list of transfer transactions with timestamps between the specified values and associated with the specified destination account IDs
     */
    List<Transfer> findByTimestampBetweenAndDestinationAccountId (LocalDateTime timestampAfter, LocalDateTime timestampBefore, Long accountId);

    /**
     * Retrieves a list of transfer transactions with timestamps between the specified values and associated with the specified source account IDs and destination account IDs.
     *
     * @param timestampAfter the start timestamp for the search range
     * @param timestampBefore the end timestamp for the search range
     * @param sourceAccountId the unique identifier of the source account
     * @param destinationAccountId the unique identifier of the destination account
     * @return a list of transfer transactions with timestamps between the specified values and associated with the specified source account IDs and destination account IDs
     */
    List<Transfer> findByTimestampBetweenAndSourceAccountIdAndDestinationAccountId (LocalDateTime timestampAfter, LocalDateTime timestampBefore, Long sourceAccountId, Long destinationAccountId);

    /**
     * Checks if a transfer transaction exists with the specified ID and source account ID.
     *
     * @param id the unique identifier of the transfer transaction
     * @param accountId the unique identifier of the source account
     * @return true if a transfer transaction exists with the specified ID and source account ID, false otherwise
     */
    boolean existsByIdAndSourceAccountId (Long id, Long accountId);

    /**
     * Checks if a transfer transaction exists with the specified ID and destination account ID.
     *
     * @param id the unique identifier of the transfer transaction
     * @param accountId the unique identifier of the destination account
     * @return true if a transfer transaction exists with the specified ID and destination account ID, false otherwise
     */
    boolean existsByIdAndDestinationAccountId (Long id, Long accountId);

    /**
     * Checks if a transfer transaction exists with the specified ID, source account ID, and destination account ID.
     *
     * @param id the unique identifier of the transfer transaction
     * @param sourceAccountId the unique identifier of the source account
     * @param destinationAccountId the unique identifier of the destination account
     * @return true if a transfer transaction exists with the specified ID, source account ID, and destination account ID, false otherwise
     */
    boolean existsByIdAndSourceAccountIdAndDestinationAccountId (Long id, Long sourceAccountId, Long destinationAccountId);

    /**
     * Checks if a transfer transaction exists with the specified amount and source account ID.
     *
     * @param amount the amount of the transfer transaction
     * @param accountId the unique identifier of the source account
     * @return true if a transfer transaction exists with the specified amount and source account ID, false otherwise
     */
    boolean existsByAmountAndSourceAccountId (BigDecimal amount, Long accountId);

    /**
     * Checks if a transfer transaction exists with the specified amount and destination account ID.
     *
     * @param amount the amount of the transfer transaction
     * @param accountId the unique identifier of the destination account
     * @return true if a transfer transaction exists with the specified amount and destination account ID, false otherwise
     */
    boolean existsByAmountAndDestinationAccountId (BigDecimal amount, Long accountId);

    /**
     * Checks if a transfer transaction exists with the specified amount, source account ID, and destination account ID.
     *
     * @param amount the amount of the transfer transaction
     * @param sourceAccountId the unique identifier of the source account
     * @param destinationAccountId the unique identifier of the destination account
     * @return true if a transfer transaction exists with the specified amount, source account ID, and destination account ID, false otherwise
     */
    boolean existsByAmountAndSourceAccountIdAndDestinationAccountId (BigDecimal amount, Long sourceAccountId, Long destinationAccountId);

    /**
     * Checks if a transfer transaction exists with the specified amount, source account ID, destination account ID, and ID.
     *
     * @param amount the amount of the transfer transaction
     * @param sourceAccountId the unique identifier of the source account
     * @param destinationAccountId the unique identifier of the destination account
     * @param id the unique identifier of the transfer transaction
     * @return true if a transfer transaction exists with the specified amount, source account ID, destination account ID, and ID, false otherwise
     */
    boolean existsByAmountAndSourceAccountIdAndDestinationAccountIdAndIdNot (BigDecimal amount, Long sourceAccountId, Long destinationAccountId, Long id);
}