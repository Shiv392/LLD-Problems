
package DesignHashMap.STRIPE_LOCKING;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

public class Main {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {

        System.out.println("==================================");
        System.out.println(" HIGH THROUGHPUT CONCURRENT MAP");
        System.out.println("==================================");

        basicTests();

        collisionTests();

        resizeTests();

        concurrentInsertionTests();

        sameKeyConcurrentTests();

        concurrentReadWriteTests();

        throughputBenchmark();

        System.out.println("\n========== FINAL RESULTS ==========");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
    }

    // 1. BASIC OPERATIONS
    private static void basicTests() {

        System.out.println("\n========== BASIC TESTS ==========");

        HighThroughputConcurrentMap map =
                new HighThroughputConcurrentMap();

        test("Initial size", map.Size() == 0);

        map.put("name", "Shiv");
        map.put("city", "Raipur");
        map.put("age", "26");

        test("Insert and get",
                "Shiv".equals(map.get("name")));

        test("Contains existing key",
                map.containsKey("city"));

        test("Missing key returns null",
                map.get("unknown") == null);

        map.put("name", "Shiv Soni");

        test("Update existing key",
                "Shiv Soni".equals(map.get("name")));

        test("Update does not increase size",
                map.Size() == 3);
    }

    // 2. COLLISION TEST
    private static void collisionTests() {

        System.out.println("\n========== COLLISION TESTS ==========");

        HighThroughputConcurrentMap map =
                new HighThroughputConcurrentMap();

        // Both strings have the same hashCode.
        map.put("Aa", "First");
        map.put("BB", "Second");

        test("Aa inserted",
                "First".equals(map.get("Aa")));

        test("BB inserted",
                "Second".equals(map.get("BB")));

        test("Collision does not lose records",
                map.Size() == 2);

        map.put("Aa", "Updated");

        test("Collision key update",
                "Updated".equals(map.get("Aa")));

        test("Collision update size",
                map.Size() == 2);
    }

    // 3. RESIZE TEST
    private static void resizeTests() {

        System.out.println("\n========== RESIZE TESTS ==========");

        HighThroughputConcurrentMap map =
                new HighThroughputConcurrentMap();

        for (int i = 0; i < 1000; i++) {
            map.put("key-" + i, "value-" + i);
        }

        test("1000 records inserted",
                map.Size() == 1000);

        boolean allRecordsValid = true;

        for (int i = 0; i < 1000; i++) {

            String expected = "value-" + i;
            String actual = map.get("key-" + i);

            if (!expected.equals(actual)) {
                allRecordsValid = false;
                break;
            }
        }

        test("All records available after resize",
                allRecordsValid);
    }

