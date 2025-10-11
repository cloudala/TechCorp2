package com.example;

import com.example.model.Employee;
import com.example.model.Position;
import com.example.service.EmployeeService;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        EmployeeService employeeService = new EmployeeService();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("Choose an option:");
            System.out.println("1. List all employees");
            System.out.println("2. Add new employee");
            System.out.println("3. Get employees by company");
            System.out.println("4. Sort employees by surname");
            System.out.println("5. Group employees by position");
            System.out.println("6. Count employees by position");
            System.out.println("7. Calculate average salary");
            System.out.println("8. Get employee with highest salary");
            System.out.println("0. Exit");
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1 -> System.out.println(employeeService.getAllEmployees());
                case 2 -> {
                    System.out.println("Enter first name:");
                    String firstName = scanner.nextLine();
                    System.out.println("Enter last name:");
                    String lastName = scanner.nextLine();
                    System.out.println("Enter email:");
                    String email = scanner.nextLine();
                    System.out.println("Enter company:");
                    String company = scanner.nextLine();
                    System.out.println("Enter position (PREZES, WICEPREZES, MANAGER, PROGRAMISTA, STAZYSTA):");
                    Position position = null;
                    while (position == null) {
                        String posInput = scanner.nextLine().toUpperCase();
                        try {
                            position = Position.valueOf(posInput);
                        } catch (IllegalArgumentException e) {
                            System.out.println("Invalid position. Please enter one of: PREZES, WICEPREZES, MANAGER, PROGRAMISTA, STAZYSTA");
                        }
                    }

                    System.out.println("Enter salary:");
                    while (!scanner.hasNextDouble()) {
                        System.out.println("Invalid input. Please enter a valid number for salary:");
                        scanner.nextLine(); // discard invalid input
                    }
                    Double salary = scanner.nextDouble();
                    scanner.nextLine();
                    Employee newEmployee = new Employee(firstName, lastName, email, company, position, salary);
                    employeeService.addEmployee(newEmployee);
                }
                case 3 -> {
                    System.out.println("Enter company name:");
                    String company = scanner.nextLine();
                    System.out.println(employeeService.getEmployeesByCompany(company));
                }
                case 4 -> System.out.println(employeeService.sortEmployeesBySurname());
                case 5 -> System.out.println(employeeService.groupEmployeesByPosition());
                case 6 -> System.out.println(employeeService.countEmployeesByPosition());
                case 7 -> System.out.println("Average salary: " + employeeService.calculateAverageSalary());
                case 8 -> employeeService.getEmployeeWithHighestSalary()
                        .ifPresentOrElse(employee -> System.out.println("Employee with highest salary: " + employee),
                                () -> System.out.println("No employees found"));
                case 0 -> running = false;
            }
        }
        scanner.close();
    }
}