package com.tuon.tbank.dto.transaction;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.tuon.tbank.enums.transaction.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a response to a withdrawal transaction.
 *
 * @param id                        the ID of the withdrawal transaction
 * @param sourceAccountId           the ID of the account from which the withdrawal is made
 * @param sourceAccountNumber       the full account number (prefix and eight digits, e.g. CA-00000001)
 * @param amount                    the amount of money being withdrawn
 * @param status                    the status of the withdrawal transaction
 * @param timestamp                 the timestamp of when the withdrawal transaction was created
 */
public record WithdrawalProcessResponse(Long id,
                                        Long sourceAccountId,
                                        String sourceAccountNumber,
                                        BigDecimal amount,
                                        TransactionStatus status,
                                        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "GMT")
                                        LocalDateTime timestamp) {
}
