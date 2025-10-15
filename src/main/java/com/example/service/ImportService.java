package com.example.service;

import com.example.model.Employee;
import com.example.model.ImportSummary;
import com.example.model.Position;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ImportService {
    private final EmployeeService employeeService;

    public ImportService(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    public ImportSummary importFromCsv(String filePath) {
        List<String> errors = new ArrayList<>();
        Integer importedCount = 0;

        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            List<String[]> allRows = reader.readAll();

            // Skip header
            for (int i = 1; i < allRows.size(); i++) {
                String[] row = allRows.get(i);
                Integer lineNumber = i + 1; // +1 actual csv line number

                // Skip empty rows
                if (row == null || row.length == 0) {
                    continue;
                }

                // skip rows where all cells are blank (handles OpenCSV's single-empty-field for blank lines)
                boolean allBlank = true;
                for (String cell : row) {
                    if (cell != null && !cell.trim().isEmpty()) {
                        allBlank = false;
                        break;
                    }
                }

                if (allBlank) {
                    continue;
                }

                // Validate row length
                if (row.length != 6) {
                    errors.add("Line " + lineNumber + ": Insufficient columns (expected 6)");
                    continue;
                }

                String name = row[0];
                String surname = row[1];
                String email = row[2];
                String company = row[3];

                // Validate position
                Position position;
                try {
                    position = Position.valueOf(row[4].trim().toUpperCase().replace(' ', '_'));
                } catch (IllegalArgumentException e) {
                    errors.add("Line " + lineNumber + ": Invalid position for employee");
                    continue;
                }

                // Validate salary
                Double salary;
                try {
                    salary = Double.parseDouble(row[5]);
                    if (salary < 0) {
                        errors.add("Line " + lineNumber + ": Salary cannot be negative");
                        continue;
                    }
                } catch (NumberFormatException e) {
                    errors.add("Line " + lineNumber + ": Invalid salary format (expected numeric)");
                    continue;
                }

                Employee employee = new Employee(name, surname, email, company, position, salary);
                employeeService.addEmployee(employee);
                importedCount++;
            }
        } catch (IOException | CsvException e) {
            throw new RuntimeException(e);
        }

        return new ImportSummary(importedCount, errors);
    }
}
