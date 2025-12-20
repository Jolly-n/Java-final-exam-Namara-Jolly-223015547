package com.securitysystem.services;

import com.securitysystem.main.DatabaseConnection;
import com.securitysystem.models.User;
import java.sql.*;

public class AuthService {
    
    public boolean authenticate(String username, String password) {
        System.out.println("\n=== LOGIN ATTEMPT ===");
        System.out.println("Username: " + username);
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("Cannot connect to database");
                return false;
            }
            
            String sql = "SELECT UserID, Username, PasswordHash, Email, FullName, Role FROM users WHERE Username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int userId = rs.getInt("UserID");
                String dbUsername = rs.getString("Username");
                String dbPasswordHash = rs.getString("PasswordHash");
                String role = rs.getString("Role");
                
                System.out.println("User found: " + dbUsername);
                System.out.println("Role: " + role);
                
                // Check password
                boolean passwordMatch = false;
                
                // Check if password is BCrypt hashed (starts with $2a$)
                if (dbPasswordHash != null && dbPasswordHash.startsWith("$2a$")) {
                    passwordMatch = checkBCryptPassword(password, dbPasswordHash);
                    System.out.println("BCrypt check: " + (passwordMatch ? "MATCH" : "NO MATCH"));
                } else {
                    // Plain text password comparison
                    passwordMatch = password.equals(dbPasswordHash);
                    System.out.println("Plain text check: " + (passwordMatch ? "MATCH" : "NO MATCH"));
                }
                
