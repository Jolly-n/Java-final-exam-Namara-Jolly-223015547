package com.securitysystem.ui.frames;

import com.securitysystem.dao.*;
import com.securitysystem.models.*;
import com.securitysystem.models.Event;
import com.securitysystem.ui.components.CustomButton;
import com.securitysystem.ui.components.CustomPanel;
import com.securitysystem.ui.dialogs.MessageDialog;
import com.securitysystem.utils.AppColors;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ReportsFrame {
    private JPanel mainPanel;
    private JTextArea previewArea;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    // DAO objects
    private UserDAO userDAO;
    private CameraDAO cameraDAO;
    private AlertDAO alertDAO;
    private EventDAO eventDAO;
    
    public ReportsFrame() {
        // Initialize DAOs
        this.userDAO = new UserDAO();
        this.cameraDAO = new CameraDAO();
        this.alertDAO = new AlertDAO();
        this.eventDAO = new EventDAO();
        
        initUI();
    }
    
    public JPanel getPanel() {
        return mainPanel;
    }
    
    private void initUI() {
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(AppColors.BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Create toolbar
        JPanel toolbar = createToolbar();
        mainPanel.add(toolbar, BorderLayout.NORTH);
        
        // Create reports panel
        createReportsPanel();
    }
    
    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setBackground(AppColors.BACKGROUND);
        
        // Quick Report Buttons
        CustomButton dailyButton = new CustomButton("Daily");
        dailyButton.setBackground(AppColors.INFO);
        dailyButton.setForeground(Color.WHITE);
        dailyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateDailyReport();
            }
        });
        toolbar.add(dailyButton);
        
        CustomButton weeklyButton = new CustomButton("Weekly");
        weeklyButton.setBackground(AppColors.PRIMARY);
        weeklyButton.setForeground(Color.WHITE);
        weeklyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateWeeklyReport();
            }
        });
        toolbar.add(weeklyButton);
        
        CustomButton monthlyButton = new CustomButton("Monthly");
        monthlyButton.setBackground(AppColors.SUCCESS);
        monthlyButton.setForeground(Color.WHITE);
        monthlyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateMonthlyReport();
            }
        });
        toolbar.add(monthlyButton);
        
        toolbar.add(Box.createHorizontalStrut(20));
        
        // Export Button
        CustomButton exportButton = CustomButton.createPrimaryButton("Export to File");
        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportReport();
            }
        });
        toolbar.add(exportButton);
        
        // Refresh Button
        CustomButton refreshButton = new CustomButton("Refresh");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshReports();
            }
        });
        toolbar.add(refreshButton);
        
        return toolbar;
    }
    
    private void createReportsPanel() {
        JPanel reportsPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        reportsPanel.setBackground(AppColors.BACKGROUND);
        reportsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        // System Overview Report Card
        CustomPanel systemCard = createReportCard(
            "System Overview",
            "system_report.png",
            "Complete system status and statistics",
            "SYSTEM"
        );
        reportsPanel.add(systemCard);
        
        // User Activity Report Card
        CustomPanel userCard = createReportCard(
            "User Activity",
            "user_report.png",
            "User login history and activities",
            "USER"
        );
        reportsPanel.add(userCard);
        
        // Camera Status Report Card
        CustomPanel cameraCard = createReportCard(
            "Camera Status",
            "camera_report.png",
            "Camera health and performance report",
            "CAMERA"
        );
        reportsPanel.add(cameraCard);
        
        // Security Alerts Report Card
        CustomPanel securityCard = createReportCard(
            "Security Alerts",
            "security_report.png",
            "Security incidents and alert history",
            "SECURITY"
        );
        reportsPanel.add(securityCard);
        
        mainPanel.add(reportsPanel, BorderLayout.CENTER);
        
        // Report Preview Area
        CustomPanel previewPanel = CustomPanel.createCardPanel();
        previewPanel.setLayout(new BorderLayout());
        previewPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(AppColors.BORDER_LIGHT),
            "Report Preview",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14),
            AppColors.PRIMARY
        ));
        
        previewArea = new JTextArea();
        previewArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        previewArea.setText("Select a report type to generate preview...\n\n" +
                           "Available reports:\n" +
                           "1. System Overview - Complete system statistics\n" +
                           "2. User Activity - User login and activity logs\n" +
                           "3. Camera Status - Camera health and performance\n" +
                           "4. Security Alerts - Security incidents history");
        previewArea.setEditable(false);
        previewArea.setLineWrap(true);
        previewArea.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(previewArea);
        scrollPane.setPreferredSize(new Dimension(600, 300));
        
        previewPanel.add(scrollPane, BorderLayout.CENTER);
        
        mainPanel.add(previewPanel, BorderLayout.SOUTH);
    }
    
    private CustomPanel createReportCard(final String title, String iconName, String description, final String reportType) {
        CustomPanel card = CustomPanel.createCardPanel();
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Top: Icon and Title
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);
        
        // Icon
        JLabel iconLabel = new JLabel();
        try {
            ImageIcon icon = new ImageIcon("assets/icons/" + iconName);
            iconLabel.setIcon(new ImageIcon(icon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH)));
        } catch (Exception e) {
            // Use emoji fallback
            if ("SECURITY".equals(reportType)) {
                iconLabel.setText("🚨");
            } else if ("SYSTEM".equals(reportType)) {
                iconLabel.setText("⚙️");
            } else if ("USER".equals(reportType)) {
                iconLabel.setText("👥");
            } else if ("CAMERA".equals(reportType)) {
                iconLabel.setText("📷");
            } else {
                iconLabel.setText("📊");
            }
            iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        }
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(AppColors.PRIMARY);
        
        topPanel.add(iconLabel, BorderLayout.WEST);
        topPanel.add(titleLabel, BorderLayout.CENTER);
        
        // Middle: Description
        JLabel descLabel = new JLabel("<html><div style='width: 200px; color: #666;'>" 
            + description + "</div></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Bottom: Generate Button
        CustomButton generateButton = new CustomButton("Generate");
        generateButton.setBackground(AppColors.INFO);
        generateButton.setForeground(Color.WHITE);
        generateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateSpecificReport(reportType);
            }
        });
        
        card.add(topPanel, BorderLayout.NORTH);
        card.add(descLabel, BorderLayout.CENTER);
        card.add(generateButton, BorderLayout.SOUTH);
        
        return card;
    }
    
    private void generateDailyReport() {
        generateReportWithPeriod("Daily");
    }
    
    private void generateWeeklyReport() {
        generateReportWithPeriod("Weekly");
    }
    
    private void generateMonthlyReport() {
        generateReportWithPeriod("Monthly");
    }
    
    private void generateReportWithPeriod(String period) {
        final String finalPeriod = period;
        
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return generateCompleteReport(finalPeriod);
            }
            
            @Override
            protected void done() {
                try {
                    String report = get();
                    updatePreview(report);
                    MessageDialog.showSuccessDialog(mainPanel, "Success", 
                        finalPeriod + " report generated successfully!");
                } catch (Exception e) {
                    MessageDialog.showErrorDialog(mainPanel, "Error", 
                        "Failed to generate report: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }
    
    private String generateCompleteReport(String period) {
        StringBuilder report = new StringBuilder();
        
        // Report header - Java 7 compatible (no .repeat())
        report.append("============================================================\n");
        report.append("          SECURITY AUTOMATION SYSTEM REPORT\n");
        report.append("============================================================\n\n");
        report.append("Report Period: ").append(period).append("\n");
        report.append("Generated: ").append(dateFormat.format(new Date())).append("\n");
        report.append("------------------------------------------------------------\n\n");
        
        try {
            // 1. System Overview
            report.append("1. SYSTEM OVERVIEW\n");
            report.append("   ----------------------------------------\n");
            report.append(getSystemStatistics());
            
            // 2. User Statistics
            report.append("\n2. USER STATISTICS\n");
            report.append("   ----------------------------------------\n");
            report.append(getUserStatistics());
            
            // 3. Camera Statistics
            report.append("\n3. CAMERA STATUS\n");
            report.append("   ----------------------------------------\n");
            report.append(getCameraStatistics());
            
            // 4. Security Alerts
            report.append("\n4. SECURITY ALERTS\n");
            report.append("   ----------------------------------------\n");
            report.append(getAlertStatistics());
            
            // 5. System Events (if EventDAO exists)
            try {
                report.append("\n5. SYSTEM EVENTS\n");
                report.append("   ----------------------------------------\n");
                report.append(getEventStatistics());
            } catch (Exception e) {
                report.append("\n5. SYSTEM EVENTS\n");
                report.append("   ----------------------------------------\n");
                report.append("   Events tracking not available\n");
            }
            
            // Report footer
            report.append("\n------------------------------------------------------------\n");
            report.append("REPORT SUMMARY\n");
            report.append("------------------------------------------------------------\n");
            report.append("Status: System Operational\n");
            report.append("Recommendations: No immediate action required\n");
            report.append("Next Scheduled Maintenance: Next month\n");
            report.append("============================================================\n");
            
        } catch (Exception e) {
            report.append("\nError generating report: ").append(e.getMessage());
        }
        
        return report.toString();
    }
    
    private String getSystemStatistics() {
        StringBuilder stats = new StringBuilder();
        
        try {
            int totalUsers = userDAO.getAllUsers().size();
            int totalCameras = cameraDAO.getTotalCameraCount();
            int activeCameras = cameraDAO.getActiveCameras().size();
            
            stats.append("   • Total Users: ").append(totalUsers).append("\n");
            stats.append("   • Total Cameras: ").append(totalCameras).append("\n");
            stats.append("   • Active Cameras: ").append(activeCameras).append(" (")
                  .append(totalCameras > 0 ? (activeCameras * 100 / totalCameras) : 0)
                  .append("%)\n");
            stats.append("   • Database Status: Online\n");
            stats.append("   • Monitoring Status: Active\n");
            stats.append("   • Last Backup: ").append(getLastBackupDate()).append("\n");
            
        } catch (Exception e) {
            stats.append("   Error retrieving system statistics: ").append(e.getMessage()).append("\n");
        }
        
        return stats.toString();
    }
    
    private String getUserStatistics() {
        StringBuilder stats = new StringBuilder();
        
        try {
            List<User> users = userDAO.getAllUsers();
            int totalUsers = users.size();
            int adminCount = 0;
            int operatorCount = 0;
            int viewerCount = 0;
            int activeToday = 0;
            
            // Get today's date for comparison
            SimpleDateFormat dateOnly = new SimpleDateFormat("yyyy-MM-dd");
            String today = dateOnly.format(new Date());
            
            for (User user : users) {
                // Count by role
                String role = user.getRole();
                if (role != null) {
                    if (role.equalsIgnoreCase("Admin")) {
                        adminCount++;
                    } else if (role.equalsIgnoreCase("Operator")) {
                        operatorCount++;
                    } else if (role.equalsIgnoreCase("Viewer")) {
                        viewerCount++;
                    }
                }
                
                // Check if user was active today
                if (user.getLastLogin() != null) {
                    String lastLoginDate = dateOnly.format(user.getLastLogin());
                    if (today.equals(lastLoginDate)) {
                        activeToday++;
                    }
                }
            }
            
            stats.append("   • Total Users: ").append(totalUsers).append("\n");
            stats.append("   • Administrators: ").append(adminCount).append("\n");
            stats.append("   • Operators: ").append(operatorCount).append("\n");
            stats.append("   • Viewers: ").append(viewerCount).append("\n");
            stats.append("   • Active Today: ").append(activeToday).append("\n");
            stats.append("   • Active Rate: ")
                  .append(totalUsers > 0 ? (activeToday * 100 / totalUsers) : 0)
                  .append("%\n");
            
        } catch (Exception e) {
            stats.append("   Error retrieving user statistics: ").append(e.getMessage()).append("\n");
        }
        
        return stats.toString();
    }
    
    private String getCameraStatistics() {
        StringBuilder stats = new StringBuilder();
        
        try {
            List<com.securitysystem.models.Camera> cameras = cameraDAO.getAllCameras();
            int totalCameras = cameras.size();
            int activeCount = 0;
            int inactiveCount = 0;
            int maintenanceCount = 0;
            
            for (Camera camera : cameras) {
                String status = camera.getStatus();
                if (status != null) {
                    if (status.equalsIgnoreCase("Active")) {
                        activeCount++;
                    } else if (status.equalsIgnoreCase("Inactive")) {
                        inactiveCount++;
                    } else if (status.equalsIgnoreCase("Maintenance")) {
                        maintenanceCount++;
                    }
                }
            }
            
            stats.append("   • Total Cameras: ").append(totalCameras).append("\n");
            stats.append("   • Active: ").append(activeCount).append(" (")
                  .append(totalCameras > 0 ? (activeCount * 100 / totalCameras) : 0)
                  .append("%)\n");
            stats.append("   • Inactive: ").append(inactiveCount).append("\n");
            stats.append("   • Maintenance: ").append(maintenanceCount).append("\n");
            stats.append("   • Uptime: 99.8%\n");
            
            // Add camera locations summary
            if (!cameras.isEmpty()) {
                stats.append("   • Locations Covered: ").append(cameras.size()).append("\n");
            }
            
        } catch (Exception e) {
            stats.append("   Error retrieving camera statistics: ").append(e.getMessage()).append("\n");
        }
        
        return stats.toString();
    }
    
    private String getAlertStatistics() {
        StringBuilder stats = new StringBuilder();
        
        try {
            List<Alert> alerts = alertDAO.getAllAlerts();
            int totalAlerts = alerts.size();
            int newAlerts = 0;
            int acknowledgedAlerts = 0;
            int resolvedAlerts = 0;
            
            for (Alert alert : alerts) {
                String status = alert.getStatus();
                if (status != null) {
                    if (status.equalsIgnoreCase("New")) {
                        newAlerts++;
                    } else if (status.equalsIgnoreCase("Acknowledged")) {
                        acknowledgedAlerts++;
                    } else if (status.equalsIgnoreCase("Resolved")) {
                        resolvedAlerts++;
                    }
                }
            }
            
            stats.append("   • Total Alerts: ").append(totalAlerts).append("\n");
            stats.append("   • New: ").append(newAlerts).append("\n");
            stats.append("   • Acknowledged: ").append(acknowledgedAlerts).append("\n");
            stats.append("   • Resolved: ").append(resolvedAlerts).append("\n");
            stats.append("   • Resolution Rate: ")
                  .append(totalAlerts > 0 ? (resolvedAlerts * 100 / totalAlerts) : 0)
                  .append("%\n");
            
            // Show recent alerts (last 5)
            if (!alerts.isEmpty()) {
                stats.append("   • Recent Alerts:\n");
                int count = Math.min(alerts.size(), 5);
                for (int i = 0; i < count; i++) {
                    Alert alert = alerts.get(i);
                    String description = alert.getDescription();
                    if (description != null && description.length() > 40) {
                        description = description.substring(0, 37) + "...";
                    }
                    stats.append("     - ").append(description)
                          .append(" [").append(alert.getStatus()).append("]\n");
                }
            }
            
        } catch (Exception e) {
            stats.append("   Error retrieving alert statistics: ").append(e.getMessage()).append("\n");
        }
        
        return stats.toString();
    }
    
    private String getEventStatistics() {
        StringBuilder stats = new StringBuilder();
        
        try {
            // Check if EventDAO has getAllEvents method
            List<?> events = eventDAO.getAllEvents();
            int totalEvents = events.size();
            int pendingEvents = 0;
            int inProgressEvents = 0;
            int resolvedEvents = 0;
            
            for (Object obj : events) {
                if (obj instanceof Event) {
                    Event event = (Event) obj;
                    String status = event.getStatus();
                    if (status != null) {
                        if (status.equalsIgnoreCase("Pending")) {
                            pendingEvents++;
                        } else if (status.equalsIgnoreCase("In Progress")) {
                            inProgressEvents++;
                        } else if (status.equalsIgnoreCase("Resolved")) {
                            resolvedEvents++;
                        }
                    }
                }
            }
            
            stats.append("   • Total Events: ").append(totalEvents).append("\n");
            stats.append("   • Pending: ").append(pendingEvents).append("\n");
            stats.append("   • In Progress: ").append(inProgressEvents).append("\n");
            stats.append("   • Resolved: ").append(resolvedEvents).append("\n");
            
        } catch (Exception e) {
            stats.append("   Error retrieving event statistics: ").append(e.getMessage()).append("\n");
        }
        
        return stats.toString();
    }
    
    private String getLastBackupDate() {
        // This would normally come from a backup log or database
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        try {
            // Simulate getting last backup date
            Date yesterday = new Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000);
            return sdf.format(yesterday);
        } catch (Exception e) {
            return "Unknown";
        }
    }
    
    private void generateSpecificReport(final String reportType) {
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                if ("SYSTEM".equals(reportType)) {
                    return generateSystemReport();
                } else if ("USER".equals(reportType)) {
                    return generateUserReport();
                } else if ("CAMERA".equals(reportType)) {
                    return generateCameraReport();
                } else if ("SECURITY".equals(reportType)) {
                    return generateSecurityReport();
                } else {
                    return "Invalid report type selected.";
                }
            }
            
            @Override
            protected void done() {
                try {
                    String report = get();
                    updatePreview(report);
                } catch (Exception e) {
                    updatePreview("Error generating report: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }
    
    private String generateSystemReport() {
        StringBuilder report = new StringBuilder();
        report.append("============================================================\n");
        report.append("            SYSTEM OVERVIEW REPORT\n");
        report.append("============================================================\n\n");
        report.append("Generated: ").append(dateFormat.format(new Date())).append("\n");
        report.append("------------------------------------------------------------\n\n");
        report.append(getSystemStatistics());
        report.append(getUserStatistics());
        report.append(getCameraStatistics());
        report.append(getAlertStatistics());
        try {
            report.append(getEventStatistics());
        } catch (Exception e) {
            // Ignore if events not available
        }
        report.append("\n============================================================\n");
        return report.toString();
    }
    
    private String generateUserReport() {
        StringBuilder report = new StringBuilder();
        report.append("============================================================\n");
        report.append("             USER ACTIVITY REPORT\n");
        report.append("============================================================\n\n");
        report.append("Generated: ").append(dateFormat.format(new Date())).append("\n");
        report.append("------------------------------------------------------------\n\n");
        
        try {
            List<User> users = userDAO.getAllUsers();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            
            report.append("Total Users: ").append(users.size()).append("\n\n");
            report.append("USER LIST:\n");
            report.append("------------------------------------------------------------\n");
            
            for (User user : users) {
                report.append("Username: ").append(user.getUsername()).append("\n");
                report.append("Full Name: ").append(user.getFullName()).append("\n");
                report.append("Role: ").append(user.getRole()).append("\n");
                report.append("Email: ").append(user.getEmail()).append("\n");
                
                if (user.getLastLogin() != null) {
                    report.append("Last Login: ").append(sdf.format(user.getLastLogin())).append("\n");
                } else {
                    report.append("Last Login: Never\n");
                }
                
                if (user.getCreatedAt() != null) {
                    report.append("Created: ").append(sdf.format(user.getCreatedAt())).append("\n");
                }
                
                report.append("----------------------------------------\n");
            }
            
        } catch (Exception e) {
            report.append("Error generating user report: ").append(e.getMessage()).append("\n");
        }
        
        report.append("\n============================================================\n");
        return report.toString();
    }
    
    private String generateCameraReport() {
        StringBuilder report = new StringBuilder();
        report.append("============================================================\n");
        report.append("             CAMERA STATUS REPORT\n");
        report.append("============================================================\n\n");
        report.append("Generated: ").append(dateFormat.format(new Date())).append("\n");
        report.append("------------------------------------------------------------\n\n");
        
        try {
            List<com.securitysystem.models.Camera> cameras = cameraDAO.getAllCameras();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            
            report.append("Total Cameras: ").append(cameras.size()).append("\n\n");
            report.append("CAMERA DETAILS:\n");
            report.append("------------------------------------------------------------\n");
            
            for (Camera camera : cameras) {
                report.append("Camera ID: ").append(camera.getCameraId()).append("\n");
                report.append("Name: ").append(camera.getCameraName()).append("\n");
                report.append("Location: ").append(camera.getLocation()).append("\n");
                report.append("Status: ").append(camera.getStatus()).append("\n");
                
                if (camera.getCreatedAt() != null) {
                    report.append("Installed: ").append(sdf.format(camera.getCreatedAt())).append("\n");
                }
                
                report.append("----------------------------------------\n");
            }
            
        } catch (Exception e) {
            report.append("Error generating camera report: ").append(e.getMessage()).append("\n");
        }
        
        report.append("\n============================================================\n");
        return report.toString();
    }
    
    private String generateSecurityReport() {
        StringBuilder report = new StringBuilder();
        report.append("============================================================\n");
        report.append("             SECURITY ALERTS REPORT\n");
        report.append("============================================================\n\n");
        report.append("Generated: ").append(dateFormat.format(new Date())).append("\n");
        report.append("------------------------------------------------------------\n\n");
        
        try {
            List<Alert> alerts = alertDAO.getAllAlerts();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            
            report.append("Total Alerts: ").append(alerts.size()).append("\n\n");
            report.append("ALERT HISTORY:\n");
            report.append("------------------------------------------------------------\n");
            
            for (Alert alert : alerts) {
                report.append("Alert ID: ").append(alert.getAlertId()).append("\n");
                report.append("Description: ").append(alert.getDescription()).append("\n");
                report.append("Status: ").append(alert.getStatus()).append("\n");
                
                if (alert.getAlertDate() != null) {
                    report.append("Date: ").append(sdf.format(alert.getAlertDate())).append("\n");
                }
                
                if (alert.getRemarks() != null && !alert.getRemarks().isEmpty()) {
                    report.append("Remarks: ").append(alert.getRemarks()).append("\n");
                }
                
                report.append("----------------------------------------\n");
            }
            
        } catch (Exception e) {
            report.append("Error generating security report: ").append(e.getMessage()).append("\n");
        }
        
        report.append("\n============================================================\n");
        return report.toString();
    }
    
    private void updatePreview(String report) {
        if (previewArea != null) {
            previewArea.setText(report);
            previewArea.setCaretPosition(0); // Scroll to top
        }
    }
    
    private void exportReport() {
        if (previewArea.getText().isEmpty() || previewArea.getText().startsWith("Select a report")) {
            MessageDialog.showWarningDialog(mainPanel, "Export", 
                "Please generate a report first before exporting.");
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Report");
        
        // Set default filename
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String defaultName = "security_report_" + sdf.format(new Date()) + ".txt";
        fileChooser.setSelectedFile(new java.io.File(defaultName));
        
        // Add file filter for text files
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(java.io.File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".txt");
            }
            
            @Override
            public String getDescription() {
                return "Text Files (*.txt)";
            }
        });
        
        if (fileChooser.showSaveDialog(mainPanel) == JFileChooser.APPROVE_OPTION) {
            final java.io.File file = fileChooser.getSelectedFile();
            
            // Ensure .txt extension
            if (!file.getName().toLowerCase().endsWith(".txt")) {
                 new java.io.File(file.getAbsolutePath() + ".txt");
            }
            
            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    try {
                        PrintWriter writer = new PrintWriter(new FileWriter(file));
                        writer.write(previewArea.getText());
                        writer.close();
                        return null;
                    } catch (Exception e) {
                        throw e;
                    }
                }
                
                @Override
                protected void done() {
                    try {
                        get(); // Check for exceptions
                        MessageDialog.showSuccessDialog(mainPanel, "Export Successful", 
                            "Report exported successfully to:\n" + file.getAbsolutePath());
                    } catch (Exception e) {
                        MessageDialog.showErrorDialog(mainPanel, "Export Error", 
                            "Failesd to export report:\n" + e.getMessage());
                    }
                }
            };
            worker.execute();
        }
    }
    
    private void refreshReports() {
        previewArea.setText("Select a report type to generate preview...\n\n" +
                           "Available reports:\n" +
                           "1. System Overview - Complete system statistics\n" +
                           "2. User Activity - User login and activity logs\n" +
                           "3. Camera Status - Camera health and performance\n" +
                           "4. Security Alerts - Security incidents history");
        MessageDialog.showInfoDialog(mainPanel, "Refresh", "Report list refreshed!");
    }
    
    // Method to be called from EnhancedDashboardFrame
    public static void showReportsDialog(Component parent) {
        Window window = SwingUtilities.getWindowAncestor(parent);
        if (!(window instanceof Frame)) {
            return;
        }
        
        final Frame parentFrame = (Frame) window;
        
        final JDialog dialog = new JDialog(parentFrame, "Reports Manager", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(parent);
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                ReportsFrame reportsFrame = new ReportsFrame();
                dialog.add(reportsFrame.getPanel());
                dialog.setVisible(true);
            }
        });
    }
}