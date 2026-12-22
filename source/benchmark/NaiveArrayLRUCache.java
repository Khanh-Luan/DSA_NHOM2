package source.benchmark;

import source.core.LRUCache;
import source.model.CacheStats;
import source.model.WebPage;

public class NaiveArrayLRUCache implements LRUCache {
    private final int maxItems;
    private final long maxBytes;
    private WebPage[] items;
    private int count;
    private long currentBytes;
    private final CacheStats stats;

    public NaiveArrayLRUCache(int maxItems) {
        this(maxItems, Long.MAX_VALUE);
    }

    public NaiveArrayLRUCache(int maxItems, long maxBytes) {
        if (maxItems < 0 || maxBytes < 0) {
            throw new IllegalArgumentException("Tham so suc chua khong duoc am.");
        }
        this.maxItems = maxItems;
        this.maxBytes = maxBytes;
        int initialArrayCap = (maxItems == Integer.MAX_VALUE) ? 16 : (maxItems > 0 ? maxItems : 1);
        this.items = new WebPage[initialArrayCap];
        this.count = 0;
        this.currentBytes = 0L;
        this.stats = new CacheStats();
    }

    @Override
    public WebPage get(String url) {
        return get(url, System.currentTimeMillis());
    }

    public WebPage get(String url, long nowMs) {
        if (url == null || maxItems == 0 || maxBytes == 0) {
            stats.recordMiss();
            return null;
        }

        int foundIndex = findIndexByUrl(url);
        if (foundIndex == -1) {
            stats.recordMiss();
            return null;
        }

        WebPage page = items[foundIndex];
        if (page.isExpired(nowMs)) {
            removeAtIndex(foundIndex, "TTL het han");
            stats.recordExpiration();
            stats.recordMiss();
            return null;
        }

        for (int i = foundIndex; i > 0; i--) {
            items[i] = items[i - 1];
        }
        items[0] = page;

        stats.recordHit();
        return page;
    }

    @Override
    public boolean put(WebPage page) {
        return put(page, System.currentTimeMillis());
    }

    public boolean put(WebPage page, long nowMs) {
        if (page == null) {
            throw new IllegalArgumentException("WebPage khong duoc null.");
        }
        String url = page.getUrl();

        if (maxItems == 0 || maxBytes == 0 || page.isExpired(nowMs) || page.getSizeBytes() > maxBytes) {
            invalidate(url);
            return false;
        }

        int foundIndex = findIndexByUrl(url);
        if (foundIndex != -1) {
            long oldSize = items[foundIndex].getSizeBytes();
            currentBytes = currentBytes - oldSize + page.getSizeBytes();
            for (int i = foundIndex; i > 0; i--) {
                items[i] = items[i - 1];
            }
            items[0] = page;
            while (count > 0 && (count > maxItems || currentBytes > maxBytes)) {
                evictLast();
            }
            return true;
        }

        while (count > 0 && (count >= maxItems || currentBytes + page.getSizeBytes() > maxBytes)) {
            evictLast();
        }

        ensureCapacity(count + 1);

        for (int i = count; i > 0; i--) {
            items[i] = items[i - 1];
        }
        items[0] = page;
        count++;
        currentBytes += page.getSizeBytes();
        return true;
    }

    private int findIndexByUrl(String url) {
        for (int i = 0; i < count; i++) {
            if (items[i].getUrl().equals(url)) {
                return i;
            }
        }
        return -1;
    }

    private void removeAtIndex(int index, String reason) {
        WebPage removed = items[index];
        for (int i = index; i < count - 1; i++) {
            items[i] = items[i + 1];
        }
        items[count - 1] = null;
        count--;
        currentBytes -= removed.getSizeBytes();
        if (currentBytes < 0) {
            currentBytes = 0;
        }
        if (reason != null) {
            stats.recordEviction(removed.getUrl(), reason);
        }
    }

    private void evictLast() {
        if (count > 0) {
            removeAtIndex(count - 1, "LRU");
        }
    }

    private void ensureCapacity(int minCapacity) {
        if (minCapacity <= items.length) {
            return;
        }
        int newCap = items.length * 2;
        if (newCap < minCapacity) {
            newCap = minCapacity;
        }
        WebPage[] newArr = new WebPage[newCap];
        for (int i = 0; i < count; i++) {
            newArr[i] = items[i];
        }
        items = newArr;
    }

    @Override
    public boolean invalidate(String url) {
        if (url == null) {
            return false;
        }
        int idx = findIndexByUrl(url);
        if (idx == -1) {
            return false;
        }
        removeAtIndex(idx, "Xoa thu cong");
        return true;
    }

    @Override
    public void clear() {
        for (int i = 0; i < count; i++) {
            items[i] = null;
        }
        count = 0;
        currentBytes = 0L;
    }

    @Override
    public int getItemCount() {
        return count;
    }

    @Override
    public long getCurrentBytes() {
        return currentBytes;
    }

    @Override
    public CacheStats getStats() {
        return stats;
    }

    @Override
    public WebPage[] getOrderedPages() {
        WebPage[] copy = new WebPage[count];
        for (int i = 0; i < count; i++) {
            copy[i] = items[i];
        }
        return copy;
    }
}
