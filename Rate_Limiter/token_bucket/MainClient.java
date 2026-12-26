
package Rate_Limiter.token_bucket;

import Rate_Limiter.token_bucket.services.TokenBucketService;

public class MainClient {

    public static void main(String[] args) throws InterruptedException {

        // Capacity = 10 tokens
        // Refill rate = 2 tokens per second
        TokenBucketService rateLimiter = new TokenBucketService(10, 2);

        String userA = "user-101";
        String userB = "user-102";

        // Test 1: Initially bucket has 10 tokens
        System.out.println("----- Test 1: Initial Capacity -----");

        for (int i = 1; i <= 11; i++) {
            System.out.println(
                "Request " + i + " : " + rateLimiter.allowRequest(userA)
            );
        }

        // First 10 requests should be allowed.
        // 11th request should be rejected.

        // Test 2: Wait for 500ms
        System.out.println("\n----- Test 2: Partial Refill -----");

        Thread.sleep(500);

        System.out.println("Request after 500ms: " +
                rateLimiter.allowRequest(userA));

        // 500ms * 2 tokens/sec = 1 token
        // Request should be allowed.

        // Test 3: Fractional refill
        System.out.println("\n----- Test 3: Fractional Refill -----");

        // Consume remaining tokens first
        for (int i = 1; i <= 10; i++) {
            rateLimiter.allowRequest(userB);
        }

        // User B bucket is now empty
        Thread.sleep(250);

        System.out.println("Request after 250ms: " +
                rateLimiter.allowRequest(userB));

        // 250ms * 2 tokens/sec = 0.5 token
        // Request should be rejected.

        // Test 4: Another 250ms wait
        Thread.sleep(250);

        System.out.println("Request after another 250ms: " +
                rateLimiter.allowRequest(userB));

        // Total refill = 1 token
        // Request should be allowed.

        // Test 5: Independent buckets
        System.out.println("\n----- Test 5: Independent Clients -----");

        System.out.println("User A request: " +
                rateLimiter.allowRequest(userA));

        System.out.println("User B request: " +
                rateLimiter.allowRequest(userB));
    }
}
