package model;

public class CacheNode {
    public String url;
    public int freq;
    public CacheNode prev;
    public CacheNode next;

    public CacheNode() {
        this.url = null;
        this.freq = 0;
    }

    public CacheNode(String url) {
        this.url = url;
        this.freq = 1;
    }
}
