
package DesignHashMap;

import DesignHashMap.Classes.CustomHashMap;

import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

public class Main {

    private int passed = 0;
    private int failed = 0;

    void main() {

        IO.println("\n========== CUSTOM HASHMAP TESTING ==========\n");

        testBasicOperations();
        testNegativeCases();
        testCollisionHandling();
        testResizing();
        testConcurrentDifferentKeys();
        testConcurrentSameKey();

        IO.println("\n========== TEST SUMMARY ==========");
        IO.println("Passed: " + passed);
        IO.println("Failed: " + failed);
        IO.println("Total:  " + (passed + failed));
    }

    // Helper method
    private void check(String testName, boolean condition) {

        if (condition) {
            passed++;
            IO.println("[PASS] " + testName);
        } else {
            failed++;
            IO.println("[FAIL] " + testName);
        }
    }

    // 1. Basic functional testing
    private void testBasicOperations() {

        IO.println("\n--- BASIC OPERATIONS ---");

        CustomHashMap map = new CustomHashMap();

        check("Initial size is zero", map.getSize() == 0);

        map.put("name", "Shiv Soni");
        map.put("city", "Raipur");
        map.put("age", "26");

        check("Three records inserted", map.getSize() == 3);

        check("Get name", Objects.equals(
                map.get("name"), "Shiv Soni"
        ));

        check("Get city", Objects.equals(
                map.get("city"), "Raipur"
        ));

        check("Get age", Objects.equals(
                map.get("age"), "26"
        ));

        check("Contains existing key", map.containsKey("name"));

        check("Does not contain missing key",
                !map.containsKey("country"));

        // Update existing key
        map.put("name", "Shiv");

        check("Existing key updated",
                Objects.equals(map.get("name"), "Shiv"));

        check("Update does not increase size",
                map.getSize() == 3);

        check("Missing key returns null",
                map.get("unknown") == null);
    }

    // 2. Negative testing
    private void testNegativeCases() {

        IO.println("\n--- NEGATIVE TESTING ---");

        CustomHashMap map = new CustomHashMap();

        map.put(null, "value");

        check("Null key rejected", map.getSize() == 0);

        map.put("name", null);

        check("Null value rejected", map.getSize() == 0);

        check("Get null key returns null",
                map.get(null) == null);

        check("Contains null key returns false",
                !map.containsKey(null));

        check("Missing key returns false",
                !map.containsKey("missing"));

        check("Empty map size remains zero",
                map.getSize() == 0);
    }

    // 3. Collision testing
    private void testCollisionHandling() {

        IO.println("\n--- COLLISION TESTING ---");

        CustomHashMap map = new CustomHashMap();

        // These two strings have the same Java hashCode.
        String key1 = "Aa";
        String key2 = "BB";

        check("Both keys have same hash code",
                key1.hashCode() == key2.hashCode());

        map.put(key1, "First Value");
        map.put(key2, "Second Value");

        check("Both collision keys inserted",
                map.getSize() == 2);

        check("First collision key retrievable",
                Objects.equals(map.get(key1), "First Value"));

        check("Second collision key retrievable",
                Objects.equals(map.get(key2), "Second Value"));

        map.put(key1, "Updated First Value");

        check("Collision key updated correctly",
                Objects.equals(map.get(key1), "Updated First Value"));

        check("Collision update does not increase size",
                map.getSize() == 2);
    }

    // 4. Resizing and rehashing testing
    private void testResizing() {

        IO.println("\n--- RESIZING TESTING ---");

        CustomHashMap map = new CustomHashMap();

        // Insert 100 records.
        // This should trigger multiple resizes.
        for (int i = 1; i <= 100; i++) {

            map.put("key-" + i, "value-" + i);
        }

        check("100 records inserted",
                map.getSize() == 100);

        // Verify all records after multiple resizes.
        boolean allRecordsValid = true;

        for (int i = 1; i <= 100; i++) {

            String actual = map.get("key-" + i);
            String expected = "value-" + i;

            if (!Objects.equals(actual, expected)) {
                allRecordsValid = false;
                break;
            }
        }

        check("All records valid after resizing",
                allRecordsValid);

        check("First record available",
                Objects.equals(map.get("key-1"), "value-1"));

        check("Last record available",
                Objects.equals(map.get("key-100"), "value-100"));

        check("Size remains 100 after resizing",
                map.getSize() == 100);
    }

    // 5. Concurrent writes with different keys
    private void testConcurrentDifferentKeys() {

        IO.println("\n--- CONCURRENT DIFFERENT KEY TEST ---");

        CustomHashMap map = new CustomHashMap();

        int threadCount = 10;
        int recordsPerThread = 1000;

        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch completionSignal =
                new CountDownLatch(threadCount);

        AtomicReference<Throwable> error =
                new AtomicReference<>();

        for (int t = 0; t < threadCount; t++) {

            final int threadId = t;

            Thread thread = new Thread(() -> {

                try {

                    startSignal.await();

                    for (int i = 0; i < recordsPerThread; i++) {

                        String key = "thread-" + threadId + "-key-" + i;
                        String value = "value-" + i;

                        map.put(key, value);
                    }

                } catch (Throwable e) {

                    error.compareAndSet(null, e);

                } finally {

                    completionSignal.countDown();
                }
            });

            thread.start();
        }

        try {

            // Release all threads together.
            startSignal.countDown();

            // Wait for all threads.
            completionSignal.await();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }

        check("No thread execution errors",
                error.get() == null);

        check("All 10000 records inserted",
                map.getSize() == 10000);

        check("Thread 0 record exists",
                map.containsKey("thread-0-key-500"));

        check("Thread 9 record exists",
                map.containsKey("thread-9-key-999"));

        check("Concurrent inserted value is correct",
                Objects.equals(
                        map.get("thread-5-key-100"),
                        "value-100"
                ));
    }

    // 6. Concurrent writes on the same key
    private void testConcurrentSameKey() {

        IO.println("\n--- CONCURRENT SAME KEY TEST ---");

        CustomHashMap map = new CustomHashMap();

        int threadCount = 10;

        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch completionSignal =
                new CountDownLatch(threadCount);

        AtomicReference<Throwable> error =
                new AtomicReference<>();

        for (int t = 0; t < threadCount; t++) {

            final int threadId = t;

            Thread thread = new Thread(() -> {

                try {

                    startSignal.await();

                    for (int i = 0; i < 1000; i++) {

                        map.put("name", "writer-" + threadId);
                    }

                } catch (Throwable e) {

                    error.compareAndSet(null, e);

                } finally {

                    completionSignal.countDown();
                }
            });

            thread.start();
        }

        try {

            startSignal.countDown();
            completionSignal.await();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }

        String finalValue = map.get("name");

        check("No thread execution errors",
                error.get() == null);

        check("Only one unique key exists",
                map.getSize() == 1);

        check("Final value belongs to a valid writer",
                finalValue != null &&
                finalValue.startsWith("writer-"));
    }
}
