package com.tuon.tbank.service.transaction.external;

import com.tuon.tbank.integration.frankfurter.ExchangeRateSnapshot;
import com.tuon.tbank.integration.frankfurter.FrankfurterClient;
import com.tuon.tbank.integration.frankfurter.FrankfurterResponseException;
import com.tuon.tbank.exception.serviceException.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Locale;
import java.util.Objects;

/**
 * Service for retrieving exchange rates between currencies, with caching and fallback support.
 */
@Slf4j
@Service
public class ExchangeRateService {

    private static final String EXCHANGE_RATES_CACHE = "exchangeRates";

    private final FrankfurterClient frankfurterClient;
    private final CacheManager cacheManager;
    private final Clock clock;
    private final Duration rateFreshness;
    private final Duration maximumFallbackAge;

    /**
     * Constructs an ExchangeRateService with the specified dependencies and configuration.
     *
     * @param frankfurterClient the client for fetching exchange rates from Frankfurter
     * @param cacheManager the cache manager for caching exchange rates
     * @param clock the clock for determining current time
     * @param rateFreshness the duration after which cached rates are considered stale
     * @param maximumFallbackAge the maximum age of a cached rate that can be used as a fallback
     */
    public ExchangeRateService(
            FrankfurterClient frankfurterClient,
            CacheManager cacheManager,
            Clock clock,
            @Value("${integration.frankfurter.rate-freshness:PT24H}") Duration rateFreshness,
            @Value("${integration.frankfurter.maximum-fallback-age:P2D}") Duration maximumFallbackAge) {
        this.frankfurterClient = frankfurterClient;
        this.cacheManager = cacheManager;
        this.clock = clock;
        this.rateFreshness = requirePositiveDuration(rateFreshness, "rate freshness");
        this.maximumFallbackAge = requirePositiveDuration(maximumFallbackAge, "maximum fallback age");

        if (this.maximumFallbackAge.compareTo(this.rateFreshness) < 0) {
            throw new IllegalArgumentException("Maximum fallback age must not be shorter than rate freshness.");
        }
    }

    /**
     * Retrieves the exchange rate between the specified source and target currencies.
     * If a fresh cached rate is available, it will be returned. Otherwise, the service will attempt to fetch a new rate.
     * If fetching fails and a fallback rate is available within the allowed age, it will be used.
     *
     * @param sourceCurrency the source currency code (e.g., "USD")
     * @param targetCurrency the target currency code (e.g., "EUR")
     * @return an ExchangeRateResult containing the exchange rate and whether it was a fallback
     * @throws BusinessException if both fetching and fallback fail or if input is invalid
     */
    public ExchangeRateResult getExchangeRate(String sourceCurrency, String targetCurrency) {
        String normalizedSource = normalizeCurrencyCode(sourceCurrency);
        String normalizedTarget = normalizeCurrencyCode(targetCurrency);
        validateCurrencyPair(normalizedSource, normalizedTarget);

        String cacheKey = buildCacheKey(normalizedSource, normalizedTarget);
        ExchangeRateSnapshot cachedRate = getCachedRate(cacheKey);
        if (cachedRate != null && isFresh(cachedRate)) {
            return new ExchangeRateResult(cachedRate, false);
        }

        try {
            return new ExchangeRateResult(
                    fetchAndCacheRate(normalizedSource, normalizedTarget, cacheKey),
                    false);
        } catch (RestClientException e) {
            if (!isFallbackEligible(e)) {
                throw e;
            }
            if (cachedRate != null && isWithinFallbackLimit(cachedRate)) {
                return useFallbackRate(cachedRate, e);
            }
            log.error("Frankfurter failed and no acceptable cached exchange rate exists for {} -> {}.",
                    normalizedSource, normalizedTarget, e);
            throw new BusinessException(
                    "Exchange rate provider is unavailable and no acceptable cached rate exists.");
        }
    }

    // AUXILIARY

    /**
     * Validates that the provided currency codes are valid and different.
     *
     * @param sourceCurrency the source currency code
     * @param targetCurrency the target currency code
     * @throws BusinessException if either currency code is invalid or if they are the same
     */
    private void validateCurrencyPair(String sourceCurrency, String targetCurrency) {
        try {
            Currency.getInstance(sourceCurrency);
            Currency.getInstance(targetCurrency);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Source or target currency code is invalid.");
        }

        if (sourceCurrency.equals(targetCurrency)) {
            throw new BusinessException("Source and target currencies must be different.");
        }
    }

