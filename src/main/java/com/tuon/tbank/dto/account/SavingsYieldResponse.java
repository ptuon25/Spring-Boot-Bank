package com.tuon.tbank.dto.account;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents the response for a savings yield.
 *
 * <p>This record contains information about the savings yield, including the associated savings account ID,
 * reference month, applied rate, base balance, calculated amount, and the timestamp when the yield was processed.</p>
 *
 * <p>It is used to transfer savings yield data between different layers of the application.</p>
 *
 * @param id               the unique identifier of the savings yield
 * @param savingsAccountId the ID of the associated savings account
 * @param referenceMonth   the month for which the yield is calculated
 * @param appliedRate      the interest rate applied to the savings account
 * @param baseBalance      the base balance of the savings account
 * @param amount           the calculated amount of the savings yield
 * @param processedAt      the timestamp when the yield was processed
 */
public record SavingsYieldResponse(Long id,
                                   Long savingsAccountId,
                                   LocalDate referenceMonth,
                                   BigDecimal appliedRate,
                                   BigDecimal baseBalance,
                                   BigDecimal amount,
                                   LocalDateTime processedAt) {
}
