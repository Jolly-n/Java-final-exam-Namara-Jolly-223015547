package com.securitysystem.models;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Alert {
    private int alertId;
    private int referenceId;  // Changed from alertType to match database
    private String description;
    private Timestamp date;  // Changed from title to match database column "Date"
    private String status;
    private String remarks;
    private LocalDateTime acknowledgedAt;  // Additional fields for UI
    private LocalDateTime resolvedAt;      // Additional fields for UI
    
    // Constructors
    public Alert() {}
    
    public Alert(int referenceId, String description, String status) {
        this.referenceId = referenceId;
        this.description = description;
        this.status = status;
        this.date = new Timestamp(System.currentTimeMillis());
    }
    
    // Getters and Setters
    public int getAlertId() { return alertId; }
    public void setAlertId(int alertId) { this.alertId = alertId; }
    
    public int getReferenceId() { return referenceId; }
    public void setReferenceId(int referenceId) { this.referenceId = referenceId; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    // This method is called by AlertDAO and ReportsFrame
    public Timestamp getDate() { return date; }
    public void setDate(Timestamp date) { this.date = date; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    
    // Additional getters for UI convenience
    public LocalDateTime getAcknowledgedAt() { return acknowledgedAt; }
    public void setAcknowledgedAt(LocalDateTime acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; }
    
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
    
    // Utility methods - simplified to match database enum values
    public boolean isNew() {
        return "New".equalsIgnoreCase(status);
    }
    
    public boolean isAcknowledged() {
        return "Acknowledged".equalsIgnoreCase(status);
    }
    
    public boolean isResolved() {
        return "Resolved".equalsIgnoreCase(status);
    }
    
    public String getFormattedDate() {
        if (date == null) return "N/A";
        // Convert Timestamp to LocalDateTime for formatting
        LocalDateTime localDateTime = date.toLocalDateTime();
        return localDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    // Status color method (for UI) - based on your AlertManagementFrame colors
    public String getStatusColor() {
        if (status == null) return "#6c757d"; // Gray for null
        
        switch (status.toUpperCase()) {
            case "NEW": return "#dc3545";     // Red
            case "ACKNOWLEDGED": return "#ffc107"; // Yellow
            case "RESOLVED": return "#28a745"; // Green
            default: return "#6c757d";         // Gray
        }
    }
    
    // This is for backward compatibility with ReportsFrame
    public Timestamp getAlertDate() {
        return date; // Return the same Timestamp
    }
    
    @Override
    public String toString() {
        return "Alert [ID=" + alertId + ", Ref=" + referenceId + ", Desc=" + 
               (description != null && description.length() > 20 ? 
                description.substring(0, 17) + "..." : description) + 
               ", Status=" + status + "]";
    }

	public void setTitle(Timestamp timestamp) {
		// TODO Auto-generated method stub
		
	}
}