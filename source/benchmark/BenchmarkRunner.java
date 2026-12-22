package source.benchmark;

import source.core.BrowserLRUCache;
import source.core.LRUCache;
import source.model.WebPage;

public class BenchmarkRunner {
    private static final int CACHE_CAPACITY = 1000;
    private static final int TOTAL_UNIQUE_PAGES = 2500;

    private static class SimplePrng {
        private long state;

        SimplePrng(long seed) {
            this.state = seed == 0 ? 0x9E3779B97F4A7C15L : seed;
        }

        int nextInt(int bound) {
            long x = state;
            x ^= (x << 13);
            x ^= (x >>> 7);
            x ^= (x << 17);
            state = x;
            long positive = x & 0x7FFFFFFFFFFFFFFFL;
            return (int) (positive % bound);
        }
    }

    public static void main(String[] args) {
        runFullBenchmark();
    }

    public static void runFullBenchmark() {
        System.out.println("\n===========================================================================");
        System.out.println("  BENCHMARK: BrowserLRUCache O(1) vs NaiveArrayLRUCache O(N)");
        System.out.println("  Suc chua Cache: " + CACHE_CAPACITY + " trang | Tap trang: " + TOTAL_UNIQUE_PAGES + " URL");
        System.out.println("===========================================================================");

        WebPage[] pagePool = buildPagePool(TOTAL_UNIQUE_PAGES);

        int[] warmupTrace = generateWorkload(4000, TOTAL_UNIQUE_PAGES, true, 12345L);
        executeTrace(new BrowserLRUCache(CACHE_CAPACITY), pagePool, warmupTrace);
        executeTrace(new NaiveArrayLRUCache(CACHE_CAPACITY), pagePool, warmupTrace);

        int[] operationCounts = {2000, 10000, 25000, 50000};

        System.out.println("\n1) Truy cap thuc te 80/20 (20% trang hot chiem 80% luot vao)");
        printTableHeader();
        for (int i = 0; i < operationCounts.length; i++) {
            int ops = operationCounts[i];
            int[] workload = generateWorkload(ops, TOTAL_UNIQUE_PAGES, true, 2026L + ops);
            runSingleComparison(ops, pagePool, workload);
        }

        System.out.println("\n2) Truy cap ngau nhien deu (Uniform)");
        printTableHeader();
        for (int i = 0; i < operationCounts.length; i++) {
            int ops = operationCounts[i];
            int[] workload = generateWorkload(ops, TOTAL_UNIQUE_PAGES, false, 9999L + ops);
            runSingleComparison(ops, pagePool, workload);
        }
    }

    private static void printTableHeader() {
        System.out.printf("  %-11s | %-13s | %-14s | %-10s | %-9s%n",
                "Truy van", "O(1) Hash+DLL", "O(N) Mang tinh", "Nhanh hon", "Hit Rate");
        System.out.println("  ------------+---------------+----------------+------------+----------");
    }

    private static void runSingleComparison(int ops, WebPage[] pagePool, int[] workload) {
        BrowserLRUCache fastCache = new BrowserLRUCache(CACHE_CAPACITY);
        NaiveArrayLRUCache slowCache = new NaiveArrayLRUCache(CACHE_CAPACITY);

        long fastNs = executeTrace(fastCache, pagePool, workload);
        long slowNs = executeTrace(slowCache, pagePool, workload);

        double fastMs = fastNs / 1_000_000.0;
        double slowMs = slowNs / 1_000_000.0;
        double speedup = fastNs > 0 ? (double) slowNs / fastNs : 0.0;

        if (fastCache.getStats().getHits() != slowCache.getStats().getHits()) {
            throw new IllegalStateException("Loi lech ket qua giua ban O(1) va O(N).");
        }

        System.out.printf("  %,11d | %10.2f ms | %11.2f ms | %8.1fx  | %7.2f%%%n",
                ops, fastMs, slowMs, speedup, fastCache.getStats().getHitRate());
    }

    private static long executeTrace(LRUCache cache, WebPage[] pagePool, int[] workload) {
        long start = System.nanoTime();
        for (int i = 0; i < workload.length; i++) {
            WebPage target = pagePool[workload[i]];
            WebPage cached = cache.get(target.getUrl());
            if (cached == null) {
                cache.put(target);
            }
        }
        return System.nanoTime() - start;
    }

    private static WebPage[] buildPagePool(int count) {
        WebPage[] pool = new WebPage[count];
        for (int i = 0; i < count; i++) {
            String url = "site" + (i % 50) + ".example.com/page-" + i;
            long size = (20L + (i % 80)) * 1024L;
            pool[i] = new WebPage(url, "Trang " + i, "Noi dung #" + i, size);
        }
        return pool;
    }

    private static int[] generateWorkload(int ops, int uniquePages, boolean hotCold8020, long seed) {
        int[] trace = new int[ops];
        SimplePrng rng = new SimplePrng(seed);
        int hotBoundary = uniquePages / 5;

        for (int i = 0; i < ops; i++) {
            if (hotCold8020 && rng.nextInt(100) < 80) {
                trace[i] = rng.nextInt(hotBoundary);
            } else {
                trace[i] = rng.nextInt(uniquePages);
            }
        }
        return trace;
    }
}
