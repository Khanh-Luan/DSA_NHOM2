package source.app;

import java.util.Scanner;
import source.benchmark.BenchmarkRunner;
import source.core.BrowserLRUCache;
import source.ds.CustomHashTable;
import source.model.CacheNode;
import source.model.CacheStats;
import source.model.WebPage;

public class BrowserCLI {
    private static final String SAMPLE_DATA_PATH = "data/sample_urls.txt";

    private BrowserLRUCache cache;
    private final MockWebServer server;

    public BrowserCLI(int maxItems, long maxBytes) {
        this.cache = new BrowserLRUCache(maxItems, maxBytes);
        this.server = new MockWebServer(SAMPLE_DATA_PATH);
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equals(args[0])) {
            runGuidedDemo();
            return;
        }
        if (args.length > 0 && "--benchmark".equals(args[0])) {
            BenchmarkRunner.runFullBenchmark();
            return;
        }

        BrowserCLI cli = new BrowserCLI(4, 500L * 1024L);
        cli.startInteractiveLoop();
    }

    public static void runGuidedDemo() {
        BrowserLRUCache demo = new BrowserLRUCache(4, 500L * 1024L);
        MockWebServer mock = new MockWebServer(SAMPLE_DATA_PATH);

        System.out.println("\n===========================================================================");
        System.out.println("  DEMO MINH HOA: BO DEM TRINH DUYET LRU (JAVA THUAN O(1))");
        System.out.println("  Suc chua: Toi da 4 trang | Toi da 500.0 KB | Co ho tro TTL");
        System.out.println("===========================================================================");

        System.out.println("\n[Buoc 1] Nap 3 trang moi -> deu bi MISS va chen vao dau [HEAD]");
        visitStep(demo, mock, "google.com");
        visitStep(demo, mock, "github.com");
        visitStep(demo, mock, "docs.oracle.com");

        System.out.println("\n[Buoc 2] Truy cap lai 'google.com' -> CACHE HIT, nhay len dau [HEAD]");
        visitStep(demo, mock, "google.com");

        System.out.println("\n[Buoc 3] Nap them 2 trang -> vuot 4 trang -> duoi trang cu nhat (LRU)");
        visitStep(demo, mock, "vnexpress.net");
        visitStep(demo, mock, "stackoverflow.com");

        System.out.println("\n[Buoc 4] Nap trang nang 'youtube.com' (300 KB) -> duoi nhieu trang theo Byte");
        visitStep(demo, mock, "youtube.com");

        System.out.println("\n[Buoc 5] Thu nap trang qua kho '4k-stream.tv' (800 KB > 500 KB)");
        WebPage huge = mock.fetchPage("4k-stream.tv");
        boolean stored = demo.put(huge);
        System.out.println("  Ket qua: " + (stored ? "DA LUU" : "TU CHOI (vuot tong bo nho 500 KB, giu nguyen cache cu)"));
        System.out.println("  Cache  : " + demo.formatVisualChain());

        System.out.println("\n[Buoc 6] Kiem chung het han TTL (trang 'weather.vn', TTL = 2 giay)");
        long t0 = System.currentTimeMillis();
        demo.put(new WebPage("weather.vn", "Thoi tiet", "30C", 40L * 1024L, t0, 2000L), t0);
        System.out.println("  t = 0.0s -> Nap weather.vn (TTL 2s)");
        System.out.println("  Cache    : " + demo.formatVisualChain());
        WebPage check1 = demo.get("weather.vn", t0 + 1000L);
        System.out.println("  t = 1.0s -> Truy cap weather.vn: " + (check1 != null ? "CACHE HIT (con han)" : "MISS"));
        WebPage check2 = demo.get("weather.vn", t0 + 2500L);
        System.out.println("  t = 2.5s -> Truy cap weather.vn: " + (check2 != null ? "HIT" : "CACHE MISS (het han -> tu dong xoa)"));
        System.out.println("  Cache    : " + demo.formatVisualChain());

        System.out.println("\n[Tong ket Demo]");
        printCompactSummary(demo);
    }

    private static void visitStep(BrowserLRUCache targetCache, MockWebServer targetServer, String rawUrl) {
        String url = MockWebServer.normalizeUrl(rawUrl);
        WebPage page = targetCache.get(url);

        if (page != null) {
            System.out.printf("  [HIT ] %-18s (%s)%n", page.getUrl(), WebPage.formatBytes(page.getSizeBytes()));
        } else {
            WebPage fetched = targetServer.fetchPage(url);
            boolean stored = targetCache.put(fetched);
            String status = stored ? "Tai tu Server -> Nap vao Cache" : "Tai tu Server -> Khong luu (qua lon)";
            System.out.printf("  [MISS] %-18s (%s) | %s%n",
                    fetched.getUrl(), WebPage.formatBytes(fetched.getSizeBytes()), status);
            String[] evicted = targetCache.getLastEvictedUrls();
            if (evicted.length > 0) {
                System.out.println("         -> Da duoi trang cu (LRU): " + joinUrls(evicted));
            }
        }
        System.out.println("         Cache: " + targetCache.formatVisualChain());
        System.out.println("         Dung : " + targetCache.getItemCount() + "/" + formatMaxItems(targetCache.getMaxItems())
                + " trang | " + WebPage.formatBytes(targetCache.getCurrentBytes()) + " / " + formatMaxBytes(targetCache.getMaxBytes()));
    }

    private void startInteractiveLoop() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n===========================================================================");
        System.out.println("  MO PHONG BO DEM TRINH DUYET LRU (JAVA THUAN - KHONG DUNG COLLECTIONS)");
        System.out.println("===========================================================================");
        System.out.println("  URL mau: " + server.getCompactHints());

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Chon (0-7): ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print("Nhap URL muon truy cap: ");
                    if (scanner.hasNextLine()) {
                        String url = scanner.nextLine().trim();
                        if (url.length() > 0) {
                            visitStep(cache, server, url);
                        }
                    }
                    break;
                case "2":
                    handleCustomPut(scanner);
                    break;
                case "3":
                    System.out.print("Nhap URL can xoa khoi cache: ");
                    if (scanner.hasNextLine()) {
                        String url = MockWebServer.normalizeUrl(scanner.nextLine());
                        boolean ok = cache.invalidate(url);
                        System.out.println(ok ? "  Da xoa: " + url : "  Khong tim thay: " + url);
                        System.out.println("  Cache : " + cache.formatVisualChain());
                    }
                    break;
                case "4":
                    printDashboard();
                    break;
                case "5":
                    handleClearOrResize(scanner);
                    break;
                case "6":
                    runGuidedDemo();
                    break;
                case "7":
                    BenchmarkRunner.runFullBenchmark();
                    break;
                case "0":
                    running = false;
                    System.out.println("Da thoat chuong trinh.");
                    break;
                default:
                    System.out.println("Vui long chon so tu 0 den 7.");
                    break;
            }
        }
    }

    private void printMenu() {
        System.out.println("\n---------------------------------------------------------------------------");
        System.out.println("  Trang thai: " + cache.getItemCount() + "/" + formatMaxItems(cache.getMaxItems())
                + " trang | " + WebPage.formatBytes(cache.getCurrentBytes()) + " / " + formatMaxBytes(cache.getMaxBytes()));
        System.out.println("  1. Truy cap URL (visit)             5. Xoa sach / Doi suc chua Cache");
        System.out.println("  2. Them trang tuy chinh (KB, TTL)   6. Chay Demo minh hoa (6 buoc)");
        System.out.println("  3. Xoa 1 URL (invalidate)           7. Chay Benchmark O(1) vs O(N)");
        System.out.println("  4. Xem Cache & Thong ke             0. Thoat");
        System.out.println("---------------------------------------------------------------------------");
    }

    private void handleCustomPut(Scanner scanner) {
        try {
            System.out.print("  URL: ");
            String url = MockWebServer.normalizeUrl(scanner.nextLine());
            System.out.print("  Dung luong (KB): ");
            long sizeKb = Long.parseLong(scanner.nextLine().trim());
            System.out.print("  TTL (giay, 0 = khong het han): ");
            long ttlSec = Long.parseLong(scanner.nextLine().trim());

            WebPage page = new WebPage(url, "Trang " + url, "Noi dung",
                    sizeKb * 1024L, System.currentTimeMillis(), ttlSec * 1000L);
            boolean stored = cache.put(page);
            System.out.println(stored ? "  Da nap vao dau Cache (MRU)." : "  Tu choi luu (vuot suc chua).");
            String[] evicted = cache.getLastEvictedUrls();
            if (evicted.length > 0) {
                System.out.println("  -> Da duoi trang cu (LRU): " + joinUrls(evicted));
            }
            System.out.println("  Cache: " + cache.formatVisualChain());
        } catch (IllegalArgumentException ex) {
            System.out.println("  Du lieu khong hop le: " + ex.getMessage());
        }
    }

    private void handleClearOrResize(Scanner scanner) {
        System.out.print("  Chon [c] Xoa sach cache | [r] Doi suc chua: ");
        String opt = scanner.nextLine().trim().toLowerCase();
        if ("c".equals(opt)) {
            cache.clear();
            System.out.println("  Da xoa sach bo dem.");
        } else if ("r".equals(opt)) {
            try {
                System.out.print("  So trang toi da (>= 0): ");
                int newMaxItems = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("  Bo nho toi da (KB, nhap -1 neu khong gioi han): ");
                long kb = Long.parseLong(scanner.nextLine().trim());
                long newMaxBytes = kb < 0 ? Long.MAX_VALUE : kb * 1024L;
                this.cache = new BrowserLRUCache(newMaxItems, newMaxBytes);
                System.out.println("  Da cap nhat suc chua moi.");
            } catch (IllegalArgumentException ex) {
                System.out.println("  Gia tri khong hop le.");
            }
        }
    }

    private void printDashboard() {
        System.out.println("\n  [TRANG THAI CACHE]");
        System.out.println("  So do: " + cache.formatVisualChain());
        WebPage[] pages = cache.getOrderedPages();
        long now = System.currentTimeMillis();
        for (int i = 0; i < pages.length; i++) {
            String role = (i == 0) ? "MRU" : (i == pages.length - 1 ? "LRU" : "   ");
            System.out.printf("   %2d. [%s] %s%n", i + 1, role, pages[i].toSummaryString(now));
        }
        System.out.println("\n  [THONG KE & NOI BO CTDL]");
        printCompactSummary(cache);
    }

    private static void printCompactSummary(BrowserLRUCache targetCache) {
        CacheStats s = targetCache.getStats();
        CustomHashTable<String, CacheNode> ht = targetCache.getHashTable();
        System.out.printf("  Truy cap : Tong %d | HIT %d | MISS %d | Hit Rate %.2f%%%n",
                s.getTotalRequests(), s.getHits(), s.getMisses(), s.getHitRate());
        System.out.printf("  Duoi/Xoa : %d lan | Het han TTL: %d lan%n", s.getEvictions(), s.getExpirations());
        String[] logs = s.getRecentEvictionLogs();
        if (logs.length > 0) {
            System.out.println("  Gan nhat : " + joinUrls(logs));
        }
        boolean synced = targetCache.getDoublyLinkedList().getSize() == ht.getSize();
        System.out.printf("  Dong bo  : DLL=%d, HashTable=%d (%s) | Buckets=%d | Load=%.2f | MaxChain=%d%n",
                targetCache.getDoublyLinkedList().getSize(), ht.getSize(),
                synced ? "KHOP" : "LECH", ht.getCapacity(), ht.getLoadFactor(), ht.getMaxChainLength());
    }

    private static String joinUrls(String[] items) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(items[i]);
        }
        return sb.toString();
    }

    private static String formatMaxItems(int maxItems) {
        return maxItems == Integer.MAX_VALUE ? "Khong gioi han" : String.valueOf(maxItems);
    }

    private static String formatMaxBytes(long maxBytes) {
        return maxBytes == Long.MAX_VALUE ? "Khong gioi han" : WebPage.formatBytes(maxBytes);
    }
}
