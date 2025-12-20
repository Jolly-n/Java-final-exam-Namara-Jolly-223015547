package com.securitysystem.dao;

import com.securitysystem.main.DatabaseConnection;
import com.securitysystem.models.Alert;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlertDAO {
    
    // Add new alert - CORRECTED to match your database schema
    public boolean addAlert(Alert alert) {
        String sql = "INSERT INTO alerts (ReferenceID, Description, Status, Remarks) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, alert.getReferenceId());
            pstmt.setString(2, alert.getDescription());
            pstmt.setString(3, alert.getStatus() != null ? alert.getStatus() : "New");
            pstmt.setString(4, alert.getRemarks());
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                // Get the generated ID
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    alert.setAlertId(rs.getInt(1));
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding alert: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    // Get alert by ID
    public Alert getAlertById(int alertId) {
        String sql = "SELECT * FROM alerts WHERE AlertID = ?";
        Alert alert = null;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, alertId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                alert = mapResultSetToAlert(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting alert by ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return alert;
    }
    
    // Get all alerts - CORRECTED to use correct column name
    public List<Alert> getAllAlerts() {
        List<Alert> alerts = new ArrayList<>();
        String sql = "SELECT * FROM alerts ORDER BY Date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                alerts.add(mapResultSetToAlert(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all alerts: " + e.getMessage());
            e.printStackTrace();
        }
        
        return alerts;
    }
    
    // Get alerts by status
    public List<Alert> getAlertsByStatus(String status) {
        List<Alert> alerts = new ArrayList<>();
        String sql = "SELECT * FROM alerts WHERE Status = ? ORDER BY Date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                alerts.add(mapResultSetToAlert(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting alerts by status: " + e.getMessage());
            e.printStackTrace();
        }
        
        return alerts;
    }
    
    // Get alerts by reference ID - IMPLEMENTED THIS METHOD
    public List<Alert> getAlertsByReferenceId(int referenceId) {
        List<Alert> alerts = new ArrayList<>();
        String sql = "SELECT * FROM alerts WHERE ReferenceID = ? ORDER BY Date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, referenceId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                alerts.add(mapResultSetToAlert(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting alerts by reference ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return alerts;
    }
    
    // Get new (unacknowledged) alerts
    public List<Alert> getNewAlerts() {
        return getAlertsByStatus("New");
    }
    
    // Update alert status
    public boolean updateAlertStatus(int alertId, String status, Integer userId, String remarks) {
        String sql;
        
        // Build the remarks with user info
        String newRemarks = (remarks != null && !remarks.trim().isEmpty()) ? remarks : "";
        if (userId != null) {
            if (!newRemarks.isEmpty()) {
                newRemarks = "User " + userId + ": " + newRemarks;
            } else {
                newRemarks = "Updated by User " + userId;
            }
        }
        
        sql = "UPDATE alerts SET Status = ?, Remarks = ? WHERE AlertID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setString(2, newRemarks);
            pstmt.setInt(3, alertId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating alert status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Acknowledge alert
    public boolean acknowledgeAlert(int alertId, int userId, String remarks) {
        return updateAlertStatus(alertId, "Acknowledged", userId, remarks);
    }
    
    // Resolve alert
    public boolean resolveAlert(int alertId, int userId, String remarks) {
        return updateAlertStatus(alertId, "Resolved", userId, remarks);
    }
    
    // Delete alert
    public boolean deleteAlert(int alertId) {
        String sql = "DELETE FROM alerts WHERE AlertID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, alertId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting alert: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Get alert statistics - SIMPLIFIED for your schema
    public int[] getAlertStatistics() {
        int[] stats = new int[3]; // [total, new, acknowledged, resolved]
        String sql = "SELECT Status, COUNT(*) as count FROM alerts GROUP BY Status";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String status = rs.getString("Status");
                int count = rs.getInt("count");
                
                stats[0] += count; // Total
                
                if (status != null) {
                    switch (status.toUpperCase()) {
                        case "NEW": stats[1] += count; break;
                        case "ACKNOWLEDGED": stats[2] += count; break;
                        case "RESOLVED": stats[3] += count; break;
                    }
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting alert statistics: " + e.getMessage());
            e.printStackTrace();
        }
        
        return stats;
    }
    
    // Get count of new alerts - ADDED THIS METHOD for Dashboard
    public int getNewAlertsCount() {
        String sql = "SELECT COUNT(*) as count FROM alerts WHERE Status = 'New'";
        int count = 0;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                count = rs.getInt("count");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting new alerts count: " + e.getMessage());
            e.printStackTrace();
        }
        
        return count;
    }
    
    // Get recent alerts
    public List<Alert> getRecentAlerts(int limit) {
        List<Alert> alerts = new ArrayList<>();
        String sql = "SELECT * FROM alerts ORDER BY Date DESC LIMIT ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                alerts.add(mapResultSetToAlert(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting recent alerts: " + e.getMessage());
            e.printStackTrace();
        }
        
        return alerts;
    }
    
 // In AlertDAO.java, add these methods:
    public List<Alert> getNewAlerts1() {
        return getAlertsByStatus("New");
    }

    public List<Alert> getAcknowledgedAlerts() {
        return getAlertsByStatus("Acknowledged");
    }

    public List<Alert> getResolvedAlerts() {
        return getAlertsByStatus("Resolved");
    }

    public int getTotalAlertsCount() {
        String sql = "SELECT COUNT(*) as count FROM alerts";
        int count = 0;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                count = rs.getInt("count");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting total alerts count: " + e.getMessage());
            e.printStackTrace();
        }
        
        return count;
    }
    
    // Map ResultSet to Alert object - CORRECTED for your actual database schema
    private Alert mapResultSetToAlert(ResultSet rs) throws SQLException {
        Alert alert = new Alert();
        
        // Map only the columns that exist in your database
        alert.setAlertId(rs.getInt("AlertID"));
        alert.setReferenceId(rs.getInt("ReferenceID"));
        alert.setDescription(rs.getString("Description"));
        
        // The date field - column name is "Date" in database
        Timestamp date = rs.getTimestamp("Date");
        alert.setDate(date);
        
        alert.setStatus(rs.getString("Status"));
        alert.setRemarks(rs.getString("Remarks"));
        
        return alert;
    }
}