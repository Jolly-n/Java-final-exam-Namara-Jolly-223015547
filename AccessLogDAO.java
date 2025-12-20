package com.securitysystem.dao;

import com.securitysystem.main.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccessLogDAO {
    
    // Get all access logs
    public List<Object[]> getAllAccessLogs() {
        List<Object[]> logs = new ArrayList<>();
        String sql = "SELECT l.*, u.Username, u.FullName FROM logs l " +
                     "LEFT JOIN users u ON l.UserID = u.UserID " +
                     "ORDER BY l.CreatedAt DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] log = new Object[6];
                log[0] = rs.getInt("LogID");
                log[1] = rs.getInt("UserID");
                log[2] = rs.getString("Username");
                log[3] = rs.getString("Action");
                log[4] = rs.getString("Details");
                log[5] = rs.getTimestamp("CreatedAt");
                logs.add(log);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting access logs: " + e.getMessage());
            e.printStackTrace();
        }
        
        return logs;
    }
    
    // Get recent access logs (last 50)
    public List<Object[]> getRecentAccessLogs() {
        List<Object[]> logs = new ArrayList<>();
        String sql = "SELECT l.*, u.Username, u.FullName FROM logs l " +
                     "LEFT JOIN users u ON l.UserID = u.UserID " +
                     "ORDER BY l.CreatedAt DESC LIMIT 50";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] log = new Object[6];
                log[0] = rs.getInt("LogID");
                log[1] = rs.getInt("UserID");
                log[2] = rs.getString("Username");
                log[3] = rs.getString("Action");
                log[4] = rs.getString("Details");
                log[5] = rs.getTimestamp("CreatedAt");
                logs.add(log);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting recent access logs: " + e.getMessage());
            e.printStackTrace();
        }
        
        return logs;
    }
    
    // Add access log
    public boolean addAccessLog(Integer userId, String action, String details) {
        String sql = "INSERT INTO logs (UserID, Action, Details) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (userId != null) {
                pstmt.setInt(1, userId);
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            pstmt.setString(2, action);
            pstmt.setString(3, details);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding access log: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Get access log count
    public int getAccessLogCount() {
        String sql = "SELECT COUNT(*) as count FROM logs";
        int count = 0;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                count = rs.getInt("count");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting access log count: " + e.getMessage());
            e.printStackTrace();
        }
        
        return count;
    }
    
    // Get access logs by user
    public List<Object[]> getAccessLogsByUser(int userId) {
        List<Object[]> logs = new ArrayList<>();
        String sql = "SELECT l.*, u.Username, u.FullName FROM logs l " +
                     "LEFT JOIN users u ON l.UserID = u.UserID " +
                     "WHERE l.UserID = ? ORDER BY l.CreatedAt DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Object[] log = new Object[6];
                log[0] = rs.getInt("LogID");
                log[1] = rs.getInt("UserID");
                log[2] = rs.getString("Username");
                log[3] = rs.getString("Action");
                log[4] = rs.getString("Details");
                log[5] = rs.getTimestamp("CreatedAt");
                logs.add(log);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting access logs by user: " + e.getMessage());
            e.printStackTrace();
        }
        
        return logs;
    }
}