package com.tuon.tbank.dto.integration.frankfurter;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a currency entry returned by Frankfurter's currencies endpoint.
 */
public record FrankfurterCurrencyResponse(
        @JsonProperty("iso_code") String isoCode,
        String type) {
}
