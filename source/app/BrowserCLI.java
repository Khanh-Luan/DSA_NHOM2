package source.app;

import source.core.BrowserLRUCache;
import source.model.CacheStats;
import source.model.WebPage;
import java.util.Scanner;

public class BrowserCLI {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        BrowserLRUCache cache = new BrowserLRUCache(3, 1024 * 1024); // 3 trang, 1 MB

        while (true) {
            System.out.println("\n1.Visit  2.Invalidate  3.Clear  4.Thong ke  0.Thoat");
            System.out.print("Chon: ");
            if (!sc.hasNextLine()) return;
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1": {
                    String url = readUrl(sc);
                    if (url.isEmpty()) break;
                    long hitsBefore = cache.getStats().hits;
                    WebPage page = cache.visit(url);
                    System.out.println(cache.getStats().hits > hitsBefore ? "HIT" : "MISS");
                    System.out.println(page.content);
                    System.out.println(cache);
                    break;
                }
                case "2": {
                    cache.invalidate(readUrl(sc));
                    System.out.println(cache);
                    break;
                }
                case "3":
                    cache.clear();
                    System.out.println(cache);
                    break;
                case "4": {
                    CacheStats s = cache.getStats();
                    System.out.println("Tong: " + s.totalRequests + " | Hit: " + s.hits
                            + " | Miss: " + s.misses + " | Evict: " + s.evictions);
                    System.out.printf("Hit rate: %.2f%%%n", s.hitRate());
                    cache.printEvictionLog();
                    break;
                }
                case "0":
                    return;
                default:
                    System.out.println("Lua chon khong hop le");
            }
        }
    }

    private static String readUrl(Scanner sc) {
        System.out.print("URL: ");
        return sc.hasNextLine() ? sc.nextLine().trim() : "";
    }
}