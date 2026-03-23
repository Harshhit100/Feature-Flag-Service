package com.featureflags.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlagCacheService {

    private static final String FLAG_CACHE = "flags";
    private static final String FLAG_ENV_CACHE = "flagEnvironments";

    private final CacheManager cacheManager;

    public void evictFlagCache(String flagKey) {
        evictFromCache(FLAG_CACHE, flagKey);
    }

    public void evictFlagEnvironmentCache(String flagKey, String environment) {
        evictFromCache(FLAG_ENV_CACHE, buildEnvCacheKey(flagKey, environment));
        evictFromCache(FLAG_ENV_CACHE, "bulk:" + environment);
    }

    public void evictAllCaches() {
        try {
            Objects.requireNonNull(cacheManager.getCache(FLAG_CACHE)).clear();
            Objects.requireNonNull(cacheManager.getCache(FLAG_ENV_CACHE)).clear();
            log.info("All feature flag caches cleared");
        } catch (Exception e) {
            log.error("Error clearing caches: {}", e.getMessage());
        }
    }

    private void evictFromCache(String cacheName, String key) {
        try {
            var cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.evict(key);
                log.debug("Evicted cache entry: {} from cache: {}", key, cacheName);
            }
        } catch (Exception e) {
            log.error("Error evicting cache entry {} from {}: {}", key, cacheName, e.getMessage());
        }
    }

    private String buildEnvCacheKey(String flagKey, String environment) {
        return flagKey + ":" + environment;
    }
}
