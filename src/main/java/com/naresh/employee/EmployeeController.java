package com.naresh.employee;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class EmployeeController {

    @GetMapping("/api/employee")
    public Map<String, Object> getEmployee() {

        Map<String, Object> employee = new HashMap<>();

        employee.put("id", 101);
        employee.put("name", "Naresh");
        employee.put("department", "DevOps");

        return employee;
    }
}