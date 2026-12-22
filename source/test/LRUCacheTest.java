package source.test;

import source.ds.CustomDoublyLinkedList;
import source.ds.CustomHashTable;
import source.model.CacheNode;

public class LRUCacheTest {
    public static void main(String[] args) {
        CustomHashTable<CacheNode> table = new CustomHashTable<>(16);
        CustomDoublyLinkedList list = new CustomDoublyLinkedList();

        // 3 key này đụng độ cùng bucket
        String[] keys = {"a", "q", "1"};
        for (String k : keys) {
            CacheNode node = new CacheNode(k, null);
            table.put(k, node);
            list.addFirst(node);
        }
        System.out.println(list); // 1, q, a

        list.moveToHead(table.get("a"));
        System.out.println(list); // a, 1, q

        CacheNode lru = list.removeLast();
        table.remove(lru.key);
        System.out.println(list); // a, 1

        System.out.println(table.containsKey("q")); // false
        System.out.println(table.size() + " " + list.size()); // 2 2
    }
}