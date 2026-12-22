package DSA_NHOM2.model;

public class WebPage {
    private String url;
    private String title;
    private String content;
    private long sizeBytes;
    private long createdAt; 
    private long ttlMs;  
    
    public String getUrl() {
        return url;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public void setSizeBytes(long sizeBytes) {
        this.sizeBytes = sizeBytes;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getTtlMs() {
        return ttlMs;
    }

    public WebPage(String url, String title, String content, long sizeBytes, long ttlMs) {
        this.url = url;
        this.title = title;
        this.content = content;
        this.sizeBytes = sizeBytes;
        this.createdAt = System.currentTimeMillis();
        this.ttlMs = ttlMs;
    }

    public WebPage(String url, String title, String content, long sizeBytes) {
        this.url = url;
        this.title = title;
        this.content = content;
        this.sizeBytes = sizeBytes;
        this.createdAt = System.currentTimeMillis();
        this.ttlMs = -1;
    }

    public boolean isExpired(long currentTimeMs) {
        if (this.ttlMs <= 0) {
            return false;
        }
        return (currentTimeMs - this.createdAt) > this.ttlMs;
    }
 
    public void refreshTimestamp() {
        this.createdAt = System.currentTimeMillis();
    }

    @Override
    public String toString() {
        return "WebPage{url='" + url + "', title='" + title + "', size=" + sizeBytes + "B}";
    }
}
