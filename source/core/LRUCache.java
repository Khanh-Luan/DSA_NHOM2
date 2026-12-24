package core;

import ds.DoublyLinkedList;
import ds.MyHashMap;
import model.CacheNode;
import model.CacheStats;

// Bo dem LRU (Least Recently Used): bo trang lau nhat khong dung - O(1)
// Dau danh sach = moi dung nhat (MRU), cuoi danh sach = lau nhat (LRU)
public class LRUCache implements CachePolicy {
    private final int capacity;
    private final MyHashMap<String, CacheNode> map;
    private final DoublyLinkedList list;
    private final CacheStats stats;
    private String lastEvicted;

    public LRUCache(int capacity) {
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
        return "LRU";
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
        // Vua truy cap -> dua len dau danh sach
        list.moveToHead(node);
        stats.recordHit();
        return node.url;
    }

    @Override
    public void put(String url) {
        lastEvicted = null;
        if (url == null || capacity == 0) {
            return;
        }
        CacheNode node = map.get(url);
        if (node != null) {
            list.moveToHead(node);
            return;
        }
        if (list.size() >= capacity) {
            CacheNode old = list.removeLast();
            if (old != null) {
                map.remove(old.url); // nho xoa khoi map (Buoi 9 - Slide 51)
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
