package com.workflow.service;

import com.workflow.entity.WorkflowEntity;
import com.workflow.entity.TaskEntity;
import com.workflow.repository.WorkflowRepository;
import com.workflow.repository.TaskRepository;
import com.workflow.config.ApprovalLevelConfig;
import com.workflow.config.ApprovalLevel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class MultiLevelWorkflowService {
    
    private final WorkflowRepository workflowRepository;
    private final TaskRepository taskRepository;
    private final ApprovalLevelConfig approvalConfig;
    private final EmailService emailService;
    
    public MultiLevelWorkflowService(WorkflowRepository workflowRepository, 
                                      TaskRepository taskRepository,
                                      ApprovalLevelConfig approvalConfig,
                                      EmailService emailService) {
        this.workflowRepository = workflowRepository;
        this.taskRepository = taskRepository;
        this.approvalConfig = approvalConfig;
        this.emailService = emailService;
    }
    
    @Transactional
    public WorkflowEntity createWorkflow(String documentName, String documentType, 
                                          String workflowType, Double amount, 
                                          String initiatedBy) {
        WorkflowEntity workflow = new WorkflowEntity();
        workflow.setDocumentName(documentName);
        workflow.setDocumentType(documentType);
        workflow.setWorkflowType(workflowType);
        workflow.setAmount(amount);
        workflow.setInitiatedBy(initiatedBy);
        workflow.setStatus("IN_PROGRESS");
        workflow.setCurrentLevel(0);
        
        List<ApprovalLevel> levels = approvalConfig.getWorkflowLevels(workflowType);
        workflow.setTotalLevels(levels.size());
        
        WorkflowEntity saved = workflowRepository.save(workflow);
        
        // Create first task
        TaskEntity task = new TaskEntity();
        task.setTaskId(UUID.randomUUID().toString());
        task.setName("Manager Approval");
        task.setStatus("PENDING");
        task.setAssignee("manager@company.com");
        task.setApproverRole("manager");
        task.setLevel(1);
        task.setWorkflow(saved);
        taskRepository.save(task);
        
        // Send email notification
        emailService.sendTaskAssignedEmail(task, saved);
        
        return saved;
    }
    
    @Transactional
    public TaskEntity approveTask(String taskId, String userId, String comments) {
        TaskEntity task = taskRepository.findByTaskId(taskId)
            .orElseThrow(() -> new RuntimeException("Task not found: " + taskId));
        
        task.setStatus("APPROVED");
        task.setApprovedBy(userId);
        task.setApprovedAt(LocalDateTime.now());
        task.setComments(comments);
        taskRepository.save(task);
        
        WorkflowEntity workflow = task.getWorkflow();
        
        // Send approval notification
        emailService.sendTaskApprovedEmail(task, workflow, userId);
        
        int nextLevel = task.getLevel();
        
        if (nextLevel < workflow.getTotalLevels()) {
            // Create next level task
            TaskEntity nextTask = new TaskEntity();
            nextTask.setTaskId(UUID.randomUUID().toString());
            
            if (nextLevel == 1) nextTask.setName("Director Approval");
            else if (nextLevel == 2) nextTask.setName("VP Finance Approval");
            else if (nextLevel == 3) nextTask.setName("Finance Processing");
            
            nextTask.setStatus("PENDING");
            nextTask.setAssignee(getAssigneeForLevel(nextLevel));
            nextTask.setApproverRole(getRoleForLevel(nextLevel));
            nextTask.setLevel(nextLevel + 1);
            nextTask.setWorkflow(workflow);
            taskRepository.save(nextTask);
            
            // Send email for next task
            emailService.sendTaskAssignedEmail(nextTask, workflow);
        } else {
            workflow.setStatus("APPROVED");
            workflow.setCompletedAt(LocalDateTime.now());
            workflowRepository.save(workflow);
            emailService.sendWorkflowCompletedEmail(workflow);
        }
        
        return task;
    }
    
    @Transactional
    public TaskEntity rejectTask(String taskId, String userId, String comments) {
        TaskEntity task = taskRepository.findByTaskId(taskId)
            .orElseThrow(() -> new RuntimeException("Task not found: " + taskId));
        
        task.setStatus("REJECTED");
        task.setApprovedBy(userId);
        task.setApprovedAt(LocalDateTime.now());
        task.setComments(comments);
        taskRepository.save(task);
        
        WorkflowEntity workflow = task.getWorkflow();
        workflow.setStatus("REJECTED");
        workflow.setCompletedAt(LocalDateTime.now());
        workflowRepository.save(workflow);
        
        // Send rejection notification
        emailService.sendTaskRejectedEmail(task, workflow, userId);
        
        return task;
    }
    
    private String getAssigneeForLevel(int level) {
        switch (level) {
            case 1: return "director@company.com";
            case 2: return "vp.finance@company.com";
            case 3: return "finance@company.com";
            default: return "approver@company.com";
        }
    }
    
    private String getRoleForLevel(int level) {
        switch (level) {
            case 1: return "director";
            case 2: return "vp_finance";
            case 3: return "finance";
            default: return "approver";
        }
    }
    
    public List<WorkflowEntity> getAllWorkflows() {
        return workflowRepository.findAll();
    }
    
    public WorkflowEntity getWorkflow(Long id) {
        return workflowRepository.findById(id).orElse(null);
    }
    
    public List<TaskEntity> getAllPendingTasks() {
        return taskRepository.findByStatus("PENDING");
    }
}
