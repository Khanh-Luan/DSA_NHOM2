package source.ds;

public class CustomHashTable<V> {
    private static class Entry<V> {
        final String key;
        V value;
        Entry<V> next;

        Entry(String key, V value, Entry<V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry<V>[] table;
    private int size;

    public CustomHashTable(int initialCapacity) {
        table = newTable(Math.max(1, initialCapacity));
    }

    @SuppressWarnings("unchecked")
    private Entry<V>[] newTable(int length) {
        return (Entry<V>[]) new Entry<?>[length];
    }

    // DJB2
    private int hash(String key, int length) {
        int h = 5381;
        for (int i = 0; i < key.length(); i++) {
            h = h * 33 + key.charAt(i);
        }
        return (h & 0x7FFFFFFF) % length;
    }

    private Entry<V> find(String key) {
        Entry<V> current = table[hash(key, table.length)];
        while (current != null && !current.key.equals(key)) {
            current = current.next;
        }
        return current;
    }

    public void put(String key, V value) {
        Entry<V> found = find(key);
        if (found != null) {
            found.value = value;
            return;
        }
        int index = hash(key, table.length);
        table[index] = new Entry<>(key, value, table[index]);
        size++;
        if (size > table.length * 0.75) {
            rehash();
        }
    }

    public V get(String key) {
        Entry<V> found = find(key);
        return found == null ? null : found.value;
    }

    public boolean containsKey(String key) {
        return find(key) != null;
    }

    public V remove(String key) {
        int index = hash(key, table.length);
        Entry<V> current = table[index];
        Entry<V> prev = null;

        while (current != null) {
            if (current.key.equals(key)) {
                if (prev == null) {
                    table[index] = current.next;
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

    private void rehash() {
        Entry<V>[] bigger = newTable(table.length * 2);
        for (Entry<V> head : table) {
            while (head != null) {
                Entry<V> next = head.next; // giữ lại trước khi đổi link
                int index = hash(head.key, bigger.length);
                head.next = bigger[index];
                bigger[index] = head;
                head = next;
            }
        }
        table = bigger;
    }

    public int size() {
        return size;
    }

    public void clear() {
        table = newTable(table.length);
        size = 0;
    }
}