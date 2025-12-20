package com.securitysystem.models;

import java.time.LocalDateTime;

public class AccessControl {
    private int accessControlId;
    private String accessPointName;
    private String location;
    private String accessLevel;
    private String status;
    private LocalDateTime lastAccessed;
    private LocalDateTime createdAt;
    
    // Getters and Setters
    public int getAccessControlId() { return accessControlId; }
    public void setAccessControlId(int accessControlId) { this.accessControlId = accessControlId; }
    
    public String getAccessPointName() { return accessPointName; }
    public void setAccessPointName(String accessPointName) { this.accessPointName = accessPointName; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getAccessLevel() { return accessLevel; }
    public void setAccessLevel(String accessLevel) { this.accessLevel = accessLevel; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getLastAccessed() { return lastAccessed; }
    public void setLastAccessed(LocalDateTime lastAccessed) { this.lastAccessed = lastAccessed; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}