package ds;

import model.CacheNode;

// Danh sach lien ket kep co 2 nut canh head va tail (theo Buoi 9 - Slide 44 & 51)
public class DoublyLinkedList {
    private final CacheNode head;
    private final CacheNode tail;
    private int size;

    public DoublyLinkedList() {
        head = new CacheNode();
        tail = new CacheNode();
        head.next = tail;
        tail.prev = head;
        size = 0;
    }

    // Chen nut moi vao ngay sau head - O(1)
    public void addFirst(CacheNode node) {
        if (node == null) {
            return;
        }
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
        size++;
    }

    // Go mot nut bat ky ra khoi danh sach - O(1)
    public void remove(CacheNode node) {
        if (node == null || node == head || node == tail || node.prev == null || node.next == null) {
            return;
        }
        node.prev.next = node.next;
        node.next.prev = node.prev;
        node.prev = null;
        node.next = null;
        size--;
    }

    // Dua nut len ngay sau head (moi dung nhat) - O(1)
    public void moveToHead(CacheNode node) {
        if (node == null || node == head.next) {
            return;
        }
        remove(node);
        addFirst(node);
    }

    // Xoa va tra ve nut cuoi cung (ngay truoc tail) - O(1)
    public CacheNode removeLast() {
        if (size == 0) {
            return null;
        }
        CacheNode last = tail.prev;
        remove(last);
        return last;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        CacheNode p = head.next;
        while (p != tail) {
            CacheNode next = p.next;
            p.prev = null;
            p.next = null;
            p = next;
        }
        head.next = tail;
        tail.prev = head;
        size = 0;
    }

    public CacheNode[] toArray() {
        CacheNode[] arr = new CacheNode[size];
        CacheNode p = head.next;
        int i = 0;
        while (p != tail) {
            arr[i++] = p;
            p = p.next;
        }
        return arr;
    }

    @Override
    public String toString() {
        if (size == 0) {
            return "(rong)";
        }
        StringBuilder sb = new StringBuilder();
        CacheNode p = head.next;
        while (p != tail) {
            if (p != head.next) {
                sb.append(" -> ");
            }
            sb.append(p.url);
            p = p.next;
        }
        return sb.toString();
    }
}
