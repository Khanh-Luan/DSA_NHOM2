package source.test;

import source.benchmark.NaiveArrayLRUCache;
import source.core.BrowserLRUCache;
import source.ds.CustomDoublyLinkedList;
import source.ds.CustomHashTable;
import source.model.CacheNode;
import source.model.WebPage;

public class LRUCacheTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("===========================================================================");
        System.out.println("  BO KIEM THU TU DONG - BROWSER LRU CACHE (JAVA THUAN)");
        System.out.println("===========================================================================");

        runTest("01. CustomDoublyLinkedList - Lien ket 2 chieu & ngat tham chieu", LRUCacheTest::testDoublyLinkedList);
        runTest("02. CustomHashTable - Put, Get, Remove & tu dong Rehash", LRUCacheTest::testHashTableBasicAndRehash);
        runTest("03. CustomHashTable - Ep dung do bam & xoa dau/giua/cuoi chuoi", LRUCacheTest::testHashTableForcedCollision);
        runTest("04. CustomHashTable - Chi so bam an toan (MIN_VALUE, Unicode)", LRUCacheTest::testHashFunctionSafety);
        runTest("05. BrowserLRUCache - Chuoi LRU kinh dien (A->B->C->A->D->B->E)", LRUCacheTest::testClassicLruTrace);
        runTest("06. BrowserLRUCache - Ca bien capacity = 0 va capacity = 1", LRUCacheTest::testZeroAndOneCapacity);
        runTest("07. BrowserLRUCache - Cap nhat trung URL & thay doi dung luong", LRUCacheTest::testDuplicateUrlUpdate);
        runTest("08. BrowserLRUCache - Gioi han theo Byte & tu choi trang qua kho", LRUCacheTest::testByteBasedEviction);
        runTest("09. BrowserLRUCache - Het han du lieu TTL (Lazy Expiration)", LRUCacheTest::testTtlExpiration);
        runTest("10. Doi chung 50.000 thao tac ngau nhien O(1) vs O(N)", LRUCacheTest::testRandomizedDifferentialEquivalence);

        System.out.println("---------------------------------------------------------------------------");
        System.out.printf("  KET QUA: %d PASS | %d FAIL (Tong %d)%n", passed, failed, passed + failed);
        System.out.println("===========================================================================");

        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runTest(String name, Runnable testFn) {
        try {
            testFn.run();
            passed++;
            System.out.println("  [PASS] " + name);
        } catch (Throwable ex) {
            failed++;
            System.out.println("  [FAIL] " + name);
            System.out.println("         " + ex.getMessage());
        }
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError(msg);
        }
    }

    private static void assertEquals(long expected, long actual, String msg) {
        if (expected != actual) {
            throw new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void assertEqualsStr(String expected, String actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void assertDllIntegrity(CustomDoublyLinkedList dll) {
        CacheNode[] forward = dll.toOrderedArray();
        CacheNode[] backward = dll.toReverseArray();
        assertEquals(dll.getSize(), forward.length, "Sai chieu dai duyet xuoi");
        assertEquals(dll.getSize(), backward.length, "Sai chieu dai duyet nguoc");
        for (int i = 0; i < forward.length; i++) {
            assertTrue(forward[i] == backward[backward.length - 1 - i], "Lech con tro prev/next tai " + i);
        }
    }

    private static WebPage page(String url, long sizeBytes) {
        return new WebPage(url, "Title " + url, "Content " + url, sizeBytes);
    }

    private static void testDoublyLinkedList() {
        CustomDoublyLinkedList dll = new CustomDoublyLinkedList();
        assertTrue(dll.isEmpty(), "DLL moi phai rong");
        assertTrue(dll.removeLast() == null, "removeLast tren DLL rong phai null");

        CacheNode a = new CacheNode("A", page("A", 10));
        CacheNode b = new CacheNode("B", page("B", 10));
        CacheNode c = new CacheNode("C", page("C", 10));

        dll.addFirst(a);
        dll.addFirst(b);
        dll.addFirst(c);
        assertEquals(3, dll.getSize(), "Size phai la 3");
        assertEqualsStr("C", dll.peekFirst().url, "Head phai la C");
        assertEqualsStr("A", dll.peekLast().url, "Tail phai la A");
        assertDllIntegrity(dll);

        dll.moveToHead(a);
        assertEqualsStr("A", dll.peekFirst().url, "Head sau moveToHead phai la A");
        assertEqualsStr("B", dll.peekLast().url, "Tail sau moveToHead phai la B");
        assertDllIntegrity(dll);

        dll.removeNode(c);
        assertTrue(c.prev == null && c.next == null, "Nut bi xoa phai ngat prev/next");
        assertEquals(2, dll.getSize(), "Size phai la 2");
        assertDllIntegrity(dll);

        CacheNode removed = dll.removeLast();
        assertTrue(removed == b, "removeLast phai tra ve B");
        assertTrue(b.prev == null && b.next == null, "B phai ngat prev/next");
        assertEquals(1, dll.getSize(), "Size phai la 1");
        assertDllIntegrity(dll);

        dll.clear();
        assertEquals(0, dll.getSize(), "Size sau clear phai la 0");
        assertTrue(a.prev == null && a.next == null, "A phai ngat lien ket sau clear");
        assertDllIntegrity(dll);
    }

    private static void testHashTableBasicAndRehash() {
        CustomHashTable<String, CacheNode> ht = new CustomHashTable<>(4, true);
        for (int i = 0; i < 40; i++) {
            String key = "page-" + i + ".vn";
            ht.put(key, new CacheNode(key, page(key, 100)));
        }
        assertEquals(40, ht.getSize(), "Size phai la 40");
        assertTrue(ht.getRehashCount() >= 2, "Phai tu dong rehash nhieu lan");
        assertTrue(ht.getLoadFactor() <= 0.75, "Load factor phai <= 0.75");

        for (int i = 0; i < 40; i++) {
            String key = "page-" + i + ".vn";
            CacheNode found = ht.get(new String(key));
            assertTrue(found != null && found.url.equals(key), "Phai tim thay " + key);
        }

        for (int i = 0; i < 40; i += 2) {
            String key = "page-" + i + ".vn";
            assertTrue(ht.remove(key) != null, "Remove phai tra ve node");
            assertTrue(ht.get(key) == null, "Key da xoa phai null");
        }
        assertEquals(20, ht.getSize(), "Size con lai phai la 20");
    }

    private static void testHashTableForcedCollision() {
        CustomHashTable<String, CacheNode> ht = new CustomHashTable<>(1, false);
        String[] keys = {"k1", "k2", "k3", "k4", "k5"};
        for (int i = 0; i < keys.length; i++) {
            ht.put(keys[i], new CacheNode(keys[i], page(keys[i], 10)));
        }
        assertEquals(5, ht.getMaxChainLength(), "5 key phai nam chung 1 bucket");

        assertTrue(ht.remove("k5") != null, "Xoa dau chuoi that bai");
        assertTrue(ht.remove("k3") != null, "Xoa giua chuoi that bai");
        assertTrue(ht.remove("k1") != null, "Xoa cuoi chuoi that bai");

        assertEquals(2, ht.getSize(), "Size con lai phai la 2");
        assertTrue(ht.get("k4") != null && ht.get("k2") != null, "k4 va k2 phai con");
        assertTrue(ht.get("k5") == null && ht.get("k3") == null && ht.get("k1") == null, "Key da xoa phai null");
    }

    private static void testHashFunctionSafety() {
        CustomHashTable<String, CacheNode> ht = new CustomHashTable<>(17);
        String[] trickyKeys = {
                "polygenelubricants",
                "GydZG_",
                "DESIGNING WORKHOUSES",
                "tieng-viet-co-dau.vn/bai-viet",
                "a",
                "very-long-url-".repeat(25)
        };
        for (int i = 0; i < trickyKeys.length; i++) {
            String k = trickyKeys[i];
            ht.put(k, new CacheNode(k, page(k, 50)));
            assertTrue(ht.get(k) != null, "Khong tra cuu duoc key " + k);
        }
        assertEquals(trickyKeys.length, ht.getSize(), "Size phai khop so key");
    }

    private static void testClassicLruTrace() {
        BrowserLRUCache cache = new BrowserLRUCache(3);
        String[] seq = {"A", "B", "C", "A", "D", "B", "E"};

        for (int i = 0; i < seq.length; i++) {
            String u = seq[i];
            if (cache.get(u) == null) {
                cache.put(page(u, 100));
            }
        }
        assertEquals(1, cache.getStats().getHits(), "Hits phai la 1");
        assertEquals(6, cache.getStats().getMisses(), "Misses phai la 6");
        assertEquals(3, cache.getStats().getEvictions(), "Evictions phai la 3");

        WebPage[] order = cache.getOrderedPages();
        assertEquals(3, order.length, "Phai con 3 trang");
        assertEqualsStr("E", order[0].getUrl(), "MRU phai la E");
        assertEqualsStr("B", order[1].getUrl(), "Thu 2 phai la B");
        assertEqualsStr("D", order[2].getUrl(), "LRU phai la D");
        assertDllIntegrity(cache.getDoublyLinkedList());
    }

    private static void testZeroAndOneCapacity() {
        BrowserLRUCache zero = new BrowserLRUCache(0);
        assertTrue(!zero.put(page("A", 10)), "Capacity 0 khong duoc luu");
        assertTrue(zero.get("A") == null, "Capacity 0 luon MISS");
        assertEquals(0, zero.getItemCount(), "Size luon 0");

        BrowserLRUCache one = new BrowserLRUCache(1);
        assertTrue(one.put(page("A", 10)), "Luu A thanh cong");
        assertTrue(one.get("A") != null, "HIT A");
        assertTrue(one.put(page("B", 20)), "Luu B phai duoi A");
        assertTrue(one.get("A") == null, "A phai bi duoi");
        assertTrue(one.get("B") != null, "B phai con");
        assertEquals(1, one.getItemCount(), "Size phai la 1");
        assertEquals(20, one.getCurrentBytes(), "Bytes phai la 20");
        assertDllIntegrity(one.getDoublyLinkedList());
    }

    private static void testDuplicateUrlUpdate() {
        BrowserLRUCache cache = new BrowserLRUCache(3, 300);
        cache.put(page("A", 100));
        cache.put(page("B", 100));
        cache.put(page("C", 100));

        assertTrue(cache.put(page("A", 220)), "Cap nhat A phai thanh cong");
        assertEquals(1, cache.getItemCount(), "Phai duoi B va C de vua 300B");
        assertEquals(220, cache.getCurrentBytes(), "Bytes phai la 220");
        assertTrue(cache.get("A") != null, "A phai con");
        assertEquals(cache.getDoublyLinkedList().getSize(), cache.getHashTable().getSize(), "DLL va HashTable phai khop");
    }

    private static void testByteBasedEviction() {
        BrowserLRUCache cache = BrowserLRUCache.withByteLimit(500);
        cache.put(page("A", 150));
        cache.put(page("B", 150));
        cache.put(page("C", 150));

        assertTrue(cache.put(page("D", 300)), "Nap D phai thanh cong");
        assertEquals(2, cache.getItemCount(), "Phai con 2 trang");
        assertEquals(450, cache.getCurrentBytes(), "Bytes phai la 450");
        assertTrue(cache.get("A") == null && cache.get("B") == null, "A va B phai bi duoi");
        assertTrue(cache.get("D") != null && cache.get("C") != null, "D va C phai con");

        assertTrue(!cache.put(page("HUGE", 600)), "Trang qua kho phai bi tu choi");
        assertEquals(2, cache.getItemCount(), "Khong duoc xoa cache cu");
        assertEquals(450, cache.getCurrentBytes(), "Bytes cu phai giu nguyen");
    }

    private static void testTtlExpiration() {
        BrowserLRUCache cache = new BrowserLRUCache(5, 1000);
        long t0 = 1_000_000L;
        WebPage temp = new WebPage("news.vn", "Tin nong", "HTML", 200, t0, 5000L);
        cache.put(temp, t0);

        assertTrue(cache.get("news.vn", t0 + 4999L) != null, "Truoc 5000ms phai HIT");
        assertTrue(cache.get("news.vn", t0 + 5001L) == null, "Sau 5000ms phai MISS");
        assertEquals(0, cache.getItemCount(), "Trang het han phai bi go");
        assertEquals(0, cache.getCurrentBytes(), "Bytes phai ve 0");
        assertEquals(0, cache.getHashTable().getSize(), "HashTable phai xoa key het han");
        assertEquals(1, cache.getStats().getExpirations(), "So het han phai la 1");
    }

    private static void testRandomizedDifferentialEquivalence() {
        BrowserLRUCache fast = new BrowserLRUCache(50, 2500L);
        NaiveArrayLRUCache naive = new NaiveArrayLRUCache(50, 2500L);

        long seed = 0x123456789ABCDEFL;
        for (int step = 0; step < 50_000; step++) {
            seed ^= (seed << 13);
            seed ^= (seed >>> 7);
            seed ^= (seed << 17);
            long pos = seed & 0x7FFFFFFFFFFFFFFFL;

            int op = (int) (pos % 10);
            int keyId = (int) ((pos / 10) % 80);
            String url = "url-" + keyId;

            if (op < 5) {
                WebPage r1 = fast.get(url);
                WebPage r2 = naive.get(url);
                assertTrue((r1 == null) == (r2 == null), "Lech GET tai buoc " + step);
                if (r1 != null) {
                    assertEqualsStr(r2.getUrl(), r1.getUrl(), "Lech URL tai buoc " + step);
                }
            } else if (op < 9) {
                long size = 50L + ((pos / 100) % 300);
                WebPage p = page(url, size);
                boolean ok1 = fast.put(p);
                boolean ok2 = naive.put(p);
                assertTrue(ok1 == ok2, "Lech PUT tai buoc " + step);
            } else {
                boolean rm1 = fast.invalidate(url);
                boolean rm2 = naive.invalidate(url);
                assertTrue(rm1 == rm2, "Lech INVALIDATE tai buoc " + step);
            }

            if (step % 5000 == 0) {
                assertEquals(naive.getItemCount(), fast.getItemCount(), "Lech size tai buoc " + step);
                assertEquals(naive.getCurrentBytes(), fast.getCurrentBytes(), "Lech bytes tai buoc " + step);
                assertEquals(fast.getDoublyLinkedList().getSize(), fast.getHashTable().getSize(),
                        "Lech dong bo DLL/HashTable tai buoc " + step);
                assertDllIntegrity(fast.getDoublyLinkedList());
            }
        }

        WebPage[] o1 = fast.getOrderedPages();
        WebPage[] o2 = naive.getOrderedPages();
        assertEquals(o2.length, o1.length, "So trang cuoi phai khop");
        for (int i = 0; i < o1.length; i++) {
            assertEqualsStr(o2[i].getUrl(), o1[i].getUrl(), "Lech thu tu tai " + i);
        }
        assertEquals(naive.getStats().getHits(), fast.getStats().getHits(), "Tong HIT phai khop");
        assertEquals(naive.getStats().getMisses(), fast.getStats().getMisses(), "Tong MISS phai khop");
    }
}
