# JUnit 5: Mock vs Spy in Mockito

In JUnit 5, we use Mockito to create Mock and Spy objects for unit testing.

## 1. Simple definitions

Mock (`@Mock`): A mock is a fake object that does not execute real methods by default. We define its behavior using `when().thenReturn()`.

Spy (`@Spy`): A spy is a partial mock that executes real methods by default, but we can override specific methods using `doReturn().when()`.

Easy way to remember:

- Mock: Fake object → Fake behavior.
- Spy: Real object → Real behavior, unless overridden.

## 2. Difference between Mock and Spy

| Feature                | Mock                                          | Spy                              |
| ---------------------- | --------------------------------------------- | -------------------------------- |
| Annotation             | `@Mock`                                       | `@Spy`                           |
| Object                 | Mock object                                   | Real object wrapped by Mockito   |
| Real methods executed? | No, by default                                | Yes, by default                  |
| Stubbing required?     | For desired behavior                          | Only when overriding behavior    |
| Default return         | `null`, `0`, `false`, empty collections, etc. | Actual method result             |
| Main use               | Isolate dependencies                          | Partially override real behavior |
| Stubbing               | `when().thenReturn()`                         | Prefer `doReturn().when()`       |

## 3. Code example

Let's create a simple `Calculator` class.

### Step 1: Calculator.java

```
public class Calculator {

    public int add(int a, int b) {
        System.out.println("Real add() method executed");
        return a + b;
    }

    public int multiply(int a, int b) {
        System.out.println("Real multiply() method executed");
        return a * b;
    }
}
```

### Step 2: Mock example

```
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculatorMockTest {

    @Mock
    private Calculator calculator;

    @Test
    void testMock() {

        // No real method execution
        System.out.println(calculator.add(10, 20));

        // Define fake behavior
        when(calculator.add(10, 20)).thenReturn(100);

        System.out.println(calculator.add(10, 20));

        // Verify
        assertEquals(100, calculator.add(10, 20));
    }
}
```

Output:

```
0
100
```

Explanation:

- First call returns `0` because the method is not stubbed.
- `when().thenReturn()` defines fake behavior.
- Second call returns `100`, not `30`.
- The actual `add()` method never executes.

### Step 3: Spy example

```
import org.junit.jupiter.api.Test;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculatorSpyTest {

    @Spy
    private Calculator calculator;

    @Test
    void testSpy() {

        // Executes actual method
        System.out.println(calculator.add(10, 20));

        // Override add() method
        doReturn(100).when(calculator).add(10, 20);

        System.out.println(calculator.add(10, 20));

        // Other methods still execute normally
        System.out.println(calculator.multiply(10, 20));

        assertEquals(100, calculator.add(10, 20));
        assertEquals(200, calculator.multiply(10, 20));
    }
}
```

Output:

```
Real add() method executed
30
100
Real multiply() method executed
200
Real multiply() method executed
```

Explanation:

- First `add()` executes the real method and returns `30`.
- `doReturn(100)` overrides the behavior of `add(10, 20)`.
- Second `add()` returns `100` without executing the real method.
- `multiply()` still executes its actual implementation.
- The assertion calls `multiply()` again, so its log appears twice.

## 4. Important: `when()` vs `doReturn()` with Spy

When using a Spy, prefer:

```
doReturn(100).when(calculator).add(10, 20);
```

Instead of:

```
when(calculator.add(10, 20)).thenReturn(100);
```

Why?

With a Spy, `when(calculator.add(10, 20))` actually calls the real method during stubbing.

Example:

```
@Spy
Calculator calculator = new Calculator();

@Test
void test() {

    when(calculator.add(10, 20)).thenReturn(100);

    System.out.println(calculator.add(10, 20));
}
```

Output:

```
Real add() method executed
100
```

Using `doReturn()` avoids executing the real method during stubbing. This is especially useful when a real method performs database operations, API calls, or throws exceptions.

## 5. When to use Mock vs Spy in real projects?

| Scenario                                                    | Use                      | Reason                           |
| ----------------------------------------------------------- | ------------------------ | -------------------------------- |
| Mock a database repository                                  | `@Mock`                  | Avoid actual database operations |
| Mock an external REST API client                            | `@Mock`                  | Avoid real HTTP calls            |
| Test service business logic independently                   | `@Mock` for dependencies | Isolate the service              |
| Test a real class while overriding one method               | `@Spy`                   | Preserve remaining real behavior |
| Verify real method behavior while stubbing selected methods | `@Spy`                   | Partial mocking                  |

In Spring Boot unit tests, prefer `@Mock` for dependencies and a real instance of the class under test. Use `@Spy` only when partial mocking is genuinely necessary.

## 6. Interview-ready answer

Mock: A mock is a fake object created using Mockito. By default, it does not execute real methods, and we define its behavior through stubbing.

Spy: A spy is a partial mock that executes real methods by default, but allows us to override selected methods.

Key difference: Mock does not call real methods by default, whereas Spy calls real methods unless they are stubbed.

When to use: Use Mock to isolate external dependencies such as repositories and API clients. Use Spy when you need actual class behavior but want to override a few methods.

Important: `@Mock` and `@Spy` are Mockito annotations, not JUnit 5 annotations. JUnit 5 integrates with Mockito through `@ExtendWith(MockitoExtension.class)`.
