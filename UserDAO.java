package com.securitysystem.dao;

import com.securitysystem.main.DatabaseConnection;
import com.securitysystem.models.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    
    // Create/Add new user - SIMPLIFIED for your actual database
    public boolean addUser(User user) {
        String sql = "INSERT INTO users (Username, PasswordHash, Email, FullName, Role) VALUES (?, ?, ?, ?, ?)";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPasswordHash());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getFullName());
            pstmt.setString(5, user.getRole());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding user: " + e.getMessage());
            return false;
        } finally {
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) { e.printStackTrace(); }
            DatabaseConnection.closeConnection(conn);
        }
    }
    
    // Get user by ID
    public User getUserById(int userId) {
        String sql = "SELECT UserID, Username, PasswordHash, Email, FullName, Role, CreatedAt, LastLogin FROM users WHERE UserID = ?";
        User user = null;
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                user = new User();
                user.setUserId(rs.getInt("UserID"));
                user.setUsername(rs.getString("Username"));
                user.setPasswordHash(rs.getString("PasswordHash"));
                user.setEmail(rs.getString("Email"));
                user.setFullName(rs.getString("FullName"));
                user.setRole(rs.getString("Role"));
                
                // Handle timestamps
                Timestamp createdAt = rs.getTimestamp("CreatedAt");
                if (createdAt != null) {
                    user.setCreatedAt(new java.util.Date(createdAt.getTime()));
                }
                
                Timestamp lastLogin = rs.getTimestamp("LastLogin");
                if (lastLogin != null) {
                    user.setLastLogin(new java.util.Date(lastLogin.getTime()));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting user by ID: " + e.getMessage());
        } finally {
            DatabaseConnection.closeResources(rs, pstmt);
            DatabaseConnection.closeConnection(conn);
        }
        
        return user;
    }
    
    // Get user by username
    public User getUserByUsername(String username) {
        String sql = "SELECT UserID, Username, PasswordHash, Email, FullName, Role, CreatedAt, LastLogin FROM users WHERE Username = ?";
        User user = null;
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                user = new User();
                user.setUserId(rs.getInt("UserID"));
                user.setUsername(rs.getString("Username"));
                user.setPasswordHash(rs.getString("PasswordHash"));
                user.setEmail(rs.getString("Email"));
                user.setFullName(rs.getString("FullName"));
                user.setRole(rs.getString("Role"));
                
                // Handle timestamps
                Timestamp createdAt = rs.getTimestamp("CreatedAt");
                if (createdAt != null) {
                    user.setCreatedAt(new java.util.Date(createdAt.getTime()));
                }
                
                Timestamp lastLogin = rs.getTimestamp("LastLogin");
                if (lastLogin != null) {
                    user.setLastLogin(new java.util.Date(lastLogin.getTime()));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting user by username: " + e.getMessage());
        } finally {
            DatabaseConnection.closeResources(rs, pstmt);
            DatabaseConnection.closeConnection(conn);
        }
        
        return user;
    }
    
    // Authenticate user
    public User authenticateUser(String username, String passwordHash) {
        String sql = "SELECT UserID, Username, PasswordHash, Email, FullName, Role, CreatedAt, LastLogin FROM users WHERE Username = ? AND PasswordHash = ?";
        User user = null;
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, username);
            pstmt.setString(2, passwordHash);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                user = new User();
                user.setUserId(rs.getInt("UserID"));
                user.setUsername(rs.getString("Username"));
                user.setPasswordHash(rs.getString("PasswordHash"));
                user.setEmail(rs.getString("Email"));
                user.setFullName(rs.getString("FullName"));
                user.setRole(rs.getString("Role"));
                
                // Handle timestamps
                Timestamp createdAt = rs.getTimestamp("CreatedAt");
                if (createdAt != null) {
                    user.setCreatedAt(new java.util.Date(createdAt.getTime()));
                }
                
                Timestamp lastLogin = rs.getTimestamp("LastLogin");
                if (lastLogin != null) {
                    user.setLastLogin(new java.util.Date(lastLogin.getTime()));
                }
                
                // Update last login
                updateLastLogin(user.getUserId());
            }
            
        } catch (SQLException e) {
            System.err.println("Error authenticating user: " + e.getMessage());
        } finally {
            DatabaseConnection.closeResources(rs, pstmt);
            DatabaseConnection.closeConnection(conn);
        }
        
        return user;
    }
    
    // Update last login
    private void updateLastLogin(int userId) {
        String sql = "UPDATE users SET LastLogin = NOW() WHERE UserID = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error updating last login: " + e.getMessage());
        } finally {
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) { e.printStackTrace(); }
            DatabaseConnection.closeConnection(conn);
        }
    }
    
    // Get all users
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<User>();
        String sql = "SELECT UserID, Username, PasswordHash, Email, FullName, Role, CreatedAt, LastLogin FROM users ORDER BY CreatedAt DESC";
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("UserID"));
                user.setUsername(rs.getString("Username"));
                user.setPasswordHash(rs.getString("PasswordHash"));
                user.setEmail(rs.getString("Email"));
                user.setFullName(rs.getString("FullName"));
                user.setRole(rs.getString("Role"));
                
                // Handle timestamps
                Timestamp createdAt = rs.getTimestamp("CreatedAt");
                if (createdAt != null) {
                    user.setCreatedAt(new java.util.Date(createdAt.getTime()));
                }
                
                Timestamp lastLogin = rs.getTimestamp("LastLogin");
                if (lastLogin != null) {
                    user.setLastLogin(new java.util.Date(lastLogin.getTime()));
                }
                
                users.add(user);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all users: " + e.getMessage());
        } finally {
            DatabaseConnection.closeResources(rs, stmt);
            DatabaseConnection.closeConnection(conn);
        }
        
        return users;
    }
    
    // Get users by role
    public List<User> getUsersByRole(String role) {
        List<User> users = new ArrayList<User>();
        String sql = "SELECT UserID, Username, PasswordHash, Email, FullName, Role, CreatedAt, LastLogin FROM users WHERE Role = ? ORDER BY FullName";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, role);
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("UserID"));
                user.setUsername(rs.getString("Username"));
                user.setPasswordHash(rs.getString("PasswordHash"));
                user.setEmail(rs.getString("Email"));
                user.setFullName(rs.getString("FullName"));
                user.setRole(rs.getString("Role"));
                
                // Handle timestamps
                Timestamp createdAt = rs.getTimestamp("CreatedAt");
                if (createdAt != null) {
                    user.setCreatedAt(new java.util.Date(createdAt.getTime()));
                }
                
                Timestamp lastLogin = rs.getTimestamp("LastLogin");
                if (lastLogin != null) {
                    user.setLastLogin(new java.util.Date(lastLogin.getTime()));
                }
                
                users.add(user);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting users by role: " + e.getMessage());
        } finally {
            DatabaseConnection.closeResources(rs, pstmt);
            DatabaseConnection.closeConnection(conn);
        }
        
        return users;
    }
    
    // Update user
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET Email = ?, FullName = ?, Role = ? WHERE UserID = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, user.getEmail());
            pstmt.setString(2, user.getFullName());
            pstmt.setString(3, user.getRole());
            pstmt.setInt(4, user.getUserId());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
            return false;
        } finally {
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) { e.printStackTrace(); }
            DatabaseConnection.closeConnection(conn);
        }
    }
    
    // Delete user
    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE UserID = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            
            pstmt.setInt(1, userId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting user: " + e.getMessage());
            return false;
        } finally {
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) { e.printStackTrace(); }
            DatabaseConnection.closeConnection(conn);
        }
    }
    
    // Change password
    public boolean changePassword(int userId, String newPasswordHash) {
        String sql = "UPDATE users SET PasswordHash = ? WHERE UserID = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, newPasswordHash);
            pstmt.setInt(2, userId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error changing password: " + e.getMessage());
            return false;
        } finally {
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) { e.printStackTrace(); }
            DatabaseConnection.closeConnection(conn);
        }
    }
    
    // Check if username exists
    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) as count FROM users WHERE Username = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking username existence: " + e.getMessage());
        } finally {
            DatabaseConnection.closeResources(rs, pstmt);
            DatabaseConnection.closeConnection(conn);
        }
        
        return false;
    }
    
    // Check if email exists
    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) as count FROM users WHERE Email = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking email existence: " + e.getMessage());
        } finally {
            DatabaseConnection.closeResources(rs, pstmt);
            DatabaseConnection.closeConnection(conn);
        }
        
        return false;
    }
    
    // Get total user count
    public int getTotalUserCount() {
        String sql = "SELECT COUNT(*) as count FROM users";
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting total user count: " + e.getMessage());
        } finally {
            DatabaseConnection.closeResources(rs, stmt);
            DatabaseConnection.closeConnection(conn);
        }
        
        return 0;
    }
    
    // Get users count by role
    public int getUsersCountByRole(String role) {
        String sql = "SELECT COUNT(*) as count FROM users WHERE Role = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, role);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting user count by role: " + e.getMessage());
        } finally {
            DatabaseConnection.closeResources(rs, pstmt);
            DatabaseConnection.closeConnection(conn);
        }
        
        return 0;
    }
}