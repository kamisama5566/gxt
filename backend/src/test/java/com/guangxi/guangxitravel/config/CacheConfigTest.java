package com.guangxi.guangxitravel.config;

import org.junit.jupiter.api.Test;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.interceptor.CacheErrorHandler;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;

class CacheConfigTest {

    @Test
    void cacheErrorsDoNotBreakBusinessRequests() {
        CacheConfig config = new CacheConfig();
        CacheErrorHandler handler = config.cacheErrorHandler();
        RuntimeException redisUnavailable = new RuntimeException("Redis unavailable");

        assertThatCode(() -> handler.handleCacheGetError(redisUnavailable, mock(), "foods"))
                .doesNotThrowAnyException();
        assertThatCode(() -> handler.handleCachePutError(redisUnavailable, mock(), "foods", "value"))
                .doesNotThrowAnyException();
        assertThatCode(() -> handler.handleCacheEvictError(redisUnavailable, mock(), "foods"))
                .doesNotThrowAnyException();
        assertThatCode(() -> handler.handleCacheClearError(redisUnavailable, mock()))
                .doesNotThrowAnyException();
    }

    @Test
    void cacheConfigRegistersErrorHandlerWithSpringCaching() {
        CacheConfig config = new CacheConfig();

        assertThatCode(() -> ((CachingConfigurer) config).errorHandler())
                .doesNotThrowAnyException();
    }
}
