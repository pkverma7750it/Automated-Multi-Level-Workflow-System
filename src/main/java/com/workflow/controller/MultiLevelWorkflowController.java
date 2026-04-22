package com.workflow.controller;

import com.workflow.entity.WorkflowEntity;
import com.workflow.entity.TaskEntity;
import com.workflow.dto.TaskWithWorkflowDTO;
import com.workflow.service.MultiLevelWorkflowService;
import com.workflow.repository.TaskRepository;
import com.workflow.config.ApprovalLevelConfig;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/multi-workflows")
public class MultiLevelWorkflowController {
    
    private final MultiLevelWorkflowService workflowService;
    private final ApprovalLevelConfig approvalConfig;
    private final TaskRepository taskRepository;
    
    public MultiLevelWorkflowController(MultiLevelWorkflowService workflowService,
                                         ApprovalLevelConfig approvalConfig,
                                         TaskRepository taskRepository) {
        this.workflowService = workflowService;
        this.approvalConfig = approvalConfig;
        this.taskRepository = taskRepository;
    }
    
    @GetMapping("/types")
    public ResponseEntity<Map<String, Object>> getWorkflowTypes() {
        Map<String, Object> response = new HashMap<>();
        response.put("types", approvalConfig.getAvailableWorkflowTypes());
        response.put("description", Map.of(
            "expense", "Multi-level expense approval",
            "contract", "Contract approval with legal review",
            "simple", "Single-level approval",
            "hr", "HR approval workflow"
        ));
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/start")
    public ResponseEntity<WorkflowEntity> startWorkflow(@RequestBody MultiLevelStartRequest request) {
        WorkflowEntity workflow = workflowService.createWorkflow(
            request.getDocumentName(),
            request.getDocumentType(),
            request.getWorkflowType(),
            request.getAmount(),
            request.getInitiatedBy()
        );
        return ResponseEntity.ok(workflow);
    }
    
    @PostMapping("/tasks/{taskId}/approve")
    public ResponseEntity<Map<String, Object>> approveTask(
            @PathVariable String taskId,
            @RequestBody MultiLevelApprovalRequest request) {
        TaskEntity task = workflowService.approveTask(taskId, request.getUserId(), request.getComments());
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Task approved successfully");
        response.put("taskId", taskId);
        response.put("status", task.getStatus());
        response.put("workflowId", task.getWorkflow().getId());
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/tasks/{taskId}/reject")
    public ResponseEntity<Map<String, Object>> rejectTask(
            @PathVariable String taskId,
            @RequestBody MultiLevelApprovalRequest request) {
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
    public ResponseEntity<List<TaskWithWorkflowDTO>> getPendingTasks() {
        List<TaskEntity> tasks = taskRepository.findAllPendingTasksWithWorkflow();
        List<TaskWithWorkflowDTO> dtos = new ArrayList<>();
        for (TaskEntity task : tasks) {
            dtos.add(new TaskWithWorkflowDTO(task));
        }
        return ResponseEntity.ok(dtos);
    }
}

class MultiLevelStartRequest {
    private String documentName;
    private String documentType;
    private String workflowType;
    private Double amount;
    private String initiatedBy;
    
    public String getDocumentName() { return documentName; }
    public void setDocumentName(String documentName) { this.documentName = documentName; }
    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }
    public String getWorkflowType() { return workflowType; }
    public void setWorkflowType(String workflowType) { this.workflowType = workflowType; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public String getInitiatedBy() { return initiatedBy; }
    public void setInitiatedBy(String initiatedBy) { this.initiatedBy = initiatedBy; }
}

class MultiLevelApprovalRequest {
    private String userId;
    private String comments;
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
}
