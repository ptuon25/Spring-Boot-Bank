package com.tuon.tbank.dto.transaction;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Represents a request to create a withdrawal transaction.
 *
 * <p>The account is identified by both its ID and its account number, which must refer
 * to the same account. The amount is rounded to two decimal places by the service.</p>
 *
 * @param sourceAccountId     the ID of the account from which the withdrawal is made
 * @param sourceAccountNumber the full account number (prefix and eight digits, e.g. CA-00000001)
 * @param amount                   the amount of money being withdrawn, greater than zero
 */
public record WithdrawalProcessRequest(@NotNull @Positive Long sourceAccountId,
                                       @NotBlank @Pattern(regexp = "^(CA|SA|JA|BA)-\\d{8}$",
                                               message = "Account number must be in the format XX-00000000 (CA, SA, JA or BA)")
                                       String sourceAccountNumber,
                                       @NotNull @Positive @Digits(integer = 17, fraction = 10) BigDecimal amount) {
}
