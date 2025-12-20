package com.securitysystem.utils;

import java.awt.Color;

public class AppColors {
    // ============== PROFESSIONAL SECURITY SYSTEM COLOR PALETTE ==============
    
    // Primary Brand Colors (Modern Security Theme)
    public static final Color PRIMARY_DARK = new Color(13, 27, 42);        // Dark Navy
    public static final Color PRIMARY = new Color(27, 38, 59);             // Navy Blue
    public static final Color PRIMARY_LIGHT = new Color(65, 90, 119);      // Steel Blue
    public static final Color PRIMARY_ACCENT = new Color(41, 128, 185);    // Bright Blue
    
    // Secondary Colors
    public static final Color SECONDARY = new Color(224, 122, 95);         // Coral (Alerts/Notifications)
    public static final Color SECONDARY_LIGHT = new Color(240, 178, 161);  // Light Coral
    public static final Color ACCENT = new Color(118, 171, 174);           // Teal (Active/Online)
    public static final Color ACCENT_LIGHT = new Color(178, 223, 219);     // Light Teal
    
    // UI Background Colors
    public static final Color BACKGROUND = new Color(245, 248, 250);       // Very Light Gray-Blue
    public static final Color CARD_BG = Color.WHITE;                       // Pure White Cards
    public static final Color PANEL_BG = new Color(248, 249, 250);         // Light Panel BG
    public static final Color SIDEBAR_BG = new Color(34, 49, 63);          // Dark Sidebar
    
    // Text Colors
    public static final Color TEXT_PRIMARY = new Color(33, 33, 33);        // Almost Black
    public static final Color TEXT_SECONDARY = new Color(117, 117, 117);   // Medium Gray
    public static final Color TEXT_LIGHT = new Color(158, 158, 158);       // Light Gray
    public static final Color TEXT_DISABLED = new Color(189, 189, 189);    // Disabled Gray
    public static final Color TEXT_ON_DARK = Color.WHITE;                  // White on Dark BG
    public static final Color TEXT_ON_LIGHT = new Color(33, 33, 33);       // Dark on Light BG
    
    // Status & Alert Colors
    public static final Color SUCCESS = new Color(46, 204, 113);           // Bright Green
    public static final Color SUCCESS_LIGHT = new Color(200, 230, 201);    // Light Green
    public static final Color SUCCESS_DARK = new Color(39, 174, 96);       // Dark Green
    
    public static final Color WARNING = new Color(241, 196, 15);          // Amber/Yellow
    public static final Color WARNING_LIGHT = new Color(255, 224, 178);   // Light Amber
    public static final Color WARNING_DARK = new Color(230, 126, 34);     // Dark Orange
    
    public static final Color DANGER = new Color(231, 76, 60);            // Bright Red
    public static final Color DANGER_LIGHT = new Color(255, 205, 210);    // Light Red
    public static final Color DANGER_DARK = new Color(192, 57, 43);       // Dark Red
    
    public static final Color INFO = new Color(52, 152, 219);             // Sky Blue
    public static final Color INFO_LIGHT = new Color(179, 229, 252);      // Light Blue
    public static final Color INFO_DARK = new Color(41, 128, 185);        // Dark Blue
    
    public static final Color NEUTRAL = new Color(149, 165, 166);         // Gray
    public static final Color NEUTRAL_LIGHT = new Color(236, 240, 241);   // Light Gray
    
    // Special UI Colors
    public static final Color HIGHLIGHT = new Color(255, 234, 167);       // Yellow Highlight
    public static final Color SELECTION = new Color(220, 237, 255);       // Blue Selection
    public static final Color HOVER = new Color(240, 248, 255);           // Very Light Blue Hover
    
    // Border Colors
    public static final Color BORDER_LIGHT = new Color(222, 226, 230);    // Light Gray Border
    public static final Color BORDER_MEDIUM = new Color(206, 212, 218);   // Medium Gray Border
    public static final Color BORDER_DARK = new Color(173, 181, 189);     // Dark Gray Border
    public static final Color BORDER_ACCENT = new Color(26, 188, 156);    // Teal Border
    
    // Gradient Colors (for headers)
    public static final Color GRADIENT_START = new Color(44, 62, 80);     // Header Gradient Start
    public static final Color GRADIENT_END = new Color(52, 73, 94);       // Header Gradient End
    public static final Color GRADIENT_ACCENT = new Color(26, 188, 156);  // Accent Gradient
    
    // Button Colors
    public static final Color BTN_PRIMARY = PRIMARY_ACCENT;
    public static final Color BTN_PRIMARY_HOVER = new Color(41, 128, 185);
    public static final Color BTN_PRIMARY_ACTIVE = new Color(31, 97, 141);
    
    public static final Color BTN_SUCCESS = SUCCESS;
    public static final Color BTN_SUCCESS_HOVER = SUCCESS_DARK;
    
    public static final Color BTN_DANGER = DANGER;
    public static final Color BTN_DANGER_HOVER = DANGER_DARK;
    
    public static final Color BTN_WARNING = WARNING;
    public static final Color BTN_WARNING_HOVER = WARNING_DARK;
    
    public static final Color BTN_INFO = INFO;
    public static final Color BTN_INFO_HOVER = INFO_DARK;
    
    public static final Color BTN_SECONDARY = SECONDARY;
    public static final Color BTN_SECONDARY_HOVER = new Color(205, 97, 85);
    
    public static final Color BTN_DISABLED = new Color(189, 189, 189);
    
