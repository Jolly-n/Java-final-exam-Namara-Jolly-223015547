package com.securitysystem.services;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

public class SecurityMonitor {
    private Timer timer;
    private boolean isMonitoring;
    
    public SecurityMonitor() {
        this.timer = new Timer(true); // Daemon timer
        this.isMonitoring = false;
    }
    
    public void startMonitoring() {
        if (!isMonitoring) {
            System.out.println("Security monitoring started");
            isMonitoring = true;
            
            // Schedule monitoring tasks
            timer.scheduleAtFixedRate(new TimerTask() {
                @Override
                public void run() {
                    try {
                        checkCameraStatus();
                        checkNewAlerts();
                        logSystemStatus();
                    } catch (Exception e) {
                        System.err.println("Error in monitoring task: " + e.getMessage());
                    }
                }
            }, 0, 60000); // Run every 60 seconds
        }
    }
    
    public void stopMonitoring() {
        if (isMonitoring) {
            timer.cancel();
            isMonitoring = false;
            System.out.println("Security monitoring stopped");
        }
    }
    
    private void checkCameraStatus() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            if (conn == null) return;
            
            stmt = conn.createStatement();
            
            // Check camera status - using your actual table structure
            rs = stmt.executeQuery(
                "SELECT COUNT(*) as total, " +
                "SUM(CASE WHEN Status = 'Active' THEN 1 ELSE 0 END) as active, " +
                "SUM(CASE WHEN Status = 'Inactive' THEN 1 ELSE 0 END) as inactive, " +
                "SUM(CASE WHEN Status = 'Maintenance' THEN 1 ELSE 0 END) as maintenance " +
                "FROM cameras"
            );
            
            if (rs.next()) {
                int total = rs.getInt("total");
                int active = rs.getInt("active");
                int inactive = rs.getInt("inactive");
                int maintenance = rs.getInt("maintenance");
                
                if (inactive > 0 || maintenance > 0) {
                    System.out.println("Camera Status Alert: " + 
                        active + " active, " + inactive + " inactive, " + 
                        maintenance + " in maintenance");
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error checking camera status: " + e.getMessage());
        } finally {
            closeResources(rs, stmt, conn);
        }
    }
    
    private void checkNewAlerts() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            if (conn == null) return;
            
            stmt = conn.createStatement();
            
            // Check for new alerts - using your actual table structure
            rs = stmt.executeQuery(
                "SELECT COUNT(*) as newAlerts FROM alerts " +
                "WHERE Status = 'New' AND Date > DATE_SUB(NOW(), INTERVAL 1 HOUR)"
            );
            
            if (rs.next()) {
                int newAlerts = rs.getInt("newAlerts");
                if (newAlerts > 0) {
                    System.out.println("New Alerts Found: " + newAlerts + " alert(s) in the last hour");
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error checking new alerts: " + e.getMessage());
        } finally {
            closeResources(rs, stmt, conn);
        }
    }
    
    private void logSystemStatus() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            if (conn == null) return;
            
            stmt = conn.createStatement();
            
            // Get system statistics
            String[] queries = {
                "SELECT COUNT(*) as count FROM users",
                "SELECT COUNT(*) as count FROM cameras WHERE Status = 'Active'",
                "SELECT COUNT(*) as count FROM alerts WHERE Status = 'New'",
                "SELECT COUNT(*) as count FROM logs WHERE CreatedAt > DATE_SUB(NOW(), INTERVAL 24 HOUR)"
            };
            
            String[] labels = {"Total Users", "Active Cameras", "New Alerts", "24h Logs"};
            StringBuilder status = new StringBuilder("System Status: ");
            
            for (int i = 0; i < queries.length; i++) {
                rs = stmt.executeQuery(queries[i]);
                if (rs.next()) {
                    status.append(labels[i]).append("=").append(rs.getInt("count"));
                    if (i < queries.length - 1) {
                        status.append(", ");
                    }
                }
                rs.close();
            }
            
            System.out.println(status.toString());
            
            // Log system status to database
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String logDetails = "System check at " + sdf.format(new Date());
            
            Statement logStmt = conn.createStatement();
            logStmt.executeUpdate(
                "INSERT INTO logs (Action, Details) VALUES ('System Check', '" + logDetails + "')"
            );
            logStmt.close();
            
        } catch (Exception e) {
            System.err.println("Error logging system status: " + e.getMessage());
        } finally {
            closeResources(rs, stmt, conn);
        }
    }
    
    private Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://localhost:3306/security_automation_system";
            String user = "root";
            String password = "";
            return DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            System.err.println("Database connection error in monitor: " + e.getMessage());
            return null;
        }
    }
    
    private void closeResources(ResultSet rs, Statement stmt, Connection conn) {
        try {
            if (rs != null) rs.close();
        } catch (Exception e) {
            System.err.println("Error closing ResultSet: " + e.getMessage());
        }
        try {
            if (stmt != null) stmt.close();
        } catch (Exception e) {
            System.err.println("Error closing Statement: " + e.getMessage());
        }
        try {
            if (conn != null) conn.close();
        } catch (Exception e) {
            System.err.println("Error closing Connection: " + e.getMessage());
        }
    }
    
    public boolean isMonitoring() {
        return isMonitoring;
    }
}