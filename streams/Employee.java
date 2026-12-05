package streams;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class  Employee {
    int empId;
    String name;
    String dept;
    double salary;

    public Employee(int empId, String name, String dept, double salary) {
        this.empId = empId;
        this.name = name;
        this.dept = dept;
        this.salary = salary;
    }

    public int getEmpId() {
        return empId;
    }

    public String getName() {
        return name;
    }

    public String getDept() {
        return dept;
    }

    public double getSalary() {
        return salary;
    }

    static void main() {
        Employee e1 = new Employee(101, "Joy", "IT", 10);
        Employee e2 = new Employee(102, "John", "IT", 20);
        Employee e3 = new Employee(103, "Jack", "IT", 30);
        Employee e4 = new Employee(104, "Macky", "HR", 5);
        Employee e5 = new Employee(105, "Martin", "HR", 6);
        Employee e6 = new Employee(106, "Moly", "HR", 7);
        Employee e7 = new Employee(107, "Katty", "Dev", 20);
        Employee e8 = new Employee(108, "Katrina", "Dev", 30);
        Employee e9 = new Employee(109, "Kim", "Dev", 40);

        List<Employee> employeeList = List.of(e1, e2, e3, e4, e5, e6, e7, e8, e9);

        // Find employee from each dept with highest salary
        Map<String, Optional<String>> collect = employeeList.stream()
                .collect(Collectors.groupingBy(Employee::getDept, Collectors.collectingAndThen(
                        Collectors.toList(),
                        empList -> empList.stream()
                                .max((em1, em2) -> (int) (em1.getSalary() - em2.getSalary()))
                                .map(employee -> employee.getName() + " " + employee.getSalary())
                )));
        System.out.println(collect);

        // employee with second highest Salary From Each Dept
        Map<String, Optional<String>> collect1 = employeeList.stream()
                .collect(Collectors.groupingBy(Employee::getDept, Collectors.collectingAndThen(
                        Collectors.toList(),
                        empList -> empList.stream()
                                .sorted((em1, em2) -> (int) (em2.getSalary() - em1.getSalary()))
                                .skip(1)
                                .findFirst()
                                .map(employee -> employee.getName() + " " + employee.getSalary())
                )));
        System.out.println(collect1);

        // employees from each department with more than average salary
        Map<String, List<String>> collect2 = employeeList.stream()
                .collect(Collectors.groupingBy(Employee::getDept, Collectors.collectingAndThen(
                        Collectors.toList(),
                        empList -> {
                            double avgSalary = empList.stream().map(Employee::getSalary).mapToDouble(num -> num).average().getAsDouble();
                            List<String> list = empList.stream()
                                    .filter(employee -> employee.getSalary() > avgSalary)
                                    .map(employee -> employee.getName() + " " + employee.getSalary())
                                    .toList();
                            return list;
                        }
                )));
        System.out.println(collect2);
    }
}
