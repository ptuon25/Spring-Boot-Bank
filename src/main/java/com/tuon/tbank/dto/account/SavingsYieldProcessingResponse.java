package com.tuon.tbank.dto.account;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents the response of a savings yield processing operation.
 *
 * <p>This record contains information about the reference month, applied interest rate,
 * and the number of processed, skipped, and failed yield calculations.</p>
 *
 * <p>It is used to communicate the results of a savings yield processing operation to the client.</p>
 *
 * @param referenceMonth the reference month for which the yield was processed
 * @param appliedRate    the interest rate applied to the savings account
 * @param processed      the number of processed yield calculations
 * @param skipped        the number of skipped yield calculations
 * @param failed         the number of failed yield calculations
 */
public record SavingsYieldProcessingResponse(LocalDate referenceMonth,
                                             BigDecimal appliedRate,
                                             Integer processed,
                                             Integer skipped,
                                             Integer failed) {
}
