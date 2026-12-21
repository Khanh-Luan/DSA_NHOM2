package scr.ds;

public class CustomHashTable<K, V> {
    // Entry lưu Key - Value
    class Entry {
        K key;
        V value;
        Entry next;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private Entry[] table;
    private int capacity;

    // Constructor
    public CustomHashTable(int capacity) {
        this.capacity = capacity;
        table = new CustomHashTable.Entry[capacity];
    }

    // Hash Function
    private int hash(K key) {
        return Math.abs(key.hashCode()) % capacity;
    }

    // Thêm phần tử
    public void put(K key, V value) {
        int index = hash(key);

        Entry current = table[index];

        while (current != null) {
            if (current.key.equals(key)) {
                current.value = value;
                return;
            }

            current = current.next;
        }

        Entry newEntry = new Entry(key, value);

        newEntry.next = table[index];
        table[index] = newEntry;
    }

    public V get(K key) {
        int index = hash(key);
        Entry current = table[index];

        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    // Xóa
    public void remove(K key) {
        int index = hash(key);
        Entry current = table[index];
        Entry prev = null;

        while (current != null) {
            if (current.key.equals(key)) {
                if (prev == null) {
                    table[index] = current.next;
                } else {
                    prev.next = current.next;
                }
                return;
            }
            prev = current;
            current = current.next;
        }
    }

    // Kiểm tra Key tồn tại
    public boolean containsKey(K key) {
        return get(key) != null;
    }
}

