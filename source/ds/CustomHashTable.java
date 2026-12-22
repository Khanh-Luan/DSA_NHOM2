package source.ds;

public class CustomHashTable<K, V> {
    private static final int DEFAULT_CAPACITY = 17;
    private static final double LOAD_FACTOR_THRESHOLD = 0.75;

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

    private Entry<K, V>[] table;
    private int capacity;
    private int size;
    private final boolean autoRehash;
    private int rehashCount;

    public CustomHashTable() {
        this(DEFAULT_CAPACITY, true);
    }

    public CustomHashTable(int capacity) {
        this(capacity, true);
    }

    @SuppressWarnings("unchecked")
    public CustomHashTable(int capacity, boolean autoRehash) {
        if (capacity < 1) {
            capacity = DEFAULT_CAPACITY;
        }
        this.capacity = capacity;
        this.table = (Entry<K, V>[]) new Entry<?, ?>[this.capacity];
        this.size = 0;
        this.autoRehash = autoRehash;
        this.rehashCount = 0;
    }

    private int computeRawHash(K key) {
        String text = (key instanceof String) ? (String) key : String.valueOf(key);
        int h = 0;
        for (int i = 0; i < text.length(); i++) {
            h = h * 31 + text.charAt(i);
        }
        return h;
    }

    private int hash(K key, int bucketCount) {
        int rawHash = computeRawHash(key);
        return (rawHash & 0x7FFFFFFF) % bucketCount;
    }

    public void put(K key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("Key khong duoc null.");
        }

        int index = hash(key, capacity);
        Entry<K, V> current = table[index];

        while (current != null) {
            if (current.key.equals(key)) {
                current.value = value;
                return;
            }
            current = current.next;
        }

        table[index] = new Entry<>(key, value, table[index]);
        size++;

        if (autoRehash && ((double) size / capacity) > LOAD_FACTOR_THRESHOLD) {
            rehash();
        }
    }

    public V get(K key) {
        if (key == null) {
            return null;
        }
        int index = hash(key, capacity);
        Entry<K, V> current = table[index];

        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    public V remove(K key) {
        if (key == null) {
            return null;
        }
        int index = hash(key, capacity);
        Entry<K, V> current = table[index];
        Entry<K, V> prev = null;

        while (current != null) {
            if (current.key.equals(key)) {
                if (prev == null) {
                    table[index] = current.next;
                } else {
                    prev.next = current.next;
                }
                V removedValue = current.value;
                current.next = null;
                size--;
                return removedValue;
            }
            prev = current;
            current = current.next;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public void rehash() {
        int newCapacity = capacity * 2 + 1;
        Entry<K, V>[] newTable = (Entry<K, V>[]) new Entry<?, ?>[newCapacity];

        for (int i = 0; i < capacity; i++) {
            Entry<K, V> current = table[i];
            while (current != null) {
                Entry<K, V> nextEntry = current.next;
                int newIndex = hash(current.key, newCapacity);
                current.next = newTable[newIndex];
                newTable[newIndex] = current;
                current = nextEntry;
            }
            table[i] = null;
        }

        this.table = newTable;
        this.capacity = newCapacity;
        this.rehashCount++;
    }

    public boolean containsKey(K key) {
        return get(key) != null;
    }

    public void clear() {
        for (int i = 0; i < capacity; i++) {
            table[i] = null;
        }
        size = 0;
    }

    public int getSize() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getLoadFactor() {
        return (double) size / capacity;
    }

    public int getRehashCount() {
        return rehashCount;
    }

    public int getMaxChainLength() {
        int maxLen = 0;
        for (int i = 0; i < capacity; i++) {
            int len = 0;
            Entry<K, V> current = table[i];
            while (current != null) {
                len++;
                current = current.next;
            }
            if (len > maxLen) {
                maxLen = len;
            }
        }
        return maxLen;
    }

    public int getUsedBucketCount() {
        int used = 0;
        for (int i = 0; i < capacity; i++) {
            if (table[i] != null) {
                used++;
            }
        }
        return used;
    }
}
