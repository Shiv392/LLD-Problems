# Requirement Document: LRU Cache

## 1. Objective

Implement a simple **Least Recently Used (LRU) Cache** with a fixed
capacity.

## 2. Functional Requirements

1.  The cache must store data as **key-value pairs**.
2.  The cache must be initialized with a fixed, positive capacity.
3.  `get(key)`:
    -   Return the value if the key exists.
    -   Mark the accessed key as the most recently used.
    -   Return `-1` if the key does not exist.
4.  `put(key, value)`:
    -   Insert a new key-value pair or update the value of an existing
        key.
    -   Mark the inserted or updated key as the most recently used.
5.  If inserting a new key causes the cache size to exceed its capacity,
    remove the **least recently used** entry.
6.  Updating or accessing an existing key must not increase the cache
    size.

## 3. Constraints

-   Cache capacity is fixed after initialization.
-   The cache must never contain more entries than its capacity.
-   Each key is unique; inserting an existing key updates its value.
-   `get` and `put` should run in **O(1) average time**.

## 4. Example

For a cache with capacity `2`:

``` text
put(1, 10)  // cache: {1=10}
put(2, 20)  // cache: {1=10, 2=20}
get(1)      // returns 10; key 1 becomes most recently used
put(3, 30)  // evicts key 2; cache: {1=10, 3=30}
get(2)      // returns -1
put(4, 40)  // evicts key 1; cache: {3=30, 4=40}
get(1)      // returns -1
get(3)      // returns 30
get(4)      // returns 40
```

## 5. Out of Scope

-   TTL or time-based expiration.
-   Distributed or persistent caching.
-   Thread safety and concurrency handling.
-   Cache statistics or monitoring.
