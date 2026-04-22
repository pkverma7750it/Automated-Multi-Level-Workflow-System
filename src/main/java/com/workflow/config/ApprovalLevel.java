package com.workflow.config;

public class ApprovalLevel {
    private int level;
    private String name;
    private String role;
    private double minAmount;
    private double maxAmount;
    private int priority;
    
    public ApprovalLevel(int level, String name, String role, double minAmount, double maxAmount, int priority) {
        this.level = level;
        this.name = name;
        this.role = role;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
        this.priority = priority;
    }
    
    public int getLevel() { return level; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public double getMinAmount() { return minAmount; }
    public double getMaxAmount() { return maxAmount; }
    public int getPriority() { return priority; }
}
