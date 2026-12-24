package app;

import core.CachePolicy;
import core.FIFOCache;
import core.LFUCache;
import core.LRUCache;
import java.io.IOException;
import java.util.Locale;
import java.util.Scanner;
import model.CacheStats;

// Giao dien dong lenh cho De tai 15 - Nhom 02: Bo dem LRU cho trinh duyet
// Ho tro menu tuong tac va 2 co: --demo | --simulate [file]
public class BrowserCLI {
    private static final String DEFAULT_TRACE = "data/access_trace.txt";
    private static final String DEMO_TRACE = "data/access_trace_demo.txt";
    private static final String CSV_OUT = "output/ket_qua_theo_k.csv";
    private static final String HTML_OUT = "output/bieu_do_theo_k.html";

    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equals(args[0])) {
            runDemo();
            return;
        }
        if (args.length > 0 && "--simulate".equals(args[0])) {
            String path = args.length >= 2 ? args[1] : DEFAULT_TRACE;
            TraceSimulator.runComparison(path, CSV_OUT, HTML_OUT);
            return;
        }

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== DE TAI 15: BO DEM LRU CHO TRINH DUYET ===");
            System.out.println("1. Mo phong tu file & so sanh LRU / FIFO / LFU theo k (CSV + HTML)");
            System.out.println("2. Chay demo tung buoc (data/access_trace_demo.txt, k = 3)");
            System.out.println("3. Thu nghiem nhap URL tay (LRU / FIFO / LFU)");
            System.out.println("0. Thoat");
            System.out.print("Chon: ");
            if (!sc.hasNextLine()) {
                break;
            }
            String choice = sc.nextLine().trim();
            if ("1".equals(choice)) {
                System.out.print("Duong dan file (Enter = " + DEFAULT_TRACE + "): ");
                if (!sc.hasNextLine()) {
                    break;
                }
                String path = sc.nextLine().trim();
                TraceSimulator.runComparison(path.isEmpty() ? DEFAULT_TRACE : path, CSV_OUT, HTML_OUT);
            } else if ("2".equals(choice)) {
                runDemo();
            } else if ("3".equals(choice)) {
                runInteractive(sc);
            } else if ("0".equals(choice)) {
                System.out.println("Tam biet!");
                break;
            } else {
                System.out.println("Vui long chon tu 0 den 3.");
            }
        }
    }

    private static void runDemo() {
        try {
            String[] trace = TraceSimulator.loadTrace(DEMO_TRACE);
            System.out.println("\nFile: " + DEMO_TRACE + " | Tong luot: " + trace.length
                    + " | URL duy nhat: " + TraceSimulator.countUnique(trace) + " | k = 3");
            TraceSimulator.runStepByStep(new LRUCache(3), trace);
            TraceSimulator.runStepByStep(new FIFOCache(3), trace);
            TraceSimulator.runStepByStep(new LFUCache(3), trace);
        } catch (IOException ex) {
            System.out.println("Khong doc duoc file demo: " + ex.getMessage());
        }
    }

    private static void runInteractive(Scanner sc) {
        System.out.print("Chon chien luoc (1=LRU, 2=FIFO, 3=LFU): ");
        if (!sc.hasNextLine()) {
            return;
        }
        String mode = sc.nextLine().trim();
        System.out.print("Nhap dung luong k (vd 3): ");
        if (!sc.hasNextLine()) {
            return;
        }
        int k;
        try {
            k = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException ex) {
            System.out.println("Gia tri k khong hop le.");
            return;
        }
        if (k < 0) {
            System.out.println("k phai >= 0.");
            return;
        }

        CachePolicy cache;
        if ("2".equals(mode)) {
            cache = new FIFOCache(k);
        } else if ("3".equals(mode)) {
            cache = new LFUCache(k);
        } else {
            cache = new LRUCache(k);
        }

        System.out.println("Da tao " + cache.getName() + " (k=" + k
                + "). Nhap URL de truy cap, 'stats' xem thong ke, 'q' de thoat.");
        while (true) {
            System.out.print("[" + cache.getName() + "]> ");
            if (!sc.hasNextLine()) {
                return;
            }
            String in = sc.nextLine().trim();
            if ("q".equalsIgnoreCase(in)) {
                break;
            }
            if ("stats".equalsIgnoreCase(in)) {
                CacheStats s = cache.getStats();
                System.out.printf(Locale.US, "HIT=%d, MISS=%d, Evict=%d, HitRate=%.2f%% | %s%n",
                        s.getHits(), s.getMisses(), s.getEvictions(), s.getHitRate(), cache.getState());
                continue;
            }
            String url = TraceSimulator.normalizeUrl(in);
            if (url.isEmpty()) {
                continue;
            }
            boolean hit = cache.visit(url);
            String evicted = cache.getLastEvicted();
            System.out.println((hit ? "[HIT] " : "[MISS] ") + url
                    + (evicted != null ? " | Bo: " + evicted : "")
                    + " | " + cache.getState());
        }
    }
}
