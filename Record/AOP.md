# AOP (Aspect-Oriented Programming) in Spring Boot

## 1. What is AOP?

Simple Definition:

AOP (Aspect-Oriented Programming) is a programming technique that allows us to execute common logic, such as logging, security, auditing, or performance monitoring, before, after, or around a method execution without modifying the actual business logic.

Real-life example:

Suppose we have three methods:

- `createUser()`
- `updateUser()`
- `deleteUser()`

We want to log whenever these methods execute.

Instead of writing logging code inside every method, we can use AOP to automatically execute logging logic.

## 2. Important AOP annotations

| Annotation                | Description                                                                                                |
| ------------------------- | ---------------------------------------------------------------------------------------------------------- |
| `@Aspect`                 | Marks a class as an Aspect containing AOP logic.                                                           |
| `@Before`                 | Executes before the target method.                                                                         |
| `@After`                  | Executes after the target method, whether it succeeds or throws an exception.                              |
| `@AfterReturning`         | Executes when the target method completes successfully.                                                    |
| `@AfterThrowing`          | Executes when the target method throws an exception.                                                       |
| `@Around`                 | Executes before and after the target method and can control its execution.                                 |
| `@Pointcut`               | Defines which methods should be intercepted.                                                               |
| `@EnableAspectJAutoProxy` | Enables Spring AOP proxy support explicitly (usually unnecessary with Spring Boot AOP auto-configuration). |

## 3. Maven dependency

Add the following dependency to `pom.xml`:

```
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aspectj</artifactId>
</dependency>
```

This is the starter name for Spring Boot 4.x. For Spring Boot 3.x, use `spring-boot-starter-aop`.

## 4. Complete AOP code example

### Step 1: Create a service class

```
@Service
public class UserService {

    public String createUser() {
        System.out.println("User created successfully");
        return "SUCCESS";
    }

    public void deleteUser() {
        System.out.println("User deleted successfully");
    }
}
```

### Step 2: Create an Aspect class

```
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    // Executes before the method
    @Before("execution(* com.example.service.UserService.*(..))")
    public void beforeMethod(JoinPoint joinPoint) {
        log.info("[beforeMethod] Method started: {}",
                joinPoint.getSignature().getName());
    }

    // Executes after method completion (success or exception)
    @After("execution(* com.example.service.UserService.*(..))")
    public void afterMethod(JoinPoint joinPoint) {
        log.info("[afterMethod] Method finished: {}",
                joinPoint.getSignature().getName());
    }

    // Executes only when method returns successfully
    @AfterReturning(
        pointcut = "execution(* com.example.service.UserService.*(..))",
        returning = "result"
    )
    public void afterReturning(JoinPoint joinPoint, Object result) {
        log.info("[afterReturning] Method: {}, Result: {}",
                joinPoint.getSignature().getName(), result);
    }

    // Executes when method throws an exception
    @AfterThrowing(
        pointcut = "execution(* com.example.service.UserService.*(..))",
        throwing = "exception"
    )
    public void afterThrowing(JoinPoint joinPoint, Exception exception) {
        log.error("[afterThrowing] Method: {}, Error: {}",
                joinPoint.getSignature().getName(),
                exception.getMessage());
    }
}
```

Explanation:

When `createUser()` executes:

1. `@Before` executes first.
2. `createUser()` executes.
3. `@AfterReturning` executes because the method succeeded.
4. `@After` executes as the method finishes.

If `createUser()` throws an exception, `@AfterThrowing` executes instead of `@AfterReturning`, and `@After` still executes.

## 5. @Around annotation (Important)

`@Around` is the most powerful advice annotation because it allows us to execute logic before and after the target method, modify the returned result, or even skip the method execution.

Example: Calculate method execution time.

```
@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    @Around("execution(* com.example.service.UserService.*(..))")
    public Object measureTime(ProceedingJoinPoint joinPoint)
            throws Throwable {

        long startTime = System.currentTimeMillis();

        log.info("[measureTime] Before method execution");

        // Execute the actual method
        try {
            return joinPoint.proceed();
        } finally {
            long endTime = System.currentTimeMillis();

            log.info("[measureTime] Method: {}, Execution time: {} ms",
                    joinPoint.getSignature().getName(),
                    endTime - startTime);
        }
    }
}
```

Important: `joinPoint.proceed()` invokes the target method (or continues the advice chain). Without calling it, the actual method will not execute.

## 6. @Pointcut annotation

`@Pointcut` allows us to define a reusable expression so we don't need to repeat it in every annotation.

```
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Pointcut("execution(* com.example.service.*.*(..))")
    public void serviceMethods() {}

    @Before("serviceMethods()")
    public void beforeMethod(JoinPoint joinPoint) {
        log.info("[beforeMethod] Method: {}",
                joinPoint.getSignature().getName());
    }

    @After("serviceMethods()")
    public void afterMethod(JoinPoint joinPoint) {
        log.info("[afterMethod] Method finished: {}",
                joinPoint.getSignature().getName());
    }
}
```

### Understanding the execution expression

```
execution(* com.example.service.*.*(..))
```

| Part                  | Meaning                                |
| --------------------- | -------------------------------------- |
| `execution`           | Matches method execution.              |
| First `*`             | Any return type.                       |
| `com.example.service` | Target package.                        |
| Second `*`            | Any class directly inside the package. |
| Third `*`             | Any method name.                       |
| `(..)`                | Any number and type of arguments.      |

For example:

```
// Target a specific method
@Before("execution(* com.example.service.UserService.createUser(..))")

// Target all methods of a class
@Before("execution(* com.example.service.UserService.*(..))")

// Target all methods in a package and its subpackages
@Before("execution(* com.example.service..*(..))")
```

## 7. Important AOP terminology (Interview)

| Term          | Definition                                                                      |
| ------------- | ------------------------------------------------------------------------------- |
| Aspect        | Class containing cross-cutting logic, such as logging.                          |
| Advice        | Action executed before, after, or around a method.                              |
| Join Point    | A point where AOP logic can execute. In Spring AOP, this is a method execution. |
| Pointcut      | Expression specifying which methods should be intercepted.                      |
| Target Object | Actual object containing the business logic.                                    |
| Weaving       | Process of applying aspects to target code. Spring AOP uses runtime proxies.    |
| Proxy         | Wrapper object that intercepts method calls and applies advice.                 |

## 8. How Spring AOP works internally

Spring AOP works using proxy objects. When another Spring bean calls a method through the proxy, Spring intercepts the call, executes the applicable advice, and invokes the target method.

Important limitation: Spring AOP generally intercepts calls through Spring-managed proxies. Calling one method from another method in the same class using `this` bypasses the proxy, so advice will not execute for that internal call.

## 9. Quick revision notes

- AOP: Separates common logic from business logic.
- `@Aspect`: Defines an aspect class.
- `@Before`: Runs before method execution.
- `@After`: Runs after method completion, including exceptions.
- `@AfterReturning`: Runs after successful completion.
- `@AfterThrowing`: Runs when an exception is thrown.
- `@Around`: Controls method execution using `proceed()`.
- `@Pointcut`: Defines reusable method-matching expressions.
- Spring AOP: Works through runtime proxies.

Interview answer: AOP is a programming paradigm that separates cross-cutting concerns like logging, auditing, and performance monitoring from business logic. In Spring Boot, AOP is implemented using proxies, aspects, pointcuts, and advice annotations such as `@Before`, `@After`, and `@Around`.