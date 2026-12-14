# High Throughput Concurrent HashMap – Locking Strategy

## 1. Overview

Is project mein humne Custom HashMap ko concurrent access support karne ke liye optimize kiya hai.

**Main goal:**
- Multiple threads simultaneously map access kar sakein.
- Different buckets par write operations concurrently execute ho sakein.
- Same bucket par conflicting writes prevent ho sakein.
- Resize ke time data corruption na ho.

Humne iske liye **Lock Striping + Global ReadWriteLock** use kiya hai.

---

## 2. Approach

- Normal HashMap mein agar ek global lock use karein, toh ek time par limited operations hi execute ho paayenge.
- Is problem ko solve karne ke liye humne locking ko multiple stripes mein divide kiya.
- Humne total 64 stripes create ki hain.
- Har stripe multiple buckets ko protect karti hai.
- Different stripes par operations concurrently execute ho sakte hain.
- Same stripe par write operations ek doosre ka wait karenge.
- Resize ke liye ek separate Global ReadWriteLock use kiya hai.

### Simple Example

Maan lo humare paas 64 stripes hain.

- Thread A → Bucket 10 → Stripe 10
- Thread B → Bucket 50 → Stripe 50
- Thread C → Bucket 10 → Stripe 10

Result:

- Thread A aur B concurrently write kar sakte hain.
- Thread C ko Thread A ka wait karna padega, kyunki dono same stripe use kar rahe hain.

**Note:** Different buckets bhi same stripe share kar sakte hain. Isliye different buckets ka matlab hamesha different locks nahi hota.

---

## 3. Lock Striping kya hai?

Lock Striping ek technique hai jisme ek shared data structure ko multiple sections mein logically divide karte hain aur har section ke liye separate lock use karte hain.

Humare implementation mein:

```java
private static final int STRIPE_COUNT = 64;

private final ReentrantReadWriteLock[] stripeLocks;
```

Har stripe ke paas:
- Read Lock
- Write Lock

Stripe calculate karne ke liye:

```java
private Lock getStripeWriteLock(int bucketIndex) {
    int stripeIndex = bucketIndex % STRIPE_COUNT;
    return stripeLocks[stripeIndex].writeLock();
}
```

Read operation ke liye:

```java
private Lock getStripeReadLock(int bucketIndex) {
    int stripeIndex = bucketIndex % STRIPE_COUNT;
    return stripeLocks[stripeIndex].readLock();
}
```

### Read Lock vs Write Lock

**Read Lock:**
- Multiple threads simultaneously read kar sakte hain.
- Lekin writer ke saath conflict prevent hota hai.

**Write Lock:**
- Ek time par sirf ek writer same stripe ko modify kar sakta hai.
- Readers bhi us stripe par wait karenge.

---

## 4. Global Lock ka kya use hai?

Ye is implementation ka sabse important concept hai.

Humne ek separate Global ReadWriteLock banaya hai:

```java
private final ReentrantReadWriteLock resizeLock =
        new ReentrantReadWriteLock();

private final Lock globalReadLock =
        resizeLock.readLock();

private final Lock globalWriteLock =
        resizeLock.writeLock();
```

Iska purpose normal operations ko ek doosre se block karna nahi hai.

**Iska main purpose resize ke time bucket array ko protect karna hai.**

### Global Read Lock

Normal `put()`, `get()` aur `containsKey()` operations global read lock acquire karte hain.

- Multiple threads global read lock ek saath acquire kar sakte hain.
- Isse normal operations concurrently execute kar sakte hain.
- Lekin global write lock active hone par ye operations wait karenge.

### Global Write Lock

Resize ke time global write lock acquire hota hai.

- Ye saare active global readers ke finish hone ka wait karta hai.
- Naye readers aur writers ko block karta hai.
- Resize ke time bucket array aur existing Node links safely modify kiye ja sakte hain.
- Resize complete hone ke baad normal operations resume ho jaate hain.

### Global Lock kyon zaroori hai?

Maan lo map ki capacity 16 hai aur resize ke through 32 ho rahi hai.

Resize ke time:
- New bucket array create hota hai.
- Existing Nodes ko new buckets mein rehash kiya jaata hai.
- Nodes ke `next` pointers modify hote hain.
- Old bucket array ko new bucket array se replace kiya jaata hai.

Agar isi time koi thread `get()` ya `put()` execute kare, toh woh old ya partially modified structure access kar sakta hai.

Global Write Lock isi problem ko prevent karta hai.

---

## 5. Put Operation ka Locking Flow

`put()` ke andar locks is order mein acquire hote hain:

