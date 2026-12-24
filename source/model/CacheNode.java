package model;

// Nut dung trong danh sach lien ket kep (dung chung cho LRU, FIFO va LFU)
public class CacheNode {
    public String url;
    public int freq;    // so lan truy cap (dung cho LFU)
    public CacheNode prev;
    public CacheNode next;

    // Tao nut canh (sentinel) khong chua du lieu
    public CacheNode() {
        this.url = null;
        this.freq = 0;
    }

    public CacheNode(String url) {
        this.url = url;
        this.freq = 1;
    }
}
