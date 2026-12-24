package ds;

// Bang bam day chuyen (Separate Chaining) tu cai dat - theo Buoi 8 (Slide 10-11 & B12)
public class MyHashMap<K, V> {
    private static final int DEFAULT_CAPACITY = 17;
    private static final double LOAD_LIMIT = 0.75;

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
    private int collisions;

    public MyHashMap() {
        this(DEFAULT_CAPACITY);
    }

    @SuppressWarnings("unchecked")
    public MyHashMap(int capacity) {
        if (capacity < 1) {
            capacity = DEFAULT_CAPACITY;
        }
        this.capacity = capacity;
        this.table = (Entry<K, V>[]) new Entry<?, ?>[capacity];
        this.size = 0;
        this.collisions = 0;
    }

    // Ham bam luon tra ve chi so khong am trong [0, mod - 1] (an toan voi ca so am)
    private int hash(K key, int mod) {
        return ((key.hashCode() % mod) + mod) % mod;
    }

    public void put(K key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("Key khong duoc null.");
        }
        int idx = hash(key, capacity);
        Entry<K, V> p = table[idx];
        while (p != null) {
            if (p.key.equals(key)) {
                p.value = value;
                return;
            }
            p = p.next;
        }
        if (table[idx] != null) {
            collisions++;
        }
        table[idx] = new Entry<>(key, value, table[idx]);
        size++;

        // Tang kich thuoc bang khi he so tai alpha = size / capacity > 0.75
        if ((double) size / capacity > LOAD_LIMIT) {
            rehash();
        }
    }

    public V get(K key) {
        if (key == null) {
            return null;
        }
        int idx = hash(key, capacity);
        Entry<K, V> p = table[idx];
        while (p != null) {
            if (p.key.equals(key)) {
                return p.value;
            }
            p = p.next;
        }
        return null;
    }

    public boolean containsKey(K key) {
        if (key == null) {
            return false;
        }
        int idx = hash(key, capacity);
        Entry<K, V> p = table[idx];
        while (p != null) {
            if (p.key.equals(key)) {
                return true;
            }
            p = p.next;
        }
        return false;
    }

    public V remove(K key) {
        if (key == null) {
            return null;
        }
        int idx = hash(key, capacity);
        Entry<K, V> p = table[idx];
        Entry<K, V> prev = null;
        while (p != null) {
            if (p.key.equals(key)) {
                if (prev == null) {
                    table[idx] = p.next;
                } else {
                    prev.next = p.next;
                }
                size--;
                return p.value;
            }
            prev = p;
            p = p.next;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private void rehash() {
        int newCap = capacity * 2 + 1;
        Entry<K, V>[] newTable = (Entry<K, V>[]) new Entry<?, ?>[newCap];
        for (int i = 0; i < capacity; i++) {
            Entry<K, V> p = table[i];
            while (p != null) {
                Entry<K, V> next = p.next;
                int newIdx = hash(p.key, newCap);
                p.next = newTable[newIdx];
                newTable[newIdx] = p;
                p = next;
            }
        }
        table = newTable;
        capacity = newCap;
    }

    public void clear() {
        for (int i = 0; i < capacity; i++) {
            table[i] = null;
        }
        size = 0;
        collisions = 0;
    }

    public int size() {
        return size;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getLoadFactor() {
        return (double) size / capacity;
    }

    public int getCollisions() {
        return collisions;
    }

    public int getMaxChainLength() {
        int max = 0;
        for (int i = 0; i < capacity; i++) {
            int len = 0;
            Entry<K, V> p = table[i];
            while (p != null) {
                len++;
                p = p.next;
            }
            if (len > max) {
                max = len;
            }
        }
        return max;
    }
}
