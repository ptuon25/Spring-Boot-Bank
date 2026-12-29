package com.tuon.tbank.enums.transaction;

/**
 * Defines the statuses of transaction reversal requests.
 *
 * <p>The possible values are:</p>
 * <ul>
 *   <li>PENDING: The reversal request is pending review.</li>
 *   <li>APPROVED: The reversal request has been approved.</li>
 *   <li>REJECTED: The reversal request has been rejected.</li>
 *   <li>FAILED: The reversal was approved for execution but could not be completed.</li>
 * </ul>
 */
public enum ReversalStatus {

    PENDING,
    APPROVED,
    REJECTED,
    FAILED
}
