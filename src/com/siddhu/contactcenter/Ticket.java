package com.siddhu.contactcenter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Ticket {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final int id;
    private final String customerName;
    private final String issueDescription;
    private final Priority priority;
    private Status status;
    private Agent assignedAgent;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Ticket(int id, String customerName, String issueDescription, Priority priority) {
        this.id = id;
        this.customerName = customerName;
        this.issueDescription = issueDescription;
        this.priority = priority;
        this.status = Status.OPEN;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public int getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    public Priority getPriority() {
        return priority;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public Agent getAssignedAgent() {
        return assignedAgent;
    }

    public void setAssignedAgent(Agent assignedAgent) {
        this.assignedAgent = assignedAgent;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public String toString() {
        String agentInfo = (assignedAgent == null) ? "Unassigned" : assignedAgent.getName();
        return String.format(
                "Ticket#%d | %-8s | %-10s | Customer: %-15s | Agent: %-12s | Issue: %s | Created: %s",
                id, priority, status, customerName, agentInfo, issueDescription,
                createdAt.format(FORMATTER)
        );
    }
}
