package com.tuon.tbank.service.transaction.external;

import com.tuon.tbank.integration.frankfurter.ExchangeRateSnapshot;

import java.util.Objects;

/**
 * Represents the result of an exchange rate retrieval operation.
 *
 * <p>This class encapsulates the exchange rate snapshot and indicates whether the rate was retrieved from a fallback source.</p>
 */
public record ExchangeRateResult(ExchangeRateSnapshot snapshot, boolean fallback) {

    public ExchangeRateResult {
        Objects.requireNonNull(snapshot, "Exchange rate snapshot must not be null.");
    }
}
