package com.workflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.time.LocalDateTime;

@SpringBootApplication
@RestController
public class WorkflowApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(WorkflowApplication.class, args);
        System.out.println("=== Workflow System Started ===");
        System.out.println("API available at: http://localhost:8080");
        System.out.println("Health check: http://localhost:8080/health");
    }
    
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
            "status", "UP",
            "timestamp", LocalDateTime.now().toString(),
            "docker", isDockerAvailable() ? "connected" : "disconnected"
        );
    }
    
    private boolean isDockerAvailable() {
        try {
            return java.lang.Runtime.getRuntime().exec("docker ps").waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }
}
