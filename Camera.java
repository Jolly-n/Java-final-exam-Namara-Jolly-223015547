package com.securitysystem.models;

import java.util.Date;

public class Camera {
    private int cameraId;
    private String cameraName;
    private String location;
    private String status; // Active, Inactive, Maintenance
    private Date createdAt;
    
    // Constructors
    public Camera() {}
    
    public Camera(int cameraId, String cameraName, String location, String status, Date createdAt) {
        this.cameraId = cameraId;
        this.cameraName = cameraName;
        this.location = location;
        this.status = status;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public int getCameraId() {
        return cameraId;
    }
    
    public void setCameraId(int cameraId) {
        this.cameraId = cameraId;
    }
    
    public String getCameraName() {
        return cameraName;
    }
    
    public void setCameraName(String cameraName) {
        this.cameraName = cameraName;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Date getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public String toString() {
        return cameraName + " (" + location + ") - " + status;
    }
}