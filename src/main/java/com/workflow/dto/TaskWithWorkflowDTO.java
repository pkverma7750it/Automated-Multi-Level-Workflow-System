package com.workflow.dto;

import com.workflow.entity.TaskEntity;
import com.workflow.entity.WorkflowEntity;
import java.time.LocalDateTime;

public class TaskWithWorkflowDTO {
    private Long id;
    private String taskId;
    private String name;
    private String status;
    private String assignee;
    private String approverRole;
    private Integer level;
    private Double amount;
    private LocalDateTime dueDate;
    private String approvedBy;
    private LocalDateTime approvedAt;
    private String comments;
    private WorkflowInfo workflow;
    
    public TaskWithWorkflowDTO(TaskEntity task) {
        this.id = task.getId();
        this.taskId = task.getTaskId();
        this.name = task.getName();
        this.status = task.getStatus();
        this.assignee = task.getAssignee();
        this.approverRole = task.getApproverRole();
        this.level = task.getLevel();
        this.amount = task.getAmount();
        this.dueDate = task.getDueDate();
        this.approvedBy = task.getApprovedBy();
        this.approvedAt = task.getApprovedAt();
        this.comments = task.getComments();
        
        if (task.getWorkflow() != null) {
            this.workflow = new WorkflowInfo(task.getWorkflow());
        }
    }
    
    // Getters
    public Long getId() { return id; }
    public String getTaskId() { return taskId; }
    public String getName() { return name; }
    public String getStatus() { return status; }
    public String getAssignee() { return assignee; }
    public String getApproverRole() { return approverRole; }
    public Integer getLevel() { return level; }
    public Double getAmount() { return amount; }
    public LocalDateTime getDueDate() { return dueDate; }
    public String getApprovedBy() { return approvedBy; }
    public LocalDateTime getApprovedAt() { return approvedAt; }
    public String getComments() { return comments; }
    public WorkflowInfo getWorkflow() { return workflow; }
    
    public static class WorkflowInfo {
        private Long id;
        private String documentName;
        private String documentType;
        private String status;
        private String initiatedBy;
        private Double amount;
        private Integer currentLevel;
        private Integer totalLevels;
        private LocalDateTime startedAt;
        
        public WorkflowInfo(WorkflowEntity workflow) {
            this.id = workflow.getId();
            this.documentName = workflow.getDocumentName();
            this.documentType = workflow.getDocumentType();
            this.status = workflow.getStatus();
            this.initiatedBy = workflow.getInitiatedBy();
            this.amount = workflow.getAmount();
            this.currentLevel = workflow.getCurrentLevel();
            this.totalLevels = workflow.getTotalLevels();
            this.startedAt = workflow.getStartedAt();
        }
        
        public Long getId() { return id; }
        public String getDocumentName() { return documentName; }
        public String getDocumentType() { return documentType; }
        public String getStatus() { return status; }
        public String getInitiatedBy() { return initiatedBy; }
        public Double getAmount() { return amount; }
        public Integer getCurrentLevel() { return currentLevel; }
        public Integer getTotalLevels() { return totalLevels; }
        public LocalDateTime getStartedAt() { return startedAt; }
    }
}
