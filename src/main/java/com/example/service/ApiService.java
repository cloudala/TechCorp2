package com.example.service;

import com.example.exception.ApiException;
import com.example.model.Employee;
import com.example.model.Position;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class ApiService {
    private final EmployeeService employeeService;

    public ApiService(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    public List<Employee> fetchEmployeesFromApi(String apiAddress) throws IOException, InterruptedException, ApiException {
        HttpClient httpClient = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiAddress))
                .GET()
                .build();

        HttpResponse<String> response = httpClient
                .send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            Gson gson = new Gson();
            JsonArray employeesJson = gson.fromJson(response.body(), JsonArray.class);
            // List<Employee> employees = new ArrayList<>();

            for (JsonElement employeeJson : employeesJson) {
                JsonObject employeeJsonObject = employeeJson.getAsJsonObject();
                String fullName = employeeJsonObject.get("name").getAsString();
                String name = fullName.split(" ")[0];
                String surname = fullName.split(" ")[1];
                String email = employeeJsonObject.get("email").getAsString();
                String company = employeeJsonObject.getAsJsonObject("company").get("name").getAsString();
                Position position = Position.PROGRAMISTA;
                Double salary = 8000.0;
                Employee employee = new Employee(name, surname, email, company, position, salary);
                // employees.add(employee);
                employeeService.addEmployee(employee); // Save employees to global list
            }
            return employeeService.getAllEmployees();
        } else {
            throw new ApiException("HTTP error: " + response.statusCode());
        }
    }
}
