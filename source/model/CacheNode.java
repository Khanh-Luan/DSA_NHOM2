package source.model;

public class CacheNode {
    public final String url;
    public WebPage page;
    public CacheNode prev;
    public CacheNode next;

    public CacheNode() {
        this.url = null;
        this.page = null;
        this.prev = null;
        this.next = null;
    }

    public CacheNode(String url, WebPage page) {
        this.url = url;
        this.page = page;
        this.prev = null;
        this.next = null;
    }
}