    /**
     * Normalizes the currency code by trimming whitespace and converting to uppercase.
     *
     * @param currencyCode the currency code to normalize
     * @return the normalized currency code
     * @throws BusinessException if the currency code is null or blank
     */
    private String normalizeCurrencyCode(String currencyCode) {
        if (currencyCode == null || currencyCode.isBlank()) {
            throw new BusinessException("Currency code must not be blank.");
        }
        return currencyCode.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Builds a cache key for the given source and target currencies.
     *
     * @param sourceCurrency the source currency code
     * @param targetCurrency the target currency code
     * @return a string representing the cache key
     */
    private String buildCacheKey(String sourceCurrency, String targetCurrency) {
        return sourceCurrency + ":" + targetCurrency;
    }

    /**
     * Retrieves the cached exchange rate snapshot for the given cache key.
     *
     * @param cacheKey the cache key for the exchange rate
     * @return the cached ExchangeRateSnapshot, or null if not found
     */
    private ExchangeRateSnapshot getCachedRate(String cacheKey) {
        Cache cache = getExchangeRatesCache();
        return cache.get(cacheKey, ExchangeRateSnapshot.class);
    }

    /**
     * Retrieves the exchange rates cache from the cache manager.
     *
     * @return the Cache instance for exchange rates
     * @throws IllegalStateException if the cache is not configured
     */
    private Cache getExchangeRatesCache() {
        Cache cache = cacheManager.getCache(EXCHANGE_RATES_CACHE);
        if (cache == null) {
            throw new IllegalStateException("Exchange rate cache is not configured.");
        }
        return cache;
    }

    /**
     * Determines if the provided exchange rate snapshot is considered fresh based on its age.
     *
     * @param snapshot the ExchangeRateSnapshot to check
     * @return true if the snapshot is fresh, false otherwise
     */
    private boolean isFresh(ExchangeRateSnapshot snapshot) {
        Duration age = getSnapshotAge(snapshot);
        return !age.isNegative() && age.compareTo(rateFreshness) <= 0;
    }

    /**
     * Determines if the provided exchange rate snapshot is within the allowed fallback age.
     *
     * @param snapshot the ExchangeRateSnapshot to check
     * @return true if the snapshot is within the fallback limit, false otherwise
     */
    private boolean isWithinFallbackLimit(ExchangeRateSnapshot snapshot) {
        Duration age = getSnapshotAge(snapshot);
        return !age.isNegative() && age.compareTo(maximumFallbackAge) <= 0;
    }

    private boolean isFallbackEligible(RestClientException failure) {
        return failure instanceof ResourceAccessException
                || failure instanceof HttpServerErrorException
                || failure instanceof FrankfurterResponseException
                || (failure instanceof HttpClientErrorException clientError
                && clientError.getStatusCode().value() == HttpStatus.TOO_MANY_REQUESTS.value())
                || hasCause(failure, HttpMessageNotReadableException.class);
    }

    private boolean hasCause(Throwable failure, Class<? extends Throwable> causeType) {
        Throwable cause = failure.getCause();
        while (cause != null) {
            if (causeType.isInstance(cause)) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }

    /**
     * Calculates the age of the provided exchange rate snapshot.
     *
     * @param snapshot the ExchangeRateSnapshot to calculate age for
     * @return the Duration representing the age of the snapshot
     * @throws IllegalStateException if the snapshot has no consultation timestamp
     */
    private Duration getSnapshotAge(ExchangeRateSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "Exchange rate snapshot must not be null.");
        if (snapshot.consultedAt() == null) {
            throw new IllegalStateException("Cached exchange rate has no consultation timestamp.");
        }
        return Duration.between(snapshot.consultedAt(), LocalDateTime.now(clock));
    }

    /**
     * Fetches the exchange rate from the external service and caches it.
     *
     * @param sourceCurrency the source currency code
     * @param targetCurrency the target currency code
     * @param cacheKey the cache key for storing the fetched rate
     * @return the fetched ExchangeRateSnapshot
     * @throws BusinessException if the external service does not support the currencies
     */
    private ExchangeRateSnapshot fetchAndCacheRate(
            String sourceCurrency,
            String targetCurrency,
            String cacheKey) {
        if (!frankfurterClient.areCurrenciesSupported(sourceCurrency, targetCurrency)) {
            throw new BusinessException("Frankfurter does not support one or both currencies.");
        }
        var response = frankfurterClient.getRate(sourceCurrency, targetCurrency);
        ExchangeRateSnapshot snapshot = new ExchangeRateSnapshot(
                response.base(),
                response.quote(),
                response.rate(),
                response.date(),
                LocalDateTime.now(clock));
        getExchangeRatesCache().put(cacheKey, snapshot);
        return snapshot;
    }

    /**
     * Uses a fallback exchange rate when the external service is unavailable.
     *
     * @param snapshot the ExchangeRateSnapshot to use as a fallback
     * @param failure the exception that caused the failure
     * @return the ExchangeRateResult with the fallback rate
     */
    private ExchangeRateResult useFallbackRate(ExchangeRateSnapshot snapshot, RestClientException failure) {
        log.warn("Frankfurter is unavailable; using cached exchange rate {} -> {} from {}.",
                snapshot.sourceCurrency(), snapshot.targetCurrency(), snapshot.exchangeRateDate(), failure);
        return new ExchangeRateResult(snapshot, true);
    }

    /**
     * Ensures that the provided duration is positive and not null.
     *
     * @param duration the Duration to check
     * @param name the name of the duration for error messages
     * @return the validated Duration
     * @throws NullPointerException if the duration is null
     * @throws IllegalArgumentException if the duration is zero or negative
     */
    private static Duration requirePositiveDuration(Duration duration, String name) {
        Objects.requireNonNull(duration, name + " must not be null.");
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException(name + " must be positive.");
        }
        return duration;
    }
}
