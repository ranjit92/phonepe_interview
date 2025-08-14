package com.phonepe.interview;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class HPInMemoryCache<K, V> {
    private final ConcurrentHashMap<K, CacheEntry<K, V>> cache;
    private final ConcurrentHashMap<K, V> backStore;
    private int maxSize;
    private final long defaultTTL;

    private final CacheEntry<K, V> head;
    private final CacheEntry<K, V> tail;

    private final ScheduledExecutorService scheduler;
    private final long cleanupInterval;
    private volatile boolean shutdown = false;

    public HPInMemoryCache(int maxSize, long defaultTTL) {
        this(maxSize, defaultTTL, 60000);
    }

    public HPInMemoryCache(int maxSize, long defaultTTL, long cleanupInterval) {
        this.maxSize = maxSize;
        this.defaultTTL = defaultTTL;
        this.cleanupInterval = cleanupInterval;

        this.cache = new ConcurrentHashMap<>();
        this.backStore = new ConcurrentHashMap<>();
        this.head = new CacheEntry<>(null, null, 0);
        this.tail = new CacheEntry<>(null, null, 0);
        head.next = tail;
        tail.prev = head;

        this.scheduler = Executors.newScheduledThreadPool(1, t -> {
            Thread thread = new Thread(t, "CleanupThread");
            thread.setDaemon(true);
            return thread;
        });

        scheduleCleanup();
    }

    private void scheduleCleanup() {
        scheduler.scheduleAtFixedRate(this::cleanupExpired,
                cleanupInterval, cleanupInterval, TimeUnit.MILLISECONDS);
    }

    private void cleanupExpired() {
        System.out.println(shutdown);
        if (shutdown) return;

        System.out.println("Cleanup started");

        for (var entry : cache.entrySet()) {
            if (entry.getValue().isExpired()) {
                cache.remove(entry.getKey());
                removeFromLRU(entry.getValue());
            }
        }
        System.out.println("Cleanup end");
    }

    public V get(K key) {
        if (key == null) return null;

        CacheEntry<K, V> entry = cache.get(key);

        if (entry == null || entry.isExpired()) {
            if (backStore.containsKey(key)) {
                put(key, backStore.get(key));
                return backStore.get(key);
            } else {
                return null;
            }
        }

        moveToFront(entry);
        return entry.getValue();
    }

    public void put(K key, V value) {
        put(key, value, defaultTTL);
    }

    public void put(K key, V value, long ttl) {
        if (key == null || value == null) return;

        CacheEntry<K, V> existingEntry = cache.get(key);

        if (existingEntry != null) {
            // Update existing entry
            backStore.put(existingEntry.key, value);
            existingEntry.setValue(value);
            moveToFront(existingEntry);
        } else {
            // Create new entry
            CacheEntry<K, V> newEntry = new CacheEntry<>(key, value, ttl);
            // Check if we need to evict
            if (cache.size() >= maxSize) {
                evictLRU();
            }

            cache.put(key, newEntry);
            backStore.put(key, value);
            addToFront(newEntry);
        }
    }

    /**
     * Remove entry from cache
     */
    public V remove(K key) {
        if (key == null) return null;

        CacheEntry<K, V> entry = cache.remove(key);
        if (entry != null) {
            removeFromLRU(entry);
            return entry.getValue();
        }
        return null;
    }

    public int size() {
        return cache.size();
    }

    /**
     * Check if cache is empty
     */
    public boolean isEmpty() {
        return cache.isEmpty();
    }

    // LRU List Management

    private void moveToFront(CacheEntry<K, V> entry) {
        removeFromLRU(entry);
        addToFront(entry);
    }

    private void addToFront(CacheEntry<K, V> entry) {
        entry.setNext(head.getNext());
        entry.setPrev(head);
        head.getNext().setPrev(entry);
        head.setNext(entry);
    }

    private void removeFromLRU(CacheEntry<K, V> entry) {
        if (entry.getPrev() != null && entry.getNext() != null) {
            entry.getPrev().setNext(entry.getNext());
            entry.getNext().setPrev(entry.getPrev());
            entry.setPrev(null);
            entry.setNext(null);
        }
    }

    private void evictLRU() {
        CacheEntry<K, V> lruEntry = tail.getPrev();
        if (lruEntry != head) {
            cache.remove(lruEntry.getKey());
            removeFromLRU(lruEntry);
        }
        System.out.println("Evicting >> " + lruEntry.getKey());
    }

    @Override
    public String toString() {
        return "HPInMemoryCache{" +
                ", backStore=" + backStore +
                ", maxSize=" + maxSize +
                ", defaultTTL=" + defaultTTL +
                ", scheduler=" + scheduler +
                ", cleanupInterval=" + cleanupInterval +
                ", shutdown=" + shutdown +
                '}';
    }
}
