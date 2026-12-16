In Spring Boot, both `RedisTemplate` and Spring Cache annotations (`@Cacheable`, `@CachePut`, `@CacheEvict`) are used to interact with Redis, but their purposes are different.

The simplest way to understand:

- **RedisTemplate:** You manually control Redis operations.
- **Caching Annotations:** Spring manages cache operations automatically around your service methods.

Let's understand when to use each with practical examples.

# **1. RedisTemplate vs Cache Annotations**

| Feature            | RedisTemplate                          | Cache Annotations               |
| ------------------ | -------------------------------------- | ------------------------------- |
| Control            | Manual                                 | Automatic                       |
| Redis commands     | You write them                         | Spring handles them             |
| Cache key          | You define                             | Defined using annotation        |
| TTL                | You configure manually                 | Configure through cache manager |
| Complex operations | Excellent                              | Limited                         |
| OTP management     | Suitable                               | Not ideal                       |
| Rate limiting      | Suitable                               | Not suitable                    |
| Session management | Possible, but Spring Session preferred | Not typical                     |
| Database caching   | Suitable                               | Excellent                       |

# **2. When to use @Cacheable, @CachePut and @CacheEvict?**

Suppose we have a User Management application.

We have a database containing user information, and we want to cache frequently accessed users in Redis.

## **A. @Cacheable – Read and cache data**

**Scenario:** Whenever we fetch a user, first check Redis. If data exists, return it. Otherwise, fetch from the database and save it in Redis.

**GET /users/101**

Spring Boot Service

**Redis: Check&#x20;**`users::101`

**HIT**

Return Redis data

**MISS**

Fetch from DB

Database → Save result in Redis

Java code:

```
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Cacheable(value = "users", key = "#userId")
    public User getUserById(Long userId) {

        log.info("Fetching user from database: {}", userId);

        return userRepository.findById(userId)
                .orElseThrow();
    }
}
```

Redis data:

```
KEY: users::101

TYPE: String

VALUE:
{"id":101,"name":"Saurabh","email":"saurabh@example.com"}
```

**Important:** On subsequent requests, Spring returns the cached result without executing the method.

## **B. @CachePut – Always update the cache**

**Scenario:** User updates their profile.

Suppose Redis currently contains:

```
{
  "id": 101,
  "name": "Saurabh",
  "city": "Delhi"
}
```

User updates their city to Gurgaon.

We want the database and Redis cache to contain the updated information.

Java code:

```
@CachePut(value = "users", key = "#userId")
public User updateUser(Long userId, User updatedUser) {

    User user = userRepository.findById(userId)
            .orElseThrow();

    user.setName(updatedUser.getName());
    user.setCity(updatedUser.getCity());

    return userRepository.save(user);
}
```

What happens?

1. Method always executes.
2. Database gets updated.
3. Updated User object is returned.
4. Spring updates the corresponding Redis cache entry.

Redis now contains:

```
{
  "id": 101,
  "name": "Saurabh",
  "city": "Gurgaon"
}
```

**Remember:** `@CachePut` always executes the method, unlike `@Cacheable`.

## **C. @CacheEvict – Remove data from cache**

**Scenario:** User deletes their account.

We don't want deleted user information to remain in Redis.

Java code:

```
@CacheEvict(value = "users", key = "#userId")
public void deleteUser(Long userId) {

    userRepository.deleteById(userId);
}
```

What happens?

1. Delete method executes.
2. User gets deleted from database.
3. Corresponding Redis cache entry gets removed.

Redis:

```
DEL users::101
```

You can also clear the entire cache:

```
@CacheEvict(value = "users", allEntries = true)
public void clearUserCache() {
    log.info("User cache cleared");
}
```

**One important distinction:** By default, `@CacheEvict` evicts after successful method execution. You can use `beforeInvocation = true` to evict before the method runs.

# **3. When should we use RedisTemplate?**

Now consider a different scenario.

You are developing an authentication service and need to:

