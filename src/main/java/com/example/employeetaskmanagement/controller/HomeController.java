package com.example.employeetaskmanagement.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, Object> home() {
        return Map.of(
                "message", "Employee Task Management API is running",
                "version", "v1",
                "endpoints", Map.of(
                        "departments", "/api/departments",
                        "employees", "/api/employees",
                        "tasks", "/api/tasks",
                        "h2Console", "/h2-console"
                )
        );
    }
}
