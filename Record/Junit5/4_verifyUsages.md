Good question! The important thing to understand is that `verify()`**&#x20;does not make a method call. It checks whether a method was called previously.**

In our example:

```
User result = userService.getUserById(1L);

verify(userRepository, times(1)).findById(1L);
```

You might wonder: Where did we call `userRepository.findById(1L)`?

Let's understand the execution flow.

### **1. Inside UserService**

```
public User getUserById(Long id) {

    return userRepository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("User not found"));
}
```

When we execute:

```
userService.getUserById(1L);
```

Internally, the service calls:

```
userRepository.findById(1L);
```

Because `userRepository` is a mock object, Mockito intercepts this call.

### **2. Inside the test case**

```
@Test
void testGetUserById() {

    // Arrange: Define mock behavior
    User user = new User();
    user.setId(1L);
    user.setName("Saurabh");

    when(userRepository.findById(1L))
            .thenReturn(Optional.of(user));

    // Act: Call the service method
    User result = userService.getUserById(1L);

    // Assert: Verify the result
    assertNotNull(result);
    assertEquals("Saurabh", result.getName());

    // Verify: Check repository interaction
    verify(userRepository, times(1)).findById(1L);
}
```

### **3. Understand the execution flow**

**Test method**

`userService.getUserById(1L)`

Calls internally

**UserService**

`userRepository.findById(1L)`

Mockito intercepts the call

**Mock UserRepository**

Returns `Optional.of(user)` as configured by `when().thenReturn()`.

**Finally, verify() checks the interaction history:**

`verify(userRepository, times(1)).findById(1L);`



PASS

&#x20;If the method was called exactly once.



### **4. What if the service never calls the repository?**

Suppose someone accidentally removes the repository call from `getUserById()`.

```
public User getUserById(Long id) {
    return new User();
}
```

Now execute:

```
userService.getUserById(1L);

verify(userRepository, times(1)).findById(1L);
```



FAIL

&#x20;Mockito throws an assertion error because `findById()` was never called.



### **5. Common verify() variations**

```
// Verify method called exactly once
verify(userRepository, times(1)).findById(1L);

// Verify method called at least once
verify(userRepository, atLeastOnce()).findById(1L);

// Verify method called at most twice
verify(userRepository, atMost(2)).findById(1L);

// Verify method never called
verify(userRepository, never()).deleteById(1L);

// Verify method called exactly twice
verify(userRepository, times(2)).findById(1L);
```

**Remember this simple distinction:**

- `when().thenReturn()` → Defines what a mock should return when called.
- `verify()` → Checks whether the mock method was actually called.
- `assertEquals()` → Checks whether the returned result is correct.

This is the difference between **testing the output** and **testing interactions between objects**.
