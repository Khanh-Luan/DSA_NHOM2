package source.model;

public class WebPage {
    public final String url;
    public final String title;
    public final String content;
    public final long sizeBytes;
    public final long createdAt;
    public final long ttlMs; // <= 0: không hết hạn

    public WebPage(String url, String title, String content, long sizeBytes, long ttlMs) {
        this.url = url;
        this.title = title;
        this.content = content;
        this.sizeBytes = sizeBytes;
        this.createdAt = System.currentTimeMillis();
        this.ttlMs = ttlMs;
    }

    public boolean isExpired() {
        return ttlMs > 0 && System.currentTimeMillis() - createdAt >= ttlMs;
    }
}