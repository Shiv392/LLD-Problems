package DesignHashMap.Classes;

import DesignHashMap.Utils.Utils;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class CustomHashMap {

    private Node[] buckets;
    private int capacity;
    private int size; //to keep track of number of record not bucket count; 
    private final Utils utils;
    private final float LOAD_FACTOR = 0.75f;

    //locks 
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private final Lock readLock = lock.readLock();
    private final Lock writeLock = lock.writeLock();

    public CustomHashMap() {
        this.size = 0;
        this.capacity = 16;
        buckets = new Node[this.capacity];
        this.utils = new Utils();
    }

    public void put(String key, String value) {
        if (key == null || value == null) {
            IO.println("invalid inputs.............");
            return;
        }

        this.writeLock.lock(); //aquire lock for the update operation 
        try {

            int bucketIndex = this.utils.calculateIndex(key, capacity);

            //1. if bucket is empty
            if (buckets[bucketIndex] == null) {
                buckets[bucketIndex] = new Node(key, value);
                this.size++;
                IO.println("Key: " + key + "of value: " + value + " has been added into the map");
                if (this.size > this.capacity * this.LOAD_FACTOR) {
                    this.resize();
                }
                return;
            }

            //2. bucket already contains node & key
            Node current = this.buckets[bucketIndex];
            while (current != null) {
                //existing key: update value
                if (current.getKey().equals(key)) {
                    current.setValue(value);
                    IO.println("Key :" + key + " has been updated to value: " + value);
                    return;
                }

                //move to the next node
                current = current.getNext();
            }

            Node newNode = new Node(key, value);
            //3. if bucket doesn't have this key then insert at head
            newNode.setNext(this.buckets[bucketIndex]);
            this.buckets[bucketIndex] = newNode;

            IO.println("Key :" + key + " has been add at head with value: " + value);
            this.size++;

            if (this.size > this.capacity * this.LOAD_FACTOR) {
                this.resize();
            }
        } 
         finally {
            this.writeLock.unlock();
        }
    }

    public String get(String key) {
        if (key == null) {
            return null;
        }

        //lock for read operation
        this.readLock.lock();
        try {

            int bucketIndex = this.utils.calculateIndex(key, capacity);
            Node current = this.buckets[bucketIndex];

            while (current != null) {
                if (current.getKey().equals(key)) {
                    IO.println("GET OPERATION: key: " + key + " value" + current.getValue());
                    return current.getValue();
                }
                current = current.getNext();
            }

            IO.println("key not present into the map..................");
            return null;

        } finally {
            this.readLock.unlock();
        }
    }

    public boolean containsKey(String key) {
        if (key == null) {
            return false;
        }

        this.readLock.lock();

        try {
            int bucketIndex = this.utils.calculateIndex(key, capacity);
            Node current = this.buckets[bucketIndex];

            while (current != null) {
                if (current.getKey().equals(key)) {
                    return true;
                }
                current = current.getNext();
            }

            return false;
        } finally {
            this.readLock.unlock();
        }
    }

    public int getSize() {
        this.readLock.lock();

        try {
            return this.size;
        } finally {
            this.readLock.unlock();
        }
    }

    private void resize() {
        //1. keep reference of old buckets
        Node[] oldBuckets = this.buckets;

        //2. double capacity;
        this.capacity = this.capacity * 2;

        //3. create new bucket array
        this.buckets = new Node[this.capacity];

        //4. traversing the old buckets
        for (Node head : oldBuckets) {
            Node current = head;

            while (current != null) {

                //keep track of next node
                Node nextNode = current.getNext();

                //calculate new bucket index
                int newIndex = this.utils.calculateIndex(current.getKey(), capacity);

                //insert existing node at the bucket head
                current.setNext(this.buckets[newIndex]);
                this.buckets[newIndex] = current;

                //move to next
                current = nextNode;

            }
        }

        IO.println("Hashmap resized. new capacity: " + this.capacity);
    }
}
