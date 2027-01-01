package com.tuon.tbank.integration.frankfurter;

import com.tuon.tbank.dto.integration.frankfurter.FrankfurterRateResponse;
import com.tuon.tbank.dto.integration.frankfurter.FrankfurterCurrencyResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Client for interacting with the Frankfurter API.
 *
 * <p>This client provides a simple way to fetch exchange rates from the Frankfurter API.</p>
 */
@Component
public class FrankfurterClient {

    private final RestClient restClient;

    /**
     * Constructs a new instance of {@link FrankfurterClient}.
     *
     * @param restClientBuilder the builder for creating a {@link RestClient} instance
     * @param baseUrl           the base URL for the Frankfurter API, injected from application properties
     */
    public FrankfurterClient(
            RestClient.Builder restClientBuilder,
            @Value("${integration.frankfurter.base-url:https://api.frankfurter.dev}") String baseUrl) {
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(8));
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    /**
     * Fetches the exchange rate for the specified base and quote currencies from the Frankfurter API.
     *
     * @param baseCurrency  the base currency code (e.g., "USD")
     * @param quoteCurrency the quote currency code (e.g., "EUR")
     * @return a {@link FrankfurterRateResponse} containing the exchange rate information
     * @throws FrankfurterResponseException if the response from Frankfurter is invalid or does not match the requested currencies
     */
    public FrankfurterRateResponse getRate(String baseCurrency, String quoteCurrency) {
        FrankfurterRateResponse response = restClient.get()
                .uri("/v2/rate/{base}/{quote}", baseCurrency, quoteCurrency)
                .retrieve()
                .body(FrankfurterRateResponse.class);

        if (response == null
                || response.date() == null
                || response.rate() == null
                || response.rate().signum() <= 0
                || !baseCurrency.equals(response.base())
                || !quoteCurrency.equals(response.quote())) {
            throw new FrankfurterResponseException("Frankfurter returned an invalid exchange rate response.");
        }

        return response;
    }

    /**
     * Checks if the specified base and quote currencies are supported by the Frankfurter API.
     *
     * @param baseCurrency  the base currency code (e.g., "USD")
     * @param quoteCurrency the quote currency code (e.g., "EUR")
     * @return true if both currencies are supported; false otherwise
     */
    @Cacheable(cacheNames = "frankfurterCurrencySupport")
    public boolean areCurrenciesSupported(String baseCurrency, String quoteCurrency) {
        String normalizedBase = normalizeCurrencyCode(baseCurrency);
        String normalizedQuote = normalizeCurrencyCode(quoteCurrency);

        try {
            Currency.getInstance(normalizedBase);
            Currency.getInstance(normalizedQuote);
        } catch (IllegalArgumentException e) {
            return false;
        }

        List<FrankfurterCurrencyResponse> supportedCurrencies = restClient.get()
                .uri("/v2/currencies")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });

        if (supportedCurrencies == null) {
            throw new FrankfurterResponseException("Frankfurter returned an empty currencies response.");
        }

        return supportsCurrency(supportedCurrencies, normalizedBase)
                && supportsCurrency(supportedCurrencies, normalizedQuote);
    }

    /**
     * Checks if the specified currency code is supported in the list of Frankfurter currencies.
     *
     * @param currencies   the list of supported currencies from Frankfurter
     * @param currencyCode the currency code to check (e.g., "USD")
     * @return true if the currency is supported; false otherwise
     */
    private boolean supportsCurrency(List<FrankfurterCurrencyResponse> currencies, String currencyCode) {
        return currencies.stream()
                .filter(Objects::nonNull)
                .anyMatch(currency -> currencyCode.equals(currency.isoCode())
                        && "currency".equalsIgnoreCase(currency.type()));
    }

    /**
     * Normalizes the currency code by trimming whitespace and converting to uppercase.
     *
     * @param currencyCode the currency code to normalize
     * @return the normalized currency code
     * @throws IllegalArgumentException if the currency code is null or blank
     */
    private String normalizeCurrencyCode(String currencyCode) {
        if (currencyCode == null || currencyCode.isBlank()) {
            throw new IllegalArgumentException("Currency code must not be blank.");
        }
        return currencyCode.trim().toUpperCase(Locale.ROOT);
    }
}