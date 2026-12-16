Redis mein **Key Design** bahut important hai, kyunki Redis ek key-value store hai. Hum Redis mein key ko meaningful, structured aur predictable way mein design karte hain, taaki data ko easily store, retrieve, expire aur manage kar sakein.

Chalo isko Spring Boot + Java examples ke saath samajhte hain. Hum 4 real-world use cases cover karenge:

1. Redis as Cache
2. Redis as Session Store
3. Redis for OTP Management
4. Redis for Rate Limiting

Pehle key naming convention samajhte hain.

# **1. Redis Key Design**

Redis keys ko generally is format mein design karte hain:

```
<application>:<module>:<identifier>:<attribute>
```

For example:

```
user:101:profile
user:101:orders
product:501:details
otp:user:101
session:abc123
rate-limit:login:192.168.1.10
```

Yahan:

- `user` = entity/module
- `101` = unique identifier
- `profile` = data ka purpose

**Good Redis key naming practices:**

- Consistent naming convention use karo.
- Lowercase keys prefer karo.
- Colon (`:`) se logical separation rakho.
- Keys mein unnecessary personal information mat rakho.
- Temporary data ke liye TTL (expiration) zaroor set karo.
- Keys ko predictable rakho, taaki debugging aur deletion easy ho.

Ab practical use cases dekhte hain.

# **2. Redis as Cache**

## **Theory: Why do we use Redis as Cache?**

Suppose tumhare Spring Boot application mein ek API hai:

```
GET /users/101
```

Normally flow:

**Client / API Request**

**Spring Boot Service**

**Database (PostgreSQL / MySQL)**

**Return User Details**

Problem: Agar same user ki details 1,000 times fetch karni hain, toh database ko baar-baar hit karna padega.

Redis caching se hum database calls reduce kar sakte hain.

## **Cache flow**

**Client Request: GET /users/101**

**Spring Boot Service**

**Check Redis Cache**

`user:101:profile`

**Cache HIT**

Return cached data

**Cache MISS**

Fetch from DB

**Database**

Fetch user details

**Store result in Redis with TTL**

Return response

## **How data looks in Redis**

Suppose database se user details mili:

```
{
  "id": 101,
  "name": "Saurabh",
  "email": "saurabh@example.com",
  "city": "Delhi"
}
```

Redis mein:

```
KEY:
user:101:profile

TYPE:
String

VALUE:
{"id":101,"name":"Saurabh","email":"saurabh@example.com","city":"Delhi"}

TTL:
3600 seconds
```

Redis commands:

```
SET user:101:profile '{"id":101,"name":"Saurabh"}' EX 3600

GET user:101:profile

TTL user:101:profile
```

## **Spring Boot implementation**

Dependencies:

- `spring-boot-starter-data-redis`
- `spring-boot-starter-cache`

Enable caching:

```
@SpringBootApplication
@EnableCaching
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

Service:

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

    @CacheEvict(value = "users", key = "#userId")
    public void deleteUser(Long userId) {

        userRepository.deleteById(userId);
    }
}
```

**Important annotations:**

| Annotation    | Purpose                                         |
| ------------- | ----------------------------------------------- |
| `@Cacheable`  | Check cache first; execute method on cache miss |
| `@CachePut`   | Always execute method and update cache          |
| `@CacheEvict` | Remove data from cache                          |

`@Cacheable(value = "users", key = "#userId")` generally creates a cache key like:

```
users::101
```

The exact key depends on your cache configuration.

# **3. Redis as Session Store**

## **Theory: Why do we use Redis for Session Management?**

Suppose tum ek application mein login karte ho.

Server tumhari authentication ke baad ek session create karta hai.

Session mein generally ye information hoti hai:

- Session ID
- User ID
- Login information
- Session creation time
- Session expiry time

Problem tab aati hai jab application multiple instances par deployed ho.

Suppose:

**Load Balancer**

**Server 1**

User login request

**Server 2**

Next API request

**Shared Redis Session Store**

`session:abc123`

Consider this scenario:

