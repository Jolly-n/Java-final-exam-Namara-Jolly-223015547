package com.securitysystem.models;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;

public class User {
    private int userId;
    private String username;
    private String passwordHash;
    private String email;
    private String fullName;
    private String role;
    private String department;
    private String phone;
    private boolean isActive;
    private int failedLoginAttempts;
    private Date lastPasswordChange;
    private Date createdAt;
    private Date lastLogin;
    
    // Constructors
    public User() {
        this.isActive = true;
        this.createdAt = new Date();
        this.failedLoginAttempts = 0;
    }
    
    public User(String username, String passwordHash, String email, String fullName, String role) {
        this();
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
    }
    
    // Getters and Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    public int getFailedLoginAttempts() { return failedLoginAttempts; }
    public void setFailedLoginAttempts(int failedLoginAttempts) { this.failedLoginAttempts = failedLoginAttempts; }
    
    public Date getLastPasswordChange() { return lastPasswordChange; }
    public void setLastPasswordChange(Date lastPasswordChange) { this.lastPasswordChange = lastPasswordChange; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    
    public Date getLastLogin() { return lastLogin; }
    public void setLastLogin(Date lastLogin) { this.lastLogin = lastLogin; }
    
    // Set last login from Timestamp (for database results)
    public void setLastLoginFromTimestamp(Timestamp timestamp) {
        if (timestamp != null) {
            this.lastLogin = new Date(timestamp.getTime());
        }
    }
    
    // Set created at from Timestamp (for database results)
    public void setCreatedAtFromTimestamp(Timestamp timestamp) {
        if (timestamp != null) {
            this.createdAt = new Date(timestamp.getTime());
        }
    }
    
    // Utility methods
    public String getFormattedCreatedAt() {
        if (createdAt == null) return "N/A";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(createdAt);
    }
    
    public String getFormattedLastLogin() {
        if (lastLogin == null) return "Never";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(lastLogin);
    }
    
    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", role='" + role + '\'' +
                ", isActive=" + isActive +
                '}';
    }
}