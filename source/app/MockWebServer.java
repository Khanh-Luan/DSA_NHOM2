package source.app;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import source.model.WebPage;

public class MockWebServer {
    private static class PageBlueprint {
        final String url;
        final String title;
        final long sizeBytes;
        final long ttlMs;
        final String content;

        PageBlueprint(String url, String title, long sizeBytes, long ttlMs, String content) {
            this.url = url;
            this.title = title;
            this.sizeBytes = sizeBytes;
            this.ttlMs = ttlMs;
            this.content = content;
        }
    }

    private PageBlueprint[] catalog;
    private int catalogCount;

    public MockWebServer(String sampleFilePath) {
        this.catalog = new PageBlueprint[16];
        this.catalogCount = 0;
        loadCatalog(sampleFilePath);
    }

    private void loadCatalog(String sampleFilePath) {
        if (sampleFilePath == null) {
            return;
        }
        File file = new File(sampleFilePath);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.length() == 0) {
                    continue;
                }
                String[] parts = splitByPipe(line);
                if (parts.length < 5) {
                    continue;
                }
                String url = parts[0].trim();
                String title = parts[1].trim();
                long sizeKb = Long.parseLong(parts[2].trim());
                long ttlSec = Long.parseLong(parts[3].trim());
                String content = parts[4].trim();
                addBlueprint(new PageBlueprint(url, title, sizeKb * 1024L, ttlSec * 1000L, content));
            }
        } catch (IOException | NumberFormatException ignored) {
        }
    }

    private void addBlueprint(PageBlueprint bp) {
        if (catalogCount == catalog.length) {
            PageBlueprint[] bigger = new PageBlueprint[catalog.length * 2];
            for (int i = 0; i < catalogCount; i++) {
                bigger[i] = catalog[i];
            }
            catalog = bigger;
        }
        catalog[catalogCount++] = bp;
    }

    private String[] splitByPipe(String line) {
        int count = 1;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == '|') {
                count++;
            }
        }
        String[] result = new String[count];
        int partIdx = 0;
        int start = 0;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == '|') {
                result[partIdx++] = line.substring(start, i);
                start = i + 1;
            }
        }
        result[partIdx] = line.substring(start);
        return result;
    }

    public WebPage fetchPage(String rawUrl) {
        String url = normalizeUrl(rawUrl);
        for (int i = 0; i < catalogCount; i++) {
            if (catalog[i].url.equals(url)) {
                PageBlueprint bp = catalog[i];
                return new WebPage(bp.url, bp.title, bp.content, bp.sizeBytes, System.currentTimeMillis(), bp.ttlMs);
            }
        }

        int hash = 0;
        for (int i = 0; i < url.length(); i++) {
            hash = hash * 31 + url.charAt(i);
        }
        long sizeKb = 40L + ((hash & 0x7FFFFFFF) % 141);
        return new WebPage(
                url,
                "Trang " + url,
                "Noi dung tu may chu goc: " + url,
                sizeKb * 1024L,
                System.currentTimeMillis(),
                0L
        );
    }

    public static String normalizeUrl(String rawUrl) {
        if (rawUrl == null) {
            return "";
        }
        String s = rawUrl.trim();
        if (s.startsWith("https:")) {
            s = s.substring(6);
            while (s.startsWith("/")) {
                s = s.substring(1);
            }
        } else if (s.startsWith("http:")) {
            s = s.substring(5);
            while (s.startsWith("/")) {
                s = s.substring(1);
            }
        }
        while (s.endsWith("/") && s.length() > 1) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    public String getCompactHints() {
        if (catalogCount == 0) {
            return "google.com, github.com, youtube.com, weather.vn";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < catalogCount; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(catalog[i].url);
        }
        return sb.toString();
    }
}
