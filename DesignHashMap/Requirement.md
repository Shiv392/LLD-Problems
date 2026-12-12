
# HashMap - Requirements

## 1. Overview

Design and implement a HashMap from scratch in Java, inspired by the internal working of Java's HashMap.

The objective is to understand how a HashMap stores key-value pairs, calculates hash values, handles collisions, and performs efficient lookup operations.

We will not use Java's built-in HashMap implementation.

**Initial Scope:** Single-threaded implementation. Concurrency and multithreading will be covered in a later phase.

---

## 2. Functional Requirements

Our HashMap should support the following operations:

| Method | Description |
|---|---|
| put(key, value) | Insert a new key-value pair. Update the value if the key already exists. |
| get(key) | Return the value associated with the given key. Return -1 if the key does not exist. |
| containsKey(key) | Check whether the specified key exists. |
| size() | Return the total number of unique keys currently stored. |

### Expected Behavior

- Every key must be unique.
- Inserting an existing key should update its value.
- Updating an existing key should not increase the size.
- Inserting a new key should increase the size by one.
- Size should represent the total number of unique keys.

---

## 3. Internal Architecture

We will implement our own storage mechanism using an array of buckets.

### Bucket Array

- Maintain an array of buckets.
- Each bucket represents a storage location.
- Apply a hash function to the key.
- Convert the hash value into a valid bucket index.
- Store the key-value pair in the calculated bucket.

### Hash Calculation

The general flow will be:

1. Receive the key.
2. Calculate its hash value.
3. Calculate the bucket index.
4. Access the corresponding bucket.
5. Insert or retrieve the required entry.

---

## 4. Collision Handling

We will use **Separate Chaining** to handle hash collisions.

A collision occurs when multiple different keys generate the same bucket index.

To handle this:

- Each bucket will maintain a linked list.
- Every node will contain:
  - Key
  - Value
  - Reference to the next node.

### Insertion Flow

1. Calculate the bucket index.
2. Check whether the bucket is empty.
3. If empty, insert a new node.
4. If occupied, traverse the linked list.
5. If the key already exists, update its value.
6. Otherwise, append a new node to the linked list.

Lookup operations will search the corresponding bucket's linked list.

---

## 5. Initial Type Scope

Initially, we will work with String keys and String values.

However, we have not finalized whether the implementation will use:

- String-only key-value pairs.
- Java Generics: HashMap<K, V>.

This decision will be finalized before class design.

---

## 6. Out of Scope

The following features are not part of our initial implementation:

- Multithreading.
- Thread safety.
- Concurrent access.
- Synchronization.
- Concurrent resizing.

These topics will be explored separately after completing the basic implementation.

---

## 7. Open Requirement Decisions

The following decisions must be finalized before implementation.

### 7.1 Generic Types

Should our implementation support:

- Only String keys and values?
- Generic keys and values using HashMap<K, V>?

### 7.2 Null Handling

Define the expected behavior for:

- put(null, "value")
- put("key", null)
- get(null)
- containsKey(null)

Decide whether null keys and values should be supported or rejected.

### 7.3 Initial Capacity and Resizing

Finalize:

- Initial bucket array capacity.
- Whether capacity should remain fixed or grow dynamically.
- Load factor threshold.
- Resizing strategy.
- Redistribution of existing entries after resizing.

---

## 8. Acceptance Criteria

The implementation will be considered complete when:

- A new key-value pair can be inserted.
- An existing key's value can be updated.
- Values can be retrieved using their keys.
- Missing keys return the agreed not-found result (-1 for the initial requirement).
- Key existence can be checked.
- The correct number of unique keys is returned.
- Hash collisions are handled correctly.
- Multiple keys can coexist in the same bucket.
- The implementation uses its own bucket array and collision-handling mechanism.
- Java's built-in HashMap is not used internally.

---

## 9. Development Roadmap

We will follow an incremental LLD approach.

1. Requirement Gathering and Finalization.
2. Class Identification.
3. Class Responsibilities.
4. Class Relationships.
5. UML Class Diagram.
6. Hash Function Design.
7. Bucket Index Calculation.
8. Collision Handling.
9. Java Implementation.
10. Unit Testing and Edge Cases.
11. Time and Space Complexity Analysis.
12. Performance Improvements and Resizing.

**Important:** We will not directly jump into implementation. Every design decision will be discussed and finalized before moving to the next stage.
