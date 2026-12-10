package com.tuon.tbank.repository.transaction;

import com.tuon.tbank.entity.account.Account;
import com.tuon.tbank.entity.transaction.Deposit;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Provides the data access operations for the {@link Deposit} entity, providing persistence operations
 * and database queries.
 *
 * <p>Extends {@link JpaRepository}, inheriting standard CRUD operations, such as
 * saving, retrieving by ID, and deleting records.</p>
 */
public interface DepositRepository extends JpaRepository<Deposit, Long> {

    /**
     * Retrieves a deposit transaction by its ID and the ID of the destination account.
     *
     * @param id the unique identifier of the deposit transaction
     * @param accountId the unique identifier of the destination account
     * @return an Optional containing the deposit transaction if found, or empty if not found
     */
    Optional<Deposit> findByIdAndDestinationAccountId(Long id, Long accountId);

    /**
     * Retrieves a list of deposit transactions associated with the specified destination account ID.
     *
     * @param accountId the unique identifier of the destination account
     * @return a list of deposit transactions associated with the specified destination account ID
     */
    List<Deposit> findByDestinationAccountId(Long accountId);

    /**
     * Retrieves a list of deposit transactions with the specified amount and destination account ID.
     *
     * @param amount the amount of the deposit transaction
     * @param accountId the unique identifier of the destination account
     * @return a list of deposit transactions with the specified amount and destination account ID
     */
    List<Deposit> findByAmountAndDestinationAccountId(BigDecimal amount, Long accountId);

    /**
     * Retrieves a list of deposit transactions with the specified status and destination account ID.
     *
     * @param status the status of the deposit transactions to search for
     * @param accountId the unique identifier of the destination account
     * @return a list of deposit transactions with the specified status and destination account ID
     */
    List<Deposit> findByStatusAndDestinationAccountId(TransactionStatus status, Long accountId);

    /**
     * Retrieves a list of deposit transactions with timestamps between the specified values and associated with the specified destination account IDs.
     *
     * @param startTimestamp the start timestamp for the search range
     * @param endTimestamp the end timestamp for the search range
     * @param destinationAccount_id the unique identifier of the first destination account
     * @return a list of deposit transactions with timestamps between the specified values and associated with the specified destination account IDs
     */
    List<Deposit> findByTimestampBetweenAndDestinationAccountId(LocalDateTime startTimestamp, LocalDateTime endTimestamp, Long destinationAccount_id);

    /**
     * Checks if a deposit transaction with the specified amount and destination account ID exists.
     *
     * @param amount the amount of the deposit transaction to search for
     * @param accountId the unique identifier of the destination account
     * @return true if a deposit transaction with the specified amount and destination account ID exists, false otherwise
     */
    boolean existsByAmountAndDestinationAccountId(BigDecimal amount, Long accountId);

    /**
     * Checks if a deposit transaction with the specified amount, destination account ID, and excluding the specified transaction ID exists.
     *
     * @param amount the amount of the deposit transaction to search for
     * @param accountId the unique identifier of the destination account
     * @param id the unique identifier of the deposit transaction to exclude from the search
     * @return true if a deposit transaction with the specified amount, destination account ID, and excluding the specified transaction ID exists, false otherwise
     */
    boolean existsByAmountAndDestinationAccountIdAndIdNot(BigDecimal amount, Long accountId, Long id);

    /**
     * Checks if a deposit transaction with the specified destination account exists.
     *
     * @param destinationAccount the destination account to search for
     * @return true if a deposit transaction with the specified destination account exists, false otherwise
     */
    boolean existsByDestinationAccount(Account destinationAccount);

    /**
     * Checks if a deposit transaction with the specified destination account and excluding the specified transaction ID exists.
     *
     * @param destinationAccount the destination account to search for
     * @param id the unique identifier of the deposit transaction to exclude from the search
     * @return true if a deposit transaction with the specified destination account and excluding the specified transaction ID exists, false otherwise
     */
    boolean existsByDestinationAccountAndIdNot(Account destinationAccount, Long id);


}