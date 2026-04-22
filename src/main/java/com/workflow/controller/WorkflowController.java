package com.workflow.controller;

import com.workflow.entity.WorkflowEntity;
import com.workflow.entity.TaskEntity;
import com.workflow.service.WorkflowService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/workflows")
public class WorkflowController {
    
    private final WorkflowService workflowService;
    
    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }
    
    @PostMapping("/start")
    public ResponseEntity<WorkflowEntity> startWorkflow(@RequestBody StartWorkflowRequest request) {
        WorkflowEntity workflow = workflowService.createWorkflow(
            request.getDocumentName(),
            request.getDocumentType(),
            request.getInitiatedBy()
        );
        return ResponseEntity.ok(workflow);
    }
    
    @PostMapping("/tasks/{taskId}/approve")
    public ResponseEntity<Map<String, Object>> approveTask(
            @PathVariable String taskId,
            @RequestBody ApprovalRequest request) {
        TaskEntity task = workflowService.approveTask(taskId, request.getUserId(), request.getComments());
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Task approved successfully");
        response.put("taskId", taskId);
        response.put("status", task.getStatus());
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/tasks/{taskId}/reject")
    public ResponseEntity<Map<String, Object>> rejectTask(
            @PathVariable String taskId,
            @RequestBody ApprovalRequest request) {
        TaskEntity task = workflowService.rejectTask(taskId, request.getUserId(), request.getComments());
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Task rejected");
        response.put("taskId", taskId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<List<WorkflowEntity>> getAllWorkflows() {
        return ResponseEntity.ok(workflowService.getAllWorkflows());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<WorkflowEntity> getWorkflow(@PathVariable Long id) {
        WorkflowEntity workflow = workflowService.getWorkflow(id);
        return workflow != null ? ResponseEntity.ok(workflow) : ResponseEntity.notFound().build();
    }
    
    @GetMapping("/tasks/pending")
    public ResponseEntity<List<TaskEntity>> getPendingTasks() {
        return ResponseEntity.ok(workflowService.getPendingTasks());
    }
}

// These classes are now only defined here to avoid duplication
class StartWorkflowRequest {
    private String documentName;
    private String documentType;
    private String initiatedBy;
    
    public String getDocumentName() { return documentName; }
    public void setDocumentName(String documentName) { this.documentName = documentName; }
    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }
    public String getInitiatedBy() { return initiatedBy; }
    public void setInitiatedBy(String initiatedBy) { this.initiatedBy = initiatedBy; }
}

class ApprovalRequest {
    private String userId;
    private String comments;
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
}
