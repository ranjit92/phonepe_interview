package com.phonepe.interview;

public class CacheConfig {
    private int maxSize = 3;
    private long defaultTTL = 5000000;
    private long cleanupInterval = 5000000;

    public CacheConfig maxSize(int maxSize) {
        this.maxSize = maxSize;
        return this;
    }

    public CacheConfig defaultTTL(long defaultTTL) {
        this.defaultTTL = defaultTTL;
        return this;
    }

    public CacheConfig cleanupInterval(long cleanupInterval) {
        this.cleanupInterval = cleanupInterval;
        return this;
    }

    public <K, V> HPInMemoryCache<K, V> build() {
            return new HPInMemoryCache<>(maxSize, defaultTTL, cleanupInterval);
        }
}
