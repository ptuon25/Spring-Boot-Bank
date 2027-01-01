package com.tuon.tbank.dto.integration.frankfurter;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents the response from the Frankfurter API for exchange rates.
 *
 * @param date  The date of the exchange rate.
 * @param base  The base currency code.
 * @param quote The quote currency code.
 * @param rate  The exchange rate from base to quote currency.
 */
public record FrankfurterRateResponse(
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", timezone = "GMT")
        LocalDate date,
        String base,
        String quote,
        BigDecimal rate) {
}
