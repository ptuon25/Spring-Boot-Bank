package com.tuon.tbank.repository.transaction.reversalTransaction;

import com.tuon.tbank.entity.person.Employee;
import com.tuon.tbank.entity.person.Person;
import com.tuon.tbank.entity.transaction.reversalTransaction.TransactionReversal;
import com.tuon.tbank.enums.transaction.ReversalReason;
import com.tuon.tbank.enums.transaction.ReversalStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing TransactionReversal entities.
 *
 * <p>This interface extends JpaRepository, providing CRUD operations and additional
 * query methods for TransactionReversal entities.</p>
 */
public interface TransactionReversalRepository extends JpaRepository<TransactionReversal, Long> {

    /**
     * Loads and locks a reversal request so it cannot be reviewed concurrently.
     *
     * @param id the reversal request ID
     * @return the locked reversal request, if present
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from TransactionReversal r where r.id = :id")
    Optional<TransactionReversal> findByIdForUpdate(@Param("id") Long id);

    /**
     * Finds a TransactionReversal entity by the ID of the original transaction.
     *
     * @param originalTransactionId the ID of the original transaction
     * @return an Optional containing the TransactionReversal entity associated with the given original transaction ID, or empty if not found
     */
    Optional<TransactionReversal> findByOriginalTransactionId(Long originalTransactionId);

    /**
     * Checks whether a reversal for the original transaction has one of the supplied statuses.
     *
     * @param originalTransactionId the original transaction ID
     * @param statuses statuses that block another reversal request or execution
     * @return true when a matching reversal exists
     */
    boolean existsByOriginalTransactionIdAndStatusIn(Long originalTransactionId, Collection<ReversalStatus> statuses);

    /**
     * Finds all TransactionReversal entities requested by a specific person.
     *
     * @param requestedById the ID of the person who requested the transaction reversal
     * @return a list of TransactionReversal entities requested by the specified person
     */
    List<TransactionReversal> findByRequestedById(Long requestedById);

    /**
     * Finds all TransactionReversal entities reviewed by a specific employee.
     *
     * @param reviewedById the ID of the employee who reviewed the transaction reversal
     * @return a list of TransactionReversal entities reviewed by the specified employee
     */
    List<TransactionReversal> findByReviewedById(Long reviewedById);

    /**
     * Finds all TransactionReversal entities with a specific status.
     *
     * @param status the status of the transaction reversal
     * @return a list of TransactionReversal entities with the specified status
     */
    List<TransactionReversal> findByStatus(ReversalStatus status);

    /**
     * Finds all TransactionReversal entities with a specific reason.
     *
     * @param reason the reason for the transaction reversal
     * @return a list of TransactionReversal entities with the specified reason
     */
    List<TransactionReversal> findByReason(ReversalReason reason);

    /**
     * Finds all TransactionReversal Deposits with a specific status and reason.
     *
     * @param status the status of the transaction reversal
     * @return a list of TransactionReversal entities with the specified status and reason
     */
    @Query("""
    select r
    from TransactionReversal r
    join fetch r.originalTransaction original
    left join fetch r.reversalTransaction reversal
    left join fetch r.requestedBy
    left join fetch r.reviewedBy
    where type(original) = Deposit
      and r.status = :status
    """)
    List<TransactionReversal> findAllByOriginalDepositAndStatus(
            @Param("status") ReversalStatus status
    );

    /**
     * Finds all TransactionReversal Withdrawals with a specific status and reason.
     *
     * @param status the status of the transaction reversal
     * @return a list of TransactionReversal entities with the specified status and reason
     */
    @Query("""
    select r
    from TransactionReversal r
    join fetch r.originalTransaction original
    left join fetch r.reversalTransaction reversal
    left join fetch r.requestedBy
    left join fetch r.reviewedBy
    where type(original) = Withdrawal
      and r.status = :status
    """)
    List<TransactionReversal> findAllByOriginalWithdrawalAndStatus(
            @Param("status") ReversalStatus status
    );

    /**
     * Finds all TransactionReversal Transfers with a specific status and reason.
     *
     * @param status the status of the transaction reversal
     * @return a list of TransactionReversal entities with the specified status and reason
     */
    @Query("""
    select r
    from TransactionReversal r
    join fetch r.originalTransaction original
    left join fetch r.reversalTransaction reversal
    left join fetch r.requestedBy
    left join fetch r.reviewedBy
    where type(original) = Transfer
      and r.status = :status
    """)
    List<TransactionReversal> findAllByOriginalTransferAndStatus(
            @Param("status") ReversalStatus status
    );

    /**
     * Finds all TransactionReversal PixTransfers with a specific status and reason.
     *
     * @param status the status of the transaction reversal
     * @return a list of TransactionReversal entities with the specified status and reason
     */
    @Query("""
    select r
    from TransactionReversal r
    join fetch r.originalTransaction original
    left join fetch r.reversalTransaction reversal
    left join fetch r.requestedBy
    left join fetch r.reviewedBy
    where type(original) = PixTransfer 
      and r.status = :status
    """)
    List<TransactionReversal> findAllByOriginalPixTransferAndStatus(
            @Param("status") ReversalStatus status
    );

    /**
     * Checks whether a different reversal request has the same requester, reviewer, status, and reason.
     *
     * @param requestedBy the person who requested the transaction reversal
     * @param reviewedBy  the employee who reviewed the transaction reversal
     * @param status      the status of the transaction reversal
     * @param reason      the reason for requesting the transaction reversal
     * @param idNot       the ID that should not be considered in the existence check
     * @return true if a matching TransactionReversal entity exists, false otherwise
     */
    boolean existsByRequestedByAndReviewedByAndStatusAndReasonAndIdNot(Person requestedBy, Employee reviewedBy, ReversalStatus status, ReversalReason reason, Long idNot);

}