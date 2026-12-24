package app;

import core.CachePolicy;
import core.FIFOCache;
import core.LFUCache;
import core.LRUCache;
import ds.MyHashMap;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import model.CacheStats;

// Doc file chuoi truy cap, chay mo phong, in bang so sanh, ve bieu do ASCII / CSV / HTML
public class TraceSimulator {

    // Chuan hoa URL don gian: bo http://, https:// va dau / o cuoi
    public static String normalizeUrl(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim();
        String lower = s.toLowerCase();
        if (lower.startsWith("https://")) {
            s = s.substring(8);
        } else if (lower.startsWith("http://")) {
            s = s.substring(7);
        }
        while (s.endsWith("/") && s.length() > 1) {
            s = s.substring(0, s.length() - 1);
        }
        // Ten mien khong phan biet hoa thuong, nhung duong dan thi co
        int slash = s.indexOf('/');
        if (slash < 0) {
            return s.toLowerCase(Locale.ROOT);
        }
        return s.substring(0, slash).toLowerCase(Locale.ROOT) + s.substring(slash);
    }

    // Doc chuoi truy cap tu file van ban (bo dong trong va dong #)
    public static String[] loadTrace(String filePath) throws IOException {
        String[] buf = new String[64];
        int n = 0;
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String url = normalizeUrl(line);
                if (url.isEmpty()) {
                    continue;
                }
                if (n == buf.length) {
                    String[] bigger = new String[buf.length * 2];
                    for (int i = 0; i < n; i++) {
                        bigger[i] = buf[i];
                    }
                    buf = bigger;
                }
                buf[n++] = url;
            }
        }
        String[] res = new String[n];
        for (int i = 0; i < n; i++) {
            res[i] = buf[i];
        }
        return res;
    }

    public static int countUnique(String[] trace) {
        MyHashMap<String, Boolean> seen = new MyHashMap<>();
        for (int i = 0; i < trace.length; i++) {
            seen.put(trace[i], Boolean.TRUE);
        }
        return seen.size();
    }

    public static int[] buildCapacities(int unique) {
        int[] preset = {1, 2, 3, 4, 5, 6, 8, 10, 12, 15, 20, 30, 50, 100};
        int[] temp = new int[preset.length + 1];
        int n = 0;
        for (int i = 0; i < preset.length; i++) {
            if (preset[i] < unique) {
                temp[n++] = preset[i];
            }
        }
        temp[n++] = Math.max(unique, 1);
        int[] res = new int[n];
        for (int i = 0; i < n; i++) {
            res[i] = temp[i];
        }
        return res;
    }

    // Chay chi tiet tung buoc cho 1 chien luoc
    public static void runStepByStep(CachePolicy cache, String[] trace) {
        System.out.println("\n--- " + cache.getName() + " ---");
        for (int i = 0; i < trace.length; i++) {
            boolean hit = cache.visit(trace[i]);
            String evicted = cache.getLastEvicted();
            System.out.printf("%2d | %-18s | %-4s | Bo: %-18s | %s%n",
                    i + 1, trace[i], hit ? "HIT" : "MISS",
                    evicted != null ? evicted : "-", cache.getState());
        }
        CacheStats s = cache.getStats();
        System.out.printf(Locale.US, "=> %s: HIT=%d, MISS=%d, Evict=%d, HitRate=%.2f%%%n",
                cache.getName(), s.getHits(), s.getMisses(), s.getEvictions(), s.getHitRate());

        if (cache instanceof LRUCache) {
            LRUCache lru = (LRUCache) cache;
            boolean khop = lru.getList().size() == lru.getHashMap().size();
            System.out.printf(Locale.US,
                    "   Kiem tra CTDL: DLL=%d, HashMap=%d (%s), m=%d, alpha=%.2f, MaxChain=%d%n",
                    lru.getList().size(), lru.getHashMap().size(), khop ? "KHOP" : "LECH",
                    lru.getHashMap().getCapacity(), lru.getHashMap().getLoadFactor(),
                    lru.getHashMap().getMaxChainLength());
        }
    }

    // Mo phong nhieu muc k, in bang + bieu do cot ASCII va xuat file CSV + HTML
    public static void runComparison(String tracePath, String csvPath, String htmlPath) {
        try {
            String[] trace = loadTrace(tracePath);
            if (trace.length == 0) {
                System.out.println("File rong: " + tracePath);
                return;
            }
            int unique = countUnique(trace);
            int[] ks = buildCapacities(unique);

            int[] lruHits = new int[ks.length];
            int[] fifoHits = new int[ks.length];
            int[] lfuHits = new int[ks.length];
            double[] lruRates = new double[ks.length];
            double[] fifoRates = new double[ks.length];
            double[] lfuRates = new double[ks.length];

            System.out.println("\nFile: " + tracePath + " | Tong luot: " + trace.length + " | URL duy nhat: " + unique);
            System.out.printf("%4s | %9s | %9s | %9s | %10s%n", "k", "LRU Hit%", "FIFO Hit%", "LFU Hit%", "LRU-FIFO");
            System.out.println("-----+-----------+-----------+-----------+-----------");

            double sumLru = 0, sumFifo = 0, sumLfu = 0;
            for (int i = 0; i < ks.length; i++) {
                int k = ks[i];
                LRUCache lru = new LRUCache(k);
                FIFOCache fifo = new FIFOCache(k);
                LFUCache lfu = new LFUCache(k);
                for (int j = 0; j < trace.length; j++) {
                    lru.visit(trace[j]);
                    fifo.visit(trace[j]);
                    lfu.visit(trace[j]);
                }
                lruHits[i] = lru.getStats().getHits();
                fifoHits[i] = fifo.getStats().getHits();
                lfuHits[i] = lfu.getStats().getHits();
                lruRates[i] = lru.getStats().getHitRate();
                fifoRates[i] = fifo.getStats().getHitRate();
                lfuRates[i] = lfu.getStats().getHitRate();
                sumLru += lruRates[i];
                sumFifo += fifoRates[i];
                sumLfu += lfuRates[i];

                System.out.printf(Locale.US, "%4d | %8.2f%% | %8.2f%% | %8.2f%% | %+9.2f%%%n",
                        k, lruRates[i], fifoRates[i], lfuRates[i], lruRates[i] - fifoRates[i]);
            }
            System.out.println("-----+-----------+-----------+-----------+-----------");
            System.out.printf(Locale.US, "%4s | %8.2f%% | %8.2f%% | %8.2f%% | %+9.2f%%%n",
                    "TB", sumLru / ks.length, sumFifo / ks.length, sumLfu / ks.length,
                    (sumLru - sumFifo) / ks.length);

            System.out.println("\n--- Bieu do ASCII (# = LRU, = = FIFO, * = LFU) ---");
            for (int i = 0; i < ks.length; i++) {
                System.out.println("k = " + ks[i]);
                System.out.printf(Locale.US, "  LRU  [%s] %6.2f%%%n", bar(lruRates[i], '#'), lruRates[i]);
                System.out.printf(Locale.US, "  FIFO [%s] %6.2f%%%n", bar(fifoRates[i], '='), fifoRates[i]);
                System.out.printf(Locale.US, "  LFU  [%s] %6.2f%%%n", bar(lfuRates[i], '*'), lfuRates[i]);
            }

            exportCsv(csvPath, ks, trace.length, lruHits, lruRates, fifoHits, fifoRates, lfuHits, lfuRates);
            exportSimpleChartHtml(htmlPath, tracePath, trace.length, unique, ks, lruRates, fifoRates, lfuRates);
            System.out.println("\nDa xuat CSV  : " + csvPath);
            System.out.println("Da xuat HTML : " + htmlPath);
        } catch (IOException ex) {
            System.out.println("Loi doc/ghi file: " + ex.getMessage());
        }
    }

    private static String fmt(double x) {
        return String.format(Locale.US, "%.2f", x);
    }

    private static String bar(double percent, char ch) {
        int width = 30;
        int filled = (int) Math.round(percent * width / 100.0);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < width; i++) {
            sb.append(i < filled ? ch : '.');
        }
        return sb.toString();
    }

    private static void ensureParent(File file) {
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
    }

    private static void exportCsv(
            String path, int[] ks, int total,
            int[] lruHits, double[] lruRates,
            int[] fifoHits, double[] fifoRates,
            int[] lfuHits, double[] lfuRates) throws IOException {
        File file = new File(path);
        ensureParent(file);
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            bw.write("k,TongLuot,LRU_Hit,LRU_HitRate,FIFO_Hit,FIFO_HitRate,LFU_Hit,LFU_HitRate");
            bw.newLine();
            for (int i = 0; i < ks.length; i++) {
                bw.write(ks[i] + "," + total + ","
                        + lruHits[i] + "," + fmt(lruRates[i]) + ","
                        + fifoHits[i] + "," + fmt(fifoRates[i]) + ","
                        + lfuHits[i] + "," + fmt(lfuRates[i]));
                bw.newLine();
            }
        }
    }

    // Xuat trang HTML don gian co bieu do duong SVG + bang ket qua
    private static void exportSimpleChartHtml(
            String path, String tracePath, int total, int unique,
            int[] ks, double[] lruRates, double[] fifoRates, double[] lfuRates) throws IOException {
        File file = new File(path);
        ensureParent(file);

        double padL = 60, padR = 30, padT = 30, padB = 50;
        double w = 760, h = 380;
        double pw = w - padL - padR;
        double ph = h - padT - padB;

        StringBuilder lruPts = new StringBuilder();
        StringBuilder fifoPts = new StringBuilder();
        StringBuilder lfuPts = new StringBuilder();
        StringBuilder dots = new StringBuilder();
        StringBuilder xLabels = new StringBuilder();

        for (int i = 0; i < ks.length; i++) {
            double x = ks.length == 1 ? padL + pw / 2.0 : padL + (pw * i) / (ks.length - 1);
            double yLru = padT + ph - (lruRates[i] / 100.0) * ph;
            double yFifo = padT + ph - (fifoRates[i] / 100.0) * ph;
            double yLfu = padT + ph - (lfuRates[i] / 100.0) * ph;

            if (i > 0) {
                lruPts.append(' ');
                fifoPts.append(' ');
                lfuPts.append(' ');
            }
            lruPts.append(fmt(x)).append(',').append(fmt(yLru));
            fifoPts.append(fmt(x)).append(',').append(fmt(yFifo));
            lfuPts.append(fmt(x)).append(',').append(fmt(yLfu));

            xLabels.append(String.format(Locale.US,
                    "<text x=\"%.1f\" y=\"%.1f\" text-anchor=\"middle\" font-size=\"12\">%d</text>\n",
                    x, padT + ph + 20, ks[i]));
            dots.append(String.format(Locale.US,
                    "<circle cx=\"%.1f\" cy=\"%.1f\" r=\"4\" fill=\"#2563eb\"><title>LRU k=%d: %.2f%%</title></circle>\n",
                    x, yLru, ks[i], lruRates[i]));
            dots.append(String.format(Locale.US,
                    "<circle cx=\"%.1f\" cy=\"%.1f\" r=\"4\" fill=\"#dc2626\"><title>FIFO k=%d: %.2f%%</title></circle>\n",
                    x, yFifo, ks[i], fifoRates[i]));
            dots.append(String.format(Locale.US,
                    "<circle cx=\"%.1f\" cy=\"%.1f\" r=\"4\" fill=\"#16a34a\"><title>LFU k=%d: %.2f%%</title></circle>\n",
                    x, yLfu, ks[i], lfuRates[i]));
        }

        StringBuilder grid = new StringBuilder();
        for (int pct = 0; pct <= 100; pct += 20) {
            double y = padT + ph - (pct / 100.0) * ph;
            grid.append(String.format(Locale.US,
                    "<line x1=\"%.1f\" y1=\"%.1f\" x2=\"%.1f\" y2=\"%.1f\" stroke=\"#ddd\" />\n",
                    padL, y, padL + pw, y));
            grid.append(String.format(Locale.US,
                    "<text x=\"%.1f\" y=\"%.1f\" text-anchor=\"end\" font-size=\"12\">%d%%</text>\n",
                    padL - 8, y + 4, pct));
        }

        StringBuilder rows = new StringBuilder();
        for (int i = 0; i < ks.length; i++) {
            rows.append("<tr><td>").append(ks[i])
                .append("</td><td>").append(fmt(lruRates[i])).append("%</td><td>")
                .append(fmt(fifoRates[i])).append("%</td><td>")
                .append(fmt(lfuRates[i])).append("%</td><td>")
                .append(String.format(Locale.US, "%+.2f%%", lruRates[i] - fifoRates[i]))
                .append("</td></tr>\n");
        }

        String html = "<!DOCTYPE html>\n<html lang=\"vi\">\n<head>\n<meta charset=\"UTF-8\">\n"
                + "<title>Biểu đồ tỉ lệ trúng theo k</title>\n"
                + "<style>\n"
                + "body { font-family: Arial, sans-serif; max-width: 820px; margin: 24px auto; padding: 0 12px; }\n"
                + "table { border-collapse: collapse; width: 100%; margin-top: 16px; }\n"
                + "th, td { border: 1px solid #ccc; padding: 6px 10px; text-align: center; }\n"
                + "th { background: #f2f2f2; }\n"
                + ".legend span { margin-right: 18px; font-weight: bold; }\n"
                + "</style>\n</head>\n<body>\n"
                + "<h2>Biểu đồ tỉ lệ trúng bộ đệm theo dung lượng k</h2>\n"
                + "<p>File: <b>" + tracePath + "</b> | Tổng lượt: <b>" + total + "</b> | URL duy nhất: <b>" + unique + "</b></p>\n"
                + "<p class=\"legend\">"
                + "<span style=\"color:#2563eb\">&#9632; LRU</span>"
                + "<span style=\"color:#dc2626\">&#9632; FIFO</span>"
                + "<span style=\"color:#16a34a\">&#9632; LFU</span></p>\n"
                + "<svg width=\"760\" height=\"380\" viewBox=\"0 0 760 380\" style=\"border:1px solid #ccc; background:#fff\">\n"
                + grid
                + "<line x1=\"60\" y1=\"30\" x2=\"60\" y2=\"330\" stroke=\"#333\" />\n"
                + "<line x1=\"60\" y1=\"330\" x2=\"730\" y2=\"330\" stroke=\"#333\" />\n"
                + xLabels
                + "<text x=\"395\" y=\"368\" text-anchor=\"middle\" font-size=\"13\">Dung lượng k (số trang)</text>\n"
                + "<polyline fill=\"none\" stroke=\"#dc2626\" stroke-width=\"2.5\" stroke-dasharray=\"6 4\" points=\"" + fifoPts + "\" />\n"
                + "<polyline fill=\"none\" stroke=\"#16a34a\" stroke-width=\"2.5\" stroke-dasharray=\"2 4\" points=\"" + lfuPts + "\" />\n"
                + "<polyline fill=\"none\" stroke=\"#2563eb\" stroke-width=\"2.5\" points=\"" + lruPts + "\" />\n"
                + dots
                + "</svg>\n"
                + "<table>\n<tr><th>k</th><th>LRU Hit%</th><th>FIFO Hit%</th><th>LFU Hit%</th><th>LRU - FIFO</th></tr>\n"
                + rows
                + "</table>\n</body>\n</html>\n";

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            bw.write(html);
        }
    }
}
