package source.core;

import source.model.CacheStats;
import source.model.WebPage;

public interface LRUCache {
    WebPage get(String url);

    boolean put(WebPage page);

    boolean invalidate(String url);

    void clear();

    int getItemCount();

    long getCurrentBytes();

    CacheStats getStats();

    WebPage[] getOrderedPages();
}
