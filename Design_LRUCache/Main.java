
package Design_LRUCache;

import Design_LRUCache.classes.LRUCache;

public class Main {
    void main() {

        // Initial capacity = 5
        LRUCache cache = new LRUCache(5);

        // 1. Insert 5 elements
        cache.put(1, 100);
        cache.put(2, 200);
        cache.put(3, 300);
        cache.put(4, 400);
        cache.put(5, 500);

        System.out.println("After inserting 5 elements:");
        cache.printLRUCache();

        // 2. Access key 2 - it becomes MRU
        System.out.println("\nGet key 2: " + cache.get(2));

        // 3. Insert key 6 - LRU key should be evicted
        System.out.println("\nCausing eviction condition.........");
        cache.put(6, 600);

        System.out.println("\nAfter inserting key 6:");
        cache.printLRUCache();

        // 4. Access key 4 - it becomes MRU
        System.out.println("\nGet key 4: " + cache.get(4));

        // 5. Update existing key 3
        System.out.println("\nupdate key 3 with value 999");
        cache.put(3, 999);

        System.out.println("\nAfter updating key 3:");
        cache.printLRUCache();

        // 6. Insert key 7 - current LRU should be evicted
        System.out.println("\nCausing eviction condition.........");
        cache.put(7, 700);

        System.out.println("\nAfter inserting key 7:");
        cache.printLRUCache();

        // 7. Check existing and evicted keys
        System.out.println("\nGet key 1: " + cache.get(1));
        System.out.println("Get key 3: " + cache.get(3));
        System.out.println("Get key 7: " + cache.get(7));
    }
}
