package com.securitysystem.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Log {
    private int logId;
    private Integer userId;
    private String actionType;
    private String actionDescription;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime createdAt;
    
    // Constructors
    public Log() {}
    
    public Log(Integer userId, String actionType, String actionDescription) {
        this.userId = userId;
        this.actionType = actionType;
        this.actionDescription = actionDescription;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public int getLogId() { return logId; }
    public void setLogId(int logId) { this.logId = logId; }
    
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    
    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }
    
    public String getActionDescription() { return actionDescription; }
    public void setActionDescription(String actionDescription) { this.actionDescription = actionDescription; }
    
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    // Utility methods
    public String getFormattedCreatedAt() {
        if (createdAt == null) return "N/A";
        return createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    @Override
    public String toString() {
        return createdAt.format(DateTimeFormatter.ofPattern("HH:mm:ss")) + 
               " - " + actionType + ": " + actionDescription;
    }
}