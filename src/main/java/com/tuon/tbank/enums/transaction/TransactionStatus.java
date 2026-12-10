package com.tuon.tbank.enums.transaction;

/**
 * Enum representing the status of a transaction.
 *
 * <p>This enum is used to indicate the current state of a transaction in the banking system.</p>
 *
 * <p>Each transaction can be in one of the following states: PENDING, COMPLETED, FAILED, CANCELLED, or REVERSED.</p>
 * <li>PENDING: The transaction is awaiting processing.</li>
 * <li>COMPLETED: The transaction has been successfully processed.</li>
 * <li>FAILED: The transaction has failed due to an error or issue.</li>
 * <li>CANCELLED: The transaction has been canceled by the user or system.</li>
 * <li>REVERSED: The transaction has been reversed, typically due to a dispute or error.</li>
 *
 * <p><u>Note: The status of a transaction is crucial for determining the next steps in processing and handling the transaction.<u></p>
 *
 */
public enum TransactionStatus {

    PENDING,
    COMPLETED,
    FAILED,
    CANCELED,
    REVERSED

}
