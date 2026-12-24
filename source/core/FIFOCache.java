package core;

import ds.DoublyLinkedList;
import ds.MyHashMap;
import model.CacheNode;
import model.CacheStats;

// Bo dem FIFO (First-In, First-Out): bo trang vao som nhat - O(1)
// Khac LRU: khi HIT hoac put trung URL thi KHONG doi vi tri trong danh sach
public class FIFOCache implements CachePolicy {
    private final int capacity;
    private final MyHashMap<String, CacheNode> map;
    private final DoublyLinkedList list;
    private final CacheStats stats;
    private String lastEvicted;

    public FIFOCache(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Dung luong k khong duoc am.");
        }
        this.capacity = capacity;
        this.map = new MyHashMap<>();
        this.list = new DoublyLinkedList();
        this.stats = new CacheStats();
    }

    @Override
    public String getName() {
        return "FIFO";
    }

    @Override
    public String get(String url) {
        lastEvicted = null;
        if (url == null || capacity == 0) {
            stats.recordMiss();
            return null;
        }
        CacheNode node = map.get(url);
        if (node == null) {
            stats.recordMiss();
            return null;
        }
        // FIFO: giu nguyen thu tu vao bo dem, khong dua len dau
        stats.recordHit();
        return node.url;
    }

    @Override
    public void put(String url) {
        lastEvicted = null;
        if (url == null || capacity == 0) {
            return;
        }
        if (map.containsKey(url)) {
            return;
        }
        if (list.size() >= capacity) {
            CacheNode old = list.removeLast();
            if (old != null) {
                map.remove(old.url);
                lastEvicted = old.url;
                stats.recordEviction();
            }
        }
        CacheNode x = new CacheNode(url);
        list.addFirst(x);
        map.put(url, x);
    }

    @Override
    public boolean visit(String url) {
        if (get(url) != null) {
            return true;
        }
        put(url);
        return false;
    }

    @Override
    public CacheStats getStats() {
        return stats;
    }

    @Override
    public String getLastEvicted() {
        return lastEvicted;
    }

    @Override
    public int getSize() {
        return list.size();
    }

    @Override
    public String getState() {
        return list.toString();
    }

    public MyHashMap<String, CacheNode> getHashMap() {
        return map;
    }

    public DoublyLinkedList getList() {
        return list;
    }
}
