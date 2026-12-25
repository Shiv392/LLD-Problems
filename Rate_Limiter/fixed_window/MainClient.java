package Rate_Limiter.fixed_window;

import Rate_Limiter.fixed_window.services.FixedWindowRateLimiter;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class MainClient {

    public static void main(String[] args) throws InterruptedException {

        // Step 1: Initialize Rate Limiter
        // Maximum 100 requests per client in 60 seconds
        FixedWindowRateLimiter rateLimiter =
                new FixedWindowRateLimiter(100, 60_000);

        String userA = "user-101";

        // Total requests that we want to simulate
        int totalRequests = 200;

        // Step 2: Create a thread pool with 20 worker threads
        ExecutorService executor =
                Executors.newVirtualThreadPerTaskExecutor();

        // Step 3: Create a start signal.
        // All worker threads will wait until this latch becomes zero.
        // Initially count = 1, so threads cannot proceed.
        CountDownLatch startLatch = new CountDownLatch(1);

        // Step 4: Create a completion signal.
        // Initially count = 200 because we have submitted 200 tasks.
        // Each task will decrease this count after completion.
        CountDownLatch doneLatch = new CountDownLatch(totalRequests);

        // Step 5: Thread-safe counters to track results
        AtomicInteger allowedCount = new AtomicInteger(0);
        AtomicInteger rejectedCount = new AtomicInteger(0);

        // Step 6: Submit 200 tasks to the thread pool
        for (int i = 0; i < totalRequests; i++) {

            executor.submit(() -> {
                try {
                    // Every worker waits here until startLatch is released
                    startLatch.await();

                    // Once released, execute rate limiter validation
                    boolean allowed = rateLimiter.allowRequest(userA);

                    if (allowed) {
                        allowedCount.incrementAndGet();
                    } else {
                        rejectedCount.incrementAndGet();
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                } finally {

                    // Step 7: Mark this task as completed
                    // Decrease doneLatch count by 1
                    doneLatch.countDown();
                }
            });
        }

        // Step 8: Release all waiting worker threads.
        // startLatch count becomes 0, so all workers can proceed.
        startLatch.countDown();

        // Step 9: Main thread waits until all 200 tasks complete.
        doneLatch.await();

        // Step 10: Shut down the thread pool
        executor.shutdown();

        // Step 11: Print results
        System.out.println("Total Requests: " + totalRequests);
        System.out.println("Allowed Requests: " + allowedCount.get());
        System.out.println("Rejected Requests: " + rejectedCount.get());
    }
}