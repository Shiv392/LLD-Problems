# LLD: Design Rate Limiter — Fixed Window Algorithm

## 1. Problem Statement
Design and implement a Rate Limiter that restricts the number of requests a client can make within a specific time window.

### Business Scenario
Suppose we have an e-commerce application exposing REST APIs.
We want to prevent a single client from overwhelming our backend services with too many requests.

**Example:**
- Maximum 100 requests per client.
- Time window: 1 minute.
- If a client sends more than 100 requests within that minute, subsequent requests should be rejected.
- After the window expires, the client can send requests again.

---

## 2. Functional Requirements (FR)
| ID   | Requirement | Description |

| FR-1 | Request Identification | Identify clients using API Key / User ID / IP |
| FR-2 | Request Limit | Allow maximum 100 requests per client |
| FR-3 | Time Window | Fixed window of 1 minute |
| FR-4 | Request Validation | Check whether the client has remaining quota |
| FR-5 | Request Rejection | Reject requests after limit is reached |
| FR-6 | Window Reset | Reset request count when a new window starts |
| FR-7 | Client Isolation | One client's requests should not affect another client |

### Expected Behaviour

| Client | Requests | Result |
|---|---:|---|
| User A | 100 | Allowed |
| User A | 101 | Rejected |
| User B | 100 | Allowed |
| User C | 50 | Allowed |

At the beginning of the next window, User A gets a fresh quota.

---

## 3. Non-Functional Requirements (NFR)
| ID | Requirement | Expectation |

| NFR-1 | Thread Safety | Multiple threads should safely access the same client's counter |
| NFR-2 | Performance | O(1) request validation |
| NFR-3 | Scalability | Support multiple clients and high request throughput |
| NFR-4 | Low Latency | Rate limiter should introduce minimal overhead |
| NFR-5 | Consistency | Never allow more than the configured limit within a window |
| NFR-6 | Extensibility | Support different rate limits and algorithms in future |

---

## 4. Scope and Assumptions

For the initial implementation:

1. Each client is identified by a unique client ID.
2. Default limit is 100 requests.
3. Default window duration is 60 seconds.
4. Rate limiting is applied independently to each client.
5. We will use Fixed Window Counter Algorithm.
6. Initially, we will implement a single-JVM solution.
7. Concurrent requests must not exceed the configured limit.

---

## 5. Expected API Design
public interface RateLimiter {

    boolean allowRequest(String clientId);

}

## Expected Behaviour

allowRequest("user-101"); // true
allowRequest("user-101"); // true

// After 100 requests
allowRequest("user-101"); // false

allowRequest("user-102"); // true

Later, we can make the limit and window duration configurable.

## 6. Fixed Window Algorithm

### Configuration

- Window Duration: 60 seconds
- Request Limit: 100 requests per client

### Working

1. Identify the client using client ID.
2. Maintain a request counter for each client.
3. Check whether the current request belongs to the existing time window.
4. If the window has expired:
   - Reset request counter.
   - Start a new window.
5. If the request count is less than the configured limit:
   - Increment the counter.
   - Allow the request.
6. Otherwise:
   - Reject the request.

### Example

Suppose the request limit is 5 instead of 100.

**Window 1: 10:00–10:01**

| Request | Result | Counter |
|---|---|---:|
| 1 | Allowed | 1 |
| 2 | Allowed | 2 |
| 3 | Allowed | 3 |
| 4 | Allowed | 4 |
| 5 | Allowed | 5 |
| 6 | Rejected | 5 |

**Window 2: 10:01–10:02**

The counter resets and the client gets a fresh quota of 5 requests.

---

## 7. Initial Data Model

### WindowCounter

```java
class WindowCounter {

    long windowStart;
    int requestCount;

}
```

### Client Counter Storage

```java
Map<String, WindowCounter> clientCounters;
```

Each client will have an independent counter and window start timestamp.

---

## 8. Edge Cases

1. Two threads simultaneously send the 100th and 101st requests.
2. Multiple requests arrive exactly when the window expires.
3. A new client sends its first request.
4. An inactive client has not sent requests for several hours.
5. Two different clients send requests simultaneously.
6. Application receives a burst of requests near a window boundary.

---

## 9. Important Limitation of Fixed Window

Fixed Window allows boundary bursts.

Example:

- Client sends 100 requests just before the current window ends.
- Immediately after the next window starts, the client sends another 100 requests.

This means the client can send 200 requests within a very short period around the window boundary.

This is an expected limitation of Fixed Window Algorithm.

---

## 10. Complexity Expectations

| Operation | Expected Complexity |
|---|---|
| Client lookup | O(1) average |
| Counter update | O(1) |
| Window validation | O(1) |
| Overall request validation | O(1) average |

---

## 11. Implementation Goals

- [ ] Design classes and responsibilities.
- [ ] Implement Fixed Window Counter.
- [ ] Handle concurrent requests safely.
- [ ] Test multiple clients.
- [ ] Test window expiration.
- [ ] Test concurrent requests.
- [ ] Analyze time and space complexity.
- [ ] Identify limitations and possible improvements.

---

## 12. Future Enhancements

After completing Fixed Window, explore:

1. Leaky Bucket Algorithm.
2. Token Bucket Algorithm.
3. Sliding Window Algorithm.
4. Distributed Rate Limiter using Redis.
5. Rate limiting with different configurations for different APIs.

**Interview Objective:** Build a thread-safe, extensible, in-memory Fixed Window Rate Limiter with O(1) average request validation.
