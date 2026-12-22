package source.ds;

import source.model.CacheNode;

public class CustomDoublyLinkedList {
    private final CacheNode head;
    private final CacheNode tail;
    private int size;

    public CustomDoublyLinkedList() {
        this.head = new CacheNode();
        this.tail = new CacheNode();
        this.head.next = this.tail;
        this.tail.prev = this.head;
        this.size = 0;
    }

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

    public void removeNode(CacheNode node) {
        if (node == null || node == head || node == tail || node.prev == null || node.next == null) {
            return;
        }
        node.prev.next = node.next;
        node.next.prev = node.prev;
        node.prev = null;
        node.next = null;
        size--;
    }

    public void moveToHead(CacheNode node) {
        if (node == null || node == head.next) {
            return;
        }
        removeNode(node);
        addFirst(node);
    }

    public CacheNode removeLast() {
        if (size == 0) {
            return null;
        }
        CacheNode lruNode = tail.prev;
        removeNode(lruNode);
        return lruNode;
    }

    public CacheNode peekFirst() {
        return size == 0 ? null : head.next;
    }

    public CacheNode peekLast() {
        return size == 0 ? null : tail.prev;
    }

    public void clear() {
        CacheNode curr = head.next;
        while (curr != tail) {
            CacheNode nextNode = curr.next;
            curr.prev = null;
            curr.next = null;
            curr = nextNode;
        }
        head.next = tail;
        tail.prev = head;
        size = 0;
    }

    public int getSize() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public CacheNode[] toOrderedArray() {
        CacheNode[] result = new CacheNode[size];
        CacheNode curr = head.next;
        int idx = 0;
        while (curr != tail && idx < size) {
            result[idx++] = curr;
            curr = curr.next;
        }
        return result;
    }

    public CacheNode[] toReverseArray() {
        CacheNode[] result = new CacheNode[size];
        CacheNode curr = tail.prev;
        int idx = 0;
        while (curr != head && idx < size) {
            result[idx++] = curr;
            curr = curr.prev;
        }
        return result;
    }
}
