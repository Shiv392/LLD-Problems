package Design_LRUCache.classes;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class LRUCache {

    private final int capacity;
    private final Map<Integer, Node> map;
    private int size;
    private final ReentrantReadWriteLock lock;
    private final Lock readLock;
    private final Lock writeLock;

    private LRUList doublyList;

    public LRUCache(int capacity) {
        if (capacity <= 0 || capacity > 100) {
            throw new IllegalArgumentException("Capacity should be 1 to 100");
        }

        this.capacity = capacity;
        this.size = 0;
        this.map = new HashMap<>();
        doublyList = new LRUList();

        lock = new ReentrantReadWriteLock();

        this.readLock = lock.readLock();
        this.writeLock = lock.writeLock();
    }

    public int get(int key) {
        this.writeLock.lock();

        try {
            Node node = this.map.get(key);
            if (node == null) {
                return -1;
            }

            this.doublyList.updateLRU(node);
            return node.getValue();
        } finally {
            this.writeLock.unlock();
        }
    }

    public void put(int key, int value) {
        this.writeLock.lock();

        try {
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
        } finally {
           this.writeLock.unlock();
        }
    }

    public void printLRUCache() {
        this.readLock.lock();

        try {
            for (Map.Entry<Integer, Node> entry : this.map.entrySet()) {
                IO.println("Key: " + entry.getKey() + " Value: " + entry.getValue().getValue());
            }
        } finally {
            this.readLock.unlock();
        }
    }
}
