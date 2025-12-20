package com.securitysystem.main;

import java.sql.*;
import java.util.Properties;

public class DatabaseConnection {
    
    private DatabaseConnection() {}
    
    public static Connection getConnection() {
        Connection connection = null;
        try {
            System.out.println("Creating database connection...");
            
            // Direct connection parameters (no ConfigManager needed)
            String url = "jdbc:mysql://localhost:3306/security_automation_system";
            String username = "root";
            String password = ""; // empty password
            
            System.out.println("URL: " + url);
            System.out.println("Username: " + username);
            
            // Load MySQL driver
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                System.out.println("MySQL Driver: OK");
            } catch (ClassNotFoundException e) {
                System.out.println("MySQL Driver not found, trying old driver...");
                Class.forName("com.mysql.jdbc.Driver");
            }
            
            // Set connection properties
            Properties connectionProps = new Properties();
            connectionProps.setProperty("user", username);
            connectionProps.setProperty("password", password);
            connectionProps.setProperty("useSSL", "false");
            connectionProps.setProperty("serverTimezone", "UTC");
            connectionProps.setProperty("allowPublicKeyRetrieval", "true");
            
            // Create connection
            connection = DriverManager.getConnection(url, connectionProps);
            
            // Test the connection
            if (connection != null && !connection.isClosed()) {
                DatabaseMetaData meta = connection.getMetaData();
                System.out.println("Connected to: " + meta.getDatabaseProductName());
                System.out.println("Database: " + connection.getCatalog());
            }
            
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver JAR missing!");
            System.err.println("Add mysql-connector-java-8.x.x.jar to your project");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("SQL Error: " + e.getMessage());
            if (e.getMessage().contains("Communications link failure")) {
                System.err.println("MySQL service is not running!");
                System.err.println("Start it with: net start mysql80");
            }
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
        
        return connection;
    }
    
    // Test connection method
    public static boolean testConnection() {
        Connection conn = null;
        try {
            System.out.println("Testing database connection...");
            conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("Database connection test successful!");
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        } finally {
            closeConnection(conn);
        }
    }
    
    // Method to safely close connection
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                    System.out.println("Database connection closed.");
                }
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
    
    // Method to close other resources
    public static void closeResources(ResultSet rs, Statement stmt) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                System.err.println("Error closing ResultSet: " + e.getMessage());
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing Statement: " + e.getMessage());
            }
        }
    }
    
    // Close PreparedStatement
    public static void closeStatement(PreparedStatement pstmt) {
        if (pstmt != null) {
            try {
                pstmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing PreparedStatement: " + e.getMessage());
            }
        }
    }
    
    // Check if database is accessible
    public static boolean isDatabaseAccessible() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            if (conn == null) {
                return false;
            }
            
            // Try a simple query
            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT 1");
            
            return rs.next(); // If we get a result, database is accessible
            
        } catch (Exception e) {
            System.err.println("Database not accessible: " + e.getMessage());
            return false;
        } finally {
            closeResources(rs, stmt);
            closeConnection(conn);
        }
    }
    
    // Check database tables
    public static void checkDatabaseTables() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            if (conn == null) {
                System.out.println("Cannot connect to database");
                return;
            }
            
            System.out.println("Checking database tables...");
            
            // Get all tables
            DatabaseMetaData meta = conn.getMetaData();
            String catalog = conn.getCatalog();
            rs = meta.getTables(catalog, null, "%", new String[]{"TABLE"});
            
            int tableCount = 0;
            System.out.println("Tables in database '" + catalog + "':");
            while (rs.next()) {
                String tableName = rs.getString("TABLE_NAME");
                System.out.println("  - " + tableName);
                tableCount++;
            }
            
            if (tableCount == 0) {
                System.out.println("No tables found in database!");
            } else {
                System.out.println("Total tables: " + tableCount);
            }
            
        } catch (Exception e) {
            System.err.println("Error checking tables: " + e.getMessage());
        } finally {
            closeResources(rs, stmt);
            closeConnection(conn);
        }
    }
    
    // Get data from users table
    public static void listUsers() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            stmt = conn.createStatement();
            
            // Get user data
            rs = stmt.executeQuery("SELECT UserID, Username, Role, Email, LastLogin FROM users ORDER BY Username");
            
            System.out.println("\nUsers in database:");
            System.out.println("ID\tUsername\tRole\t\tEmail\t\t\tLast Login");
            System.out.println("-------------------------------------------------------------------------");
            
            int count = 0;
            while (rs.next()) {
                count++;
                int id = rs.getInt("UserID");
                String username = rs.getString("Username");
                String role = rs.getString("Role");
                String email = rs.getString("Email");
                String lastLogin = rs.getString("LastLogin");
                
                System.out.println(id + "\t" + 
                                 username + "\t\t" + 
                                 role + "\t\t" + 
                                 (email.length() > 15 ? email.substring(0, 15) + "..." : email) + "\t" + 
                                 (lastLogin != null ? lastLogin : "Never"));
            }
            
            if (count == 0) {
                System.out.println("No users found!");
            }
            
        } catch (Exception e) {
            System.err.println("Error listing users: " + e.getMessage());
        } finally {
            closeResources(rs, stmt);
            closeConnection(conn);
        }
    }
    
    // Execute SQL query (for testing)
    public static void executeSQL(String sql) {
        Connection conn = null;
        Statement stmt = null;
        
        try {
            conn = getConnection();
            stmt = conn.createStatement();
            
            boolean hasResult = stmt.execute(sql);
            if (hasResult) {
                ResultSet rs = stmt.getResultSet();
                ResultSetMetaData rsmd = rs.getMetaData();
                int columns = rsmd.getColumnCount();
                
                // Print column names
                for (int i = 1; i <= columns; i++) {
                    System.out.print(rsmd.getColumnName(i) + "\t");
                }
                System.out.println();
                
                // Print data
                while (rs.next()) {
                    for (int i = 1; i <= columns; i++) {
                        System.out.print(rs.getString(i) + "\t");
                    }
                    System.out.println();
                }
                rs.close();
            } else {
                int rows = stmt.getUpdateCount();
                System.out.println("Query executed successfully. Rows affected: " + rows);
            }
            
        } catch (Exception e) {
            System.err.println("Error executing SQL: " + e.getMessage());
        } finally {
            if (stmt != null) {
                try { stmt.close(); } catch (Exception e) {}
            }
            closeConnection(conn);
        }
    }
    
    // Test main method
    public static void main(String[] args) {
        System.out.println("=== Database Connection Test ===");
        
        // Test basic connection
        boolean connected = testConnection();
        
        if (connected) {
            System.out.println("\n=== Database Structure ===");
            checkDatabaseTables();
            
            System.out.println("\n=== Users Data ===");
            listUsers();
            
            // Try a sample query
            System.out.println("\n=== Sample Query ===");
            executeSQL("SELECT COUNT(*) as TotalUsers FROM users");
        }
    }

	public static void initialize() {
		// TODO Auto-generated method stub
		
	}
}