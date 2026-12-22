package DSA_NHOM2.model;

public class CacheNode {
    public String key;
    public WebPage value;
    public CacheNode prev;
    public CacheNode next;

    public CacheNode() {
        this.key = null;
        this.value = null;
        this.prev = null;
        this.next = null;
    }

    public CacheNode(String key, WebPage value) {
        this.key = key;
        this.value = value;
        this.prev = null;
        this.next = null;
    }

    @Override
    public String toString() {
        if (key == null) {
            return "[DUMMY]";
        } else {
            return "[" + key + "]";
        }
    }
}
