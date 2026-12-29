package com.tuon.tbank.dto.transaction.reversalTransaction;

import com.tuon.tbank.enums.transaction.ReversalReason;
import com.tuon.tbank.enums.transaction.ReversalStatus;

/**
 * Represents the response for a transaction reversal profile.
 *
 * @param id                    the reversal request ID
 * @param originalTransactionId the unique identifier of the original transaction
 * @param reversalTransactionId the generated reversal transaction ID, or null until execution succeeds
 * @param requestedById         the unique identifier of the person who requested the reversal
 * @param reviewedById          the unique identifier of the employee who reviewed the request
 * @param status                the current status of the reversal request
 * @param reason                the reason for requesting the reversal
 * @param failureDetails        execution failure details, if applicable
 */
public record TransactionReversalProfileResponse(Long id,
                                                 Long originalTransactionId,
                                                 Long reversalTransactionId,
                                                 Long requestedById,
                                                 Long reviewedById,
                                                 ReversalStatus status,
                                                 ReversalReason reason,
                                                 String failureDetails) {
}
