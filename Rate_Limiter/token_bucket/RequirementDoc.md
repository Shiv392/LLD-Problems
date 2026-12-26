# Token Bucket Rate Limiter – Requirement Document

## 1. Problem Statement
Design and implement a thread-safe, in-memory Token Bucket Rate Limiter using Java.

The rate limiter should control the number of incoming requests from individual clients using a token-based mechanism.

Each client will have an independent token bucket. A request will be allowed only when at least one token is available in that client's bucket.

Tokens will be replenished automatically based on the configured refill rate.

The objective is to control request traffic while allowing short bursts of requests.
---

## 2. Functional Requirements ------------------------------------>
### FR-1: Bucket Initialization
- Each client should have an independent token bucket.
- Every bucket should have a configurable maximum capacity.
- Initially, the bucket should be full.
- Example: If bucket capacity is 10, a newly initialized client should have 10 tokens.

### FR-2: Token Consumption
- Every incoming request should consume exactly one token.
- If at least one token is available, the request should be allowed.
- After allowing a request, the available token count should decrease by one.
- If no tokens are available, the request should be rejected.

### FR-3: Token Refill
- Tokens should be replenished automatically based on elapsed time.
- The refill rate should be configurable.
- Example: If the refill rate is 2 tokens per second, the bucket should receive 2 tokens after one second.
- Fractional token calculations should be handled accurately.
- Tokens must never exceed the maximum bucket capacity.
- If the bucket is already full, additional tokens should be discarded.

### FR-4: Client Isolation
- Every client should have an independent bucket.
- Requests from one client should not affect another client's token count.
- Client identification should be based on a unique Client ID / User ID.

### FR-5: Request Validation
- The rate limiter should expose a common method:

  `boolean allowRequest(String clientId)`
- The method should return `true` when a request is allowed.
- The method should return `false` when the bucket has insufficient tokens.

### FR-6: Configuration Validation
- Bucket capacity must be greater than zero.
- Refill rate must be greater than zero.
- Invalid configurations should throw `IllegalArgumentException`.
- Client ID must not be null or blank.

---

## 3. Non-Functional Requirements
### NFR-1: Thread Safety
- Multiple threads should be able to access the rate limiter concurrently.
- Token refill and token consumption must be atomic for an individual client.
- Concurrent requests must not consume more tokens than available.

### NFR-2: Performance
- Average request validation should be O(1).
- Token refill calculation should be O(1).
- The implementation should avoid unnecessary global synchronization.
- Different clients should be able to process requests independently.

### NFR-3: Scalability
- The design should support multiple independent client buckets.
- The implementation should be extensible to distributed storage such as Redis in the future.
- The algorithm should be independent of HTTP-specific implementation details.

### NFR-4: Maintainability
- Separate bucket state from rate limiter business logic.
- Use a common RateLimiter interface.
- Keep the implementation modular and extensible.

### NFR-5: Reliability
- Token count should never become negative.
- Token count should never exceed bucket capacity.
- Concurrent execution should not produce inconsistent bucket state.

---

## 4. Initial Configuration

For our initial implementation, we will use:

| Parameter | Value |
|---|---:|
| Bucket capacity | 10 tokens |
| Refill rate | 2 tokens/second |
| Tokens consumed per request | 1 |
| Client identification | User ID |
| Storage | In-memory |
| Synchronization | Per-client locking |
| Algorithm | Token Bucket |

---

## 5. Functional Test Cases

| Test Case | Scenario | Expected Result |
|---|---|---|
| TC-01 | Initialize a new client | Bucket starts with 10 tokens |
| TC-02 | Send 1 request | Request allowed; 9 tokens remain |
| TC-03 | Send 10 requests immediately | All 10 allowed |
| TC-04 | Send 11th request without refill | Request rejected |
| TC-05 | Wait for 1 second after bucket is empty | 2 tokens available |
| TC-06 | Send 2 requests after refill | Both allowed |
| TC-07 | Wait long enough to refill an empty bucket | Token count reaches maximum capacity |
| TC-08 | Wait while bucket is partially full | Refilled tokens are added without exceeding capacity |
| TC-09 | Send requests from two different clients | Each client has an independent bucket |
| TC-10 | Initialize with zero or negative capacity | IllegalArgumentException |
| TC-11 | Initialize with zero or negative refill rate | IllegalArgumentException |
| TC-12 | Send request with null or blank client ID | IllegalArgumentException |

---

## 6. Concurrency Test Cases

Concurrency testing is important because multiple threads may attempt to consume tokens simultaneously.

### TC-13: Same Client – Concurrent Requests

**Configuration:**
- Bucket capacity: 100
- Refill rate: 1 token/second
- Total concurrent requests: 200
- Worker threads: 20
- All requests belong to the same client.

**Expected Result:**
- Exactly 100 requests should be allowed.
- Exactly 100 requests should be rejected.
- Token count should never become negative.

### TC-14: Different Clients – Concurrent Requests

**Configuration:**
- Client A bucket capacity: 100
- Client B bucket capacity: 100
- Total requests: 300 per client.
- Worker threads: 20.

**Expected Result:**
- Each client should independently allow a maximum of 100 immediate requests.
- One client's requests should not affect the other client's bucket.
- Both clients should be processed concurrently.

### TC-15: Concurrent Refill and Consumption

**Scenario:**
- Bucket starts empty.
- Refill rate: 10 tokens/second.
- Multiple threads attempt requests while tokens are being replenished.

**Expected Result:**
- No more requests should be allowed than the available token budget permits.
- Token refill and consumption should remain atomic.
- No duplicate token consumption should occur.

### TC-16: High Concurrency Burst Test

**Configuration:**
- Bucket capacity: 100
- Refill rate: 5 tokens/second
- Total requests: 10,000
- Worker threads: 100
- Same client ID.

**Expected Result:**
- At most 100 initial requests can be allowed if all requests arrive before meaningful refill occurs.
- Additional requests should be rejected until tokens become available.
- Token count must remain within [0, 100].

---

## 7. Out of Scope

The following features are not part of the initial implementation:

- Distributed rate limiting using Redis.
- Persistence of bucket state.
- Spring Boot HTTP filters or interceptors.
- Custom token costs per request.
- Background token refill scheduler.
- Dynamic rate limit configuration.
- Multi-node synchronization.

These can be considered as future enhancements.

---

## 8. Acceptance Criteria

The implementation will be considered complete when:

1. Each client has an independent token bucket.
2. Requests consume one token each.
3. Tokens refill according to elapsed time and configured refill rate.
4. Bucket capacity is never exceeded.
5. Requests are rejected when no tokens are available.
6. Concurrent requests do not cause race conditions.
7. All functional and concurrency test cases pass.
8. Average request validation remains O(1).

---

## 9. Implementation Roadmap

1. Design the `TokenBucket` class.
2. Implement token refill calculation.
3. Implement the `TokenBucketRateLimiter` service.
4. Add client-specific bucket management.
5. Implement thread safety using per-client synchronization.
6. Test functional scenarios.
7. Perform concurrency testing using ExecutorService and CountDownLatch.
8. Review edge cases and complexity.