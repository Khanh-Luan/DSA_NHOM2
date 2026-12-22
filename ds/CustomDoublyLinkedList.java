package DSA_NHOM2.ds;

import DSA_NHOM2.model.CacheNode;

public class CustomDoublyLinkedList {
    private final CacheNode head; 
    private final CacheNode tail;
    private int size;

    public CustomDoublyLinkedList() {
        head = new CacheNode(null, null);
        tail = new CacheNode(null, null);
        head.next = tail;
        tail.prev = head;
        size = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void addFirst(CacheNode node) {
        if (node == null || node == head || node == tail ||
            node.prev != null || node.next != null)
            throw new IllegalArgumentException("Node khong hop le");

        CacheNode first = head.next;
        node.prev = head;
        node.next = first;
        first.prev = node;
        head.next = node;
        size++;
    }

    public void removeNode(CacheNode node) {
        if (node == null || node == head || node == tail ||
            node.prev == null || node.next == null)
            throw new IllegalArgumentException("Node khong hop le");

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

    public CacheNode removeLast() {
        if (isEmpty()) return null;
        CacheNode last = tail.prev;
        removeNode(last);
        return last;
    }

    public void clear() {
        while (!isEmpty()) removeLast();
    }

    public void printList() {
        System.out.print("[HEAD]");
        CacheNode current = head.next;
        while (current != tail) {
            System.out.print(" <-> " + current.key);
            current = current.next;
        }
        System.out.println(" <-> [TAIL]");
    }
}