1. User login karta hai, request Server 1 par jaati hai.
2. Server 1 session create karta hai.
3. Session Redis mein save ho jaata hai.
4. Next API request Server 2 par jaati hai.
5. Server 2 Redis se same session retrieve kar leta hai.
6. User ko dobara login karne ki zaroorat nahi padti.

**Main benefit:** Session kisi ek application server ke local memory mein dependent nahi hota. All application instances shared Redis session store access kar sakte hain.

## **How data looks in Redis**

Example:

```
KEY:
spring:session:sessions:abc123

TYPE:
Hash

FIELDS:
sessionAttr:userId = 101
sessionAttr:username = Saurabh
sessionAttr:role = ADMIN
creationTime = 1797330000
lastAccessedTime = 1797330100
maxInactiveInterval = 1800
```

Illustrative representation. Spring Session uses its own internal key naming and fields, which can vary by version and configuration.

Redis commands:

```
HGETALL spring:session:sessions:abc123

TTL spring:session:sessions:abc123
```

## **Spring Boot implementation using Spring Session**

Dependencies:

```
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.session</groupId>
    <artifactId>spring-session-data-redis</artifactId>
</dependency>
```

Application properties:

```
spring.data.redis.host=localhost
spring.data.redis.port=6379

spring.session.timeout=30m
spring.session.redis.namespace=spring:session
```

Spring Boot mein Spring Session Redis integration configure karne ke baad HTTP sessions Redis mein store ho sakte hain.

Controller:

```
@RestController
@RequestMapping("/api")
public class SessionController {

    @PostMapping("/login")
    public String login(HttpSession session) {

        session.setAttribute("userId", 101L);
        session.setAttribute("username", "Saurabh");

        return "Session created successfully";
    }

    @GetMapping("/profile")
    public String getProfile(HttpSession session) {

        Long userId =
            (Long) session.getAttribute("userId");

        String username =
            (String) session.getAttribute("username");

        return "User: " + username
                + ", ID: " + userId;
    }
}
```

**Important:** Spring Session automatically session data ko Redis mein persist karta hai. Tumhe manually `SET` ya `HSET` karne ki zaroorat nahi hoti.

# **4. Redis for OTP Management**

## **Theory: Why do we use Redis for OTP?**

Suppose user login kar raha hai using mobile number.

Application user ke mobile number par OTP send karti hai.

Example:

```
Mobile Number: 9876543210
OTP: 458921
Validity: 5 minutes
```

Question: OTP ko database mein store karna chahiye ya Redis mein?

Redis is a good choice because:

1. OTP temporary data hai.
2. OTP ki validity limited hoti hai.
3. Redis automatically OTP expire kar sakta hai.
4. OTP verification fast hoti hai.
5. Expired OTP ko manually delete karne ki zaroorat nahi hoti.

## **OTP flow**

**User enters mobile number**

**Spring Boot generates OTP**

**Store OTP in Redis**

`otp:login:9876543210`

TTL = 300 seconds

**Send OTP through SMS provider**

**User submits OTP**

**Verify OTP from Redis**

Correct → Login success

Incorrect → Reject

## **How data looks in Redis**

```
KEY:
otp:login:9876543210

TYPE:
String

VALUE:
458921

TTL:
300 seconds
```

Redis commands:

```
SET otp:login:9876543210 458921 EX 300

GET otp:login:9876543210

TTL otp:login:9876543210
```

After five minutes, Redis automatically expires the key.

## **Spring Boot Java implementation**

Here we will use `StringRedisTemplate`.

**Step 1: Generate and store OTP**

```
@Service
public class OtpService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final long OTP_EXPIRY = 300;

    public String generateOtp(String mobileNumber) {

        // Generate a 6-digit OTP
        int otp = 100000 +
                new SecureRandom().nextInt(900000);

        String key = "otp:login:" + mobileNumber;

        // Store OTP in Redis for 5 minutes
        redisTemplate.opsForValue().set(
                key,
                String.valueOf(otp),
                Duration.ofSeconds(OTP_EXPIRY)
        );

        // Integrate SMS provider here
        // smsService.sendOtp(mobileNumber, otp);

        log.info("OTP generated for mobile number");

        return "OTP sent successfully";
    }
}
```

