package com.tuon.tbank.repository.account;

import com.tuon.tbank.entity.account.SavingsAccount;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.List;

/**
 * Provides database access operations for savings accounts.
 */
public interface SavingsAccountRepository extends JpaRepository<SavingsAccount, Long> {

    /**
     * Retrieves all savings accounts that are not marked as deleted.
     *
     * @return a list of all non-deleted savings accounts
     */
    List<SavingsAccount> findAllByDeletedFalse();

    /**
     * Retrieves a savings account by its ID, ensuring it is not marked as deleted.
     *
     * @param id the ID of the savings account
     * @return an {@link Optional} containing the found savings account, or empty if not found
     */
    Optional<SavingsAccount> findByIdAndDeletedFalse(Long id);

    /**
     * Retrieves a savings account by its owner ID, ensuring it is not marked as deleted.
     *
     * @param ownerId the ID of the owner
     * @return an {@link Optional} containing the found savings account, or empty if not found
     */
    List<SavingsAccount> findByOwnerIdAndDeletedFalse(Long ownerId);

    /**
     * Retrieves a savings account by its account number, ensuring it is not marked as deleted.
     *
     * @param accountNumber the account number of the savings account
     * @return an {@link Optional} containing the found savings account, or empty if not found
     */
    Optional<SavingsAccount> findByAccountNumberAndDeletedFalse(String accountNumber);

    /**
     * Retrieves all savings accounts that are marked as deleted.
     *
     * @return a list of all deleted savings accounts
     */
    List<SavingsAccount> findAllByDeletedTrue();

    /**
     * Retrieves a savings account by its ID, ensuring it is marked as deleted.
     *
     * @param id the ID of the savings account
     * @return an {@link Optional} containing the found savings account, or empty if not found
     */
    Optional<SavingsAccount> findByIdAndDeletedTrue(Long id);

    /**
     * Retrieves a savings account by its account number, ensuring it is marked as deleted.
     *
     * @param accountNumber the account number of the savings account
     * @return an {@link Optional} containing the found savings account, or empty if not found
     */
    Optional<SavingsAccount> findByAccountNumberAndDeletedTrue(String accountNumber);

    /**
     * Retrieves a list of savings account IDs that are eligible for yield calculation.
     * <p>
     * An account is considered eligible if it meets the following criteria:
     * <ul>
     *     <li>Not marked as deleted</li>
     *     <li>Status is ACTIVE</li>
     *     <li>Balance is greater than zero</li>
     *     <li>ID is greater than the specified lastId</li>
     *     <li>No existing yield record for the specified reference month</li>
     * </ul>
     *
     * @param lastId         the last processed account ID
     * @param referenceMonth the reference month for yield calculation
     * @param pageable       pagination information
     * @return a list of eligible savings account IDs
     */
    @Query("""
    select s.id from SavingsAccount s
    where s.deleted = false
      and s.status = com.tuon.tbank.enums.account.AccountStatus.ACTIVE
      and s.balance > 0
      and s.id > :lastId
      and not exists (select 1 from SavingsYield y
                      where y.savingsAccount = s
                        and y.referenceMonth = :referenceMonth)
    order by s.id
    """)
    List<Long> findEligibleIdsForYield(@Param("lastId") Long lastId,
                                       @Param("referenceMonth") LocalDate referenceMonth,
                                       Pageable pageable);

    /**
     * Checks if a savings account exists by its ID, owner ID, and ensures the owner is not marked as deleted.
     *
     * @param accountId the ID of the savings account
     * @param ownerId the ID of the owner of the savings account
     * @return true if the savings account exists and the owner is not deleted, false otherwise
     */
    boolean existsByIdAndOwnerIdAndOwnerDeletedFalse(Long accountId, Long ownerId);

    /**
     * Checks if a savings account exists by its ID and ensures it is not marked as deleted.
     *
     * @param accountId the ID of the savings account
     * @return true if the savings account exists and is not deleted, false otherwise
     */
    boolean existsByIdAndDeletedFalse(Long accountId);
}
