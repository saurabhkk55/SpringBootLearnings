Redis uses an **in-memory data structure-based storage model**. It stores data as key-value pairs, where values can be different data structures depending on the caching requirement.

Redis supports the following data structures:

| Data Structure  | Use Case                           | Example                             |
| --------------- | ---------------------------------- | ----------------------------------- |
| **String**      | Simple key-value caching           | User details, tokens, API responses |
| **Hash**        | Store objects with multiple fields | User profile (name, email, age)     |
| **List**        | Store ordered collections          | Recent activities, task queues      |
| **Set**         | Store unique values                | Unique user IDs                     |
| **Sorted Set**  | Store values with scores           | Leaderboards, rankings              |
| **Bitmap**      | Store bit-level information        | User login tracking                 |
| **HyperLogLog** | Approximate unique counting        | Unique visitors                     |
| **Stream**      | Event-based data storage           | Event processing                    |

### **1. Which data structure is commonly used for caching?**

**Redis String** is the most commonly used data type for caching.

Example:

```
SET user:101 "Saurabh"
GET user:101
```

Output:

```
"Saurabh"
```

You can also set an expiration time:

```
SET user:101 "Saurabh" EX 3600
```

The key automatically expires after 3600 seconds (1 hour).

### **2. Can we cache Java objects in Redis?**

Yes. In Spring Boot, we commonly use Redis with serializers to store Java objects.

For example:

```
@Cacheable(value = "users", key = "#userId")
public User getUserById(Long userId) {
    return userRepository.findById(userId).orElseThrow();
}
```

Spring Cache with Redis typically serializes the Java object and stores it as a Redis value (commonly using the Redis String data type).

### **3. Interview question: Does Redis use HashMap internally?**

Not exactly.

- Redis uses different internal encodings and data structures depending on the data type and size.
- Strings use dynamic strings (SDS).
- Hashes, Lists, Sets, and Sorted Sets have their own internal representations.
- Redis primarily keeps data in memory for fast access.

**Interview-ready answer:**

"Redis is an in-memory key-value data store that supports multiple data structures like Strings, Hashes, Lists, Sets, and Sorted Sets. For typical caching scenarios, we commonly use Redis Strings to store serialized objects or API responses with a TTL (Time To Live) to automatically expire cached data."
