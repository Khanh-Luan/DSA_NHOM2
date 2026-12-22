package source.ds;

import source.model.CacheNode;

public class CustomDoublyLinkedList {
    private final CacheNode head = new CacheNode(null, null); // dummy
    private final CacheNode tail = new CacheNode(null, null); // dummy
    private int size;

    public CustomDoublyLinkedList() {
        head.next = tail;
        tail.prev = head;
    }

    // Thêm vào đầu (MRU)
    public void addFirst(CacheNode node) {
        node.prev = head;
        node.next = head.next;
        head.next.prev = node;
        head.next = node;
        size++;
    }

    public void removeNode(CacheNode node) {
        if (node == null || node.prev == null || node.next == null) {
            return; // node không nằm trong list
        }
        node.prev.next = node.next;
        node.next.prev = node.prev;
        node.prev = null;
        node.next = null;
        size--;
    }

    public void moveToHead(CacheNode node) {
        removeNode(node);
        addFirst(node);
    }

    // Xóa và trả về node ít dùng nhất (LRU)
    public CacheNode removeLast() {
        if (size == 0) {
            return null;
        }
        CacheNode last = tail.prev;
        removeNode(last);
        return last;
    }

    public void clear() {
        while (size > 0) {
            removeLast();
        }
    }

    public int size() {
        return size;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[HEAD]");
        for (CacheNode cur = head.next; cur != tail; cur = cur.next) {
            sb.append(" <-> ").append(cur.key);
        }
        return sb.append(" <-> [TAIL]").toString();
    }
}