package source.core;

import source.ds.CustomDoublyLinkedList;
import source.ds.CustomHashTable;
import source.model.CacheNode;
import source.model.CacheStats;
import source.model.WebPage;

public class BrowserLRUCache implements LRUCache {
    private final int maxItems;
    private final long maxBytes;
    private long currentBytes;

    private final CustomHashTable<String, CacheNode> hashTable;
    private final CustomDoublyLinkedList dll;
    private final CacheStats stats;

    private String[] lastEvictedBuffer;
    private int lastEvictedCount;

    public BrowserLRUCache(int maxItems) {
        this(maxItems, Long.MAX_VALUE);
    }

    public BrowserLRUCache(int maxItems, long maxBytes) {
        if (maxItems < 0) {
            throw new IllegalArgumentException("maxItems khong duoc am.");
        }
        if (maxBytes < 0) {
            throw new IllegalArgumentException("maxBytes khong duoc am.");
        }
        this.maxItems = maxItems;
        this.maxBytes = maxBytes;
        this.currentBytes = 0L;

        int initialBuckets = 17;
        if (maxItems > 0 && maxItems <= 10000) {
            int estimated = (int) (maxItems / 0.75) + 1;
            initialBuckets = (estimated % 2 == 0) ? estimated + 1 : estimated;
            if (initialBuckets < 17) {
                initialBuckets = 17;
            }
        }

        this.hashTable = new CustomHashTable<>(initialBuckets);
        this.dll = new CustomDoublyLinkedList();
        this.stats = new CacheStats();
        this.lastEvictedBuffer = new String[8];
        this.lastEvictedCount = 0;
    }

    public static BrowserLRUCache withByteLimit(long maxBytes) {
        return new BrowserLRUCache(Integer.MAX_VALUE, maxBytes);
    }

    private void resetLastEvicted() {
        lastEvictedCount = 0;
    }

    private void trackLastEvicted(String url) {
        if (lastEvictedCount == lastEvictedBuffer.length) {
            String[] bigger = new String[lastEvictedBuffer.length * 2];
            for (int i = 0; i < lastEvictedCount; i++) {
                bigger[i] = lastEvictedBuffer[i];
            }
            lastEvictedBuffer = bigger;
        }
        lastEvictedBuffer[lastEvictedCount++] = url;
    }

    public String[] getLastEvictedUrls() {
        String[] result = new String[lastEvictedCount];
        for (int i = 0; i < lastEvictedCount; i++) {
            result[i] = lastEvictedBuffer[i];
        }
        return result;
    }

    @Override
    public WebPage get(String url) {
        return get(url, System.currentTimeMillis());
    }

    public WebPage get(String url, long nowMs) {
        resetLastEvicted();
        if (url == null || maxItems == 0 || maxBytes == 0) {
            stats.recordMiss();
            return null;
        }

        CacheNode node = hashTable.get(url);
        if (node == null) {
            stats.recordMiss();
            return null;
        }

        if (node.page.isExpired(nowMs)) {
            removeExistingNode(node, "TTL het han");
            trackLastEvicted(url);
            stats.recordExpiration();
            stats.recordMiss();
            return null;
        }

        dll.moveToHead(node);
        stats.recordHit();
        return node.page;
    }

    @Override
    public boolean put(WebPage page) {
        return put(page, System.currentTimeMillis());
    }

    public boolean put(WebPage page, long nowMs) {
        resetLastEvicted();
        if (page == null) {
            throw new IllegalArgumentException("WebPage khong duoc null.");
        }
        String url = page.getUrl();

        if (maxItems == 0 || maxBytes == 0 || page.isExpired(nowMs)) {
            invalidate(url);
            return false;
        }

        if (page.getSizeBytes() > maxBytes) {
            invalidate(url);
            return false;
        }

        CacheNode existing = hashTable.get(url);
        if (existing != null) {
            long oldSize = existing.page.getSizeBytes();
            existing.page = page;
            currentBytes = currentBytes - oldSize + page.getSizeBytes();
            dll.moveToHead(existing);
            evictUntilWithinLimit();
            return true;
        }

        while (!dll.isEmpty() && (dll.getSize() >= maxItems || currentBytes + page.getSizeBytes() > maxBytes)) {
            evictLeastRecentlyUsed();
        }

        CacheNode newNode = new CacheNode(url, page);
        dll.addFirst(newNode);
        hashTable.put(url, newNode);
        currentBytes += page.getSizeBytes();
        return true;
    }

    private void evictUntilWithinLimit() {
        while (!dll.isEmpty() && (dll.getSize() > maxItems || currentBytes > maxBytes)) {
            evictLeastRecentlyUsed();
        }
    }

    private void evictLeastRecentlyUsed() {
        CacheNode lru = dll.removeLast();
        if (lru != null) {
            hashTable.remove(lru.url);
            currentBytes -= lru.page.getSizeBytes();
            if (currentBytes < 0) {
                currentBytes = 0;
            }
            trackLastEvicted(lru.url);
            stats.recordEviction(lru.url, "LRU");
        }
    }

    private void removeExistingNode(CacheNode node, String evictionReason) {
        dll.removeNode(node);
        hashTable.remove(node.url);
        currentBytes -= node.page.getSizeBytes();
        if (currentBytes < 0) {
            currentBytes = 0;
        }
        if (evictionReason != null) {
            stats.recordEviction(node.url, evictionReason);
        }
    }

    @Override
    public boolean invalidate(String url) {
        if (url == null) {
            return false;
        }
        CacheNode node = hashTable.get(url);
        if (node == null) {
            return false;
        }
        removeExistingNode(node, "Xoa thu cong");
        return true;
    }

    @Override
    public void clear() {
        dll.clear();
        hashTable.clear();
        currentBytes = 0L;
        resetLastEvicted();
    }

    @Override
    public int getItemCount() {
        return dll.getSize();
    }

    @Override
    public long getCurrentBytes() {
        return currentBytes;
    }

    public int getMaxItems() {
        return maxItems;
    }

    public long getMaxBytes() {
        return maxBytes;
    }

    @Override
    public CacheStats getStats() {
        return stats;
    }

    public CustomHashTable<String, CacheNode> getHashTable() {
        return hashTable;
    }

    public CustomDoublyLinkedList getDoublyLinkedList() {
        return dll;
    }

    @Override
    public WebPage[] getOrderedPages() {
        CacheNode[] nodes = dll.toOrderedArray();
        WebPage[] pages = new WebPage[nodes.length];
        for (int i = 0; i < nodes.length; i++) {
            pages[i] = nodes[i].page;
        }
        return pages;
    }

    public String formatVisualChain() {
        CacheNode[] nodes = dll.toOrderedArray();
        if (nodes.length == 0) {
            return "[HEAD] -> (RONG) -> [TAIL]";
        }
        StringBuilder sb = new StringBuilder("[HEAD]");
        for (int i = 0; i < nodes.length; i++) {
            WebPage p = nodes[i].page;
            sb.append(" -> ")
              .append(p.getUrl())
              .append(" (")
              .append(WebPage.formatBytes(p.getSizeBytes()))
              .append(")");
        }
        sb.append(" -> [TAIL]");
        return sb.toString();
    }
}
