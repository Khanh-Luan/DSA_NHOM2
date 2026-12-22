package source.core;

import source.model.WebPage;

public interface LRUCache {
    WebPage get(String url);      // null nếu miss
    void put(WebPage page);
    void invalidate(String url);
    void clear();
}