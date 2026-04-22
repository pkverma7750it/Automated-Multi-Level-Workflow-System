package com.workflow.config;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class ApprovalLevelConfig {
    
    private Map<String, List<ApprovalLevel>> workflows = new HashMap<>();
    
    public ApprovalLevelConfig() {
        // Expense Approval Workflow
        List<ApprovalLevel> expenseLevels = Arrays.asList(
            new ApprovalLevel(1, "Manager Approval", "manager", 0, 50000, 2),
            new ApprovalLevel(2, "Director Approval", "director", 50000, 200000, 3),
            new ApprovalLevel(3, "VP Finance Approval", "vp_finance", 200000, 1000000, 4),
            new ApprovalLevel(4, "Finance Processing", "finance", 0, 1000000, 1)
        );
        workflows.put("expense", expenseLevels);
        
        // Contract Approval Workflow
        List<ApprovalLevel> contractLevels = Arrays.asList(
            new ApprovalLevel(1, "Legal Review", "legal", 0, 0, 2),
            new ApprovalLevel(2, "Manager Approval", "manager", 0, 0, 3),
            new ApprovalLevel(3, "Contract Sign-off", "signatory", 0, 0, 1)
        );
        workflows.put("contract", contractLevels);
        
        // Simple Approval Workflow
        List<ApprovalLevel> simpleLevels = Arrays.asList(
            new ApprovalLevel(1, "Single Approval", "approver", 0, 0, 1)
        );
        workflows.put("simple", simpleLevels);
        
        // HR Approval Workflow
        List<ApprovalLevel> hrLevels = Arrays.asList(
            new ApprovalLevel(1, "HR Review", "hr", 0, 0, 2),
            new ApprovalLevel(2, "Department Head", "dept_head", 0, 0, 3),
            new ApprovalLevel(3, "HR Director", "hr_director", 0, 0, 1)
        );
        workflows.put("hr", hrLevels);
    }
    
    public List<ApprovalLevel> getWorkflowLevels(String workflowType) {
        return workflows.getOrDefault(workflowType, workflows.get("simple"));
    }
    
    public List<String> getAvailableWorkflowTypes() {
        return new ArrayList<>(workflows.keySet());
    }
}
