package source.model;

public class CacheNode {
    public final String key;   // url
    public WebPage value;
    public CacheNode prev;
    public CacheNode next;

    public CacheNode(String key, WebPage value) {
        this.key = key;
        this.value = value;
    }
}