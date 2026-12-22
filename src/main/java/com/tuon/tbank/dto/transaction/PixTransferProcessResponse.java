package com.tuon.tbank.dto.transaction;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.tuon.tbank.enums.transaction.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents the response for a Pix transfer process.
 *
 * @param id                     The unique identifier of the Pix transfer.
 * @param sourceAccountId        The ID of the source account.
 * @param sourceAccountNumber    The number of the source account.
 * @param destinationAccountId   The ID of the destination account.
 * @param destinationAccountNumber The number of the destination account.
 * @param amount                 The amount transferred.
 * @param destinationPixKey      The Pix key of the destination account.
 * @param endToEndId             The unique end-to-end identifier for the transfer.
 * @param status                 The status of the transaction.
 * @param timestamp              The timestamp when the transaction was processed.
 */
public record PixTransferProcessResponse(Long id,
                                         Long sourceAccountId,
                                         String sourceAccountNumber,
                                         Long destinationAccountId,
                                         String destinationAccountNumber,
                                         BigDecimal amount,
                                         String destinationPixKey,
                                         String endToEndId,
                                         TransactionStatus status,
                                         @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "GMT")
                                         LocalDateTime timestamp) {
}
