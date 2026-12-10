package com.tuon.tbank.dto.transaction;

import com.tuon.tbank.enums.transaction.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents the response for a transaction profile.
 *
 * <p>This record contains the essential details of a transaction, including its unique identifier,
 * the amount involved, the timestamp of the transaction, and its current status.</p>
 *
 * @param transactionId the unique identifier of the transaction
 * @param amount        the amount involved in the transaction
 * @param timestamp     the date and time when the transaction occurred
 * @param status        the current status of the transaction
 */
public record TransactionProfileResponse(Long transactionId,
                                         BigDecimal amount,
                                         LocalDateTime timestamp,
                                         TransactionStatus status) {
}
