package source.ds;

public class CustomHashTable<V> {
    private static class Entry<V> {
        String key;
        V value;
        Entry<V> next;

        Entry(String key, V value) {
            this.key = key;
            this.value = value;
            this.next = null;
        }
    }

    private Entry<V>[] table;
    private int size;

    public CustomHashTable(int initialCapacity) {
        if (initialCapacity < 1) {
            initialCapacity = 1;
        }
        table = newTable(initialCapacity);
        size = 0;
    }

    @SuppressWarnings("unchecked")
    private Entry<V>[] newTable(int length) {
        return (Entry<V>[]) new Entry[length];
    }

    private int hash(String key) {
        if (key == null) {
            throw new IllegalArgumentException("Key khong duoc null");
        }

        int hashValue = 0;
        for (int i = 0; i < key.length(); i++) {
            hashValue = hashValue + key.charAt(i);
        }
        return (hashValue & 0x7FFFFFFF) % table.length;
    }

    public void put(String key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("Key khong duoc null");
        }
        if (value == null) {
            throw new IllegalArgumentException("Value khong duoc null");
        }

        int index = hash(key);
        Entry<V> current = table[index];

        while (current != null) {
            if (current.key.equals(key)) {
                current.value = value;
                return;
            }
            current = current.next;
        }

        Entry<V> newEntry = new Entry<>(key, value);
        newEntry.next = table[index];
        table[index] = newEntry;
        size++;

        if (size > table.length * 3 / 4) {
            growTable();
        }
    }

    public V get(String key) {
        int index = hash(key);
        Entry<V> current = table[index];

        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    public boolean containsKey(String key) {
        return get(key) != null;
    }

    public V remove(String key) {
        int index = hash(key);
        Entry<V> current = table[index];
        Entry<V> previous = null;

        while (current != null) {
            if (current.key.equals(key)) {
                if (previous == null) {
                    table[index] = current.next;
                } else {
                    previous.next = current.next;
                }
                size--;
                return current.value;
            }
            previous = current;
            current = current.next;
        }
        return null;
    }

    private void growTable() {
        Entry<V>[] oldTable = table;
        table = newTable(oldTable.length * 2);
        size = 0;

        for (int i = 0; i < oldTable.length; i++) {
            Entry<V> current = oldTable[i];
            while (current != null) {
                put(current.key, current.value);
                current = current.next;
            }
        }
    }

    public int size() {
        return size;
    }

    public void clear() {
        table = newTable(table.length);
        size = 0;
    }
}
