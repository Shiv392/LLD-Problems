package Rate_Limiter.fixed_window;

import Rate_Limiter.fixed_window.services.FixedWindowRateLimiter;

public class MainClient {

    void main() {
        //intialize rate limiter with maximum count of 100 in 1 minute i.e 60000 milli second. 
        FixedWindowRateLimiter rateLimiter = new FixedWindowRateLimiter(10, 60000);

        String userA = "user-101";
        String userB = "user-102";

        // Test 1: First 100 requests
        System.out.println("---- User A Testing ----");

        try {
            for (int i = 1; i <= 15; i++) {
                boolean allowed = rateLimiter.allowRequest(userA);
                if (!allowed) {
                    System.out.println(
                            "429 Too Many Requests at: " + i
                    );
                } else {
                    System.out.println(
                            "200 OK - Request count: " + i
                    );
                }
            }
        } catch (Exception e) {
        }
    }
}
