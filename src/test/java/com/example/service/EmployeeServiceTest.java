package com.example.service;

import com.example.model.Employee;
import com.example.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class EmployeeServiceTest {
    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService();
    }

    @Test
    @DisplayName("Getting a prepopulated list of employees")
    void shouldReturnAPrepopulatedListOfEmployees() {
        // Assert
        List<Employee> expectedEmployees = new ArrayList<>(Arrays.asList(
                new Employee("Jan", "Kowalski", "jan.kowalski@techcorp.com", "TechCorp", Position.MANAGER, 12000.0),
                new Employee("Anna", "Zawacka", "anna.zawacka@techcorp.com", "TechCorp", Position.PROGRAMISTA, 8500.0),
                new Employee("Joanna", "Nowak", "joanna.nowak@techcorp.com", "TechCorp", Position.PROGRAMISTA, 9000.0),
                new Employee("Robert", "Lewandowski", "robert.lewandowski@techcorp.com", "TechCorp", Position.PREZES, 25000.0),
                new Employee("Maria", "Wiśniewska", "maria.wisniewska@techcorp.com", "TechCorp", Position.MANAGER, 12000.0),
                new Employee("Piotr", "Kaczmarek", "piotr.kaczmarek@othercorp.com", "OtherCorp", Position.PROGRAMISTA, 8000.0),
                new Employee("Katarzyna", "Sikorska", "katarzyna.sikorska@techcorp.com", "TechCorp", Position.STAZYSTA, 3000.0),
                new Employee("Tomasz", "Grabowski", "tomasz.grabowski@othercorp.com", "OtherCorp", Position.WICEPREZES, 18000.0),
                new Employee("Ewa", "Nowicka", "ewa.nowicka@techcorp.com", "TechCorp", Position.PROGRAMISTA, 850.0),
                new Employee("Michał", "Wojcik", "michal.wojcik@othercorp.com", "OtherCorp", Position.MANAGER, 12000.0),
                new Employee("Paweł", "Lewicki", "pawel.lewicki@othercorp.com", "OtherCorp", Position.PROGRAMISTA, 8500.0),
                new Employee("Karolina", "Sadowska", "karolina.sadowska@techcorp.com", "TechCorp", Position.STAZYSTA, 300.0),
                new Employee("Mateusz", "Kowalczyk", "mateusz.kowalczyk@othercorp.com", "OtherCorp", Position.PROGRAMISTA, 8000.0),
                new Employee("Zofia", "Jankowska", "zofia.jankowska@techcorp.com", "TechCorp", Position.MANAGER, 12000.0),
                new Employee("Łukasz", "Mazur", "lukasz.mazur@othercorp.com", "OtherCorp", Position.WICEPREZES, 1800.0),
                new Employee("Natalia", "Pawlak", "natalia.pawlak@techcorp.com", "TechCorp", Position.PROGRAMISTA, 8500.0),
                new Employee("Krzysztof", "Wróblewski", "krzysztof.wroblewski@othercorp.com", "OtherCorp", Position.STAZYSTA, 3000.0),
                new Employee("Monika", "Kwiatkowska", "monika.kwiatkowska@techcorp.com", "TechCorp", Position.PROGRAMISTA, 9000.0)
        ));

        // Act
        List<Employee> employees = employeeService.getAllEmployees();

        // Assert
        assertEquals(employees, expectedEmployees);
    }

    @Test
    @DisplayName("Adding a new employee should work correctly")
    void shouldAddNewEmployee() {
        // Arrange
        Employee newEmployee = new Employee("Zofia", "Nowak", "zofia.nowak@techcorp.com", "TechCorp", Position.PROGRAMISTA, 9500.0);

        // Act
        employeeService.addEmployee(newEmployee);

        // Assert
        List<Employee> employees = employeeService.getAllEmployees();
        assertTrue(employees.contains(newEmployee));
    }

    @Test
    @DisplayName("Adding null should not add employee to the list and throw a NullPointerException")
    void shouldNotAddNullEmployee() {
        Employee newEmployee = null;
        Exception exception = assertThrows(NullPointerException.class, () -> employeeService.addEmployee(newEmployee));
        assertEquals("Employee cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Adding an employee with duplicate email should not add employee to the list")
    void shouldNotAddEmployeeWithDuplicateEmail() {
        // Arrange
        Employee duplicateEmployee = new Employee("Jan", "Kowalski", "jan.kowalski@techcorp.com", "TechCorp", Position.MANAGER, 12000.0);

        // Act
        employeeService.addEmployee(duplicateEmployee);

        List<Employee> employees = employeeService.getAllEmployees();
        long count = employees.stream()
                .filter(emp -> emp.getEmail().equalsIgnoreCase(duplicateEmployee.getEmail()))
                .count();

        // Assert
        assertEquals(1, count, "There should be only one employee with the given email");
    }

    @Test
    @DisplayName("Should return only employees from specified company")
    void shouldReturnEmployeesByCompany() {
        // Arrange
        String company = "TechCorp";

        // Act
        List<Employee> techCorpEmployees = employeeService.getEmployeesByCompany(company);

        // Assert
        assertTrue(techCorpEmployees.stream().allMatch(emp -> emp.getCompany().equalsIgnoreCase(company)));
    }

    @Test
    @DisplayName("Should return empty list when no employees from specified company")
    void shouldReturnEmptyListForNonExistentCompany() {
        // Arrange
        String company = "NonExistentCorp";
        // Act
        List<Employee> employees = employeeService.getEmployeesByCompany(company);
        // Assert
        assertTrue(employees.isEmpty());
    }

    @Test
    @DisplayName("Should sort employees by surname")
    void shouldSortEmployeesBySurname() {
        // Arrange
        // Act
        List<Employee> sortedEmployees = employeeService.sortEmployeesBySurname();
        // Assert
        assertEquals(sortedEmployees.stream()
                .map(Employee::getSurname)
                .sorted()
                .toList(),
                sortedEmployees.stream()
                        .map(Employee::getSurname)
                        .toList());
    }

    @Test
    @DisplayName("Should group MANAGER employees correctly")
    void shouldGroupManagersCorrectly() {
        Map<Position, List<Employee>> grouped = employeeService.groupEmployeesByPosition();

        List<Employee> managers = grouped.get(Position.MANAGER);
        assertTrue(managers.stream().allMatch(e -> e.getPosition() == Position.MANAGER));
    }

    @Test
    @DisplayName("Should calculate average salary correctly")
    void shouldCalculateAverageSalaryCorrectly() {
        double expected = employeeService.getAllEmployees()
                .stream().mapToDouble(Employee::getSalary).average().orElse(0.0);

        double actual = employeeService.calculateAverageSalary();

        assertEquals(expected, actual, 0.0001);
    }

    @Test
    @DisplayName("Should return 0 as average salary of empty employee list")
    void shouldReturnZeroAsAverageSalaryForEmptyEmployeeList() {
        // Arrange
        employeeService.clearEmployees();

        // Act
        double averageSalary = employeeService.calculateAverageSalary();

        // Assert
        assertEquals(0.0, averageSalary, 0.0001);
    }

    @Test
    @DisplayName("Should return employee with highest salary")
    void shouldReturnEmployeeWithHighestSalary() {
        // Arrange
        Optional<Employee> expectedHighestSalaryEmployee = employeeService.getAllEmployees()
                .stream()
                .max(Comparator.comparing(Employee::getSalary));

        // Act
        Optional<Employee> highestSalaryEmployee = employeeService.getEmployeeWithHighestSalary();

        assertEquals(expectedHighestSalaryEmployee, highestSalaryEmployee);
    }

    @Test
    @DisplayName("Should return Optional<Empty> if employee list is empty")
    void shouldReturnOptionalEmptyIfEmployeeListIsEmpty() {
        // Arrange
        employeeService.clearEmployees();

        // Act
        Optional<Employee> highestSalaryEmployee = employeeService.getEmployeeWithHighestSalary();

        // Assert
        assertTrue(highestSalaryEmployee.isEmpty());
    }

}
