package com.workflow.service;

import com.workflow.entity.WorkflowEntity;
import com.workflow.entity.TaskEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.internet.MimeMessage;
import java.time.format.DateTimeFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class EmailService {
    
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    
    @Value("${app.email.from:workflow-system@company.com}")
    private String fromEmail;
    
    @Value("${app.email.enabled:false}")
    private boolean emailEnabled;
    
    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }
    
    public void sendTaskAssignedEmail(TaskEntity task, WorkflowEntity workflow) {
        if (!emailEnabled) {
            log.info("Email disabled. Would send task assignment to: {}", task.getAssignee());
            return;
        }
        
        try {
            Context context = new Context();
            context.setVariable("assignee", task.getAssignee());
            context.setVariable("taskName", task.getName());
            context.setVariable("documentName", workflow.getDocumentName());
            context.setVariable("amount", workflow.getAmount() != null ? workflow.getAmount() : 0);
            context.setVariable("initiatedBy", workflow.getInitiatedBy());
            context.setVariable("dueDate", task.getDueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            context.setVariable("approveUrl", "http://localhost:3000/submit");
            
            String html = templateEngine.process("task-assigned", context);
            sendEmail(task.getAssignee(), "Approval Required: " + workflow.getDocumentName(), html);
            log.info("Task assignment email sent to: {}", task.getAssignee());
        } catch (Exception e) {
            log.error("Failed to send email: {}", e.getMessage());
        }
    }
    
    public void sendTaskApprovedEmail(TaskEntity task, WorkflowEntity workflow, String approvedBy) {
        if (!emailEnabled) return;
        
        try {
            Context context = new Context();
            context.setVariable("taskName", task.getName());
            context.setVariable("documentName", workflow.getDocumentName());
            context.setVariable("approvedBy", approvedBy);
            context.setVariable("comments", task.getComments());
            context.setVariable("nextLevel", task.getLevel() + 1);
            
            String html = templateEngine.process("task-approved", context);
            sendEmail(workflow.getInitiatedBy(), "Task Approved: " + workflow.getDocumentName(), html);
            log.info("Task approved email sent to: {}", workflow.getInitiatedBy());
        } catch (Exception e) {
            log.error("Failed to send email: {}", e.getMessage());
        }
    }
    
    public void sendTaskRejectedEmail(TaskEntity task, WorkflowEntity workflow, String rejectedBy) {
        if (!emailEnabled) return;
        
        try {
            Context context = new Context();
            context.setVariable("documentName", workflow.getDocumentName());
            context.setVariable("rejectedBy", rejectedBy);
            context.setVariable("comments", task.getComments());
            context.setVariable("initiatedBy", workflow.getInitiatedBy());
            
            String html = templateEngine.process("task-rejected", context);
            sendEmail(workflow.getInitiatedBy(), "Task Rejected: " + workflow.getDocumentName(), html);
            log.info("Task rejected email sent to: {}", workflow.getInitiatedBy());
        } catch (Exception e) {
            log.error("Failed to send email: {}", e.getMessage());
        }
    }
    
    public void sendWorkflowCompletedEmail(WorkflowEntity workflow) {
        if (!emailEnabled) return;
        
        try {
            Context context = new Context();
            context.setVariable("documentName", workflow.getDocumentName());
            context.setVariable("amount", workflow.getAmount() != null ? workflow.getAmount() : 0);
            context.setVariable("completedAt", workflow.getCompletedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            context.setVariable("totalLevels", workflow.getTotalLevels());
            
            String html = templateEngine.process("workflow-completed", context);
            sendEmail(workflow.getInitiatedBy(), "Workflow Completed: " + workflow.getDocumentName(), html);
            log.info("Workflow completed email sent to: {}", workflow.getInitiatedBy());
        } catch (Exception e) {
            log.error("Failed to send email: {}", e.getMessage());
        }
    }
    
    private void sendEmail(String to, String subject, String htmlContent) {
        if (to == null || to.isEmpty()) {
            log.warn("No recipient email address");
            return;
        }
        
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("Email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
