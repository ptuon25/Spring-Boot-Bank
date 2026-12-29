package com.tuon.tbank.enums.transaction;

/**
 * Defines the reasons for requesting a transaction reversal.
 *
 * <p>The possible values are:</p>
 * <ul>
 *   <li>DUPLICATE_TRANSACTION: A duplicate transaction was processed.</li>
 *   <li>FRAUD: The transaction is suspected of being fraudulent.</li>
 *   <li>OPERATIONAL_ERROR: An operational error occurred during the transaction.</li>
 *   <li>CUSTOMER_REQUEST: The customer requested a reversal of the transaction.</li>
 *   <li>OTHER: Another reason for the reversal.</li>
 * </ul>
 */
public enum ReversalReason {

    DUPLICATE_TRANSACTION,
    FRAUD,
    OPERATIONAL_ERROR,
    CUSTOMER_REQUEST,
    OTHER;
}
