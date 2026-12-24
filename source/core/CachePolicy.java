package core;

import model.CacheStats;

// Giao dien chung cho 3 chien luoc thay trang: LRU, FIFO va LFU
public interface CachePolicy {
    String getName();

    String get(String url);

    void put(String url);

    boolean visit(String url);

    CacheStats getStats();

    String getLastEvicted();

    int getSize();

    String getState();
}
