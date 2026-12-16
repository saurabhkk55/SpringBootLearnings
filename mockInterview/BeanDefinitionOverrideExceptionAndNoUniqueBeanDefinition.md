`BeanDefinitionOverrideException` occurs in Spring when **two beans are registered with the same bean name**, and Spring is not allowed to override the existing bean definition.

It is primarily a **bean name conflict**, not a bean type conflict.

### **1. Example: Same bean name**

Suppose you have two configuration classes:

```
@Configuration
public class ConfigA {

    @Bean
    public Employee employee() {
        return new Employee("Rahul");
    }
}
```

```
@Configuration
public class ConfigB {

    @Bean
    public Employee employee() {
        return new Employee("Amit");
    }
}
```

Here:

- Both methods return the same type: `Employee`.
- Both methods have the same bean name: `employee`.
- Spring tries to register two beans with the same name.

BeanDefinitionOverrideException

By default, bean definition overriding is disabled in modern Spring Boot versions.

### **2. What if bean types are the same but names are different?**

```
@Configuration
public class ConfigA {

    @Bean
    public Employee employeeOne() {
        return new Employee("Rahul");
    }
}
```

```
@Configuration
public class ConfigB {

    @Bean
    public Employee employeeTwo() {
        return new Employee("Amit");
    }
}
```

Now:

| Bean name   | Bean type |
| ----------- | --------- |
| employeeOne | Employee  |
| employeeTwo | Employee  |

No BeanDefinitionOverrideException

However, if you inject `Employee` directly:

```
@Autowired
private Employee employee;
```

Spring may throw `NoUniqueBeanDefinitionException` because it finds two beans of the same type and doesn't know which one to inject.

### **3. How to resolve these exceptions?**

| Exception                       | Solution                                                |
| ------------------------------- | ------------------------------------------------------- |
| BeanDefinitionOverrideException | Give beans unique names or remove duplicate definitions |
| NoUniqueBeanDefinitionException | Use `@Qualifier` or `@Primary`                          |

Example using `@Qualifier`:

```
@Autowired
@Qualifier("employeeOne")
private Employee employee;
```

### **4. Interview-ready answer**

"BeanDefinitionOverrideException occurs when Spring tries to register multiple beans with the same bean name, and bean overriding is disabled. It is not necessary that both beans have the same type. If two beans have the same type but different names, Spring can register them successfully, but autowiring by type may cause NoUniqueBeanDefinitionException. We can resolve this using @Qualifier or @Primary."

**Remember this distinction:**

- Same bean name → `BeanDefinitionOverrideException`
- Same bean type, different names → `NoUniqueBeanDefinitionException` (when injection is ambiguous).
