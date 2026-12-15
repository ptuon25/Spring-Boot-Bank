package com.tuon.tbank.repository.transaction;

import com.tuon.tbank.entity.account.Account;
import com.tuon.tbank.entity.transaction.Withdrawal;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Provides the data access operations for the {@link Withdrawal} entity, providing persistence operations
 * and database queries.
 *
 * <p>Extends {@link JpaRepository}, inheriting standard CRUD operations, such as
 * saving, retrieving by ID, and deleting records.</p>
 */
public interface WithdrawalRepository extends JpaRepository<Withdrawal, Long> {

    /**
     * Retrieves a withdrawal transaction by its ID and the ID of the source account.
     *
     * @param id the unique identifier of the withdrawal transaction
     * @param accountId the unique identifier of the source account
     * @return an Optional containing the withdrawal transaction if found, or empty if not found
     */
    Optional<Withdrawal> findByIdAndSourceAccountId (Long id, Long accountId);

    /**
     * Retrieves all withdrawal transactions for a given source account.
     *
     * @param accountId the unique identifier of the source account
     * @return a List of withdrawal transactions for the given source account
     */
    List<Withdrawal> findBySourceAccountId(Long accountId);

    /**
     * Retrieves a list of withdrawal transactions with the specified amount and source account ID.
     *
     * @param amount the amount of the withdrawal transaction
     * @param accountId the unique identifier of the source account
     * @return a list of withdrawal transactions with the specified amount and source account ID
     */
    List<Withdrawal> findByAmountAndSourceAccountId(BigDecimal amount, Long accountId);

    /**
     * Retrieves a list of withdrawal transactions with the specified status and source account ID.
     *
     * @param status the status of the withdrawal transactions to search for
     * @param accountId the unique identifier of the source account
     * @return a list of withdrawal transactions with the specified status and source account ID
     */
    List<Withdrawal> findByStatusAndSourceAccountId(TransactionStatus status, Long accountId);

    /**
     * Retrieves a list of withdrawal transactions with timestamps between the specified values and associated with the specified source account IDs.
     *
     * @param timestampAfter the start timestamp for the search range
     * @param timestampBefore the end timestamp for the search range
     * @param accountId the unique identifier of the source account
     * @return a list of withdrawal transactions with timestamps between the specified values and associated with the specified source account IDs
     */
    List<Withdrawal> findByTimestampBetweenAndSourceAccountId(LocalDateTime timestampAfter, LocalDateTime timestampBefore, Long accountId);

    /**
     * Checks if a withdrawal transaction exists with the specified amount and source account ID.
     *
     * @param amount the amount of the withdrawal transaction
     * @param accountId the unique identifier of the source account
     * @return true if a withdrawal transaction exists with the specified amount and source account ID, false otherwise
     */
    boolean existsByAmountAndSourceAccountId(BigDecimal amount, Long accountId);

    /**
     * Checks if a withdrawal transaction exists with the specified amount and source account ID, excluding the one with the given ID.
     *
     * @param amount the amount of the withdrawal transaction
     * @param accountId the unique identifier of the source account
     * @param id the unique identifier of the withdrawal transaction to exclude
     * @return true if a withdrawal transaction exists with the specified amount and source account ID, false otherwise
     */
    boolean existsByAmountAndSourceAccountIdAndIdNot (BigDecimal amount, Long accountId, Long id);

    /**
     * Checks if a withdrawal transaction exists for the specified source account.
     *
     * @param sourceAccount the source account to check for existing withdrawal transactions
     * @return true if a withdrawal transaction exists for the specified source account, false otherwise
     */
    boolean existsBySourceAccount (Account sourceAccount);

    /**
     * Checks if a withdrawal transaction exists for the specified source account, excluding the one with the given ID.
     *
     * @param sourceAccount the source account to check for existing withdrawal transactions
     * @param id the unique identifier of the withdrawal transaction to exclude
     * @return true if a withdrawal transaction exists for the specified source account, false otherwise
     */
    boolean existsBySourceAccountAndIdNot (Account sourceAccount, Long id);
}