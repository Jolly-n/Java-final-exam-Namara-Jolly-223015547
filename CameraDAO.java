package com.securitysystem.dao;

import com.securitysystem.models.Camera;
import com.securitysystem.main.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CameraDAO {
    
    public List<Camera> getAllCameras() {
        List<Camera> cameras = new ArrayList<Camera>();
        String query = "SELECT * FROM cameras ORDER BY CameraID DESC";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                Camera camera = new Camera();
                camera.setCameraId(rs.getInt("CameraID"));
                camera.setCameraName(rs.getString("CameraName"));
                camera.setLocation(rs.getString("Location"));
                camera.setStatus(rs.getString("Status"));
                camera.setCreatedAt(rs.getTimestamp("CreatedAt"));
                cameras.add(camera);
            }
            
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return cameras;
    }
    
    public List<Camera> getActiveCameras() {
        List<Camera> cameras = new ArrayList<Camera>();
        String query = "SELECT * FROM cameras WHERE Status = 'Active' ORDER BY CameraID DESC";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                Camera camera = new Camera();
                camera.setCameraId(rs.getInt("CameraID"));
                camera.setCameraName(rs.getString("CameraName"));
                camera.setLocation(rs.getString("Location"));
                camera.setStatus(rs.getString("Status"));
                camera.setCreatedAt(rs.getTimestamp("CreatedAt"));
                cameras.add(camera);
            }
            
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return cameras;
    }
    
    public List<Camera> getCamerasByStatus(String status) {
        List<Camera> cameras = new ArrayList<Camera>();
        String query = "SELECT * FROM cameras WHERE Status = ? ORDER BY CameraID DESC";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Camera camera = new Camera();
                camera.setCameraId(rs.getInt("CameraID"));
                camera.setCameraName(rs.getString("CameraName"));
                camera.setLocation(rs.getString("Location"));
                camera.setStatus(rs.getString("Status"));
                camera.setCreatedAt(rs.getTimestamp("CreatedAt"));
                cameras.add(camera);
            }
            
            rs.close();
            pstmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return cameras;
    }
    
    public boolean addCamera(String cameraName, String location, String status) {
        String query = "INSERT INTO cameras (CameraName, Location, Status) VALUES (?, ?, ?)";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(query);
            
            pstmt.setString(1, cameraName);
            pstmt.setString(2, location);
            pstmt.setString(3, status);
            
            int rowsAffected = pstmt.executeUpdate();
            
            pstmt.close();
            conn.close();
            
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateCameraStatus(int cameraId, String status) {
        String query = "UPDATE cameras SET Status = ? WHERE CameraID = ?";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(query);
            
            pstmt.setString(1, status);
            pstmt.setInt(2, cameraId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            pstmt.close();
            conn.close();
            
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteCamera(int cameraId) {
        String query = "DELETE FROM cameras WHERE CameraID = ?";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(query);
            
            pstmt.setInt(1, cameraId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            pstmt.close();
            conn.close();
            
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public Camera getCameraById(int cameraId) {
        String query = "SELECT * FROM cameras WHERE CameraID = ?";
        Camera camera = null;
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(query);
            
            pstmt.setInt(1, cameraId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                camera = new Camera();
                camera.setCameraId(rs.getInt("CameraID"));
                camera.setCameraName(rs.getString("CameraName"));
                camera.setLocation(rs.getString("Location"));
                camera.setStatus(rs.getString("Status"));
                camera.setCreatedAt(rs.getTimestamp("CreatedAt"));
            }
            
            rs.close();
            pstmt.close();
            conn.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return camera;
    }
    
    public int getTotalCameraCount() {
        String query = "SELECT COUNT(*) as total FROM cameras";
        int total = 0;
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            if (rs.next()) {
                total = rs.getInt("total");
            }
            
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return total;
    }
}