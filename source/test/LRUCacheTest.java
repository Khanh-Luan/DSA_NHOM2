package source.test;

import source.benchmark.NaiveArrayLRUCache;
import source.core.BrowserLRUCache;
import source.ds.CustomHashTable;
import source.model.CacheStats;
import source.model.WebPage;

public class LRUCacheTest {
    private static int passed;

    public static void main(String[] args) throws Exception {
        testHashTableCollisionsAndRehash();
        testLruEvictionAndStatistics();
        testByteLimitAndOversizedPage();
        testExpiredEntry();
        testInvalidInput();
        testNaiveCacheUpdateAndEviction();
        System.out.println("Passed " + passed + " tests.");
    }

    private static void testHashTableCollisionsAndRehash() {
        CustomHashTable<Integer> table = new CustomHashTable<>(1);
        for (int i = 0; i < 100; i++) table.put("key" + i, i);
        check(table.size() == 100, "hash table size after rehash");
        for (int i = 0; i < 100; i++) check(table.get("key" + i) == i, "hash lookup " + i);
        check(table.remove("key50") == 50, "hash remove");
        check(!table.containsKey("key50"), "removed key absent");
        table.clear();
        check(table.size() == 0, "hash clear");
    }

    private static void testLruEvictionAndStatistics() {
        BrowserLRUCache cache = new BrowserLRUCache(2, 10_000);
        cache.put(page("a", 100));
        cache.put(page("b", 100));
        check(cache.get("a") != null, "a hit"); // b becomes LRU
        cache.put(page("c", 100));
        check(cache.get("b") == null, "least recently used entry evicted");
        check(cache.get("a") != null && cache.get("c") != null, "other entries retained");
        CacheStats stats = cache.getStats();
        check(stats.evictions == 1, "one eviction counted");
        check(stats.totalRequests == stats.hits + stats.misses, "request counters consistent");
        cache.clear();
        check(cache.get("a") == null, "clear removes entries");
    }

    private static void testByteLimitAndOversizedPage() {
        BrowserLRUCache cache = new BrowserLRUCache(5, 10);
        cache.put(page("a", 6));
        cache.put(page("b", 6));
        check(cache.get("a") == null && cache.get("b") != null, "byte limit evicts LRU");
        cache.put(page("too-large", 11));
        check(cache.get("b") != null, "oversized page does not evict valid entry");
        check(cache.get("too-large") == null, "oversized page is not cached");
        BrowserLRUCache zero = new BrowserLRUCache(0, 0);
        zero.put(page("x", 0));
        check(zero.get("x") == null, "zero-capacity cache remains empty");
    }

    private static void testExpiredEntry() throws InterruptedException {
        BrowserLRUCache cache = new BrowserLRUCache(2, 100);
        cache.put(new WebPage("expired", "", "", 1, 1));
        Thread.sleep(5);
        check(cache.get("expired") == null, "expired page is a miss");
        check(cache.toString().contains("0 trang"), "expired page removed from storage");
    }

    private static void testInvalidInput() {
        BrowserLRUCache cache = new BrowserLRUCache(1, 10);
        expectIllegalArgument(() -> cache.get(null), "null URL rejected");
        expectIllegalArgument(() -> cache.put(null), "null page rejected");
        expectIllegalArgument(() -> new BrowserLRUCache(-1, 10), "negative capacity rejected");
    }

    private static void testNaiveCacheUpdateAndEviction() {
        NaiveArrayLRUCache cache = new NaiveArrayLRUCache(2);
        cache.put(page("a", 1));
        cache.put(page("b", 1));
        cache.put(page("a", 2));
        check(cache.get("a").sizeBytes == 2, "naive cache update preserves replacement");
        cache.put(page("c", 1));
        check(cache.get("b") == null, "naive cache evicts LRU");
    }

    private static WebPage page(String url, long size) {
        return new WebPage(url, url, "content", size, 0);
    }

    private static void expectIllegalArgument(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError(message + " (no exception)");
        } catch (IllegalArgumentException expected) {
            pass(message);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        pass(message);
    }

    private static void pass(String message) {
        passed++;
        System.out.println("PASS: " + message);
    }
}
