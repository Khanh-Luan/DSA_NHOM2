package core;

import model.CacheStats;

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
