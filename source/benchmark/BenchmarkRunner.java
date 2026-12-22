package source.benchmark;

import source.core.BrowserLRUCache;
import source.core.LRUCache;
import source.model.WebPage;
import java.util.Random;

public class BenchmarkRunner {
    static final int URLS = 5000, CAPACITY = 1000;

    public static void main(String[] args) {
        WebPage[] all = new WebPage[URLS];
        for (int i = 0; i < URLS; i++) {
            all[i] = new WebPage("site" + i + ".com", "", "", 1, 0);
        }

        // Zipf: trang hạng i có trọng số 1/i
        double[] cdf = new double[URLS];
        double sum = 0;
        for (int i = 0; i < URLS; i++) {
            sum += 1.0 / (i + 1);
            cdf[i] = sum;
        }

        run(all, cdf, 100_000, false); // chạy nháp cho JVM nóng máy
        System.out.println("--- Ket qua ---");
        for (int n : new int[]{1_000, 10_000, 50_000, 100_000}) {
            run(all, cdf, n, false);
            run(all, cdf, n, true);
        }
    }

    static void run(WebPage[] all, double[] cdf, int n, boolean zipf) {
        Random random = new Random(42);
        int[] queries = new int[n];
        for (int i = 0; i < n; i++) {
            if (!zipf) {
                queries[i] = random.nextInt(URLS);
                continue;
            }
            double r = random.nextDouble() * cdf[URLS - 1];
            int lo = 0, hi = URLS - 1;
            while (lo < hi) {
                int mid = (lo + hi) / 2;
                if (cdf[mid] < r) lo = mid + 1;
                else hi = mid;
            }
            queries[i] = lo;
        }

        double fast = measure(new BrowserLRUCache(CAPACITY, Long.MAX_VALUE), all, queries);
        double slow = measure(new NaiveArrayLRUCache(CAPACITY), all, queries);
        System.out.printf("%-7s n=%-6d O(1): %8.2f ms | O(N): %8.2f ms%n",
                zipf ? "Zipf" : "Uniform", n, fast, slow);
    }

    static double measure(LRUCache cache, WebPage[] all, int[] queries) {
        long start = System.nanoTime();
        for (int q : queries) {
            if (cache.get(all[q].url) == null) cache.put(all[q]);
        }
        return (System.nanoTime() - start) / 1e6;
    }
}