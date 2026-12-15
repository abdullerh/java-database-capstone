package com.project.back_end.mvc;

import com.project.back_end.services.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

// MVC controller: returns Thymeleaf view names (not JSON)
@Controller
public class DashboardController {

    // Shared service that provides token validation
    @Autowired
    private Service service;

    // Admin dashboard: /adminDashboard/{token}
    @GetMapping("/adminDashboard/{token}")
    public String adminDashboard(@PathVariable String token) {
        // An empty result means the token is valid for the "admin" role
        Map<String, String> errors = service.validateToken(token, "admin").getBody();
        if (errors == null || errors.isEmpty()) {
            return "admin/adminDashboard"; // templates/admin/adminDashboard.html
        }
        return "redirect:/"; // invalid token: back to the login / role selection page
    }

    // Doctor dashboard: /doctorDashboard/{token}
    @GetMapping("/doctorDashboard/{token}")
    public String doctorDashboard(@PathVariable String token) {
        // An empty result means the token is valid for the "doctor" role
        Map<String, String> errors = service.validateToken(token, "doctor").getBody();
        if (errors == null || errors.isEmpty()) {
            return "doctor/doctorDashboard"; // templates/doctor/doctorDashboard.html
        }
        return "redirect:/";
    }
}
