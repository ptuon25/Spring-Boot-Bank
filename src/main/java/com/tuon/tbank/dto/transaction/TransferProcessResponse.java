package com.tuon.tbank.dto.transaction;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.tuon.tbank.enums.transaction.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a response to a transfer transaction.
 *
 * @param id                        the ID of the transfer transaction
 * @param sourceAccountId           the ID of the account from which the transfer is made
 * @param sourceAccountNumber       the full account number (prefix and eight digits, e.g. CA-00000001)
 * @param destinationAccountId      the ID of the account to which the transfer is made
 * @param destinationAccountNumber  the full account number (prefix and eight digits, e.g. CA-00000002)
 * @param amount                    the amount of money being transferred
 * @param status                    the status of the transfer transaction
 * @param timestamp                 the timestamp of when the transfer transaction was created
 */
public record TransferProcessResponse(Long id,
                                      Long sourceAccountId,
                                      String sourceAccountNumber,
                                      Long destinationAccountId,
                                      String destinationAccountNumber,
                                      BigDecimal amount,
                                      TransactionStatus status,
                                      @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "GMT")
                                      LocalDateTime timestamp) {
}