- Generate OTP.
- Store OTP with 5-minute expiry.
- Retrieve OTP.
- Delete OTP after verification.
- Increment failed attempts.
- Implement rate limiting.

Here, caching annotations are not the best choice because you need direct control over Redis commands and operations.

Use `RedisTemplate` or `StringRedisTemplate`.

Example:

```
@Service
public class OtpService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    public void saveOtp(String mobileNumber, String otp) {

        String key = "otp:login:" + mobileNumber;

        // Store OTP with 5-minute expiration
        redisTemplate.opsForValue().set(
                key,
                otp,
                Duration.ofMinutes(5)
        );
    }

    public String getOtp(String mobileNumber) {

        String key = "otp:login:" + mobileNumber;

        return redisTemplate.opsForValue().get(key);
    }

    public void deleteOtp(String mobileNumber) {

        String key = "otp:login:" + mobileNumber;

        redisTemplate.delete(key);
    }
}
```

Here we are manually controlling:

- Redis key.
- Redis value.
- Expiration time.
- Read operation.
- Delete operation.

This is exactly where `RedisTemplate` is useful.

# **4. Can we use both in the same project?**

Yes — recommended approach

In real-world Spring Boot microservices, we frequently use both.

For example, consider an e-commerce application:

**Spring Boot Application**

**Spring Cache**

Annotations

- Product details
- User profiles
- Categories
- Configuration

**RedisTemplate**

Manual operations

- OTP
- Rate limiting
- Counters
- Custom Redis operations

**Same Redis Server**

Shared Redis infrastructure

You can use the same Redis server for both approaches, with separate key namespaces and appropriate serialization configurations.

# **5. How do we configure both in Spring Boot?**

Dependencies:

```
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-cache</artifactId>
</dependency>
```

Application:

```
@SpringBootApplication
@EnableCaching
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

Configuration:

```
spring.data.redis.host=localhost
spring.data.redis.port=6379
```

For caching annotations, Spring needs a `CacheManager`. Spring Boot can auto-configure a Redis-backed `RedisCacheManager` when Redis and Spring Cache are configured.

You can also configure individual cache TTLs, serializers and key prefixes using `RedisCacheConfiguration`.

# **6. Important interview question: Can we use RedisTemplate instead of @Cacheable?**

Yes!

You can implement the entire caching logic manually using RedisTemplate.

For example:

```
public User getUserById(Long userId) {

    String key = "users:" + userId;

    // First check Redis
    User cachedUser = redisTemplate
            .opsForValue()
            .get(key);

    if (cachedUser != null) {
        return cachedUser;
    }

    // Cache miss: Fetch from database
    User user = userRepository.findById(userId)
            .orElseThrow();

    // Store result in Redis
    redisTemplate.opsForValue().set(
            key,
            user,
            Duration.ofHours(1)
    );

    return user;
}
```

Compare this with:

```
@Cacheable(value = "users", key = "#userId")
public User getUserById(Long userId) {

    return userRepository.findById(userId)
            .orElseThrow();
}
```

Both implement cache-aside behavior, but annotations require much less boilerplate.

# **7. Interview-ready answer**

If an interviewer asks:

**"When do you use RedisTemplate and when do you use Spring Cache annotations?"**

You can answer:

"I use Spring Cache annotations like @Cacheable, @CachePut and @CacheEvict when I need standard caching around service methods, especially for frequently accessed database records. Spring automatically checks the cache, stores the method result and evicts or updates entries.

However, when I need more control over Redis operations, such as setting custom TTLs, managing OTPs, implementing rate limiting, maintaining counters or working with Redis data structures, I prefer RedisTemplate.

Both approaches can coexist in the same Spring Boot application, depending on the requirement."

**One important production point:** Neither approach automatically solves cache consistency across concurrent updates, transaction rollbacks, or multiple services. Those need deliberate design.

My suggestion: For your Java backend interviews, understand `@Cacheable` deeply first, then practice `RedisTemplate` with OTP and rate limiter implementations. These demonstrate both abstraction-level and low-level Redis knowledge.
