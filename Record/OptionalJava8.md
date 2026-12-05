## 1. What is the `Optional` Class?

`Optional<T>` is a **container object** used to represent the presence or absence of a value of type `T`. Instead of returning `null` to indicate no value, you return an `Optional` instance that either contains a value (`present`) or is empty.

It is part of `java.util` package.

---

## 2. Purpose of Using Optional Class

The primary purposes are:

### ✅ Avoid `NullPointerException`
- Explicitly forces the caller to handle the case of missing value.

### ✅ Improve Code Readability
- Makes the API contract clear: a method returns an `Optional` → value may be absent.

### ✅ Eliminate Null Checks
- Reduces boilerplate `if (obj != null)` code.

### ✅ Encourage Functional Programming
- Works well with streams, lambda expressions, and method references.

### ✅ Better Documentation
- The return type itself documents that the value might be missing.

---

## 3. Different Methods of Optional Class

### 🔹 **Creating Optional Objects**

| Method                       | Description                                                                            |
|------------------------------|----------------------------------------------------------------------------------------|
| `Optional.of(value)`         | Returns an `Optional` with the specified non-null value (throws NPE if value is null). |
| `Optional.ofNullable(value)` | Returns an `Optional` with the specified value (allows null → returns empty Optional). |
| `Optional.empty()`           | Returns an empty `Optional` (no value).                                                |

### 🔹 **Checking Presence/Absence**

| Method                                          | Description                                       |
|-------------------------------------------------|---------------------------------------------------|
| `isPresent()`                                   | Returns `true` if a value is present.             |
| `isEmpty()` (Java 11+)                          | Returns `true` if no value is present.            |
| `ifPresent(Consumer)`                           | Executes given action if a value is present.      |
| `ifPresentOrElse(Consumer, Runnable)` (Java 9+) | Executes one action if present, another if empty. |

### 🔹 **Retrieving Value**

| Method                     | Description                                                                                 |
|----------------------------|---------------------------------------------------------------------------------------------|
| `get()`                    | Returns the value if present, otherwise throws `NoSuchElementException` (use with caution). |
| `orElse(T other)`          | Returns the value if present, otherwise returns `other`.                                    |
| `orElseGet(Supplier)`      | Returns the value if present, otherwise returns result of supplier.                         |
| `orElseThrow()` (Java 10+) | Returns the value if present, otherwise throws `NoSuchElementException`.                    |
| `orElseThrow(Supplier)`    | Returns the value if present, otherwise throws exception from supplier.                     |

### 🔹 **Transforming and Filtering**

| Method              | Description                                                                                      |
|---------------------|--------------------------------------------------------------------------------------------------|
| `map(Function)`     | If value present, applies function and returns new `Optional` (empty if function returns null).  |
| `flatMap(Function)` | Similar to `map` but function must return an `Optional` (avoids nested `Optional<Optional<T>>`). |
| `filter(Predicate)` | If value present and matches predicate, returns same `Optional`, else returns empty.             |

### 🔹 **Other Utility Methods**

| Method               | Description                                                       |
|----------------------|-------------------------------------------------------------------|
| `equals(Object)`     | Compares two `Optional` objects.                                  |
| `hashCode()`         | Returns hash code of the value (0 for empty).                     |
| `toString()`         | Returns string representation.                                    |
| `stream()` (Java 9+) | Returns a sequential stream of the value (empty stream if empty). |

---

## 4. Example Usage

```java
import java.util.Optional;

public class OptionalDemo {
    public static void main(String[] args) {
        // Creating Optional
        Optional<String> nonEmpty = Optional.of("Hello");
        Optional<String> empty = Optional.empty();
        Optional<String> nullable = Optional.ofNullable(null);

        // Checking presence
        nonEmpty.ifPresent(System.out::println);  // Prints Hello

        // Retrieving value safely
        String result = empty.orElse("Default");
        System.out.println(result);  // Default

        String result2 = empty.orElseGet(() -> "Computed");
        System.out.println(result2); // Computed

        // Transforming
        Optional<Integer> length = nonEmpty.map(String::length);
        length.ifPresent(System.out::println);  // 5

        // Filtering
        Optional<String> filtered = nonEmpty.filter(s -> s.length() > 2);
        System.out.println(filtered.isPresent()); // true

        // Exception if empty
        try {
            empty.orElseThrow(() -> new RuntimeException("No value"));
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
```

---

## 5. When NOT to Use Optional

