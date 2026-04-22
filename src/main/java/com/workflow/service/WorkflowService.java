package com.workflow.service;

import com.workflow.entity.WorkflowEntity;
import com.workflow.entity.TaskEntity;
import com.workflow.repository.WorkflowRepository;
import com.workflow.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class WorkflowService {
    
    private final WorkflowRepository workflowRepository;
    private final TaskRepository taskRepository;
    
    // Explicit constructor
    public WorkflowService(WorkflowRepository workflowRepository, TaskRepository taskRepository) {
        this.workflowRepository = workflowRepository;
        this.taskRepository = taskRepository;
    }
    
    @Transactional
    public WorkflowEntity createWorkflow(String documentName, String documentType, String initiatedBy) {
        WorkflowEntity workflow = new WorkflowEntity();
        workflow.setDocumentName(documentName);
        workflow.setDocumentType(documentType);
        workflow.setInitiatedBy(initiatedBy);
        workflow.setStatus("PENDING");
        
        WorkflowEntity saved = workflowRepository.save(workflow);
        
        // Create initial task
        TaskEntity task = new TaskEntity();
        task.setTaskId(UUID.randomUUID().toString());
        task.setName("Manager Approval");
        task.setStatus("PENDING");
        task.setAssignee("manager@company.com");
        task.setWorkflow(saved);
        taskRepository.save(task);
        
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
        workflow.setStatus("APPROVED");
        workflow.setCompletedAt(LocalDateTime.now());
        workflowRepository.save(workflow);
        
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
        
        return task;
    }
    
    public List<WorkflowEntity> getAllWorkflows() {
        return workflowRepository.findAll();
    }
    
    public WorkflowEntity getWorkflow(Long id) {
        return workflowRepository.findById(id).orElse(null);
    }
    
    public List<TaskEntity> getPendingTasks() {
        return taskRepository.findByStatus("PENDING");
    }
}