    // 4. CONCURRENT INSERTION TEST
    private static void concurrentInsertionTests()
            throws InterruptedException {

        System.out.println("\n========== CONCURRENT INSERTION ==========");

        HighThroughputConcurrentMap map =
                new HighThroughputConcurrentMap();

        int threadCount = 10;
        int recordsPerThread = 1000;

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done =
                new CountDownLatch(threadCount);

        AtomicReference<Throwable> error =
                new AtomicReference<>();

        for (int t = 0; t < threadCount; t++) {

            final int threadId = t;

            executor.submit(() -> {

                try {
                    start.await();

                    for (int i = 0; i < recordsPerThread; i++) {

                        String key =
                                "thread-" + threadId + "-key-" + i;

                        map.put(key, "value-" + i);
                    }

                } catch (Throwable e) {
                    error.compareAndSet(null, e);
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();
        done.await();

        test("No concurrent insertion exception",
                error.get() == null);

        test("10,000 unique records inserted",
                map.Size() == 10000);

        test("Concurrent record is readable",
                "value-999".equals(
                        map.get("thread-9-key-999")
                ));

        executor.shutdown();
    }

    // 5. SAME KEY CONCURRENT UPDATE
    private static void sameKeyConcurrentTests()
            throws InterruptedException {

        System.out.println("\n========== SAME KEY TEST ==========");

        HighThroughputConcurrentMap map =
                new HighThroughputConcurrentMap();

        int threadCount = 10;

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done =
                new CountDownLatch(threadCount);

        for (int t = 0; t < threadCount; t++) {

            final int threadId = t;

            executor.submit(() -> {

                try {
                    start.await();

                    for (int i = 0; i < 1000; i++) {
                        map.put("name", "writer-" + threadId);
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();
        done.await();

        test("Only one record exists",
                map.Size() == 1);

        test("Final value belongs to a writer",
                map.get("name").startsWith("writer-"));

        executor.shutdown();
    }

    // 6. CONCURRENT READ + WRITE TEST
    private static void concurrentReadWriteTests()
            throws InterruptedException {

        System.out.println("\n========== CONCURRENT READ/WRITE ==========");

        HighThroughputConcurrentMap map =
                new HighThroughputConcurrentMap();

        int keySpace = 1000;

        for (int i = 0; i < keySpace; i++) {
            map.put("key-" + i, "initial");
        }

        int threadCount = 10;

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done =
                new CountDownLatch(threadCount);

        AtomicReference<Throwable> error =
                new AtomicReference<>();

        for (int t = 0; t < threadCount; t++) {

            final int threadId = t;

            executor.submit(() -> {

                try {
                    start.await();

                    for (int i = 0; i < 10000; i++) {

                        String key =
                                "key-" + (i % keySpace);

                        if (i % 2 == 0) {
                            map.get(key);
                        } else {
                            map.put(key,
                                    "updated-" + threadId);
                        }
                    }

                } catch (Throwable e) {
                    error.compareAndSet(null, e);
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();
        done.await();

        test("No concurrent read/write exception",
                error.get() == null);

        test("Map size remains correct",
                map.Size() == keySpace);

        executor.shutdown();
    }

    // 7. THROUGHPUT BENCHMARK
    private static void throughputBenchmark()
            throws InterruptedException {

        System.out.println("\n========== THROUGHPUT BENCHMARK ==========");

        HighThroughputConcurrentMap map =
                new HighThroughputConcurrentMap();

        int threadCount = 10;
        int operationsPerThread = 100000;
        int keySpace = 10000;

        // Prepopulate map.
        for (int i = 0; i < keySpace; i++) {
            map.put("key-" + i, "initial");
        }

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        CountDownLatch ready =
                new CountDownLatch(threadCount);

        CountDownLatch start = new CountDownLatch(1);

        CountDownLatch done =
                new CountDownLatch(threadCount);

        AtomicReference<Throwable> error =
                new AtomicReference<>();

        for (int t = 0; t < threadCount; t++) {

            final int threadId = t;

            executor.submit(() -> {

                ready.countDown();

                try {
                    start.await();

                    for (int i = 0; i < operationsPerThread; i++) {

                        int keyNumber =
                                (i + threadId) % keySpace;

                        String key = "key-" + keyNumber;

                        // 50% reads and 50% writes.
                        if (i % 2 == 0) {
                            map.get(key);
                        } else {
                            map.put(key,
                                    "updated-" + threadId);
                        }
                    }

                } catch (Throwable e) {
                    error.compareAndSet(null, e);
                } finally {
                    done.countDown();
                }
            });
        }

        ready.await();

        // Start benchmark after all workers are ready.
        long startTime = System.nanoTime();

        start.countDown();
        done.await();

        long endTime = System.nanoTime();

        executor.shutdown();

        if (error.get() != null) {
            throw new RuntimeException(
                    "Benchmark failed", error.get()
            );
        }

        int totalOperations =
                threadCount * operationsPerThread;

        double elapsedSeconds =
                (endTime - startTime) / 1_000_000_000.0;

        double throughput =
                totalOperations / elapsedSeconds;

        System.out.println("Threads: " + threadCount);

        System.out.println(
                "Total operations: " + totalOperations
        );

        System.out.printf(
                "Execution time: %.3f seconds%n",
                elapsedSeconds
        );

        System.out.printf(
                "Throughput: %.2f operations/second%n",
                throughput
        );

        System.out.println(
                "Final map size: " + map.Size()
        );

        System.out.println(
                "10K ops/sec target: " +
                (throughput >= 10000
                        ? "ACHIEVED"
                        : "NOT ACHIEVED")
        );
    }

    // TEST HELPER
    private static void test(
            String testName,
            boolean condition) {

        if (condition) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.out.println("[FAIL] " + testName);
        }
    }
}
