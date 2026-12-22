package com.tuon.tbank.dto.transaction;

import com.tuon.tbank.enums.transaction.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents the response for a Pix transfer profile.
 *
 * <p>This record contains the essential details of a Pix transfer, including its unique identifier,
 * the end-to-end identifier, the amount involved, the timestamp of the transfer, and its current status.</p>
 *
 * @param pixId       the unique identifier of the Pix transfer
 * @param endToEndId  the unique end-to-end identifier for this Pix transfer
 * @param amount      the amount involved in the Pix transfer
 * @param timestamp   the date and time when the Pix transfer occurred
 * @param status      the current status of the Pix transfer
 */
public record PixTransferProfileResponse(Long pixId,
                                         String endToEndId,
                                         BigDecimal amount,
                                         LocalDateTime timestamp,
                                         TransactionStatus status) {
}
