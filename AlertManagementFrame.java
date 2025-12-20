package com.securitysystem.ui.dialogs;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.securitysystem.main.DatabaseConnection;
import com.securitysystem.models.Alert;

public class AlertManagementFrame {
    
    public List<Alert> getAllAlerts() {
        List<Alert> alerts = new ArrayList<Alert>();
        String query = "SELECT * FROM alerts ORDER BY Date DESC";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                Alert alert = new Alert();
                alert.setAlertId(rs.getInt("AlertID"));
                alert.setReferenceId(rs.getInt("ReferenceID"));
                alert.setDescription(rs.getString("Description"));
                alert.setDate(rs.getTimestamp("Date"));
                alert.setStatus(rs.getString("Status"));
                alert.setRemarks(rs.getString("Remarks"));
                alerts.add(alert);
            }
            
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return alerts;
    }
    
    public List<Alert> getAlertsByStatus(String status) {
        List<Alert> alerts = new ArrayList<Alert>();
        String query = "SELECT * FROM alerts WHERE Status = ? ORDER BY Date DESC";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Alert alert = new Alert();
                alert.setAlertId(rs.getInt("AlertID"));
                alert.setReferenceId(rs.getInt("ReferenceID"));
                alert.setDescription(rs.getString("Description"));
                alert.setTitle(rs.getTimestamp("Date"));
                alert.setStatus(rs.getString("Status"));
                alert.setRemarks(rs.getString("Remarks"));
                alerts.add(alert);
            }
            
            rs.close();
            pstmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return alerts;
    }
    
    public List<Alert> getAlertsByReferenceId(int referenceId) {
        List<Alert> alerts = new ArrayList<Alert>();
        String query = "SELECT * FROM alerts WHERE ReferenceID = ? ORDER BY Date DESC";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, referenceId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Alert alert = new Alert();
                alert.setAlertId(rs.getInt("AlertID"));
                alert.setReferenceId(rs.getInt("ReferenceID"));
                alert.setDescription(rs.getString("Description"));
                alert.setDate(rs.getTimestamp("Date"));
                alert.setStatus(rs.getString("Status"));
                alert.setRemarks(rs.getString("Remarks"));
                alerts.add(alert);
            }
            
            rs.close();
            pstmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return alerts;
    }
    
    public boolean acknowledgeAlert(int alertId, int userId, String remarks) {
        String query = "UPDATE alerts SET Status = 'Acknowledged', Remarks = ? WHERE AlertID = ?";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(query);
            
            String newRemarks = "Acknowledged by User ID: " + userId;
            if (remarks != null && !remarks.trim().isEmpty()) {
                newRemarks += " - " + remarks;
            }
            
            pstmt.setString(1, newRemarks);
            pstmt.setInt(2, alertId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            pstmt.close();
            conn.close();
            
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean resolveAlert(int alertId, int userId, String remarks) {
        String query = "UPDATE alerts SET Status = 'Resolved', Remarks = ? WHERE AlertID = ?";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(query);
            
            String newRemarks = "Resolved by User ID: " + userId;
            if (remarks != null && !remarks.trim().isEmpty()) {
                newRemarks += " - " + remarks;
            }
            
            pstmt.setString(1, newRemarks);
            pstmt.setInt(2, alertId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            pstmt.close();
            conn.close();
            
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteAlert(int alertId) {
        String query = "DELETE FROM alerts WHERE AlertID = ?";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(query);
            
            pstmt.setInt(1, alertId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            pstmt.close();
            conn.close();
            
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean addAlert(int referenceId, String description, String remarks) {
        String query = "INSERT INTO alerts (ReferenceID, Description, Status, Remarks) VALUES (?, ?, 'New', ?)";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(query);
            
            pstmt.setInt(1, referenceId);
            pstmt.setString(2, description);
            pstmt.setString(3, remarks);
            
            int rowsAffected = pstmt.executeUpdate();
            
            pstmt.close();
            conn.close();
            
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public int getNewAlertsCount() {
        String query = "SELECT COUNT(*) as count FROM alerts WHERE Status = 'New'";
        int count = 0;
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            if (rs.next()) {
                count = rs.getInt("count");
            }
            
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return count;
    }
}