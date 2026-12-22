package source.model;

public class WebPage {
    private final String url;
    private final String title;
    private final String content;
    private final long sizeBytes;
    private final long createdAtMs;
    private final long ttlMs;

    public WebPage(String url, String title, String content, long sizeBytes, long createdAtMs, long ttlMs) {
        if (url == null || url.length() == 0) {
            throw new IllegalArgumentException("URL khong duoc rong.");
        }
        if (sizeBytes < 0) {
            throw new IllegalArgumentException("Dung luong trang khong duoc am.");
        }
        this.url = url;
        this.title = title != null ? title : "";
        this.content = content != null ? content : "";
        this.sizeBytes = sizeBytes;
        this.createdAtMs = createdAtMs;
        this.ttlMs = ttlMs;
    }

    public WebPage(String url, String title, String content, long sizeBytes) {
        this(url, title, content, sizeBytes, System.currentTimeMillis(), 0L);
    }

    public WebPage(String url, String title, String content, long sizeBytes, long ttlMs) {
        this(url, title, content, sizeBytes, System.currentTimeMillis(), ttlMs);
    }

    public boolean isExpired(long nowMs) {
        return ttlMs > 0 && (nowMs - createdAtMs) > ttlMs;
    }

    public boolean isExpired() {
        return isExpired(System.currentTimeMillis());
    }

    public long getRemainingTtlMs(long nowMs) {
        if (ttlMs <= 0) {
            return -1L;
        }
        long remaining = ttlMs - (nowMs - createdAtMs);
        return remaining > 0 ? remaining : 0L;
    }

    public String getUrl() {
        return url;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public long getCreatedAtMs() {
        return createdAtMs;
    }

    public long getTtlMs() {
        return ttlMs;
    }

    public static String formatBytes(long bytes) {
        if (bytes < 1024L) {
            return bytes + " B";
        }
        if (bytes < 1024L * 1024L) {
            return String.format("%.1f KB", bytes / 1024.0);
        }
        return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
    }

    public String toSummaryString(long nowMs) {
        String ttlPart = "";
        if (ttlMs > 0) {
            long rem = getRemainingTtlMs(nowMs);
            ttlPart = rem == 0 ? " | TTL: HET HAN" : String.format(" | TTL con %.1fs", rem / 1000.0);
        }
        return url + " (" + formatBytes(sizeBytes) + ttlPart + ")";
    }

    @Override
    public String toString() {
        return url + " (" + formatBytes(sizeBytes) + ")";
    }
}
