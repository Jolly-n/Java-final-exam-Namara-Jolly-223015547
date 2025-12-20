package com.securitysystem.utils;

import java.util.Properties;

public class ConfigManager {
    private static Properties dbProperties = null;
    
    static {
        loadConfig();
    }
    
    public static void loadConfig() {
        System.out.println("Loading configuration...");
        dbProperties = new Properties();
        
        // Set default database properties
        dbProperties.setProperty("db.url", "jdbc:mysql://localhost:3306/security_automation_system");
        dbProperties.setProperty("db.user", "root");
        dbProperties.setProperty("db.password", "");
        dbProperties.setProperty("db.driver", "com.mysql.cj.jdbc.Driver");
        
        System.out.println("Configuration loaded successfully.");
    }
    
    public static Properties getDatabaseProperties() {
        if (dbProperties == null) {
            loadConfig();
        }
        return dbProperties;
    }
    
    public static String getAppName() {
        return "Security Automation System";
    }
    
    public static String getVersion() {
        return "1.0.0";
    }
}