    // Table Colors
    public static final Color TABLE_HEADER = new Color(248, 249, 250);
    public static final Color TABLE_ROW_EVEN = Color.WHITE;
    public static final Color TABLE_ROW_ODD = new Color(250, 250, 250);
    public static final Color TABLE_ROW_HOVER = new Color(245, 248, 250);
    public static final Color TABLE_ROW_SELECTED = new Color(220, 237, 255);
    
    // Chart Colors (for reports/dashboard)
    public static final Color[] CHART_COLORS = {
        new Color(52, 152, 219),    // Blue
        new Color(46, 204, 113),    // Green
        new Color(155, 89, 182),    // Purple
        new Color(241, 196, 15),    // Yellow
        new Color(230, 126, 34),    // Orange
        new Color(231, 76, 60),     // Red
        new Color(26, 188, 156),    // Teal
        new Color(149, 165, 166)    // Gray
    };
    
    // ============== UTILITY METHODS ==============
    
    /**
     * Get status color based on status string
     */
    public static Color getStatusColor(String status) {
        if (status == null) return NEUTRAL;
        
        String upperStatus = status.toUpperCase();
        switch (upperStatus) {
            // Camera/System Status
            case "ACTIVE":
            case "ONLINE":
            case "RUNNING":
            case "OPERATIONAL":
                return SUCCESS;
                
            case "INACTIVE":
            case "OFFLINE":
            case "STOPPED":
                return DANGER;
                
            case "MAINTENANCE":
            case "UPDATING":
            
                return WARNING;
                
            // Alert Status
            case "RESOLVED":
            case "COMPLETED":
            case "CLOSED":
                return SUCCESS;
                
            case "ACKNOWLEDGED":
            case "IN_PROGRESS":
            case "PROCESSING":
                return INFO;
                
            case "NEW":
            case "PENDING":
            case "OPEN":
                return WARNING;
                
            case "CRITICAL":
            case "URGENT":
            case "FAILED":
                return DANGER;
                
            // User Roles
            case "ADMIN":
                return DANGER;
                
            case "OPERATOR":
                return INFO;
                
            case "VIEWER":
            case "USER":
                return SUCCESS;
                
            default:
                return NEUTRAL;
        }
    }
    
    /**
     * Get severity color for alerts
     */
    public static Color getSeverityColor(String severity) {
        if (severity == null) return NEUTRAL;
        
        String upperSeverity = severity.toUpperCase();
        switch (upperSeverity) {
            case "CRITICAL":
            case "EMERGENCY":
                return new Color(192, 57, 43);  // Dark Red
                
            case "HIGH":
            case "URGENT":
                return new Color(231, 76, 60);  // Bright Red
                
            case "MEDIUM":
            case "NORMAL":
                return new Color(241, 196, 15); // Amber
                
            case "LOW":
            case "INFO":
                return new Color(52, 152, 219); // Blue
                
            default:
                return NEUTRAL;
        }
    }
    
    /**
     * Get role color for user badges
     */
    public static Color getRoleColor(String role) {
        if (role == null) return NEUTRAL;
        
        String upperRole = role.toUpperCase();
        switch (upperRole) {
            case "ADMIN":
            case "ADMINISTRATOR":
                return DANGER;
                
            case "OPERATOR":
            case "MANAGER":
            case "SUPERVISOR":
                return INFO;
                
            case "VIEWER":
            case "USER":
            case "STAFF":
                return SUCCESS;
                
            case "GUEST":
            case "VISITOR":
                return WARNING;
                
            default:
                return NEUTRAL;
        }
    }
    
    /**
     * Get a lighter version of a color
     */
    public static Color getLightVersion(Color color) {
        int r = Math.min(255, color.getRed() + 40);
        int g = Math.min(255, color.getGreen() + 40);
        int b = Math.min(255, color.getBlue() + 40);
        return new Color(r, g, b);
    }
    
    /**
     * Get a darker version of a color
     */
    public static Color getDarkVersion(Color color) {
        int r = Math.max(0, color.getRed() - 40);
        int g = Math.max(0, color.getGreen() - 40);
        int b = Math.max(0, color.getBlue() - 40);
        return new Color(r, g, b);
    }
    
    /**
     * Get color for number value (green for positive, red for negative)
     */
    public static Color getValueColor(int value) {
        if (value > 0) return SUCCESS;
        if (value < 0) return DANGER;
        return NEUTRAL;
    }
    
    /**
     * Get percentage color (green for high, red for low)
     */
    public static Color getPercentageColor(double percentage) {
        if (percentage >= 80) return SUCCESS;
        if (percentage >= 50) return INFO;
        if (percentage >= 30) return WARNING;
        return DANGER;
    }
    
    /**
     * Get chart color by index (cycles through chart colors)
     */
    public static Color getChartColor(int index) {
        return CHART_COLORS[index % CHART_COLORS.length];
    }
    
    /**
     * Check if color is dark (for determining text color)
     */
    public static boolean isDarkColor(Color color) {
        // Calculate relative luminance
        double luminance = (0.299 * color.getRed() + 0.587 * color.getGreen() + 0.114 * color.getBlue()) / 255;
        return luminance < 0.5;
    }
    
    /**
     * Get appropriate text color for a background color
     */
    public static Color getContrastTextColor(Color backgroundColor) {
        return isDarkColor(backgroundColor) ? Color.WHITE : TEXT_PRIMARY;
    }
}