**Step 2: Verify OTP**

```
public String verifyOtp(
        String mobileNumber,
        String enteredOtp) {

    String key = "otp:login:" + mobileNumber;

    // Fetch OTP from Redis
    String storedOtp =
            redisTemplate.opsForValue().get(key);

    if (storedOtp == null) {
        return "OTP expired or not found";
    }

    if (storedOtp.equals(enteredOtp)) {

        // Delete OTP after successful verification
        redisTemplate.delete(key);

        return "OTP verified successfully";
    }

    return "Invalid OTP";
}
```

Production security consideration

Real applications mein OTP ko plaintext mein store nahi karna chahiye. OTP ka HMAC/hash store karo, verification attempts limit karo, aur OTP ko successful verification par atomically consume karo. OTP generation ko cryptographically secure random generator se karo. SMS sending failure aur resend scenarios bhi handle karo.

# **5. Redis for Rate Limiting**

## **Theory: What is Rate Limiting?**

Rate Limiting ka meaning hai: Kisi user, IP address ya API client ko fixed time window mein limited number of requests allow karna.

Example:

Suppose tumhare login API par rate limit configured hai:

```
Maximum Requests = 5
Time Window = 60 seconds
```

Meaning:

- First request → Allowed
- Second request → Allowed
- Third request → Allowed
- Fourth request → Allowed
- Fifth request → Allowed
- Sixth request → Rejected

60 seconds ke baad new window mein requests allow hongi.

**Why Redis?**

Suppose tumhari application ke 3 instances hain:

- Server 1
- Server 2
- Server 3

Agar rate limit local Java memory mein maintain karoge, toh har server ka counter alag hoga.

For example:

| Server   | Requests |
| -------- | -------- |
| Server 1 | 3        |
| Server 2 | 3        |
| Server 3 | 3        |
| Total    | 9        |

But allowed limit 5 thi!

Redis shared counter maintain karta hai, jise all application instances access karte hain.

## **Rate limiting flow**

**Incoming API Request**

**Spring Boot Rate Limiter**

**Redis Counter**

`rate-limit:login:192.168.1.10`

# **4 / 5**

Requests used / Maximum allowed

**Below limit**

HTTP 200

**Limit exceeded**

HTTP 429

## **How data looks in Redis**

```
KEY:
rate-limit:login:192.168.1.10

TYPE:
String

VALUE:
5

TTL:
60 seconds
```

Redis commands:

```
INCR rate-limit:login:192.168.1.10

EXPIRE rate-limit:login:192.168.1.10 60

GET rate-limit:login:192.168.1.10

TTL rate-limit:login:192.168.1.10
```

`INCR` increments the counter atomically.

However, there is an important issue: `INCR` and `EXPIRE` are two separate commands. If the application crashes between them, the key might never expire.

For production, use a Lua script to increment and set expiry atomically.

## **Spring Boot implementation using Redis Lua Script**

```
@Service
public class RateLimitService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String RATE_LIMIT_SCRIPT = """
        local count = redis.call('INCR', KEYS[1])

        if count == 1 then
            redis.call('EXPIRE', KEYS[1], ARGV[1])
        end

        return count
        """;

    private static final DefaultRedisScript<Long> SCRIPT =
            new DefaultRedisScript<>(
                    RATE_LIMIT_SCRIPT,
                    Long.class
            );

    public boolean isAllowed(String clientIp) {

        String key = "rate-limit:login:" + clientIp;

        Long requestCount = redisTemplate.execute(
                SCRIPT,
                Collections.singletonList(key),
                "60"
        );

        int maxRequests = 5;

        log.info("Rate limit request count: {}", requestCount);

        return requestCount != null
                && requestCount <= maxRequests;
    }
}
```

Controller:

