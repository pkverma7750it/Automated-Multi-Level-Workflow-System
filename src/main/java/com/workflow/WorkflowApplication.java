package com.workflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import javax.sql.DataSource;
import java.sql.Connection;
import java.util.Map;
import java.util.HashMap;
import java.time.LocalDateTime;

@SpringBootApplication
@RestController
@RequestMapping("/api")
public class WorkflowApplication {
    
    @Autowired
    private DataSource dataSource;
    
    public static void main(String[] args) {
        SpringApplication.run(WorkflowApplication.class, args);
        System.out.println("\n" +
            "╔══════════════════════════════════════════════════════════════╗\n" +
            "║     WORKFLOW SYSTEM WITH EMAIL NOTIFICATIONS!               ║\n" +
            "║                                                              ║\n" +
            "║     📍 API: http://localhost:8080/api                       ║\n" +
            "║     ❤️  Health: http://localhost:8080/api/health            ║\n" +
            "║     📧 Email notifications enabled                          ║\n" +
            "║     💾 Multi-level workflows with persistence               ║\n" +
            "╚══════════════════════════════════════════════════════════════╝\n");
    }
    
    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "UP");
        status.put("timestamp", LocalDateTime.now().toString());
        status.put("javaVersion", System.getProperty("java.version"));
        status.put("features", "Multi-level approvals, Email notifications, Database persistence");
        
        try (Connection conn = dataSource.getConnection()) {
            status.put("database", "Connected to PostgreSQL");
        } catch (Exception e) {
            status.put("database", "Error: " + e.getMessage());
        }
        
        return status;
    }
}
