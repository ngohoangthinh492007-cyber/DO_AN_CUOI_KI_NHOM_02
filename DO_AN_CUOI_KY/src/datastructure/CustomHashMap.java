package datastructure;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class CustomHashMap<K, V> {
    private static final int DEFAULT_CAPACITY = 16;
    private static final double DEFAULT_LOAD_FACTOR = 0.75;

    private static class Entry<K, V> {
        final K key;
        V value;
        Entry<K, V> next;

        Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry<K, V>[] buckets;
    private int size;
    private final double loadFactor;

    public CustomHashMap() {
        this(DEFAULT_CAPACITY, DEFAULT_LOAD_FACTOR);
    }

    public CustomHashMap(int initialCapacity) {
        this(initialCapacity, DEFAULT_LOAD_FACTOR);
    }

    @SuppressWarnings("unchecked")
    public CustomHashMap(int initialCapacity, double loadFactor) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("Suc chua ban dau phai lon hon 0");
        }
        if (Double.isNaN(loadFactor) || loadFactor <= 0.0) {
            throw new IllegalArgumentException("He so tai phai lon hon 0");
        }
        this.buckets = (Entry<K, V>[]) new Entry[initialCapacity];
        this.loadFactor = loadFactor;
        this.size = 0;
    }

    private int getBucketIndex(K key, int capacity) {
        if (key == null) {
            return 0;
        }
        int h = key.hashCode();
        h ^= (h >>> 16);
        return (h & 0x7fffffff) % capacity;
    }

    private Entry<K, V> findEntry(K key) {
        int index = getBucketIndex(key, buckets.length);
        Entry<K, V> current = buckets[index];
        while (current != null) {
            if (Objects.equals(current.key, key)) {
                return current;
            }
            current = current.next;
        }
        return null;
    }

    public V put(K key, V value) {
        int index = getBucketIndex(key, buckets.length);
        Entry<K, V> current = buckets[index];
        while (current != null) {
            if (Objects.equals(current.key, key)) {
                V oldValue = current.value;
                current.value = value;
                return oldValue;
            }
            current = current.next;
        }

        buckets[index] = new Entry<>(key, value, buckets[index]);
        size++;

        if (getLoadFactor() > loadFactor && buckets.length <= Integer.MAX_VALUE / 2) {
            resize(buckets.length * 2);
        }
        return null;
    }

    public V get(K key) {
        Entry<K, V> entry = findEntry(key);
        return entry != null ? entry.value : null;
    }

    public V getOrDefault(K key, V defaultValue) {
        Entry<K, V> entry = findEntry(key);
        return entry != null ? entry.value : defaultValue;
    }

    public boolean containsKey(K key) {
        return findEntry(key) != null;
    }

    public V remove(K key) {
        int index = getBucketIndex(key, buckets.length);
        Entry<K, V> prev = null;
        Entry<K, V> current = buckets[index];

        while (current != null) {
            if (Objects.equals(current.key, key)) {
                if (prev == null) {
                    buckets[index] = current.next;
                } else {
                    prev.next = current.next;
                }
                size--;
                return current.value;
            }
            prev = current;
            current = current.next;
        }
        return null;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int getCapacity() {
        return buckets.length;
    }

    public double getLoadFactor() {
        return (double) size / buckets.length;
    }

    public void clear() {
        Arrays.fill(buckets, null);
        size = 0;
    }

    public List<K> keySet() {
        List<K> keys = new ArrayList<>(size);
        for (Entry<K, V> head : buckets) {
            Entry<K, V> current = head;
            while (current != null) {
                keys.add(current.key);
                current = current.next;
            }
        }
        return keys;
    }

    public List<V> values() {
        List<V> result = new ArrayList<>(size);
        for (Entry<K, V> head : buckets) {
            Entry<K, V> current = head;
            while (current != null) {
                result.add(current.value);
                current = current.next;
            }
        }
        return result;
    }


    private void resize(int newCapacity) {
        Entry<K, V>[] newBuckets = (Entry<K, V>[]) new Entry[newCapacity];
        for (Entry<K, V> head : buckets) {
            Entry<K, V> current = head;
            while (current != null) {
                Entry<K, V> next = current.next;
                int newIndex = getBucketIndex(current.key, newCapacity);
                current.next = newBuckets[newIndex];
                newBuckets[newIndex] = current;
                current = next;
            }
        }
        buckets = newBuckets;
    }
}
