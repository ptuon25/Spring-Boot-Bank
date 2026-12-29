package com.tuon.tbank.dto.transaction.reversalTransaction;

import com.tuon.tbank.enums.transaction.ReversalReason;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request to create a reversal request for an existing transaction.
 *
 * @param originalTransactionId the transaction to be reversed
 * @param accountId             the account associated with the original transaction
 * @param reason                the request reason
 */
public record TransactionReversalProcessRequest(
        @NotNull @Positive Long originalTransactionId,
        @NotNull @Positive Long accountId,
        @NotNull ReversalReason reason
) {
}
