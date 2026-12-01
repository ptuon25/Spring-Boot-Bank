package com.tuon.tbank.repository.account;

import com.tuon.tbank.entity.account.SavingsYield;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for managing {@link SavingsYield} entities.
 *
 * <p>This interface extends {@link JpaRepository}, providing CRUD operations
 * and additional query methods for the {@code SavingsYield} entity.</p>
 */
public interface SavingsYieldRepository extends JpaRepository<SavingsYield, Long> {

    /**
     * Retrieves a list of {@link SavingsYield} records associated with a specific savings account,
     * ordered by the reference month in descending order.
     *
     * @param savingsAccountId the unique identifier of the savings account
     * @return a list of {@link SavingsYield} records for the specified savings account
     */
    List<SavingsYield> findBySavingsAccountIdOrderByReferenceMonthDesc(Long savingsAccountId);

    /**
     * Counts the number of {@link SavingsYield} records for a specific reference month.
     *
     * <p>This method is useful for checking how many accounts have generated yields for the given reference month.</p>
     *
     * @param referenceMonth the reference month to count yields for
     * @return the count of {@link SavingsYield} records for the specified reference month
     */
    long countByReferenceMonth(LocalDate referenceMonth);

    /**
     * Checks if a {@link SavingsYield} record exists for a specific savings account and reference month.
     *
     * @param savingsAccountId the unique identifier of the savings account
     * @param referenceMonth   the reference month to check for
     * @return {@code true} if a record exists, {@code false} otherwise
     */
    boolean existsBySavingsAccountIdAndReferenceMonth(Long savingsAccountId, LocalDate referenceMonth);
}