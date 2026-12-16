In JUnit, **Assertions are used to verify whether the actual output of a method matches the expected output.**

If the assertion passes, the test continues successfully. If it fails, JUnit marks the test as failed.

In JUnit 5, we use the `org.junit.jupiter.api.Assertions` class.

## **1. Commonly used JUnit Assertions**

| Assertion              | Purpose                                                   |
| ---------------------- | --------------------------------------------------------- |
| `assertEquals()`       | Checks whether expected and actual values are equal.      |
| `assertNotEquals()`    | Checks whether two values are different.                  |
| `assertTrue()`         | Checks whether a condition is true.                       |
| `assertFalse()`        | Checks whether a condition is false.                      |
| `assertNull()`         | Checks whether an object is null.                         |
| `assertNotNull()`      | Checks whether an object is not null.                     |
| `assertSame()`         | Checks whether two references point to the same object.   |
| `assertNotSame()`      | Checks whether two references point to different objects. |
| `assertArrayEquals()`  | Compares two arrays.                                      |
| `assertThrows()`       | Checks whether a particular exception is thrown.          |
| `assertAll()`          | Executes multiple assertions, even if one fails.          |
| `assertDoesNotThrow()` | Checks that no exception is thrown.                       |

## **2. Practical examples with code**

Let's assume we have a simple Calculator service.

**Calculator.java**

```
public class Calculator {

    public int add(int a, int b) {
        return a + b;
    }

    public int divide(int a, int b) {
        return a / b;
    }

    public boolean isPositive(int number) {
        return number > 0;
    }
}
```

**CalculatorTest.java**

```
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CalculatorTest {

    Calculator calculator = new Calculator();

    @Test
    void testAddition() {

        int actual = calculator.add(10, 20);

        // Expected: 30, Actual: 30
        assertEquals(30, actual);
    }

    @Test
    void testNotEquals() {

        int actual = calculator.add(10, 20);

        assertNotEquals(40, actual);
    }

    @Test
    void testPositiveNumber() {

        boolean actual = calculator.isPositive(10);

        assertTrue(actual);
    }

    @Test
    void testNegativeNumber() {

        boolean actual = calculator.isPositive(-10);

        assertFalse(actual);
    }

    @Test
    void testNull() {

        String name = null;

        assertNull(name);
    }

    @Test
    void testNotNull() {

        String name = "Saurabh";

        assertNotNull(name);
    }

    @Test
    void testArrayEquals() {

        int[] expected = {1, 2, 3};
        int[] actual = {1, 2, 3};

        assertArrayEquals(expected, actual);
    }

    @Test
    void testException() {

        assertThrows(ArithmeticException.class, () -> {
            calculator.divide(10, 0);
        });
    }
}
```

## **3. Important assertions explained in detail**

### **A. assertEquals()**

Used to compare expected and actual values.

```
assertEquals(expected, actual);
```

Example:

```
int result = calculator.add(10, 20);

assertEquals(30, result);
```

You can also provide a custom failure message:

```
assertEquals(30, result, "Addition result is incorrect");
```

### **B. assertSame() vs assertEquals()**

This is a very common interview question.

- `assertEquals()` checks whether two objects are equal in value (using `equals()`).
- `assertSame()` checks whether both references point to the exact same object (using `==`).

```
String s1 = new String("Java");
String s2 = new String("Java");

assertEquals(s1, s2); // PASS
assertSame(s1, s2);   // FAIL
```

Why?

Both objects contain the same value, but they are different objects in memory.

### **C. assertThrows()**

Very useful when testing exception scenarios.

Suppose dividing a number by zero should throw `ArithmeticException`.

```
@Test
void testDivideByZero() {

    assertThrows(ArithmeticException.class, () -> {
        calculator.divide(10, 0);
    });
}
```

JUnit executes the lambda and verifies that the expected exception is thrown.

If the exception is not thrown, or a different exception is thrown, the test fails.

You can also verify the exception message:

```
@Test
void testExceptionMessage() {

    ArithmeticException exception = assertThrows(
        ArithmeticException.class,
        () -> calculator.divide(10, 0)
    );

    assertEquals("/ by zero", exception.getMessage());
}
```

### **D. assertAll()**

Suppose you want to verify multiple fields of an object.

Instead of writing separate assertions, you can group them using `assertAll()`.

```
@Test
void testUserDetails() {

    String name = "Saurabh";
    int age = 27;
    String city = "Delhi";

    assertAll(
        () -> assertEquals("Saurabh", name),
        () -> assertEquals(27, age),
        () -> assertEquals("Delhi", city)
    );
}
```

**Important difference:**

- Normal assertions: If the first assertion fails, subsequent statements in that test method are not executed.
- `assertAll()`: Executes all supplied assertions and reports all failures together.

## **4. Real-world Spring Boot example**

Suppose you have a UserService that fetches a user from the database using a repository.

**UserService.java**

```
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User getUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("User not found"));
    }
}
```

**UserServiceTest.java**

```
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void testGetUserById() {

        User user = new User();
        user.setId(1L);
        user.setName("Saurabh");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        User result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Saurabh", result.getName());

        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void testUserNotFound() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            userService.getUserById(1L);
        });
    }
}
```

Here:

- `@Mock` creates a mock repository.
- `@InjectMocks` injects the mock into UserService.
- `when().thenReturn()` defines mock behavior.
- `assertNotNull()` and `assertEquals()` validate the result.
- `verify()` checks whether the repository method was called.

## **5. Important interview questions**

| Interview question                                  | Key answer                                                  |
| --------------------------------------------------- | ----------------------------------------------------------- |
| What is an assertion?                               | Validates expected vs actual output.                        |
| What happens when an assertion fails?               | The test is marked failed and an assertion error is thrown. |
| Difference between assertEquals and assertSame?     | Value equality vs reference equality.                       |
| Difference between assertAll and normal assertions? | assertAll executes all grouped assertions.                  |
| How do you test exceptions?                         | Using assertThrows().                                       |
| Can we provide a custom error message?              | Yes, most assertions support a message parameter.           |

**My recommendation:** In Spring Boot unit testing, focus especially on `assertEquals()`, `assertNotNull()`, `assertTrue()`, `assertThrows()`, `assertAll()`, and Mockito's `verify()`.

These will cover a large portion of day-to-day service-layer unit testing.
