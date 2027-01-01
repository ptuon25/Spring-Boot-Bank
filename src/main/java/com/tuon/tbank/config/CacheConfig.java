package com.tuon.tbank.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * Cache configuration class for the application.
 * This class sets up caching using Caffeine cache provider.
 *
 * <p>This configuration defines several caches with different expiration and size settings.</p>
 *
 * <p>The following caches are configured:</p>
 * <ul>
 *   <li><code>exchangeRates</code>: Expiration time is 2 days, maximum size is 1000.</li>
 *   <li><code>frankfurterCurrencySupport</code>: Expiration time is 7 days, maximum size is 1000.</li>
 *   <li><code>clients</code>: Expiration time is 1 hour, maximum size is 1000.</li>
 *   <li><code>companies</code>: Expiration time is 1 hour, maximum size is 1000.</li>
 *   <li><code>employees</code>: Expiration time is 1 hour, maximum size is 1000.</li>
 *   <li><code>accounts</code>: Expiration time is 1 hour, maximum size is 1000.</li>
 *   <li><code>transactions</code>: Expiration time is 1 hour, maximum size is 1000.</li>
 * </ul>
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * Configures the cache manager with Caffeine caches.
     *
     * @return a configured CacheManager instance
     */
    @Bean
    public CacheManager cacheManager() {

        SimpleCacheManager manager = new SimpleCacheManager();

        CaffeineCache exchangeRates = new CaffeineCache("exchangeRates",
                Caffeine.newBuilder()
                        .expireAfterWrite(2, TimeUnit.DAYS)
                        .maximumSize(1000)
                        .build());

        CaffeineCache frankfurterCurrencySupport = new CaffeineCache("frankfurterCurrencySupport",
                Caffeine.newBuilder()
                        .expireAfterWrite(7, TimeUnit.DAYS)
                        .maximumSize(1000)
                        .build());

        CaffeineCache clients = new CaffeineCache("clients",
                Caffeine.newBuilder()
                        .expireAfterWrite(1, TimeUnit.HOURS)
                        .maximumSize(1000)
                        .build());

        CaffeineCache companies = new CaffeineCache("companies",
                Caffeine.newBuilder()
                        .expireAfterWrite(1, TimeUnit.HOURS)
                        .maximumSize(1000)
                        .build());

        CaffeineCache employees = new CaffeineCache("employees",
                Caffeine.newBuilder()
                        .expireAfterWrite(1, TimeUnit.HOURS)
                        .maximumSize(1000)
                        .build());

        CaffeineCache accounts = new CaffeineCache("accounts",
                Caffeine.newBuilder()
                        .expireAfterWrite(1, TimeUnit.HOURS)
                        .maximumSize(1000)
                        .build());

        CaffeineCache transactions = new CaffeineCache("transactions",
                Caffeine.newBuilder()
                        .expireAfterWrite(1, TimeUnit.HOURS)
                        .maximumSize(1000)
                        .build());

        manager.setCaches(Arrays.asList(
                exchangeRates, frankfurterCurrencySupport, clients, companies, employees, accounts, transactions));

        return manager;
    }
}
