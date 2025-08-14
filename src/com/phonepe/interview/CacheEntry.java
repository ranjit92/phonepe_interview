package com.phonepe.interview;

public class CacheEntry<K, V> {
    public K key;
    public V value;
    private long creationTime;
    private long lastAccessTime;
    private long ttl;

    public CacheEntry<K, V> next;
    public CacheEntry<K, V> prev;

    public CacheEntry(K key, V value, long ttl) {
        this.key = key;
        this.value = value;
        this.creationTime = System.currentTimeMillis();
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > creationTime + ttl;
    }

    public K getKey() { return key; }
    public V getValue() { return value; }
    public void setValue(V value) { this.value = value; }

    public long getCreationTime() { return creationTime; }
    public long getTtl() { return ttl; }

    public CacheEntry<K, V> getPrev() { return prev; }
    public void setPrev(CacheEntry<K, V> prev) { this.prev = prev; }

    public CacheEntry<K, V> getNext() { return next; }
    public void setNext(CacheEntry<K, V> next) { this.next = next; }


    @Override
    public String toString() {
        return "CacheEntry{" +
                "key=" + key +
                ", value=" + value +
                ", creationTime=" + creationTime +
                ", lastAccessTime=" + lastAccessTime +
                ", ttl=" + ttl +
                ", next=" + next +
                ", prev=" + prev +
                '}';
    }
}
