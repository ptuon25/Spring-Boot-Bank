package com.tuon.tbank.dto.transaction;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Represents a request to process a transfer transaction.
 *
 * <p>This record encapsulates the necessary information for initiating a transfer between two accounts.</p>
 */
public record TransferProcessRequest(@NotNull @Positive Long sourceAccountId,
                                     @NotBlank @Pattern(regexp = "^(CA|SA|JA|BA)-\\d{8}$",
                                             message = "Account number must be in the format XX-00000000 (CA, SA, JA or BA)")
                                     String sourceAccountNumber,
                                     @NotNull @Positive Long destinationAccountId,
                                     @NotBlank @Pattern(regexp = "^(CA|SA|JA|BA)-\\d{8}$",
                                             message = "Account number must be in the format XX-00000000 (CA, SA, JA or BA)")
                                     String destinationAccountNumber,
                                     @NotNull @Positive @Digits(integer = 17, fraction = 10) BigDecimal amount) {
}
