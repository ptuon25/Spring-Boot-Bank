package com.tuon.tbank.dto.transaction;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Represents a request to create a deposit transaction.
 *
 * <p>The account is identified by both its ID and its account number, which must refer
 * to the same account. The amount is rounded to two decimal places by the service.</p>
 *
 * @param destinationAccountId     the ID of the account to which the deposit is made
 * @param destinationAccountNumber the full account number (prefix and eight digits, e.g. CA-00000001)
 * @param amount                   the amount of money being deposited, greater than zero
 */
public record DepositProcessRequest(
        @NotNull @Positive Long destinationAccountId,
        @NotBlank @Pattern(regexp = "^(CA|SA|JA|BA)-\\d{8}$",
                message = "Account number must be in the format XX-00000000 (CA, SA, JA or BA)")
        String destinationAccountNumber,
        @NotNull @Positive @Digits(integer = 17, fraction = 10) BigDecimal amount) {
}