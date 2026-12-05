# JUnit 5: @Mock vs @InjectMocks in Mockito

In JUnit 5, we use Mockito to mock dependencies and inject them into the class we want to test.

## 1. Simple definitions

`@Mock`: Creates a fake object of a class or interface. By default, it does not execute real methods.

`@InjectMocks`: Creates an instance of the class under test and automatically injects available `@Mock` or `@Spy` objects into its dependencies.

Easy way to remember:

- `@Mock` → Creates a fake dependency.
- `@InjectMocks` → Creates the real object under test and injects mocked dependencies into it.

## 2. Difference between @Mock and @InjectMocks

| Feature                | `@Mock`                | `@InjectMocks`                       |
| ---------------------- | ---------------------- | ------------------------------------ |
| Purpose                | Creates a mock object  | Creates an object and injects mocks  |
| Object type            | Fake object            | Real object                          |
| Real methods executed? | No, by default         | Yes                                  |
| Dependency injection   | No                     | Yes                                  |
| Stubbing               | `when().thenReturn()`  | Usually stub its mocked dependencies |
| Common usage           | Repository, API client | Service class under test             |

## 3. Real-world example: Employee Service

Suppose we have a Spring Boot application where `EmployeeService` depends on `EmployeeRepository`.

### Step 1: EmployeeRepository.java

```
public interface EmployeeRepository {

    String findEmployeeById(int id);
}
```

### Step 2: EmployeeService.java

```
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public String getEmployee(int id) {

        System.out.println("Real service method executed");

        return employeeRepository.findEmployeeById(id);
    }
}
```

### Step 3: Test using @Mock and @InjectMocks

```
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void testGetEmployee() {

        // Define fake repository response
        when(employeeRepository.findEmployeeById(1))
                .thenReturn("Rahul");

        // Calls real EmployeeService method
        String result = employeeService.getEmployee(1);

        System.out.println("Employee: " + result);

        // Assert returned result
        assertEquals("Rahul", result);

        // Verify repository was called once
        verify(employeeRepository, times(1))
                .findEmployeeById(1);
    }
}
```

Output:

```
Real service method executed
Employee: Rahul
```

### How does this work?

1. `@Mock` creates a fake `EmployeeRepository`.
2. `@InjectMocks` creates a real `EmployeeService` object.
3. Mockito injects the mocked repository through the constructor.
4. `when().thenReturn()` configures the repository to return `"Rahul"`.
5. `employeeService.getEmployee(1)` executes the real service method.
6. The service calls the mocked repository instead of a real database.

Important: `@InjectMocks` attempts constructor, setter, or field injection. It is not a full Spring dependency injection container, and injection is not guaranteed in every class design.

## 4. What happens if we use @Mock instead of @InjectMocks?

Suppose we mock both the service and repository.

```
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeService employeeService;

    @Test
    void testGetEmployee() {

        when(employeeService.getEmployee(1))
                .thenReturn("Rahul");

        System.out.println(employeeService.getEmployee(1));
    }
}
```

Output:

```
Rahul
```

Notice that:

```
Real service method executed
```

is not printed, because `EmployeeService` is mocked. Its actual business logic never executes.

This test only checks the behavior we configured in Mockito. It does not meaningfully test the service's implementation.

## 5. When to use which?

| Scenario                                         | Recommended annotation                           |
| ------------------------------------------------ | ------------------------------------------------ |
| Mock a database repository                       | `@Mock`                                          |
| Mock an external API client                      | `@Mock`                                          |
| Mock Kafka producer or email sender              | `@Mock`                                          |
| Test actual service business logic               | `@InjectMocks` on service                        |
| Inject mocked repositories into service          | `@InjectMocks` + `@Mock`                         |
| Test controller logic without real service calls | `@InjectMocks` on controller, `@Mock` on service |

For unit testing Spring Boot services, a common combination is:

```
@Mock
private EmployeeRepository employeeRepository;

@InjectMocks
private EmployeeService employeeService;
```

You can also construct `EmployeeService` manually using `new EmployeeService(employeeRepository)` instead of `@InjectMocks`.

## 6. Interview-ready answer

`@Mock`: It is a Mockito annotation used to create a fake object of a class or interface. It helps isolate external dependencies such as repositories or API clients.

`@InjectMocks`: It is a Mockito annotation used to create an instance of the class under test and automatically inject available mock or spy dependencies into it.

Key difference: `@Mock` creates a fake object whose real methods are not executed by default, whereas `@InjectMocks` creates a real object whose methods execute normally using injected dependencies.

When to use: Use `@Mock` for dependencies and `@InjectMocks` for the class whose business logic you want to test.

Both annotations belong to Mockito, not JUnit 5. We commonly enable Mockito integration in JUnit 5 using `@ExtendWith(MockitoExtension.class)`.