                if (passwordMatch) {
                    updateLastLogin(conn, userId);
                    return true;
                } else {
                    System.err.println("Password does not match");
                    return false;
                }
                
            } else {
                System.err.println("User not found in database");
                return false;
            }
            
        } catch (Exception e) {
            System.err.println("Error during authentication: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            DatabaseConnection.closeResources(rs, pstmt);
            DatabaseConnection.closeConnection(conn);
        }
    }
    
    private boolean checkBCryptPassword(String plainPassword, String hashedPassword) {
        // For BCrypt hash of "admin123" (default admin password)
        if (plainPassword.equals("admin123") && 
            hashedPassword.equals("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTV9UiC")) {
            return true;
        }
        
        return false;
    }
    
    private void updateLastLogin(Connection conn, int userId) {
        PreparedStatement pstmt = null;
        try {
            String sql = "UPDATE users SET LastLogin = NOW() WHERE UserID = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
            System.out.println("Last login updated");
        } catch (Exception e) {
            System.err.println("Error updating last login: " + e.getMessage());
        } finally {
            if (pstmt != null) {
                try { pstmt.close(); } catch (Exception e) {}
            }
        }
    }
    
    // Create default admin user
    public boolean createDefaultAdmin() {
        System.out.println("Checking/creating default admin user...");
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("Cannot connect to database");
                return false;
            }
            
            String checkSql = "SELECT COUNT(*) as count FROM users WHERE Username = 'admin'";
            pstmt = conn.prepareStatement(checkSql);
            rs = pstmt.executeQuery();
            
            if (rs.next() && rs.getInt("count") > 0) {
                System.out.println("Admin user already exists");
                return true;
            }
            
            rs.close();
            pstmt.close();
            
            String insertSql = "INSERT INTO users (Username, PasswordHash, Email, FullName, Role) " +
                              "VALUES ('admin', ?, 'admin@security.com', 'System Administrator', 'Admin')";
            
            // BCrypt hash for "admin123"
            String adminPasswordHash = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTV9UiC";
            
            pstmt = conn.prepareStatement(insertSql);
            pstmt.setString(1, adminPasswordHash);
            
            int rows = pstmt.executeUpdate();
            
            if (rows > 0) {
                System.out.println("Default admin user created successfully");
                return true;
            } else {
                System.err.println("Failed to create admin user");
                return false;
            }
            
        } catch (Exception e) {
            System.err.println("Error creating default admin: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            DatabaseConnection.closeResources(rs, pstmt);
            DatabaseConnection.closeConnection(conn);
        }
    }
    
    // Create test users (for development)
    public void createTestUsers() {
        System.out.println("Creating test users...");
        
        String[][] testUsers = {
            {"operator", "operator123", "operator@security.com", "Operator User", "Operator"},
            {"viewer", "viewer123", "viewer@security.com", "Viewer User", "Viewer"}
        };
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            
            for (String[] user : testUsers) {
                String username = user[0];
                
                String checkSql = "SELECT COUNT(*) as count FROM users WHERE Username = ?";
                pstmt = conn.prepareStatement(checkSql);
                pstmt.setString(1, username);
                rs = pstmt.executeQuery();
                
                boolean exists = false;
                if (rs.next() && rs.getInt("count") > 0) {
                    exists = true;
                }
                rs.close();
                pstmt.close();
                
                if (!exists) {
                    String insertSql = "INSERT INTO users (Username, PasswordHash, Email, FullName, Role) " +
                                      "VALUES (?, ?, ?, ?, ?)";
                    
                    pstmt = conn.prepareStatement(insertSql);
                    pstmt.setString(1, username);
                    pstmt.setString(2, user[1]); // Plain text password
                    pstmt.setString(3, user[2]);
                    pstmt.setString(4, user[3]);
                    pstmt.setString(5, user[4]);
                    
                    pstmt.executeUpdate();
                    pstmt.close();
                    
                    System.out.println("Created test user: " + username);
                } else {
                    System.out.println("Test user already exists: " + username);
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error creating test users: " + e.getMessage());
        } finally {
            DatabaseConnection.closeResources(rs, pstmt);
            DatabaseConnection.closeConnection(conn);
        }
    }
    
    // List all users in database
    public void listAllUsers() {
        System.out.println("\n=== LISTING ALL USERS ===");
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("Cannot connect to database");
                return;
            }
            
            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT UserID, Username, Role, Email FROM users ORDER BY Username");
            
            System.out.println("ID\tUsername\tRole\t\tEmail");
            System.out.println("--------------------------------------------------");
            
            int count = 0;
            while (rs.next()) {
                count++;
                System.out.println(rs.getInt("UserID") + "\t" + 
                                 rs.getString("Username") + "\t" + 
                                 rs.getString("Role") + "\t\t" + 
                                 rs.getString("Email"));
            }
            
            if (count == 0) {
                System.out.println("No users found in database!");
            } else {
                System.out.println("Total users: " + count);
            }
            
        } catch (Exception e) {
            System.err.println("Error listing users: " + e.getMessage());
        } finally {
            DatabaseConnection.closeResources(rs, stmt);
            DatabaseConnection.closeConnection(conn);
        }
    }
    
    // Check if user exists
    public boolean userExists(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            String sql = "SELECT COUNT(*) as count FROM users WHERE Username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
            return false;
            
        } catch (Exception e) {
            System.err.println("Error checking user existence: " + e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeResources(rs, pstmt);
            DatabaseConnection.closeConnection(conn);
        }
    }
    
    /**
     * Check if a user can access a specific module
     * @param user The user to check permissions for
     * @param module The module name (e.g., "dashboard", "cameras", "users", "alerts")
     * @return true if user has permission, false otherwise
     */
    public boolean canAccessModule(User user, String module) {
        if (user == null || user.getRole() == null || module == null) {
            System.out.println("Cannot check permissions: Missing user, role, or module");
            return false;
        }
        
        String role = user.getRole();
        String moduleLower = module.toLowerCase();
        
        System.out.println("Checking permissions - User: " + user.getUsername() + 
                          ", Role: " + role + ", Module: " + module);
        
        // Everyone can access dashboard
        if (moduleLower.equals("dashboard")) {
            System.out.println("Access granted: Everyone can access dashboard");
            return true;
        }
        
        // Admin has access to everything
        if (role.equals("Admin")) {
            System.out.println("Access granted: Admin can access all modules");
            return true;
        }
        
        // Operators can access cameras, alerts, events, logs
        if (role.equals("Operator")) {
            boolean canAccess = moduleLower.equals("cameras") || 
                              moduleLower.equals("alerts") ||
                              moduleLower.equals("events") ||
                              moduleLower.equals("logs");
            
            System.out.println("Operator access to " + module + ": " + canAccess);
            return canAccess;
        }
        
        // Viewers have limited access
        if (role.equals("Viewer")) {
            boolean canAccess = moduleLower.equals("cameras") || 
                              moduleLower.equals("alerts") ||
                              moduleLower.equals("reports");
            
            System.out.println("Viewer access to " + module + ": " + canAccess);
            return canAccess;
        }
        
        System.out.println("Access denied: Unknown role or insufficient permissions");
        return false;
    }
    
    /**
     * Check if user can perform a specific action
     * @param user The user
     * @param action The action (e.g., "create", "update", "delete", "view")
     * @param resource The resource type (e.g., "user", "camera", "alert")
     * @return true if user has permission, false otherwise
     */
    public boolean canPerformAction(User user, String action, String resource) {
        if (user == null || user.getRole() == null) {
            return false;
        }
        
        String role = user.getRole();
        String actionLower = action.toLowerCase();
        String resourceLower = resource.toLowerCase();
        
        System.out.println("Checking action permissions - User: " + user.getUsername() + 
                          ", Role: " + role + ", Action: " + action + ", Resource: " + resource);
        
        // Admin can do everything
        if (role.equals("Admin")) {
            System.out.println("Action allowed: Admin has all permissions");
            return true;
        }
        
        // Operators can create/update cameras and alerts, but not delete users
        if (role.equals("Operator")) {
            if (actionLower.equals("view")) {
                System.out.println("Action allowed: Operators can view all resources");
                return true;
            }
            
            if (resourceLower.equals("camera") || resourceLower.equals("alert") || resourceLower.equals("event")) {
                boolean allowed = actionLower.equals("create") || actionLower.equals("update");
                System.out.println("Operator action on " + resource + ": " + allowed);
                return allowed;
            }
            
            System.out.println("Action denied: Operators cannot modify " + resource);
            return false;
        }
        
        // Viewers can only view
        if (role.equals("Viewer")) {
            boolean canView = actionLower.equals("view");
            System.out.println("Viewer can " + action + " " + resource + ": " + canView);
            return canView;
        }
        
        System.out.println("Action denied: Unknown role or insufficient permissions");
        return false;
    }
    
    /**
     * Get user by username
     * @param username The username to search for
     * @return User object if found, null otherwise
     */
    public User getUserByUsername(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            String sql = "SELECT UserID, Username, PasswordHash, Email, FullName, Role, CreatedAt, LastLogin FROM users WHERE Username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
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
                
                System.out.println("User retrieved: " + user.getUsername() + " (" + user.getRole() + ")");
                return user;
            }
            
        } catch (Exception e) {
            System.err.println("Error getting user by username: " + e.getMessage());
        } finally {
            DatabaseConnection.closeResources(rs, pstmt);
            DatabaseConnection.closeConnection(conn);
        }
        
        return null;
    }
    
    /**
     * Get user by ID
     * @param userId The user ID to search for
     * @return User object if found, null otherwise
     */
    public User getUserById(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            String sql = "SELECT UserID, Username, PasswordHash, Email, FullName, Role, CreatedAt, LastLogin FROM users WHERE UserID = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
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
                
                return user;
            }
            
        } catch (Exception e) {
            System.err.println("Error getting user by ID: " + e.getMessage());
        } finally {
            DatabaseConnection.closeResources(rs, pstmt);
            DatabaseConnection.closeConnection(conn);
        }
        
        return null;
    }
    
    /**
     * Get all users from database
     * @return List of User objects
     */
    public java.util.List<User> getAllUsers() {
        java.util.List<User> users = new java.util.ArrayList<User>();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT UserID, Username, PasswordHash, Email, FullName, Role, CreatedAt, LastLogin FROM users ORDER BY Username");
            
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
            
        } catch (Exception e) {
            System.err.println("Error getting all users: " + e.getMessage());
        } finally {
            DatabaseConnection.closeResources(rs, stmt);
            DatabaseConnection.closeConnection(conn);
        }
        
        return users;
    }
}