package com.tuon.tbank.dto.transaction.reversalTransaction;

import com.tuon.tbank.enums.transaction.ReversalReason;
import com.tuon.tbank.enums.transaction.ReversalStatus;

/**
 * Response for a reversal request, which may not have an executed reversal transaction yet.
 *
 * @param id                    the reversal request ID
 * @param originalTransactionId the original transaction ID
 * @param reversalTransactionId the generated reversal transaction ID, or null until execution succeeds
 * @param requestedById         the requesting person's ID
 * @param reviewedById          the reviewing employee's ID, or null while pending
 * @param status                the request status
 * @param reason                the request reason
 * @param failureDetails        execution failure details, if applicable
 */
public record TransactionReversalProcessResponse(Long id,
                                                 Long originalTransactionId,
                                                 Long reversalTransactionId,
                                                 Long requestedById,
                                                 Long reviewedById,
                                                 ReversalStatus status,
                                                 ReversalReason reason,
                                                 String failureDetails) {
}