```
@RestController
@RequestMapping("/api")
public class LoginController {

    @Autowired
    private RateLimitService rateLimitService;

    @PostMapping("/login")
    public ResponseEntity<String> login(
            HttpServletRequest request) {

        String clientIp = request.getRemoteAddr();

        if (!rateLimitService.isAllowed(clientIp)) {

            return ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Too many requests. Try again later.");
        }

        return ResponseEntity.ok("Login request accepted");
    }
}
```

**Important:** This example implements a fixed-window rate limiter. For production, consider trusted proxy IP handling, atomic expiry, Redis failures, and whether you need a sliding-window or token-bucket algorithm. Also, a counter-based limiter counts requests, not necessarily successful authentication attempts.

# **6. Quick Comparison: All 4 Use Cases**

| Use Case      | Redis Key                        | Data Type | TTL               |
| ------------- | -------------------------------- | --------- | ----------------- |
| Cache         | `user:101:profile`               | String    | 1 hour            |
| Session       | `spring:session:sessions:abc123` | Hash      | 30 min inactivity |
| OTP           | `otp:login:9876543210`           | String    | 5 min             |
| Rate Limiting | `rate-limit:login:192.168.1.10`  | String    | 60 sec            |

Notice that we are using different key prefixes for different use cases.

This is called **Redis Key Namespacing**.

# **7. Useful Redis Commands for Developers**

Ye commands tumhe interview aur real project dono mein kaam aayengi.

| Command   | Purpose                    |
| --------- | -------------------------- |
| `SET`     | Store a value              |
| `GET`     | Retrieve a value           |
| `DEL`     | Delete a key               |
| `EXPIRE`  | Set expiration             |
| `TTL`     | Check remaining expiry     |
| `INCR`    | Increment counter          |
| `DECR`    | Decrement counter          |
| `HSET`    | Store Hash fields          |
| `HGETALL` | Retrieve all Hash fields   |
| `EXISTS`  | Check whether key exists   |
| `SCAN`    | Iterate over matching keys |

For example:

```
# Store data
SET user:101:name Saurabh

# Retrieve data
GET user:101:name

# Set expiration
EXPIRE user:101:name 3600

# Check remaining TTL
TTL user:101:name

# Delete data
DEL user:101:name

# Increment counter
INCR page:views
```

For production, prefer `SCAN` over `KEYS *` when iterating over large keyspaces.

# **8. Important Interview Questions**

**Q1. Why do we use Redis instead of storing cache in Java HashMap?**

Because Java HashMap is local to a particular application instance. If we have multiple application instances, each instance maintains its own cache.

Redis provides a centralized shared cache accessible by all application instances.

**Q2. Does Redis automatically delete expired keys?**

Yes. Redis uses two mechanisms:

- Passive expiration: When a key is accessed, Redis checks whether it has expired.
- Active expiration: Redis periodically samples keys and removes expired ones.

**Q3. What happens if Redis goes down?**

It depends on the use case:

- Cache: Application can fall back to the database, if designed to do so.
- Session: Users might lose access to their sessions.
- OTP: OTP verification may temporarily fail.
- Rate Limiting: We need an explicit failure policy, such as fail-open or fail-closed.

**Q4. Can Redis store Java objects?**

Yes. Java objects can be serialized into JSON or binary formats and stored in Redis.

**Q5. Which Redis data structure is best for rate limiting?**

It depends on the algorithm:

- Fixed window: String counter with `INCR` and TTL.
- Sliding window: Sorted Set (`ZSET`) or another time-window strategy.
- Token bucket: Hash or other atomic state representation.

# **9. What I want you to remember**

**Redis Key Design**

`application:module:identifier:attribute`

**Cache**

Reduce database calls and improve API response time.

**Session**

Maintain shared user sessions across multiple application instances.

**OTP**

Store temporary verification codes with automatic expiration.

**Rate Limiting**

Maintain shared counters to control incoming API requests.

**My recommendation for interview preparation:** Make sure you understand the difference between `String`, `Hash`, `List`, `Set`, and `Sorted Set`, and especially how Redis handles TTL, atomic operations, and concurrent requests. These concepts will help you explain Redis architecture and real-world Spring Boot integration confidently.