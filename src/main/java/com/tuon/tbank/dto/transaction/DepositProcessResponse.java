package com.tuon.tbank.dto.transaction;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.tuon.tbank.enums.transaction.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents the response for a successful deposit transaction.
 *
 * <p>The account balance is intentionally not included, because employees are not
 * allowed to see balances.</p>
 *
 * @param id                       the unique identifier of the transaction
 * @param destinationAccountId     the ID of the account that received the deposit
 * @param destinationAccountNumber the account number of the account that received the deposit
 * @param amount                   the amount actually credited, already rounded to two decimal places
 * @param status                   the status of the transaction
 * @param timestamp                the date and time when the transaction occurred
 */
public record DepositProcessResponse(
        Long id,
        Long destinationAccountId,
        String destinationAccountNumber,
        BigDecimal amount,
        TransactionStatus status,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "GMT")
        LocalDateTime timestamp) {
}