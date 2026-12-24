package test;

import app.TraceSimulator;
import core.FIFOCache;
import core.LFUCache;
import core.LRUCache;
import ds.DoublyLinkedList;
import ds.MyHashMap;
import model.CacheNode;

// Kiem thu don gian cho toan bo De tai 15 (khong dung JUnit)
public class CacheTest {
    private static int pass = 0;
    private static int fail = 0;

    public static void main(String[] args) {
        check("1. DoublyLinkedList (0, 1, 2, 3 nut)", CacheTest::testList);
        check("2. MyHashMap (put/get/remove/rehash & va cham Aa/BB)", CacheTest::testHashMap);
        check("3. LRUCache (A,B,C,A,D,B,E voi k=3 & ca bien)", CacheTest::testLRU);
        check("4. FIFOCache (so sanh voi LRU)", CacheTest::testFIFO);
        check("5. LFUCache (tan suat & hoa tan suat theo LRU)", CacheTest::testLFU);
        check("6. Mo phong file data/access_trace.txt", CacheTest::testSimulation);

        check("7. Chuan hoa URL (hoa/thuong, http, dau /)", CacheTest::testNormalizeUrl);

        System.out.println("--------------------------------");
        System.out.println("KET QUA: " + pass + " PASS | " + fail + " FAIL");
        if (fail > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, Runnable fn) {
        try {
            fn.run();
            pass++;
            System.out.println("[PASS] " + name);
        } catch (Throwable ex) {
            fail++;
            System.out.println("[FAIL] " + name + " -> " + ex.getMessage());
        }
    }

    private static void must(boolean ok, String msg) {
        if (!ok) {
            throw new AssertionError(msg);
        }
    }

    private static void testList() {
        DoublyLinkedList list = new DoublyLinkedList();
        must(list.isEmpty() && list.removeLast() == null, "Danh sach rong phai tra null");

        CacheNode a = new CacheNode("A");
        list.addFirst(a);
        must(list.size() == 1 && list.toString().equals("A"), "Loi 1 nut");
        list.moveToHead(a);
        must(list.toString().equals("A"), "Loi moveToHead 1 nut");

        CacheNode b = new CacheNode("B");
        CacheNode c = new CacheNode("C");
        list.addFirst(b);
        list.addFirst(c);
        must(list.toString().equals("C -> B -> A"), "Thu tu sai sau addFirst");

        list.moveToHead(a);
        must(list.toString().equals("A -> C -> B"), "Thu tu sai sau moveToHead");

        CacheNode removed = list.removeLast();
        must(removed == b && removed.prev == null && removed.next == null, "Loi removeLast");
        must(list.size() == 2 && list.toString().equals("A -> C"), "Size/thu tu sai");
    }

    private static void testHashMap() {
        MyHashMap<String, String> map = new MyHashMap<>(4);
        map.put("rong", null);
        must(map.containsKey("rong"), "containsKey phai dung ca khi value = null");
        map.remove("rong");
        must(!map.containsKey("rong"), "remove that bai");

        for (int i = 0; i < 30; i++) {
            map.put("site" + i + ".com", "v" + i);
        }
        must(map.size() == 30 && map.getLoadFactor() <= 0.75, "Loi tu dong rehash");
        must("v15".equals(map.get("site15.com")), "Loi get sau rehash");

        // Chuoi va cham co chu dich tu Buoi 8 (Slide 18)
        MyHashMap<String, Integer> col = new MyHashMap<>(17);
        String[] keys = {"Aa", "BB", "AaAa", "AaBB", "BBAa", "BBBB"};
        for (int i = 0; i < keys.length; i++) {
            col.put(keys[i], i);
        }
        must(col.size() == 6 && col.getCollisions() >= 4, "Phai dem dung va cham");
        for (int i = 0; i < keys.length; i++) {
            must(col.get(keys[i]) == i, "Loi tra cuu key va cham " + keys[i]);
        }
    }

    private static void testLRU() {
        LRUCache lru = new LRUCache(3);
        String[] seq = {"A", "B", "C", "A", "D", "B", "E"};
        for (int i = 0; i < seq.length; i++) {
            lru.visit(seq[i]);
        }
        must(lru.getStats().getHits() == 1 && lru.getStats().getMisses() == 6
                && lru.getStats().getEvictions() == 3, "Sai thong ke LRU");
        must(lru.getState().equals("E -> B -> D"), "Sai thu tu LRU: " + lru.getState());
        must(lru.getList().size() == lru.getHashMap().size(), "Lech DLL va HashMap");

        LRUCache zero = new LRUCache(0);
        must(!zero.visit("A") && zero.getSize() == 0, "Loi ca bien k=0");
        LRUCache one = new LRUCache(1);
        must(!one.visit("A") && one.visit("A") && !one.visit("B")
                && "A".equals(one.getLastEvicted()), "Loi k=1");
    }

    private static void testFIFO() {
        FIFOCache fifo = new FIFOCache(3);
        String[] seq = {"A", "B", "C", "A", "D", "B", "E"};
        for (int i = 0; i < seq.length; i++) {
            fifo.visit(seq[i]);
        }
        must(fifo.getStats().getHits() == 2 && fifo.getStats().getMisses() == 5
                && fifo.getStats().getEvictions() == 2, "Sai thong ke FIFO");
        must(fifo.getState().equals("E -> D -> C"), "Sai thu tu FIFO: " + fifo.getState());

        // Tinh cuc bo: A duoc dung lai truoc khi bi duoi -> LRU thang FIFO
        String[] local = {"A", "B", "C", "A", "D", "A"};
        LRUCache lru2 = new LRUCache(3);
        FIFOCache fifo2 = new FIFOCache(3);
        for (int i = 0; i < local.length; i++) {
            lru2.visit(local[i]);
            fifo2.visit(local[i]);
        }
        must(lru2.getStats().getHits() == 2 && fifo2.getStats().getHits() == 1,
                "LRU phai hon FIFO tren chuoi cuc bo");
    }

    private static void testLFU() {
        LFUCache lfu = new LFUCache(2);
        lfu.put("1");
        lfu.put("2");
        must(lfu.get("1") != null, "1 phai HIT (freq 2)");
        lfu.put("3"); // bo 2 (freq 1)
        must("2".equals(lfu.getLastEvicted()), "Phai bo 2");
        must(lfu.get("3") != null, "3 phai HIT (freq 2)");
        lfu.put("4"); // 1 va 3 cung freq 2 -> bo 1 vi cu hon (LRU)
        must("1".equals(lfu.getLastEvicted()), "Hoa tan suat phai bo 1");
        must(lfu.getSize() == 2 && lfu.getMinFreq() == 1, "Sai size/minFreq");
    }

    private static void testNormalizeUrl() {
        must(TraceSimulator.normalizeUrl("HTTPS://Google.com/").equals("google.com"), "Ten mien phai ve chu thuong");
        must(TraceSimulator.normalizeUrl("GitHub.com/Docs").equals("github.com/Docs"), "Duong dan phai giu nguyen");
    }

    private static void testSimulation() {
        try {
            String[] trace = TraceSimulator.loadTrace("data/access_trace.txt");
            int unique = TraceSimulator.countUnique(trace);
            must(trace.length == 300 && unique == 20, "Sai so dong/URL trong access_trace.txt");

            int[] ks = TraceSimulator.buildCapacities(unique);
            double prevLru = -1, sumLru = 0, sumFifo = 0;
            for (int i = 0; i < ks.length; i++) {
                LRUCache lru = new LRUCache(ks[i]);
                FIFOCache fifo = new FIFOCache(ks[i]);
                LFUCache lfu = new LFUCache(ks[i]);
                for (int j = 0; j < trace.length; j++) {
                    lru.visit(trace[j]);
                    fifo.visit(trace[j]);
                    lfu.visit(trace[j]);
                }
                must(lru.getStats().getHitRate() + 1e-9 >= prevLru, "LRU hit rate giam khi k tang");
                prevLru = lru.getStats().getHitRate();
                sumLru += lru.getStats().getHitRate();
                sumFifo += fifo.getStats().getHitRate();

                if (ks[i] == unique) {
                    must(lru.getStats().getEvictions() == 0
                            && fifo.getStats().getEvictions() == 0
                            && lfu.getStats().getEvictions() == 0,
                            "k == unique khong duoc duoi trang");
                    must(lru.getStats().getHits() == fifo.getStats().getHits()
                            && fifo.getStats().getHits() == lfu.getStats().getHits(),
                            "k == unique ca 3 phai bang HIT");
                }
            }
            must(sumLru > sumFifo, "Trung binh LRU phai cao hon FIFO");
        } catch (Exception ex) {
            throw new AssertionError(ex.getMessage());
        }
    }
}
