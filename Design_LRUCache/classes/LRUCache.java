package Design_LRUCache.classes;

import java.util.HashMap;
import java.util.Map;

public class LRUCache {

    private final int capacity;
    private final Map<Integer, Node> map;
    private int size;

    private LRUList doublyList;

    public LRUCache(int capacity) {
        if (capacity <= 0 || capacity > 100) {
            throw new IllegalArgumentException("Capacity should be 1 to 100");
        }

        this.capacity = capacity;
        this.size = 0;
        this.map = new HashMap<>();
        doublyList = new LRUList();
    }

    public int get(int key) {
        if (!map.containsKey(key)) {
            return -1;
        }

        Node node = this.map.get(key);
        this.doublyList.updateLRU(node);
        return node.getValue();
    }

    public void put(int key, int value) {
        if (map.containsKey(key)) {
            Node node = this.map.get(key);
            node.setValue(value);
            this.doublyList.updateLRU(node);
            return;
        }

        Node newNode = new Node(key, value);
        this.map.put(key, newNode);
        this.doublyList.addAtLast(newNode);
        this.size++;

        if (this.size > this.capacity) {
            Node evictNode = this.doublyList.evict();
            if (evictNode != null) {
                IO.println("Least recent used node after put operation........{}" + evictNode.getKey() + " " + evictNode.getValue());
                this.size--;
                this.map.remove(evictNode.getKey());
            }
        }
    }

    public void printLRUCache(){
        for(Map.Entry<Integer, Node>entry : this.map.entrySet()){
            IO.println("Key: "+entry.getKey()+" Value: "+entry.getValue().getValue());
        }
    }
}
