package DesignHashMap.STRIPE_LOCKING;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import DesignHashMap.Classes.Node;
import DesignHashMap.Utils.Utils;


public class HighThroughputConcurrentMap {
    private static final int INITIAL_CAPACITY = 16;
    private static final int STRIPE_COUNT = 64;
    private static final float LOAD_FACTOR = 0.75f;

    private Node[]buckets;
    private int capacity;

    private final AtomicInteger size;

    //global lock, protecet bucket array and resizing 
    private final ReentrantReadWriteLock resizeLock = new ReentrantReadWriteLock();
    private final Lock globalReadLock = resizeLock.readLock();
    private final Lock globalWriteLock = resizeLock.writeLock();

    //indepandant locks for group of bucket
    private final ReentrantReadWriteLock[] stripeLocks;

    private final Utils utils;

    public HighThroughputConcurrentMap(){
        this.capacity = this.INITIAL_CAPACITY;
        buckets = new Node[this.INITIAL_CAPACITY];
        this.size = new AtomicInteger(0);
        this.stripeLocks = new ReentrantReadWriteLock[this.STRIPE_COUNT];

        utils = new Utils();

        for(int i=0;i<this.STRIPE_COUNT;i++){
            stripeLocks[i] = new ReentrantReadWriteLock();
        }
    }

    public void put(String key, String value){
        if(key == null || key.isBlank() == true || key.isEmpty() || value == null || value.isEmpty() || value.isBlank()){
            throw new IllegalArgumentException("Key and value can't be null");
        }

        globalReadLock.lock();
        
        boolean inserted = false;
        try {
            int index = this.utils.calculateIndex(key, this.capacity);
            Lock stripeWriteLock = this.getStripeWriteLock(index);
            stripeWriteLock.lock();

            try {
                Node current = this.buckets[index];

                //check key already present
                while(current!=null){
                    if(current.getKey().equals(key)){
                        current.setValue(value);
                        return;
                    }
                    current = current.getNext();
                }

                //insert new Node at the bucket head
                Node newNode = new Node(key, value);
                newNode.setNext(buckets[index]);
                buckets[index] = newNode;

                size.incrementAndGet();
                inserted = true;

            } 
            finally {
                stripeWriteLock.unlock();
            }
        } 
        finally {

            globalReadLock.unlock();
        }

        //resize only if inserted and releasing operation locks
        if(inserted){
            resizeIfNeeded();
        }
    }

    public String get(String key){
        if(key == null || key.isBlank() || key.isEmpty()){
            throw new IllegalArgumentException("Key can't be null");
        }

        globalReadLock.lock();

        try {
            int index = this.utils.calculateIndex(key, this.capacity);
            Lock stripedReadLock = this.getStripeReadLock(index);
            
            stripedReadLock.lock();

            try {
                Node current = this.buckets[index];

                while(current!=null){
                    if(current.getKey().equals(key)) return current.getValue();
                    current = current.getNext();
                }

                return null;
            } 
            finally {
                stripedReadLock.unlock();
            }
        } 
        finally {
            globalReadLock.unlock();
        }
    }

    public boolean containsKey(String key){
        if(key == null || key.isEmpty() || key.isBlank()){
            throw new IllegalArgumentException("key can't be null");
        }

        globalReadLock.lock();

        try {
            int index = this.utils.calculateIndex(key, this.capacity);

            Lock stripeReadLock = this.getStripeReadLock(index);
            stripeReadLock.lock();

            try {
                Node current = this.buckets[index];
                
                while(current!=null){
                    if(current.getKey().equals(key)) return true;
                    current = current.getNext();
                }

                return false;
            } 
            finally {
                stripeReadLock.unlock();
            }
        } 
        finally {
            globalReadLock.unlock();
        }
    }

    public int Size(){
        return this.size.get();
    }

    private Lock getStripeWriteLock(int bucketIndex){
        int stripeIndex = bucketIndex % STRIPE_COUNT;
        return stripeLocks[stripeIndex].writeLock();
    }

    private Lock getStripeReadLock(int bucketIndex){
        int stripeIndex = bucketIndex % STRIPE_COUNT;
        return this.stripeLocks[stripeIndex].readLock();
    }

    private void resizeIfNeeded(){
        if(size.get()<= capacity*LOAD_FACTOR){
            return;
        }

        globalWriteLock.lock();
        try {
            if(size.get()<= capacity*LOAD_FACTOR){
                return;
            }

            resize();

        } 
        finally {
            globalWriteLock.unlock();
        }
    }

    private void resize(){
        Node[]oldBuckets = buckets;

        int newCapacity = capacity*2;
        Node[]newBuckets = new Node[newCapacity];

        for(Node head: oldBuckets){
            Node current = head;
            while(current!=null){
                Node nextNode = current.getNext();

                int newIndex = this.utils.calculateIndex(current.getKey(), newCapacity);

                current.setNext(newBuckets[newIndex]);
                newBuckets[newIndex] = current;

                current = nextNode;
            }
        }

        buckets = newBuckets;
        capacity = newCapacity;
    }
}
