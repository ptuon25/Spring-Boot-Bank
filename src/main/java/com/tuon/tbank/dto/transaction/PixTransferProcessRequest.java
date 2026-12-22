package com.tuon.tbank.dto.transaction;

import com.tuon.tbank.enums.transaction.PixKeyType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Represents a request to process a PIX transfer.
 *
 * @param sourceAccountId          The ID of the source account.
 * @param sourceAccountNumber      The number of the source account in the format XX-00000000 (CA, SA, JA or BA).
 * @param destinationAccountId     The account ID expected to be resolved from the destination Pix key.
 * @param destinationAccountNumber The account number expected for that destination account.
 * @param destinationPixKeyType    The type of destination Pix key.
 * @param destinationPixKey        The registered Pix key of the destination account.
 * @param amount                   The amount to be transferred, must be a positive value with up to 17 integer digits and 10 fractional digits.
 */
public record PixTransferProcessRequest(@NotNull @Positive Long sourceAccountId,
                                        @NotBlank @Pattern(regexp = "^(CA|SA|JA|BA)-\\d{8}$",
                                                message = "Account number must be in the format XX-00000000 (CA, SA, JA or BA)")
                                        String sourceAccountNumber,
                                        @NotNull @Positive Long destinationAccountId,
                                         @NotBlank @Pattern(regexp = "^(CA|SA|JA|BA)-\\d{8}$",
                                                 message = "Account number must be in the format XX-00000000 (CA, SA, JA or BA)")
                                         String destinationAccountNumber,
                                         @NotNull PixKeyType destinationPixKeyType,
                                         @NotNull @NotBlank @Size(max = 255) String destinationPixKey,
                                         @NotNull @Positive @Digits(integer = 17, fraction = 10) BigDecimal amount) {
}