1. Global Read Lock.
2. Required Stripe Write Lock.
3. Bucket mein key search.
4. Key present hai toh value update.
5. Key absent hai toh new Node insert.
6. Stripe Write Lock release.
7. Global Read Lock release.
8. Agar new record insert hua hai, toh resize check.

Example:

```java
globalReadLock.lock();

try {
    int index = calculateIndex(key, capacity);

    Lock stripeLock = getStripeWriteLock(index);
    stripeLock.lock();

    try {
        // Search, update or insert Node
    } finally {
        stripeLock.unlock();
    }

} finally {
    globalReadLock.unlock();
}
```

**Important:** Existing key update hone par size increase nahi hota aur resize check ki zarurat nahi hoti.

---

## 6. Get Operation ka Locking Flow

`get()` mein:

1. Global Read Lock acquire.
2. Required Stripe Read Lock acquire.
3. Bucket ke linked list mein key search.
4. Value return.
5. Stripe Read Lock release.
6. Global Read Lock release.

```java
globalReadLock.lock();

try {
    int index = calculateIndex(key, capacity);

    Lock stripeLock = getStripeReadLock(index);
    stripeLock.lock();

    try {
        // Search key and return value
    } finally {
        stripeLock.unlock();
    }

} finally {
    globalReadLock.unlock();
}
```

Multiple readers same stripe par bhi simultaneously read kar sakte hain.

---

## 7. Resize Operation ka Locking Flow

Resize tab hota hai jab:

```java
size > capacity * LOAD_FACTOR
```

Humara load factor 0.75 hai.

Resize check:

```java
private void resizeIfNeeded() {

    if (size.get() <= capacity * LOAD_FACTOR) {
        return;
    }

    globalWriteLock.lock();

    try {
        // Double check
        if (size.get() <= capacity * LOAD_FACTOR) {
            return;
        }

        resize();

    } finally {
        globalWriteLock.unlock();
    }
}
```

### Double Check kyon karte hain?

Maan lo Thread A aur Thread B dono resize threshold cross karte hain.

- Dono resize check karte hain.
- Thread A global write lock acquire kar leta hai.
- Thread B wait karta hai.
- Thread A resize complete karke lock release karta hai.
- Thread B lock acquire karta hai.
- Thread B dobara condition check karta hai.
- Agar resize already ho chuka hai, toh woh unnecessary resize nahi karega.

Isliye lock acquire karne ke baad condition dobara check karna important hai.

---

## 8. Complete Locking Summary

| Operation | Global Lock | Stripe Lock |
|---|---|---|
| put() | Read Lock | Write Lock |
| get() | Read Lock | Read Lock |
| containsKey() | Read Lock | Read Lock |
| resize() | Write Lock | No Stripe Lock |
| getSize() | No Lock | No Lock |

`getSize()` ke liye hum `AtomicInteger` use kar rahe hain.

```java
private final AtomicInteger size;
```

Isse multiple threads safely size increment kar sakte hain.

---

## 9. Important Rules to Remember

1. Normal operations mein pehle Global Read Lock acquire hoga.
2. Uske baad required Stripe Lock acquire hoga.
3. Locks release hamesha reverse order mein honge.
4. Resize ke waqt Global Write Lock use hoga.
5. Resize ke waqt individual Stripe Locks ki zarurat nahi, kyunki Global Write Lock normal operations ko completely block kar chuka hai.
6. `finally` block mein locks release karna zaroori hai.
7. `AtomicInteger` concurrent size updates ke liye use hota hai.

---

## 10. Interview Revision – One Minute Summary

Humne Custom HashMap mein concurrency handle karne ke liye Lock Striping use ki hai.

Instead of one global lock for all writes, humne 64 independent stripes banayi hain. Har bucket apni stripe ke through lock hoti hai.

Isse different stripes par writes concurrently execute kar sakte hain, while same stripe ke conflicting writes serialize hote hain.

Lekin resize ek structural modification hai, kyunki ismein complete bucket array replace hota hai aur existing Nodes ke links modify hote hain.

Isliye humne ek separate Global ReadWriteLock use kiya hai.

Normal operations Global Read Lock + Stripe Lock acquire karte hain, jabki resize Global Write Lock acquire karta hai.

**In short: Stripe Locks handle normal bucket-level concurrency, and Global Lock protects the complete map during resize.**

---

## 11. Limitations

- 64 stripes ka matlab exactly 64 concurrent writers guaranteed nahi hain.
- Same stripe ke different buckets bhi contention create kar sakte hain.
- Resize ke waqt all normal operations temporarily block hote hain.
- 10K operations/second target ko benchmark se validate karna hoga; architecture alone throughput guarantee nahi karta.
- Ye Java `ConcurrentHashMap` ka internal implementation nahi hai. Ye ek simpler educational concurrent-map design hai.