- ❌ As a field in a class (not serializable by default)
- ❌ As a method parameter (creates unnecessary overhead, none of the callers may use it)
- ❌ In collections (e.g., `List<Optional<T>>` — indicates design issue)
- ❌ For simple cases where `null` check is clear and safe

---

## 6. Summary Table

| Category   | Important Methods                           |
|------------|---------------------------------------------|
| Creation   | `of`, `ofNullable`, `empty`                 |
| Check      | `isPresent`, `isEmpty`, `ifPresent`         |
| Retrieve   | `get`, `orElse`, `orElseGet`, `orElseThrow` |
| Transform  | `map`, `flatMap`, `filter`                  |
| Utility    | `equals`, `hashCode`, `toString`, `stream`  |

Would you like a real-world example comparing `null` handling vs `Optional`?


---

In Java, use `Optional.of()` instead of `Optional.ofNullable()` if you want to throw an exception when a `null` value is passed.

### 1. `Optional.of()` — Throws NullPointerException

```
String name = null;

Optional<String> optional = Optional.of(name);
```

Output:

```
java.lang.NullPointerException
```

- Does not allow `null`.
- Throws `NullPointerException` immediately if the value is `null`.

### 2. `Optional.ofNullable()` — Allows null

```
String name = null;

Optional<String> optional = Optional.ofNullable(name);

System.out.println(optional); // Optional.empty
```

- Accepts `null`.
- Returns `Optional.empty()` instead of throwing an exception.

### 3. `orElseThrow()` — Throws a custom exception

If you want to throw a specific exception when the value is absent:

```
String name = null;

String result = Optional.ofNullable(name)
        .orElseThrow(() ->
            new IllegalArgumentException("Name cannot be null")
        );
```

Output:

```
java.lang.IllegalArgumentException: Name cannot be null
```

### Interview comparison

| Method                       | Accepts null? | Behavior                              |
| ---------------------------- | ------------- | ------------------------------------- |
| `Optional.of(value)`         | No            | Throws `NullPointerException`         |
| `Optional.ofNullable(value)` | Yes           | Returns `Optional.empty()`            |
| `Optional.empty()`           | N/A           | Creates an empty Optional             |
| `orElseThrow()`              | N/A           | Throws exception if Optional is empty |

Interview answer: Use `Optional.of()` when the value must not be null. Use `Optional.ofNullable().orElseThrow()` when you want to throw a custom exception for a null value.

---

In Java, `Optional.ifPresentOrElse()` is used to execute one action when a value is present and another action when the value is absent (`null`).

Introduced in Java 9.

### 1. Syntax

```
optional.ifPresentOrElse(
    value -> {
        // Execute if value is present
    },
    () -> {
        // Execute if value is absent
    }
);
```

- First argument: `Consumer<T>` — executes when the value is present.
- Second argument: `Runnable` — executes when the Optional is empty.
- Return type: `void`.

### 2. Example: Value is present

```
String name = "Saurabh";

Optional.ofNullable(name)
    .ifPresentOrElse(
        value -> System.out.println("Name: " + value),
        () -> System.out.println("Name is null")
    );
```

Output:

```
Name: Saurabh
```

### 3. Example: Throw exception if null

```
String name = null;

Optional.ofNullable(name)
    .ifPresentOrElse(
        value -> System.out.println("Name: " + value),
        () -> {
            throw new IllegalArgumentException("Name cannot be null");
        }
    );
```

Output:

```
java.lang.IllegalArgumentException: Name cannot be null
```

### 4. Difference between `ifPresent()` and `ifPresentOrElse()`

| Method              | Value present     | Value absent      |
| ------------------- | ----------------- | ----------------- |
| `ifPresent()`       | Executes Consumer | Does nothing      |
| `ifPresentOrElse()` | Executes Consumer | Executes Runnable |
| `orElseThrow()`     | Returns value     | Throws exception  |

### 5. Real-world example: Spring Boot

```
Optional<User> userOptional = userRepository.findById(101L);

userOptional.ifPresentOrElse(
    user -> {
        System.out.println("User found: " + user.getName());
    },
    () -> {
        throw new RuntimeException("User not found");
    }
);
```

Important: `ifPresentOrElse()` returns `void`, so you cannot use it to return a `User` object.

If you need to return a value or throw an exception, prefer:

```
User user = userRepository.findById(101L)
    .orElseThrow(() -> new RuntimeException("User not found"));
```

Interview tip: Use `ifPresentOrElse()` when you need to perform different actions based on whether the Optional contains a value. Use `orElseThrow()` when you need to retrieve the value or throw an exception.
