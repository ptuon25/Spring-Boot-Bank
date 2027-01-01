package com.tuon.tbank.integration.frankfurter;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ExchangeRateSnapshot is a record that represents a snapshot of the exchange rate between two currencies at a specific point in time.
 *
 * @param sourceCurrency   The currency code of the source currency.
 * @param targetCurrency   The currency code of the target currency.
 * @param exchangeRate     The exchange rate between the source and target currencies.
 * @param exchangeRateDate The date of the exchange rate.
 * @param consultedAt      The timestamp when the exchange rate was consulted.
 */
public record ExchangeRateSnapshot(String sourceCurrency,
                                   String targetCurrency,
                                   BigDecimal exchangeRate,
                                   @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", timezone = "GMT")
                                   LocalDate exchangeRateDate,
                                   @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "GMT")
                                   LocalDateTime consultedAt) {
}
