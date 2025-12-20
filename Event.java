package com.securitysystem.models;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Event {
    private int eventId;
    private int referenceId;
    private String description;
    private Timestamp date;  // Changed from eventDate to match database column "Date"
    private String status;
    private String remarks;
    
    // Constructors
    public Event() {}
    
    public Event(int referenceId, String description, String status) {
        this.referenceId = referenceId;
        this.description = description;
        this.status = status;
        this.date = new Timestamp(System.currentTimeMillis());
    }
    
    // Getters and Setters
    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }
    
    public int getReferenceId() { return referenceId; }
    public void setReferenceId(int referenceId) { this.referenceId = referenceId; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    // This matches the database column "Date"
    public Timestamp getDate() { return date; }
    public void setDate(Timestamp date) { this.date = date; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    
    // Utility methods for UI convenience
    public boolean isPending() {
        return "Pending".equalsIgnoreCase(status);
    }
    
    public boolean isInProgress() {
        return "In Progress".equalsIgnoreCase(status);
    }
    
    public boolean isResolved() {
        return "Resolved".equalsIgnoreCase(status);
    }
    
    public String getFormattedDate() {
        if (date == null) return "N/A";
        LocalDateTime localDateTime = date.toLocalDateTime();
        return localDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    // Status color method (for UI)
    public String getStatusColor() {
        if (status == null) return "#6c757d"; // Gray for null
        
        switch (status.toUpperCase()) {
            case "PENDING": return "#dc3545";     // Red
            case "IN PROGRESS": return "#ffc107"; // Yellow
            case "RESOLVED": return "#28a745";    // Green
            default: return "#6c757d";            // Gray
        }
    }
    
    // For backward compatibility with ReportsFrame
    public LocalDateTime getEventDate() {
        return date != null ? date.toLocalDateTime() : null;
    }
    
    public void setEventDate(LocalDateTime eventDate) {
        if (eventDate != null) {
            this.date = Timestamp.valueOf(eventDate);
        } else {
            this.date = null;
        }
    }
    
    @Override
    public String toString() {
        return "Event [ID=" + eventId + ", Ref=" + referenceId + ", Desc=" + 
               (description != null && description.length() > 30 ? 
                description.substring(0, 27) + "..." : description) + 
               ", Status=" + status + "]";
    }
}