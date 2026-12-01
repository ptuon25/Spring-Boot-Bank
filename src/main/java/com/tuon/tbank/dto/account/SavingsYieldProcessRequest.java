package com.tuon.tbank.dto.account;

import jakarta.validation.constraints.NotNull;

import java.time.YearMonth;

/**
 * Represents a request to process the yield for a savings account for a specific month.
 *
 * <p>This record is used to encapsulate the necessary information for processing
 * the yield of a savings account, specifically the reference month for which
 * the yield should be calculated.</p>
 *
 * <p>The reference month must not be null.</p>
 *
 * @param referenceMonth the month for which the yield is to be processed, must not be null.
 */
public record SavingsYieldProcessRequest(@NotNull YearMonth referenceMonth) { }
