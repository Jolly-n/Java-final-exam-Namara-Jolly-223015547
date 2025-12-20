package com.securitysystem.main;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import com.securitysystem.services.AuthService;
import com.securitysystem.ui.frames.LoginFrame;
import javax.swing.*;

public class MainApplication {
    public static void main(String[] args) {
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Note: Could not set system look and feel");
        }
        
        // Show splash screen
        showSplashScreen();
        
        // Initialize database
        initDatabase();
        
        // Start the application
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // Create and show login frame
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
                loginFrame.setLocationRelativeTo(null);
                
                // Hide splash screen
                hideSplashScreen();
            }
        });
    }
    
    private static void initializeAdminUser() {
        System.out.println("\n=== INITIALIZING ADMIN USER ===");
        
        AuthService authService = new AuthService();
        
        // List current users
        authService.listAllUsers();
        
        // Create admin if needed
        boolean adminCreated = authService.createDefaultAdmin();
        
        if (adminCreated) {
            System.out.println("\nAdmin user is ready!");
            System.out.println("   Username: admin");
            System.out.println("   Password: admin123");
            
            // Also create test users
            authService.createTestUsers();
        }
    }
    
    private static JWindow splashScreen;
    
    private static void showSplashScreen() {
        splashScreen = new JWindow();
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(new Color(13, 71, 161));
        
        // Add title
        JLabel title = new JLabel("Security Automation System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(40, 20, 20, 20));
        
        // Add loading message
        JLabel loading = new JLabel("Initializing...", SwingConstants.CENTER);
        loading.setFont(new Font("Arial", Font.PLAIN, 14));
        loading.setForeground(new Color(200, 200, 200));
        loading.setBorder(BorderFactory.createEmptyBorder(0, 20, 40, 20));
        
        content.add(title, BorderLayout.CENTER);
        content.add(loading, BorderLayout.SOUTH);
        
        splashScreen.setContentPane(content);
        splashScreen.setSize(400, 200);
        splashScreen.setLocationRelativeTo(null);
        splashScreen.setVisible(true);
    }
    
    private static void hideSplashScreen() {
        if (splashScreen != null) {
            splashScreen.dispose();
        }
    }
    
    private static void initDatabase() {
        System.out.println("=== Database Initialization ===");
        
        // Test connection
        boolean connected = testConnection();
        
        if (connected) {
            System.out.println("Database connected successfully");
            checkTables();
            initializeAdminUser();
        } else {
            System.out.println("Warning: Could not connect to database");
            showWarning("Database Connection",
                "Cannot connect to database. Please check:\n" +
                "1. MySQL service is running\n" +
                "2. Database 'security_automation_system' exists\n" +
                "3. Username: root, Password: [empty]\n\n" +
                "You can still use the application, but database features will not work.");
        }
    }
    
    private static boolean testConnection() {
        Connection conn = null;
        try {
            // Simple direct connection test
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://localhost:3306/security_automation_system";
            String user = "root";
            String password = "";
            
            conn = DriverManager.getConnection(url, user, password);
            if (conn != null && !conn.isClosed()) {
                System.out.println("Database connection OK");
                return true;
            }
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver not found. Add mysql-connector-java.jar to your project.");
            return false;
        } catch (Exception e) {
            System.err.println("Database connection error: " + e.getMessage());
            if (e.getMessage().contains("Communications link failure")) {
                System.err.println("MySQL service is not running. Start it with: net start mysql80");
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (Exception e) {
                    // Ignore close error
                }
            }
        }
        return false;
    }
    
    private static void checkTables() {
        Connection conn = null;
        Statement stmt = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://localhost:3306/security_automation_system";
            String user = "root";
            String password = "";
            
            conn = DriverManager.getConnection(url, user, password);
            stmt = conn.createStatement();
            
            System.out.println("Checking database tables...");
            
            // Check users table
            try {
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM users");
                if (rs.next()) {
                    int count = rs.getInt("count");
                    System.out.println("Users table exists with " + count + " users");
                }
                rs.close();
            } catch (Exception e) {
                System.err.println("Users table missing or error: " + e.getMessage());
                createTables(conn);
            }
            
            // Check other tables
            String[] tables = {"alerts", "cameras", "events", "logs", "access_control"};
            for (String table : tables) {
                try {
                    stmt.executeQuery("SELECT 1 FROM " + table + " LIMIT 1");
                    System.out.println(table + " table exists");
                } catch (Exception e) {
                    System.err.println(table + " table missing or error");
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error checking tables: " + e.getMessage());
        } finally {
            if (stmt != null) {
                try { stmt.close(); } catch (Exception e) {}
            }
            if (conn != null) {
                try { conn.close(); } catch (Exception e) {}
            }
        }
    }
    
    private static void createTables(Connection conn) {
        System.out.println("Creating missing tables...");
        Statement stmt = null;
        try {
            stmt = conn.createStatement();
            
            // Create users table if it doesn't exist
            String createUsersTable = 
                "CREATE TABLE IF NOT EXISTS users (" +
                "  UserID INT NOT NULL AUTO_INCREMENT," +
                "  Username VARCHAR(50) NOT NULL," +
                "  PasswordHash VARCHAR(255) NOT NULL," +
                "  Email VARCHAR(100) NOT NULL," +
                "  FullName VARCHAR(100) NOT NULL," +
                "  Role ENUM('Admin','Operator','Viewer') NOT NULL," +
                "  CreatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  LastLogin TIMESTAMP NULL," +
                "  PRIMARY KEY (UserID)," +
                "  UNIQUE KEY (Username)," +
                "  UNIQUE KEY (Email)" +
                ") ENGINE=MyISAM";
            
            stmt.execute(createUsersTable);
            System.out.println("Created users table");
            
            // Create other essential tables
            String[] tableQueries = {
                "CREATE TABLE IF NOT EXISTS alerts (" +
                "  AlertID INT NOT NULL AUTO_INCREMENT," +
                "  ReferenceID INT NOT NULL," +
                "  Description TEXT NOT NULL," +
                "  Date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  Status ENUM('New','Acknowledged','Resolved') NOT NULL," +
                "  Remarks TEXT," +
                "  PRIMARY KEY (AlertID)" +
                ") ENGINE=MyISAM",
                
                "CREATE TABLE IF NOT EXISTS cameras (" +
                "  CameraID INT NOT NULL AUTO_INCREMENT," +
                "  CameraName VARCHAR(100) NOT NULL," +
                "  Location VARCHAR(100) NOT NULL," +
                "  Status ENUM('Active','Inactive','Maintenance') NOT NULL," +
                "  CreatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  PRIMARY KEY (CameraID)" +
                ") ENGINE=MyISAM",
                
                "CREATE TABLE IF NOT EXISTS logs (" +
                "  LogID INT NOT NULL AUTO_INCREMENT," +
                "  UserID INT DEFAULT NULL," +
                "  Action VARCHAR(100) NOT NULL," +
                "  Details TEXT NOT NULL," +
                "  CreatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  PRIMARY KEY (LogID)" +
                ") ENGINE=MyISAM"
            };
            
            for (String query : tableQueries) {
                stmt.execute(query);
            }
            System.out.println("Created essential tables");
            
        } catch (Exception e) {
            System.err.println("Error creating tables: " + e.getMessage());
        } finally {
            if (stmt != null) {
                try { stmt.close(); } catch (Exception e) {}
            }
        }
    }
    
    private static void createAdminIfNeeded() {
        System.out.println("Checking admin user...");
        try {
            AuthService authService = new AuthService();
            boolean success = authService.createDefaultAdmin();
            if (success) {
                System.out.println("Admin user ready");
            } else {
                System.out.println("Could not create admin user");
            }
        } catch (Exception e) {
            System.err.println("Error with admin user: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void showWarning(String title, String message) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                JOptionPane.showMessageDialog(null,  JOptionPane.WARNING_MESSAGE);
            }
        });
    }
    
    // Utility method to get application version
    public static String getVersion() {
        return "1.0.0";
    }
    
    // Utility method to get application name
    public static String getAppName() {
        return "Security Automation System";
    }
}