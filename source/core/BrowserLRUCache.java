package source.core;

import source.app.MockWebServer;
import source.ds.CustomDoublyLinkedList;
import source.ds.CustomHashTable;
import source.model.CacheNode;
import source.model.CacheStats;
import source.model.WebPage;

public class BrowserLRUCache implements LRUCache {
    private final int maxPages;
    private final long maxBytes;
    private long usedBytes;

    private final CustomHashTable<CacheNode> table = new CustomHashTable<>(16);
    private final CustomDoublyLinkedList list = new CustomDoublyLinkedList();
    private final CacheStats stats = new CacheStats();
    private final MockWebServer server = new MockWebServer();

    private final String[] evictionLog = new String[20]; // giữ 20 URL bị đuổi gần nhất

    public BrowserLRUCache(int maxPages, long maxBytes) {
        if (maxPages < 0) {
            throw new IllegalArgumentException("Số trang tối đa không được âm");
        }
        if (maxBytes < 0) {
            throw new IllegalArgumentException("Dung lượng tối đa không được âm");
        }
        this.maxPages = maxPages;
        this.maxBytes = maxBytes;
    }

    public WebPage visit(String url) {
        validateUrl(url);
        WebPage page = get(url);
        if (page == null) {
            page = server.fetch(url);
            put(page);
        }
        return page;
    }

    @Override
    public WebPage get(String url) {
        validateUrl(url);
        stats.totalRequests++;
        CacheNode node = table.get(url);
        if (node == null || node.value.isExpired()) {
            if (node != null) {
                invalidate(url);
            }
            stats.misses++;
            return null;
        }
        stats.hits++;
        list.moveToHead(node);
        return node.value;
    }

    @Override
    public void put(WebPage page) {
        if (page == null) {
            throw new IllegalArgumentException("Trang không được null");
        }
        validateUrl(page.url);
        if (page.sizeBytes < 0) {
            throw new IllegalArgumentException("Kích thước trang không được âm");
        }
        invalidate(page.url); // bỏ bản cũ để tính lại byte
        if (maxPages <= 0 || page.sizeBytes > maxBytes) {
            return;
        }
        while (list.size() >= maxPages || page.sizeBytes > maxBytes - usedBytes) {
            evict();
        }
        CacheNode node = new CacheNode(page.url, page);
        list.addFirst(node);
        table.put(page.url, node);
        usedBytes += page.sizeBytes;
    }

    private void evict() {
        CacheNode lru = list.removeLast();
        table.remove(lru.key);
        usedBytes -= lru.value.sizeBytes;
        evictionLog[(int) (stats.evictions % evictionLog.length)] = lru.key;
        stats.evictions++;
    }

    @Override
    public void invalidate(String url) {
        validateUrl(url);
        CacheNode node = table.remove(url);
        if (node != null) {
            list.removeNode(node);
            usedBytes -= node.value.sizeBytes;
        }
    }

    @Override
    public void clear() {
        table.clear();
        list.clear();
        usedBytes = 0;
    }

    private static void validateUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL không được null hoặc rỗng");
        }
    }

    public CacheStats getStats() {
        return stats;
    }

    public void printEvictionLog() {
        long start = Math.max(0, stats.evictions - evictionLog.length);
        for (long i = start; i < stats.evictions; i++) {
            System.out.println("Evicted: " + evictionLog[(int) (i % evictionLog.length)]);
        }
    }

    @Override
    public String toString() {
        return list + " (" + list.size() + " trang, " + usedBytes + " byte)";
    }
}
