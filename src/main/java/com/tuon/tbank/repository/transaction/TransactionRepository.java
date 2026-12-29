package com.tuon.tbank.repository.transaction;

import com.tuon.tbank.entity.transaction.Transaction;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Provides the data access operations for the {@link Transaction} entity, providing persistence operations
 * and database queries.
 *
 * <p>Extends {@link JpaRepository}, inheriting standard CRUD operations, such as
 * saving, retrieving by ID, and deleting records.</p>
 */
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Loads and locks a transaction while a reversal request is created or reviewed.
     *
     * @param id the transaction ID
     * @return the locked transaction, if present
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Transaction t where t.id = :id")
    Optional<Transaction> findByIdForUpdate(@Param("id") Long id);

    /**
     * Retrieves a list of transactions that occurred between the specified start and end timestamps.
     *
     * @param start the start timestamp for the search range
     * @param end the end timestamp for the search range
     * @return a list of transactions that occurred within the specified time range
     */
    List<Transaction> findByTimestampBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Retrieves a list of transactions with the specified status.
     *
     * @param status the status of the transactions to search for
     * @return a list of transactions with the specified status
     */
    List<Transaction> findByStatus(TransactionStatus status);

    /**
     * Checks if a transaction with the specified amount exists.
     *
     * @param amount the amount of the transaction to search for
     * @return true if a transaction with the specified amount exists, false otherwise
     */
    boolean existsByAmount (BigDecimal amount);

    /**
     * Checks if a transaction with the specified amount and ID exists.
     *
     * @param amount the amount of the transaction to search for
     * @param id the ID of the transaction to exclude from the search
     * @return true if a transaction with the specified amount and ID exists, false otherwise
     */
    boolean existsByAmountAndIdNot(BigDecimal amount, Long id);
}