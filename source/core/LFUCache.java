package core;

import ds.DoublyLinkedList;
import ds.MyHashMap;
import model.CacheNode;
import model.CacheStats;

// Bo dem LFU (Least Frequently Used): bo trang it duoc dung nhat - O(1)
// Neu nhieu trang cung tan suat nho nhat (minFreq) thi bo trang lau nhat chua dung (LRU)
public class LFUCache implements CachePolicy {
    private final int capacity;
    private final MyHashMap<String, CacheNode> keyMap;
    private final MyHashMap<Integer, DoublyLinkedList> freqMap;
    private int minFreq;
    private int maxFreq;
    private final CacheStats stats;
    private String lastEvicted;

    public LFUCache(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Dung luong k khong duoc am.");
        }
        this.capacity = capacity;
        this.keyMap = new MyHashMap<>();
        this.freqMap = new MyHashMap<>();
        this.minFreq = 0;
        this.maxFreq = 0;
        this.stats = new CacheStats();
    }

    private void increaseFreq(CacheNode node) {
        int f = node.freq;
        DoublyLinkedList oldList = freqMap.get(f);
        oldList.remove(node);
        if (oldList.isEmpty()) {
            freqMap.remove(f);
            if (f == minFreq) {
                minFreq = f + 1;
            }
        }

        node.freq = f + 1;
        if (node.freq > maxFreq) {
            maxFreq = node.freq;
        }
        DoublyLinkedList newList = freqMap.get(node.freq);
        if (newList == null) {
            newList = new DoublyLinkedList();
            freqMap.put(node.freq, newList);
        }
        newList.addFirst(node);
    }

    @Override
    public String getName() {
        return "LFU";
    }

    @Override
    public String get(String url) {
        lastEvicted = null;
        if (url == null || capacity == 0) {
            stats.recordMiss();
            return null;
        }
        CacheNode node = keyMap.get(url);
        if (node == null) {
            stats.recordMiss();
            return null;
        }
        increaseFreq(node);
        stats.recordHit();
        return node.url;
    }

    @Override
    public void put(String url) {
        lastEvicted = null;
        if (url == null || capacity == 0) {
            return;
        }
        CacheNode node = keyMap.get(url);
        if (node != null) {
            increaseFreq(node);
            return;
        }
        if (keyMap.size() >= capacity) {
            DoublyLinkedList minList = freqMap.get(minFreq);
            CacheNode old = minList.removeLast();
            if (old != null) {
                keyMap.remove(old.url);
                lastEvicted = old.url;
                stats.recordEviction();
            }
            if (minList.isEmpty()) {
                freqMap.remove(minFreq);
                if (minFreq == maxFreq) {
                    maxFreq = 0;
                }
            }
        }

        CacheNode x = new CacheNode(url);
        DoublyLinkedList list1 = freqMap.get(1);
        if (list1 == null) {
            list1 = new DoublyLinkedList();
            freqMap.put(1, list1);
        }
        list1.addFirst(x);
        keyMap.put(url, x);
        minFreq = 1;
        if (maxFreq < 1) {
            maxFreq = 1;
        }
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
        return keyMap.size();
    }

    @Override
    public String getState() {
        if (keyMap.size() == 0) {
            return "(rong)";
        }
        StringBuilder sb = new StringBuilder();
        for (int f = maxFreq; f >= minFreq; f--) {
            DoublyLinkedList list = freqMap.get(f);
            if (list == null) {
                continue;
            }
            CacheNode[] nodes = list.toArray();
            for (int i = 0; i < nodes.length; i++) {
                if (sb.length() > 0) {
                    sb.append(" -> ");
                }
                sb.append(nodes[i].url).append("(f=").append(nodes[i].freq).append(')');
            }
        }
        return sb.toString();
    }

    public MyHashMap<String, CacheNode> getKeyMap() {
        return keyMap;
    }

    public int getMinFreq() {
        return minFreq;
    }
}
