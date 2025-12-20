package com.securitysystem.ui.frames;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.securitysystem.dao.AccessLogDAO;
import com.securitysystem.dao.AlertDAO;
import com.securitysystem.dao.CameraDAO;
import com.securitysystem.dao.EventDAO;
import com.securitysystem.dao.UserDAO;
import com.securitysystem.models.Alert;
import com.securitysystem.models.Event;
import com.securitysystem.models.User;
import com.securitysystem.models.Camera;
import com.securitysystem.services.AuthService;
import com.securitysystem.services.SecurityMonitor;
import com.securitysystem.ui.components.CustomPanel;
import com.securitysystem.main.*;

public class DashboardFrame extends JFrame {
    private User currentUser;
    private AuthService authService;
    private JLabel userLabel;
    private JLabel timeLabel;
    private JTabbedPane tabbedPane;
    private SecurityMonitor securityMonitor;
    
    // Statistics labels
    private JLabel totalUsersLabel;
    private JLabel totalCamerasLabel;
    private JLabel activeCamerasLabel;
    private JLabel newAlertsLabel;
    private JLabel totalEventsLabel;
    
    // Management frames
    private UserManagementFrame userManagementFrame;
    private CameraManagementFrame cameraManagementFrame;
    private CameraPanel cameraPanel;
    
    // Status panel label
    private JLabel statusInfoLabel;
    
    // Table models for real-time updates
    private DefaultTableModel alertsTableModel;
    private DefaultTableModel eventsTableModel;
    private DefaultTableModel accessLogsTableModel;
    
    // Color scheme
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);      // Dark Blue
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);    // Blue
    private final Color SUCCESS_COLOR = new Color(46, 204, 113);      // Green
    private final Color WARNING_COLOR = new Color(241, 196, 15);      // Yellow
    private final Color DANGER_COLOR = new Color(231, 76, 60);        // Red
    private final Color INFO_COLOR = new Color(155, 89, 182);         // Purple
    private final Color LIGHT_BG = new Color(245, 248, 250);
    private final Color DARK_BG = new Color(34, 49, 63);
    private final Color CARD_BG = new Color(255, 255, 255);
    private final Color HEADER_GRADIENT_START = new Color(44, 62, 80);
    private final Color HEADER_GRADIENT_END = new Color(52, 73, 94);
    
    public DashboardFrame(User user) {
        this.currentUser = user;
        this.authService = new AuthService();
        this.securityMonitor = new SecurityMonitor();
        initFrame();
        setupUI();
        loadStatistics();
        startMonitoring();
        
        // Log dashboard access
        logAccess("Dashboard Access", "User logged into dashboard: " + user.getUsername());
    }
    
    private void initFrame() {
        setTitle("Security Automation System - Dashboard [" + currentUser.getRole() + "]");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 850);
        setMinimumSize(new Dimension(1200, 700));
        
        // Center on screen
        setLocationRelativeTo(null);
        
        // Set application icon
        try {
            ImageIcon icon = new ImageIcon("assets/icons/app_icon.png");
            setIconImage(icon.getImage());
        } catch (Exception e) {
            // Continue without icon
        }
    }
    
    private void setupUI() {
        // Main layout
        setLayout(new BorderLayout());
        
        // Set background color for the entire frame
        getContentPane().setBackground(LIGHT_BG);
        
        // Create menu bar with role-based access
        createMenuBar();
        
        // Create header with logout button
        createHeader();
        
        // Create main content area with tabs
        createContentArea();
        
        // Create footer
        createFooter();
        
        // Start clock
        startClock();
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(DARK_BG);
        menuBar.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        // Dashboard Menu
        JMenu dashboardMenu = new JMenu("Dashboard");
        dashboardMenu.setForeground(Color.WHITE);
        dashboardMenu.setFont(new Font("Segoe UI", Font.BOLD, 13));
        dashboardMenu.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        JMenuItem dashboardItem = new JMenuItem("Dashboard Home");
        dashboardItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tabbedPane.setSelectedIndex(0);
            }
        });
        dashboardMenu.add(dashboardItem);
        
        // Alerts Menu
        if (canAccessModule("alerts")) {
            JMenu alertsMenu = new JMenu("Alerts");
            alertsMenu.setForeground(Color.WHITE);
            alertsMenu.setFont(new Font("Segoe UI", Font.BOLD, 13));
            alertsMenu.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            
            JMenuItem viewAlertsItem = new JMenuItem("View Alerts");
            viewAlertsItem.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    openAlertsTab();
                }
            });
            
            if (canPerformAction("create", "alert")) {
                JMenuItem addAlertItem = new JMenuItem("Create Alert");
                addAlertItem.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        showAddAlertDialog();
                    }
                });
                alertsMenu.add(addAlertItem);
            }
            
            alertsMenu.add(viewAlertsItem);
            menuBar.add(alertsMenu);
        }
        
        // Events Menu
        if (canAccessModule("events")) {
            JMenu eventsMenu = new JMenu("Events");
            eventsMenu.setForeground(Color.WHITE);
            eventsMenu.setFont(new Font("Segoe UI", Font.BOLD, 13));
            eventsMenu.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            
            JMenuItem viewEventsItem = new JMenuItem("View Events");
            viewEventsItem.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    openEventsTab();
                }
            });
            
            if (canPerformAction("create", "event")) {
                JMenuItem addEventItem = new JMenuItem("Create Event");
                addEventItem.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        showAddEventDialog();
                    }
                });
                eventsMenu.add(addEventItem);
            }
            
            eventsMenu.add(viewEventsItem);
            menuBar.add(eventsMenu);
        }
        
        // Cameras Menu
        if (canAccessModule("cameras")) {
            JMenu camerasMenu = new JMenu("Cameras");
            camerasMenu.setForeground(Color.WHITE);
            camerasMenu.setFont(new Font("Segoe UI", Font.BOLD, 13));
            camerasMenu.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            
            JMenuItem viewCamerasItem = new JMenuItem("View Cameras");
            viewCamerasItem.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    openCamerasTab();
                }
            });
            
            camerasMenu.add(viewCamerasItem);
            
            if (canPerformAction("create", "camera")) {
                camerasMenu.addSeparator();
                JMenuItem addCameraItem = new JMenuItem("Add Camera");
                addCameraItem.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        showAddCameraDialog();
                    }
                });
                camerasMenu.add(addCameraItem);
            }
            menuBar.add(camerasMenu);
        }
        
        // Users Menu - Admin only
        if (canAccessModule("users") && currentUser.getRole().equals("Admin")) {
            JMenu usersMenu = new JMenu("Users");
            usersMenu.setForeground(Color.WHITE);
            usersMenu.setFont(new Font("Segoe UI", Font.BOLD, 13));
            usersMenu.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            
            JMenuItem viewUsersItem = new JMenuItem("View Users");
            viewUsersItem.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    openUsersTab();
                }
            });
            
            JMenuItem addUserItem = new JMenuItem("Add User");
            addUserItem.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    showAddUserDialog();
                }
            });
            
            usersMenu.add(viewUsersItem);
            usersMenu.add(addUserItem);
            menuBar.add(usersMenu);
        }
        
        // Logs Menu
        if (canAccessModule("logs")) {
            JMenu logsMenu = new JMenu("Logs");
            logsMenu.setForeground(Color.WHITE);
            logsMenu.setFont(new Font("Segoe UI", Font.BOLD, 13));
            logsMenu.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            
            JMenuItem viewLogsItem = new JMenuItem("View Access Logs");
            viewLogsItem.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    openAccessLogsTab();
                }
            });
            
            logsMenu.add(viewLogsItem);
            menuBar.add(logsMenu);
        }
        
        // Reports Menu
        if (canAccessModule("reports")) {
            JMenu reportsMenu = new JMenu("Reports");
            reportsMenu.setForeground(Color.WHITE);
            reportsMenu.setFont(new Font("Segoe UI", Font.BOLD, 13));
            reportsMenu.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            
            JMenuItem systemReportItem = new JMenuItem("System Report");
            systemReportItem.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    generateSystemReport();
                }
            });
            
            reportsMenu.add(systemReportItem);
            menuBar.add(reportsMenu);
        }
        
        // Tools Menu
        JMenu toolsMenu = new JMenu("Tools");
        toolsMenu.setForeground(Color.WHITE);
        toolsMenu.setFont(new Font("Segoe UI", Font.BOLD, 13));
        toolsMenu.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        JMenuItem refreshItem = new JMenuItem("🔄 Refresh All");
        refreshItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshAll();
            }
        });
        toolsMenu.add(refreshItem);
        
        menuBar.add(toolsMenu);
        
        // Add space between left menus and right menus
        menuBar.add(Box.createHorizontalGlue());
        
        // User Menu (on right side)
        JMenu userMenu = new JMenu(currentUser.getFullName() + " ▼");
        userMenu.setForeground(Color.WHITE);
        userMenu.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userMenu.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        JMenuItem profileItem = new JMenuItem("👤 My Profile");
        profileItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openUserProfile();
            }
        });
        
        JMenuItem changePassItem = new JMenuItem("🔒 Change Password");
        changePassItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                changePassword();
            }
        });
        
        JMenuItem logoutItem = new JMenuItem("🚪 Logout");
        logoutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });
        
        userMenu.add(profileItem);
        userMenu.add(changePassItem);
        userMenu.addSeparator();
        userMenu.add(logoutItem);
        
        menuBar.add(userMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void createHeader() {
        JPanel headerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, HEADER_GRADIENT_START, getWidth(), getHeight(), HEADER_GRADIENT_END);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setPreferredSize(new Dimension(getWidth(), 120));
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, SUCCESS_COLOR),
            BorderFactory.createEmptyBorder(15, 25, 15, 25)
        ));
        
        // Left side: Logo and Title
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setOpaque(false);
        
        // Logo
        JLabel logoLabel = new JLabel();
        try {
            ImageIcon logo = new ImageIcon("assets/icons/logo.png");
            logoLabel.setIcon(new ImageIcon(logo.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH)));
        } catch (Exception e) {
            logoLabel.setText("🔒");
            logoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 42));
            logoLabel.setForeground(SUCCESS_COLOR);
        }
        
        // Title Panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("SECURITY AUTOMATION SYSTEM");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(new Color(236, 240, 241));
        
        JLabel subtitleLabel = new JLabel("Enterprise Security Management Platform");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(200, 200, 200));
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(2, 5, 0, 0));
        
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.CENTER);
        
        leftPanel.add(logoLabel);
        leftPanel.add(Box.createHorizontalStrut(20));
        leftPanel.add(titlePanel);
        
        // Right side: User info, time and logout button
        JPanel rightPanel = new JPanel(new BorderLayout(10, 0));
        rightPanel.setOpaque(false);
        
        // User info panel
        JPanel userInfoPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        userInfoPanel.setOpaque(false);
        
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topRow.setOpaque(false);
        
        userLabel = new JLabel("Welcome, " + currentUser.getFullName());
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userLabel.setForeground(new Color(236, 240, 241));
        
        // Role badge
        JPanel roleBadge = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 2));
        roleBadge.setOpaque(true);
        roleBadge.setBackground(getRoleColor(currentUser.getRole()));
        roleBadge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 100)),
            BorderFactory.createEmptyBorder(2, 10, 2, 10)
        ));
        
        JLabel roleLabel = new JLabel(currentUser.getRole().toUpperCase());
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        roleLabel.setForeground(Color.WHITE);
        roleBadge.add(roleLabel);
        
        topRow.add(roleBadge);
        topRow.add(Box.createHorizontalStrut(15));
        topRow.add(userLabel);
        
        // Time display
        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomRow.setOpaque(false);
        
        timeLabel = new JLabel();
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        timeLabel.setForeground(new Color(200, 200, 200));
        
        bottomRow.add(timeLabel);
        
        userInfoPanel.add(topRow);
        userInfoPanel.add(bottomRow);
        
        // Logout button panel
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        logoutPanel.setOpaque(false);
        logoutPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        
        // Create logout button
        final JButton logoutButton = new JButton("🚪 Logout");
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutButton.setBackground(DANGER_COLOR);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DANGER_COLOR.darker()),
            BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        
        logoutButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                logoutButton.setBackground(DANGER_COLOR.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                logoutButton.setBackground(DANGER_COLOR);
            }
        });
        
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });
        
        logoutPanel.add(logoutButton);
        
        rightPanel.add(userInfoPanel, BorderLayout.CENTER);
        rightPanel.add(logoutPanel, BorderLayout.SOUTH);
        
        headerPanel.add(leftPanel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
    }
    
    private Color getRoleColor(String role) {
        switch (role) {
            case "Admin": return DANGER_COLOR;
            case "Operator": return SECONDARY_COLOR;
            case "Viewer": return SUCCESS_COLOR;
            default: return new Color(149, 165, 166);
        }
    }
    
    private void createContentArea() {
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(LIGHT_BG);
        contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Create dashboard stats panel
        JPanel statsPanel = createStatsPanel();
        contentPanel.add(statsPanel, BorderLayout.NORTH);
        
        // Create tabbed pane for modules
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabbedPane.setBackground(CARD_BG);
        tabbedPane.setForeground(DARK_BG);
        tabbedPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        // Add tabs based on user permissions
        addDashboardTab();
        
        // Add Alerts Management tab
        if (canAccessModule("alerts")) {
            JPanel alertPanel = createAlertPanel();
            tabbedPane.addTab("⚠ Alerts Management", alertPanel);
        }
        
        // Add Events Management tab
        if (canAccessModule("events")) {
            JPanel eventPanel = createEventPanel();
            tabbedPane.addTab("📅 Events Management", eventPanel);
        }
        
        // Add Access Logs tab
        if (canAccessModule("logs")) {
            JPanel accessLogsPanel = createAccessLogsPanel();
            tabbedPane.addTab("📋 Access Logs", accessLogsPanel);
        }
        
        // Add Camera Dashboard tab
        if (canAccessModule("cameras")) {
            cameraPanel = new CameraPanel();
            tabbedPane.addTab("📷 Camera Dashboard", cameraPanel);
        }
        
        // Add Camera Management tab
        if (canAccessModule("cameras") && canPerformAction("manage", "camera")) {
            cameraManagementFrame = new CameraManagementFrame(currentUser);
            tabbedPane.addTab("📹 Camera Management", cameraManagementFrame.getPanel());
        }
        
        // Add User Management tab for Admin only
        if (canAccessModule("users") && currentUser.getRole().equals("Admin")) {
            userManagementFrame = new UserManagementFrame();
            tabbedPane.addTab("👥 User Management", userManagementFrame.getPanel());
        }
        
        // Add Reports tab
        if (canAccessModule("reports")) {
            JPanel reportsPanel = createReportsPanel();
            tabbedPane.addTab("📊 Reports & Analytics", reportsPanel);
        }
        
        contentPanel.add(tabbedPane, BorderLayout.CENTER);
        
        add(contentPanel, BorderLayout.CENTER);
    }
    
    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 5, 15, 0));
        statsPanel.setBackground(LIGHT_BG);
        statsPanel.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        // Total Users Card
        JPanel usersCard = createStatCard(
            "👥 TOTAL USERS",
            "0",
            SECONDARY_COLOR,
            "Shows total registered users in the system"
        );
        totalUsersLabel = (JLabel) ((JPanel)((BorderLayout)usersCard.getLayout()).getLayoutComponent(BorderLayout.CENTER)).getComponent(0);
        statsPanel.add(usersCard);
        
        // Total Cameras Card
        JPanel camerasCard = createStatCard(
            "📹 TOTAL CAMERAS",
            "0",
            INFO_COLOR,
            "Total number of security cameras"
        );
        totalCamerasLabel = (JLabel) ((JPanel)((BorderLayout)camerasCard.getLayout()).getLayoutComponent(BorderLayout.CENTER)).getComponent(0);
        statsPanel.add(camerasCard);
        
        // Active Cameras Card
        JPanel activeCamCard = createStatCard(
            "✅ ACTIVE CAMERAS",
            "0",
            SUCCESS_COLOR,
            "Currently active security cameras"
        );
        activeCamerasLabel = (JLabel) ((JPanel)((BorderLayout)activeCamCard.getLayout()).getLayoutComponent(BorderLayout.CENTER)).getComponent(0);
        statsPanel.add(activeCamCard);
        
        // New Alerts Card
        JPanel alertsCard = createStatCard(
            "⚠ NEW ALERTS",
            "0",
            WARNING_COLOR,
            "Unacknowledged security alerts"
        );
        newAlertsLabel = (JLabel) ((JPanel)((BorderLayout)alertsCard.getLayout()).getLayoutComponent(BorderLayout.CENTER)).getComponent(0);
        statsPanel.add(alertsCard);
        
        // Total Events Card
        JPanel eventsCard = createStatCard(
            "📅 TOTAL EVENTS",
            "0",
            PRIMARY_COLOR,
            "Total recorded security events"
        );
        totalEventsLabel = (JLabel) ((JPanel)((BorderLayout)eventsCard.getLayout()).getLayoutComponent(BorderLayout.CENTER)).getComponent(0);
        statsPanel.add(eventsCard);
        
        return statsPanel;
    }
    
    private JPanel createStatCard(final String title, String value, final Color color, String tooltip) {
        final JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.brighter()),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        if (tooltip != null) {
            card.setToolTipText(tooltip);
        }
        
        // Top section: Icon and Title
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setOpaque(false);
        
        // Icon
        JLabel iconLabel = new JLabel();
        String emoji = "";
        if (title.contains("👥")) emoji = "👥";
        else if (title.contains("📹")) emoji = "📹";
        else if (title.contains("✅")) emoji = "✅";
        else if (title.contains("⚠")) emoji = "⚠";
        else if (title.contains("📅")) emoji = "📅";
        else if (title.contains("📋")) emoji = "📋";
        else emoji = "📊";
        
        iconLabel.setText(emoji);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        
        // Title
        JLabel titleLabel = new JLabel(title.replaceAll("[^\\x00-\\x7F]", ""));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setForeground(DARK_BG);
        
        topPanel.add(iconLabel, BorderLayout.WEST);
        topPanel.add(titleLabel, BorderLayout.CENTER);
        
        // Middle section: Value
        JPanel middlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        middlePanel.setOpaque(false);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(color);
        
        middlePanel.add(valueLabel);
        
        // Bottom section: View Details button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomPanel.setOpaque(false);
        
        // Create button
        final JButton viewButton = new JButton("View →");
        viewButton.setFont(new Font("Segoe UI", Font.BOLD, 11));
        viewButton.setBackground(color);
        viewButton.setForeground(Color.WHITE);
        viewButton.setFocusPainted(false);
        viewButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker()),
            BorderFactory.createEmptyBorder(6, 15, 6, 15)
        ));
        
        // Manual hover effect
        viewButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                viewButton.setBackground(color.darker());
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color.darker()),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                viewButton.setBackground(color);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color.brighter()),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }
        });
        
        viewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (title.contains("USERS")) {
                    openUsersTab();
                } else if (title.contains("CAMERAS") && !title.contains("ACTIVE")) {
                    openCamerasTab();
                } else if (title.contains("ACTIVE")) {
                    openCamerasTab();
                } else if (title.contains("ALERTS")) {
                    openAlertsTab();
                } else if (title.contains("EVENTS")) {
                    openEventsTab();
                } else if (title.contains("LOGS")) {
                    openAccessLogsTab();
                }
            }
        });
        
        bottomPanel.add(viewButton);
        
        card.add(topPanel, BorderLayout.NORTH);
        card.add(middlePanel, BorderLayout.CENTER);
        card.add(bottomPanel, BorderLayout.SOUTH);
        
        return card;
    }
    
    private void addDashboardTab() {
        JPanel dashboardPanel = new JPanel(new BorderLayout(15, 15));
        dashboardPanel.setBackground(LIGHT_BG);
        dashboardPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Welcome panel
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(new Color(255, 255, 255, 230));
        welcomePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220, 150)),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        
        String lastLoginText = "Never";
        if (currentUser.getLastLogin() != null) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                lastLoginText = sdf.format(currentUser.getLastLogin());
            } catch (Exception e) {
                lastLoginText = "Unknown";
            }
        }
        
        JLabel welcomeLabel = new JLabel("<html>"
            + "<div style='text-align: left;'>"
            + "<h1 style='color: #2c3e50; margin-bottom: 10px; font-size: 28px;'>👋 Welcome, " + currentUser.getFullName() + "!</h1>"
            + "<p style='color: #7f8c8d; font-size: 14px; line-height: 1.6;'>"
            + "You are logged in as <span style='background-color: " + String.format("#%02x%02x%02x", 
                getRoleColor(currentUser.getRole()).getRed(),
                getRoleColor(currentUser.getRole()).getGreen(),
                getRoleColor(currentUser.getRole()).getBlue()) + 
                "; color: white; padding: 2px 10px; border-radius: 3px; font-weight: bold;'>" + 
                currentUser.getRole().toUpperCase() + "</span><br>"
            + "Last login: <span style='color: #3498db;'>" + lastLoginText + "</span><br><br>"
            + "<span style='font-size: 13px; color: #95a5a6;'>"
            + "Security Automation System v2.0 | Real-time monitoring dashboard<br>"
            + "System Status: <span style='color: #27ae60; font-weight: bold;'>● Operational</span></span>"
            + "</p></div></html>");
        
        welcomePanel.add(welcomeLabel, BorderLayout.CENTER);
        
        // Main content panel with two columns
        JPanel mainContentPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        mainContentPanel.setBackground(LIGHT_BG);
        
        // Quick Actions Panel
        JPanel actionsPanel = createQuickActionsPanel();
        
        // System Statistics Panel
        JPanel statsPanel = createSystemStatsPanel();
        
        mainContentPanel.add(actionsPanel);
        mainContentPanel.add(statsPanel);
        
        // Add panels to dashboard
        dashboardPanel.add(welcomePanel, BorderLayout.NORTH);
        dashboardPanel.add(mainContentPanel, BorderLayout.CENTER);
        
        // Add camera preview section
        addCameraPreviewToDashboard(dashboardPanel);
        
        tabbedPane.addTab("🏠 Dashboard", dashboardPanel);
    }
    
    private JPanel createQuickActionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        
        // Title
        JLabel titleLabel = new JLabel("⚡ Quick Actions");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(DARK_BG);
        titleLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, SECONDARY_COLOR),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        // Actions grid
        JPanel actionsGrid = new JPanel(new GridLayout(0, 2, 10, 10));
        actionsGrid.setBackground(new Color(250, 250, 250));
        actionsGrid.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Create quick action buttons based on user role
        String[][] actions = getQuickActionsForRole();
        
        for (final String[] action : actions) {
            if (action != null) {
                final JPanel actionPanel = new JPanel(new BorderLayout());
                actionPanel.setBackground(CARD_BG);
                actionPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(230, 230, 230)),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
                
                // Icon and text
                JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
                contentPanel.setOpaque(false);
                
                JLabel iconLabel = new JLabel(action[0]);
                iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
                iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
                
                JLabel titleTextLabel = new JLabel(action[1]);
                titleTextLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                titleTextLabel.setForeground(DARK_BG);
                titleTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
                
                JLabel descLabel = new JLabel("<html><center>" + action[2] + "</center></html>");
                descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                descLabel.setForeground(new Color(120, 120, 120));
                descLabel.setHorizontalAlignment(SwingConstants.CENTER);
                
                contentPanel.add(iconLabel, BorderLayout.NORTH);
                contentPanel.add(titleTextLabel, BorderLayout.CENTER);
                contentPanel.add(descLabel, BorderLayout.SOUTH);
                
                actionPanel.add(contentPanel, BorderLayout.CENTER);
                
                // Hover effect
                actionPanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent evt) {
                        handleQuickAction(action[1]);
                    }
                    
                    @Override
                    public void mouseEntered(MouseEvent evt) {
                        actionPanel.setBackground(new Color(240, 248, 255));
                        actionPanel.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(SECONDARY_COLOR),
                            BorderFactory.createEmptyBorder(15, 15, 15, 15)
                        ));
                    }
                    
                    @Override
                    public void mouseExited(MouseEvent evt) {
                        actionPanel.setBackground(CARD_BG);
                        actionPanel.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(230, 230, 230)),
                            BorderFactory.createEmptyBorder(15, 15, 15, 15)
                        ));
                    }
                });
                
                actionsGrid.add(actionPanel);
            }
        }
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(actionsGrid), BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createSystemStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        
        // Title
        JLabel titleLabel = new JLabel("📈 System Statistics");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(DARK_BG);
        titleLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, INFO_COLOR),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        // Stats content
        final JTextArea statsArea = new JTextArea();
        statsArea.setEditable(false);
        statsArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        statsArea.setBackground(new Color(250, 250, 250));
        statsArea.setForeground(DARK_BG);
        statsArea.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Load statistics
        loadDashboardStatistics(statsArea);
        
        // Refresh button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(CARD_BG);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        // Create refresh button
        final JButton refreshButton = new JButton("🔄 Refresh Statistics");
        refreshButton.setBackground(INFO_COLOR);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        
        refreshButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                refreshButton.setBackground(INFO_COLOR.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                refreshButton.setBackground(INFO_COLOR);
            }
        });
        
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadDashboardStatistics(statsArea);
                loadStatistics();
            }
        });
        
        buttonPanel.add(refreshButton);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(statsArea), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private String[][] getQuickActionsForRole() {
        if (currentUser.getRole().equals("Admin")) {
            return new String[][] {
                {"⚠", "Manage Alerts", "Create and manage security alerts"},
                {"📅", "Manage Events", "Create and monitor security events"},
                {"📷", "Manage Cameras", "Configure security cameras"},
                {"👥", "Manage Users", "Manage user accounts and permissions"},
                {"📋", "View Logs", "Review system access logs"},
                {"📊", "Generate Reports", "Create system reports"}
            };
        } else if (currentUser.getRole().equals("Operator")) {
            return new String[][] {
                {"⚠", "View Alerts", "Monitor security alerts"},
                {"📅", "View Events", "Check security events"},
                {"📷", "View Cameras", "Monitor camera feeds"},
                {"➕", "Add Camera", "Add new security camera"},
                {"🔄", "Refresh Data", "Update all data"},
                {"📊", "View Reports", "View system reports"}
            };
        } else {
            return new String[][] {
                {"📷", "View Cameras", "Monitor camera feeds"},
                {"📊", "View Reports", "View system reports"},
                {"ℹ", "System Info", "View system information"},
                {"📈", "Statistics", "View system statistics"},
                {"👤", "My Profile", "View your profile"},
                {"🆘", "Help", "System help and support"}
            };
        }
    }
    
    private void addCameraPreviewToDashboard(JPanel dashboardPanel) {
        final CustomPanel cameraPreviewPanel = CustomPanel.createCardPanel();
        cameraPreviewPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(SECONDARY_COLOR),
            "📹 Camera Quick View",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14),
            SECONDARY_COLOR
        ));
        cameraPreviewPanel.setLayout(new BorderLayout());
        cameraPreviewPanel.setBackground(new Color(235, 245, 251));
        
        final JPanel miniCameraPanel = new JPanel();
        miniCameraPanel.setLayout(new BoxLayout(miniCameraPanel, BoxLayout.Y_AXIS));
        miniCameraPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        miniCameraPanel.setBackground(Color.WHITE);
        
        // Load active cameras
        SwingWorker<List<Camera>, Void> worker = new SwingWorker<List<Camera>, Void>() {
            @Override
            protected List<Camera> doInBackground() throws Exception {
                CameraDAO dao = new CameraDAO();
                return dao.getActiveCameras();
            }
            
            @Override
            protected void done() {
                try {
                    List<Camera> cameras = get();
                    miniCameraPanel.removeAll();
                    
                    if (cameras.isEmpty()) {
                        JLabel noCamLabel = new JLabel("🚫 No active cameras");
                        noCamLabel.setForeground(new Color(149, 165, 166));
                        noCamLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
                        noCamLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                        miniCameraPanel.add(noCamLabel);
                    } else {
                        int count = 0;
                        for (final Camera camera : cameras){
                        	final Camera finalCamera = camera;{
                            if (count++ >= 5) break;
                            
                            JPanel camItem = new JPanel(new BorderLayout());
                            camItem.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(240, 240, 240)),
                                BorderFactory.createEmptyBorder(8, 5, 8, 5)
                            ));
                            camItem.setBackground(count % 2 == 0 ? new Color(250, 250, 250) : Color.WHITE);
                            
                            final JLabel camLabel = new JLabel("📷 " + camera.getCameraName());
                            camLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                            camLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
                            
                            camLabel.addMouseListener(new MouseAdapter() {
                                @Override
                                public void mouseClicked(MouseEvent e) {
                                    openCamerasTab();
                                }
                                
                                @Override
                                public void mouseEntered(MouseEvent e) {
                                    camLabel.setForeground(SECONDARY_COLOR);
                                }
                                
                                @Override
                                public void mouseExited(MouseEvent e) {
                                    camLabel.setForeground(Color.BLACK);
                                }
                            });
                            
                            camItem.add(camLabel, BorderLayout.WEST);
                            
                            JLabel locationLabel = new JLabel(camera.getLocation());
                            locationLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                            locationLabel.setForeground(new Color(100, 100, 100));
                            camItem.add(locationLabel, BorderLayout.CENTER);
                            
                            JLabel statusLabel = new JLabel("●");
                            statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
                            statusLabel.setForeground(SUCCESS_COLOR);
                            camItem.add(statusLabel, BorderLayout.EAST);
                            
                            miniCameraPanel.add(camItem);
                        }
                    }
                    miniCameraPanel.revalidate();
                    miniCameraPanel.repaint();
                    }} catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
        
        cameraPreviewPanel.add(new JScrollPane(miniCameraPanel), BorderLayout.CENTER);
        
        // Add "View All" button at bottom
        JButton viewAllBtn = new JButton("👁 View All Cameras");
        viewAllBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        viewAllBtn.setBackground(SECONDARY_COLOR);
        viewAllBtn.setForeground(Color.WHITE);
        viewAllBtn.setFocusPainted(false);
        viewAllBtn.setMargin(new Insets(5, 15, 5, 15));
        viewAllBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openCamerasTab();
            }
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(new Color(235, 245, 251));
        buttonPanel.add(viewAllBtn);
        cameraPreviewPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Add to dashboard panel
        dashboardPanel.add(cameraPreviewPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createAlertPanel() {
        final JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(255, 253, 231));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Header with action buttons
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(WARNING_COLOR);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(WARNING_COLOR.darker()),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        JLabel titleLabel = new JLabel("⚠ Alert Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(130, 80, 0));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Action buttons panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);
        
        // Add Alert button (Admin/Operator only)
        JButton addAlertBtn = new JButton("➕ Add Alert");
        addAlertBtn.setBackground(SUCCESS_COLOR);
        addAlertBtn.setForeground(Color.WHITE);
        addAlertBtn.setFocusPainted(false);
        addAlertBtn.setVisible(canPerformAction("create", "alert"));
        addAlertBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAddAlertDialog();
            }
        });
        
        // Refresh button
        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setBackground(WARNING_COLOR.darker());
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshAlertsTable();
            }
        });
        
        // Acknowledge All button
        JButton acknowledgeAllBtn = new JButton("✓ Acknowledge All");
        acknowledgeAllBtn.setBackground(SECONDARY_COLOR);
        acknowledgeAllBtn.setForeground(Color.WHITE);
        acknowledgeAllBtn.setFocusPainted(false);
        acknowledgeAllBtn.setVisible(canPerformAction("update", "alert"));
        acknowledgeAllBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acknowledgeAllAlerts();
            }
        });
        
        actionPanel.add(acknowledgeAllBtn);
        actionPanel.add(addAlertBtn);
        actionPanel.add(refreshBtn);
        headerPanel.add(actionPanel, BorderLayout.EAST);
        
        // Main content area
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        // Create table for alerts
        String[] columnNames = {"Alert ID", "Reference ID", "Description", "Status", "Date", "Remarks"};
        alertsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        final JTable alertsTable = new JTable(alertsTableModel);
        alertsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        alertsTable.setRowHeight(30);
        alertsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        alertsTable.getTableHeader().setBackground(new Color(240, 240, 240));
        alertsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Add renderer for status column
        alertsTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, 
                        isSelected, hasFocus, row, column);
                
                if (value != null) {
                    String status = value.toString();
                    c.setForeground(Color.BLACK);
                    
                    if ("New".equalsIgnoreCase(status)) {
                        c.setBackground(new Color(255, 204, 204)); // Light red
                    } else if ("Acknowledged".equalsIgnoreCase(status)) {
                        c.setBackground(new Color(255, 255, 204)); // Light yellow
                    } else if ("Resolved".equalsIgnoreCase(status)) {
                        c.setBackground(new Color(204, 255, 204)); // Light green
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(alertsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        // Button panel for table actions
        JPanel tableButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        tableButtonPanel.setBackground(Color.WHITE);
        
        // View Details button
        JButton viewDetailsBtn = new JButton("👁 View Details");
        viewDetailsBtn.setBackground(SECONDARY_COLOR);
        viewDetailsBtn.setForeground(Color.WHITE);
        viewDetailsBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = alertsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    viewAlertDetails(alertsTableModel, selectedRow);
                } else {
                    JOptionPane.showMessageDialog(panel, 
                        "Please select an alert to view details", 
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        
        // Acknowledge button (Admin/Operator only)
        JButton acknowledgeBtn = new JButton("✓ Acknowledge");
        acknowledgeBtn.setBackground(SUCCESS_COLOR);
        acknowledgeBtn.setForeground(Color.WHITE);
        acknowledgeBtn.setVisible(canPerformAction("update", "alert"));
        acknowledgeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = alertsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    final int alertId = (Integer) alertsTableModel.getValueAt(selectedRow, 0);
                    acknowledgeAlert(alertId);
                } else {
                    JOptionPane.showMessageDialog(panel, 
                        "Please select an alert to acknowledge", 
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        
        // Resolve button (Admin/Operator only)
        JButton resolveBtn = new JButton("✅ Resolve");
        resolveBtn.setBackground(INFO_COLOR);
        resolveBtn.setForeground(Color.WHITE);
        resolveBtn.setVisible(canPerformAction("update", "alert"));
        resolveBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = alertsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    final int alertId = (Integer) alertsTableModel.getValueAt(selectedRow, 0);
                    resolveAlert(alertId);
                } else {
                    JOptionPane.showMessageDialog(panel, 
                        "Please select an alert to resolve", 
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        
        // Delete button (Admin only)
        JButton deleteBtn = new JButton("🗑️ Delete");
        deleteBtn.setBackground(DANGER_COLOR);
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setVisible(canPerformAction("delete", "alert"));
        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = alertsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    final int alertId = (Integer) alertsTableModel.getValueAt(selectedRow, 0);
                    deleteAlert(alertId);
                } else {
                    JOptionPane.showMessageDialog(panel, 
                        "Please select an alert to delete", 
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        
        tableButtonPanel.add(viewDetailsBtn);
        tableButtonPanel.add(acknowledgeBtn);
        tableButtonPanel.add(resolveBtn);
        tableButtonPanel.add(deleteBtn);
        
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(tableButtonPanel, BorderLayout.SOUTH);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);
        
        // Load initial data
        refreshAlertsTable();
        
        return panel;
    }
    
    private void refreshAlertsTable() {
        SwingWorker<List<Alert>, Void> worker = new SwingWorker<List<Alert>, Void>() {
            @Override
            protected List<Alert> doInBackground() throws Exception {
                AlertDAO alertDAO = new AlertDAO();
                return alertDAO.getAllAlerts();
            }
            
            @Override
            protected void done() {
                try {
                    List<Alert> alerts = get();
                    alertsTableModel.setRowCount(0);
                    
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    
                    for (Alert alert : alerts) {
                        Object[] row = new Object[6];
                        row[0] = alert.getAlertId();
                        row[1] = alert.getReferenceId();
                        row[2] = alert.getDescription();
                        row[3] = alert.getStatus();
                        row[4] = alert.getDate() != null ? sdf.format(alert.getDate()) : "N/A";
                        row[5] = alert.getRemarks() != null ? alert.getRemarks() : "";
                        alertsTableModel.addRow(row);
                    }
                    
                    // Update statistics
                    updateAlertStatistics(alerts);
                    
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null, 
                        "Error loading alerts: " + e.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private void updateAlertStatistics(List<Alert> alerts) {
        int totalAlerts = alerts.size();
        int newAlerts = 0;
        
        for (Alert alert : alerts) {
            String status = alert.getStatus();
            if (status != null && "New".equalsIgnoreCase(status)) {
                newAlerts++;
            }
        }
        
        if (newAlertsLabel != null) {
            newAlertsLabel.setText(String.valueOf(newAlerts));
        }
    }
    
    private void showAddAlertDialog() {
        if (!canPerformAction("create", "alert")) {
            JOptionPane.showMessageDialog(this,
                "You don't have permission to create alerts.",
                "Permission Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        final JDialog dialog = new JDialog(this, "➕ Create New Alert", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(LIGHT_BG);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SECONDARY_COLOR),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);
        
        // Title
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("Create New Security Alert");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(DARK_BG);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(titleLabel, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridy++;
        
        // Reference ID
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel refIdLabel = new JLabel("Reference ID:");
        refIdLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(refIdLabel, gbc);
        
        gbc.gridx = 1;
        final JTextField refIdField = new JTextField(20);
        refIdField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(refIdField, gbc);
        
        // Description
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(descLabel, gbc);
        
        gbc.gridx = 1;
        final JTextArea descArea = new JTextArea(3, 20);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descArea);
        panel.add(descScroll, gbc);
        
        // Status
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(statusLabel, gbc);
        
        gbc.gridx = 1;
        final JComboBox<String> statusCombo = new JComboBox<String>(
            new String[]{"New", "Acknowledged", "Resolved"}
        );
        statusCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(statusCombo, gbc);
        
        // Remarks
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel remarksLabel = new JLabel("Remarks:");
        remarksLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(remarksLabel, gbc);
        
        gbc.gridx = 1;
        final JTextField remarksField = new JTextField(20);
        remarksField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(remarksField, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(CARD_BG);
        
        // Save button
        final JButton saveButton = new JButton("💾 Create Alert");
        saveButton.setBackground(SUCCESS_COLOR);
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        saveButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int referenceId = Integer.parseInt(refIdField.getText().trim());
                    final String description = descArea.getText().trim();
                    String status = (String) statusCombo.getSelectedItem();
                    final String remarks = remarksField.getText().trim();
                    
                    if (description.isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, 
                            "Description is required", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    Alert alert = new Alert();
                    alert.setReferenceId(referenceId);
                    alert.setDescription(description);
                    alert.setStatus(status);
                    alert.setRemarks(remarks);
                    
                    AlertDAO alertDAO = new AlertDAO();
                    if (alertDAO.addAlert(alert)) {
                        JOptionPane.showMessageDialog(dialog, 
                            "✅ Alert created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        refreshAlertsTable();
                        logAccess("Alert Created", "Created alert: " + description);
                    } else {
                        JOptionPane.showMessageDialog(dialog, 
                            "❌ Failed to create alert", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Reference ID must be a number", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        // Cancel button
        final JButton cancelButton = new JButton("❌ Cancel");
        cancelButton.setBackground(DANGER_COLOR);
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);
        cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cancelButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void viewAlertDetails(DefaultTableModel tableModel, int rowIndex) {
        final int alertId = (Integer) tableModel.getValueAt(rowIndex, 0);
        String description = (String) tableModel.getValueAt(rowIndex, 2);
        String status = (String) tableModel.getValueAt(rowIndex, 3);
        String date = (String) tableModel.getValueAt(rowIndex, 4);
        final String remarks = (String) tableModel.getValueAt(rowIndex, 5);
        
        String details = "<html><div style='font-family: Segoe UI; padding: 15px; background-color: #f8f9fa; border-radius: 5px;'>"
            + "<h3 style='color: #2c3e50; border-bottom: 2px solid #3498db; padding-bottom: 10px;'>Alert Details</h3>"
            + "<table border='0' cellpadding='6' style='width: 100%;'>"
            + "<tr style='background-color: #e8f4fc;'><td><b>Alert ID:</b></td><td>" + alertId + "</td></tr>"
            + "<tr><td><b>Reference ID:</b></td><td>" + tableModel.getValueAt(rowIndex, 1) + "</td></tr>"
            + "<tr style='background-color: #e8f4fc;'><td><b>Description:</b></td><td>" + description + "</td></tr>"
            + "<tr><td><b>Status:</b></td><td><span style='background-color: " 
                + ("New".equals(status) ? "#ffcccc" : "Acknowledged".equals(status) ? "#ffffcc" : "#ccffcc")
                + "; padding: 4px 12px; border-radius: 4px; font-weight: bold;'>" + status + "</span></td></tr>"
            + "<tr style='background-color: #e8f4fc;'><td><b>Date:</b></td><td>" + date + "</td></tr>"
            + "<tr><td><b>Remarks:</b></td><td>" + (remarks.isEmpty() ? "None" : remarks) + "</td></tr>"
            + "</table></div></html>";
        
        JOptionPane.showMessageDialog(this, details, "Alert Details", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void acknowledgeAlert(final int alertId) {
        final String remarks = JOptionPane.showInputDialog(this,
            "Enter remarks for acknowledgment:",
            "Acknowledge Alert",
            JOptionPane.QUESTION_MESSAGE);
        
        if (remarks != null && !remarks.trim().isEmpty()) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    AlertDAO alertDAO = new AlertDAO();
                    return alertDAO.acknowledgeAlert(alertId, currentUser.getUserId(), remarks);
                }
                
                @Override
                protected void done() {
                    try {
                        boolean success = get();
                        if (success) {
                            JOptionPane.showMessageDialog(null,
                                "✅ Alert #" + alertId + " has been acknowledged!",
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                            refreshAlertsTable();
                            logAccess("Alert Acknowledged", "Acknowledged alert #" + alertId);
                        } else {
                            JOptionPane.showMessageDialog(null,
                                "❌ Failed to acknowledge alert #" + alertId,
                                "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(null,
                            "Error: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }
    
    private void resolveAlert(final int alertId) {
        final String remarks = JOptionPane.showInputDialog(this,
            "Enter resolution remarks:",
            "Resolve Alert",
            JOptionPane.QUESTION_MESSAGE);
        
        if (remarks != null && !remarks.trim().isEmpty()) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    AlertDAO alertDAO = new AlertDAO();
                    return alertDAO.resolveAlert(alertId, currentUser.getUserId(), remarks);
                }
                
                @Override
                protected void done() {
                    try {
                        boolean success = get();
                        if (success) {
                            JOptionPane.showMessageDialog(null,
                                "✅ Alert #" + alertId + " has been resolved!",
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                            refreshAlertsTable();
                            logAccess("Alert Resolved", "Resolved alert #" + alertId);
                        } else {
                            JOptionPane.showMessageDialog(null,
                                "❌ Failed to resolve alert #" + alertId,
                                "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(null,
                            "Error: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }
    
    private void deleteAlert(final int alertId) {
        if (!canPerformAction("delete", "alert")) {
            JOptionPane.showMessageDialog(this,
                "You don't have permission to delete alerts.",
                "Permission Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete alert #" + alertId + "?\nThis action cannot be undone.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    AlertDAO alertDAO = new AlertDAO();
                    return alertDAO.deleteAlert(alertId);
                }
                
                @Override
                protected void done() {
                    try {
                        boolean success = get();
                        if (success) {
                            JOptionPane.showMessageDialog(null,
                                "✅ Alert #" + alertId + " has been deleted!",
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                            refreshAlertsTable();
                            logAccess("Alert Deleted", "Deleted alert #" + alertId);
                        } else {
                            JOptionPane.showMessageDialog(null,
                                "❌ Failed to delete alert #" + alertId,
                                "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(null,
                            "Error: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }
    
    private void acknowledgeAllAlerts() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to acknowledge all new alerts?",
            "Confirm Acknowledge All",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    AlertDAO alertDAO = new AlertDAO();
                    List<Alert> alerts = alertDAO.getNewAlerts();
                    boolean allAcknowledged = true;
                    
                    for (Alert alert : alerts) {
                        boolean acknowledged = alertDAO.acknowledgeAlert(
                            alert.getAlertId(), 
                            currentUser.getUserId(), 
                            "Bulk acknowledgment by " + currentUser.getUsername()
                        );
                        if (!acknowledged) {
                            allAcknowledged = false;
                        }
                    }
                    return allAcknowledged;
                }
                
                @Override
                protected void done() {
                    try {
                        boolean success = get();
                        if (success) {
                            JOptionPane.showMessageDialog(null,
                                "✅ All new alerts have been acknowledged!",
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                            refreshAlertsTable();
                            logAccess("Bulk Acknowledge", "Acknowledged all new alerts");
                        } else {
                            JOptionPane.showMessageDialog(null,
                                "⚠ Some alerts could not be acknowledged.",
                                "Warning", JOptionPane.WARNING_MESSAGE);
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(null,
                            "Error acknowledging alerts: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }
    
    private JPanel createEventPanel() {
        final JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(235, 245, 251));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Header with action buttons
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR.darker()),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        JLabel titleLabel = new JLabel("📅 Events Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Action buttons panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);
        
        // Add Event button (Admin/Operator only)
        JButton addEventBtn = new JButton("➕ Add Event");
        addEventBtn.setBackground(SUCCESS_COLOR);
        addEventBtn.setForeground(Color.WHITE);
        addEventBtn.setFocusPainted(false);
        addEventBtn.setVisible(canPerformAction("create", "event"));
        addEventBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAddEventDialog();
            }
        });
        
        // Refresh button
        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setBackground(PRIMARY_COLOR.darker());
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshEventsTable();
            }
        });
        
        actionPanel.add(addEventBtn);
        actionPanel.add(refreshBtn);
        headerPanel.add(actionPanel, BorderLayout.EAST);
        
        // Main content area
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        // Create table for events
        String[] columnNames = {"Event ID", "Reference ID", "Description", "Status", "Date", "Remarks"};
        eventsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        final JTable eventsTable = new JTable(eventsTableModel);
        eventsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        eventsTable.setRowHeight(30);
        eventsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        eventsTable.getTableHeader().setBackground(new Color(240, 240, 240));
        eventsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Add renderer for status column
        eventsTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, 
                        isSelected, hasFocus, row, column);
                
                if (value != null) {
                    String status = value.toString();
                    c.setForeground(Color.BLACK);
                    
                    if ("Pending".equalsIgnoreCase(status)) {
                        c.setBackground(new Color(255, 204, 204)); // Light red
                    } else if ("In Progress".equalsIgnoreCase(status)) {
                        c.setBackground(new Color(255, 255, 204)); // Light yellow
                    } else if ("Resolved".equalsIgnoreCase(status)) {
                        c.setBackground(new Color(204, 255, 204)); // Light green
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(eventsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        // Button panel for table actions
        JPanel tableButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        tableButtonPanel.setBackground(Color.WHITE);
        
        // View Details button
        JButton viewDetailsBtn = new JButton("👁 View Details");
        viewDetailsBtn.setBackground(SECONDARY_COLOR);
        viewDetailsBtn.setForeground(Color.WHITE);
        viewDetailsBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = eventsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    viewEventDetails(eventsTableModel, selectedRow);
                } else {
                    JOptionPane.showMessageDialog(panel, 
                        "Please select an event to view details", 
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        
        // Update Status button (Admin/Operator only)
        JButton updateStatusBtn = new JButton("✏️ Update Status");
        updateStatusBtn.setBackground(SUCCESS_COLOR);
        updateStatusBtn.setForeground(Color.WHITE);
        updateStatusBtn.setVisible(canPerformAction("update", "event"));
        updateStatusBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = eventsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int eventId = (Integer) eventsTableModel.getValueAt(selectedRow, 0);
                    updateEventStatus(eventId);
                } else {
                    JOptionPane.showMessageDialog(panel, 
                        "Please select an event to update", 
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        
        // Delete button (Admin only)
        JButton deleteBtn = new JButton("🗑️ Delete");
        deleteBtn.setBackground(DANGER_COLOR);
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setVisible(canPerformAction("delete", "event"));
        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = eventsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int eventId = (Integer) eventsTableModel.getValueAt(selectedRow, 0);
                    deleteEvent(eventId);
                } else {
                    JOptionPane.showMessageDialog(panel, 
                        "Please select an event to delete", 
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        
        tableButtonPanel.add(viewDetailsBtn);
        tableButtonPanel.add(updateStatusBtn);
        tableButtonPanel.add(deleteBtn);
        
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(tableButtonPanel, BorderLayout.SOUTH);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);
        
        // Load initial data
        refreshEventsTable();
        
        return panel;
    }
    
    private void refreshEventsTable() {
        SwingWorker<List<Event>, Void> worker = new SwingWorker<List<Event>, Void>() {
            @Override
            protected List<Event> doInBackground() throws Exception {
                EventDAO eventDAO = new EventDAO();
                return eventDAO.getAllEvents();
            }
            
            @Override
            protected void done() {
                try {
                    List<Event> events = get();
                    eventsTableModel.setRowCount(0);
                    
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    
                    for (Event event : events) {
                        Object[] row = new Object[6];
                        row[0] = event.getEventId();
                        row[1] = event.getReferenceId();
                        row[2] = event.getDescription();
                        row[3] = event.getStatus();
                        row[4] = event.getDate() != null ? sdf.format(event.getDate()) : "N/A";
                        row[5] = event.getRemarks() != null ? event.getRemarks() : "";
                        eventsTableModel.addRow(row);
                    }
                    
                    // Update statistics
                    if (totalEventsLabel != null) {
                        totalEventsLabel.setText(String.valueOf(events.size()));
                    }
                    
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null, 
                        "Error loading events: " + e.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private void showAddEventDialog() {
        if (!canPerformAction("create", "event")) {
            JOptionPane.showMessageDialog(this,
                "You don't have permission to create events.",
                "Permission Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        final JDialog dialog = new JDialog(this, "➕ Create New Event", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(LIGHT_BG);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);
        
        // Title
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("Create New Security Event");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(DARK_BG);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(titleLabel, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridy++;
        
        // Reference ID
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel refIdLabel = new JLabel("Reference ID:");
        refIdLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(refIdLabel, gbc);
        
        gbc.gridx = 1;
        final JTextField refIdField = new JTextField(20);
        refIdField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(refIdField, gbc);
        
        // Description
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(descLabel, gbc);
        
        gbc.gridx = 1;
        final JTextArea descArea = new JTextArea(3, 20);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descArea);
        panel.add(descScroll, gbc);
        
        // Status
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(statusLabel, gbc);
        
        gbc.gridx = 1;
        final JComboBox<String> statusCombo = new JComboBox<String>(
            new String[]{"Pending", "In Progress", "Resolved"}
        );
        statusCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(statusCombo, gbc);
        
        // Remarks
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel remarksLabel = new JLabel("Remarks:");
        remarksLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(remarksLabel, gbc);
        
        gbc.gridx = 1;
        final JTextField remarksField = new JTextField(20);
        remarksField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(remarksField, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(CARD_BG);
        
        // Save button
        final JButton saveButton = new JButton("💾 Create Event");
        saveButton.setBackground(SUCCESS_COLOR);
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        saveButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int referenceId = Integer.parseInt(refIdField.getText().trim());
                    String description = descArea.getText().trim();
                    String status = (String) statusCombo.getSelectedItem();
                    final String remarks = remarksField.getText().trim();
                    
                    if (description.isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, 
                            "Description is required", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    Event event = new Event();
                    event.setReferenceId(referenceId);
                    event.setDescription(description);
                    event.setStatus(status);
                    event.setRemarks(remarks);
                    
                    EventDAO eventDAO = new EventDAO();
                    if (eventDAO.addEvent(event)) {
                        JOptionPane.showMessageDialog(dialog, 
                            "✅ Event created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        refreshEventsTable();
                        logAccess("Event Created", "Created event: " + description);
                    } else {
                        JOptionPane.showMessageDialog(dialog, 
                            "❌ Failed to create event", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Reference ID must be a number", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        // Cancel button
        final JButton cancelButton = new JButton("❌ Cancel");
        cancelButton.setBackground(DANGER_COLOR);
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);
        cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cancelButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void viewEventDetails(DefaultTableModel tableModel, int rowIndex) {
        int eventId = (Integer) tableModel.getValueAt(rowIndex, 0);
        String description = (String) tableModel.getValueAt(rowIndex, 2);
        String status = (String) tableModel.getValueAt(rowIndex, 3);
        String date = (String) tableModel.getValueAt(rowIndex, 4);
        final String remarks = (String) tableModel.getValueAt(rowIndex, 5);
        
        String details = "<html><div style='font-family: Segoe UI; padding: 15px; background-color: #f8f9fa; border-radius: 5px;'>"
            + "<h3 style='color: #2c3e50; border-bottom: 2px solid #3498db; padding-bottom: 10px;'>Event Details</h3>"
            + "<table border='0' cellpadding='6' style='width: 100%;'>"
            + "<tr style='background-color: #e8f4fc;'><td><b>Event ID:</b></td><td>" + eventId + "</td></tr>"
            + "<tr><td><b>Reference ID:</b></td><td>" + tableModel.getValueAt(rowIndex, 1) + "</td></tr>"
            + "<tr style='background-color: #e8f4fc;'><td><b>Description:</b></td><td>" + description + "</td></tr>"
            + "<tr><td><b>Status:</b></td><td><span style='background-color: " 
                + ("Pending".equals(status) ? "#ffcccc" : "In Progress".equals(status) ? "#ffffcc" : "#ccffcc")
                + "; padding: 4px 12px; border-radius: 4px; font-weight: bold;'>" + status + "</span></td></tr>"
            + "<tr style='background-color: #e8f4fc;'><td><b>Date:</b></td><td>" + date + "</td></tr>"
            + "<tr><td><b>Remarks:</b></td><td>" + (remarks.isEmpty() ? "None" : remarks) + "</td></tr>"
            + "</table></div></html>";
        
        JOptionPane.showMessageDialog(this, details, "Event Details", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void updateEventStatus(final int eventId) {
        String[] statusOptions = {"Pending", "In Progress", "Resolved"};
        final String selectedStatus = (String) JOptionPane.showInputDialog(this,
            "Select new status for event #" + eventId + ":",
            "Update Event Status",
            JOptionPane.QUESTION_MESSAGE,
            null,
            statusOptions,
            statusOptions[0]);
        
        if (selectedStatus != null) {
            final String remarks = JOptionPane.showInputDialog(this,
                "Enter remarks for status update:",
                "Update Remarks",
                JOptionPane.QUESTION_MESSAGE);
            
            if (remarks != null) {
                SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                    @Override
                    protected Boolean doInBackground() throws Exception {
                        EventDAO eventDAO = new EventDAO();
                        return eventDAO.updateEventStatus(eventId, selectedStatus, remarks);
                    }
                    
                    @Override
                    protected void done() {
                        try {
                            boolean success = get();
                            if (success) {
                                JOptionPane.showMessageDialog(null,
                                    "✅ Event #" + eventId + " status updated to '" + selectedStatus + "'!",
                                    "Success", JOptionPane.INFORMATION_MESSAGE);
                                refreshEventsTable();
                                logAccess("Event Updated", "Updated event #" + eventId + " to " + selectedStatus);
                            } else {
                                JOptionPane.showMessageDialog(null,
                                    "❌ Failed to update event status",
                                    "Error", JOptionPane.ERROR_MESSAGE);
                            }
                        } catch (Exception e) {
                            JOptionPane.showMessageDialog(null,
                                "Error: " + e.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                };
                worker.execute();
            }
        }
    }
    
    private void deleteEvent(int eventId) {
        if (!canPerformAction("delete", "event")) {
            JOptionPane.showMessageDialog(this,
                "You don't have permission to delete events.",
                "Permission Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete event #" + eventId + "?\nThis action cannot be undone.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            Connection conn = null;
            PreparedStatement pstmt = null;
            
            try {
                conn = DatabaseConnection.getConnection();
                
                // First, delete from event_camera_mapping table
                String deleteMappingSql = "DELETE FROM event_camera_mapping WHERE EventID = ?";
                pstmt = conn.prepareStatement(deleteMappingSql);
                pstmt.setInt(1, eventId);
                pstmt.executeUpdate();
                pstmt.close();
                
                // Then delete from events table
                String deleteEventSql = "DELETE FROM events WHERE EventID = ?";
                pstmt = conn.prepareStatement(deleteEventSql);
                pstmt.setInt(1, eventId);
                
                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this,
                        "✅ Event #" + eventId + " has been deleted!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshEventsTable();
                    logAccess("Event Deleted", "Deleted event #" + eventId);
                } else {
                    JOptionPane.showMessageDialog(this,
                        "❌ Failed to delete event",
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                    "Error deleting event: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                try {
                    if (pstmt != null) pstmt.close();
                    if (conn != null) conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    private JPanel createAccessLogsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(250, 250, 250));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Header with action buttons
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(INFO_COLOR);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(INFO_COLOR.darker()),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        JLabel titleLabel = new JLabel("📋 System Access Logs");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Action buttons panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);
        
        // Refresh button
        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setBackground(INFO_COLOR.darker());
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshAccessLogsTable();
            }
        });
        
        // Clear Old Logs button (Admin only)
        JButton clearOldBtn = new JButton("🧹 Clear Old Logs");
        clearOldBtn.setBackground(WARNING_COLOR);
        clearOldBtn.setForeground(Color.WHITE);
        clearOldBtn.setFocusPainted(false);
        clearOldBtn.setVisible(canPerformAction("delete", "log"));
        clearOldBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearOldAccessLogs();
            }
        });
        
        actionPanel.add(clearOldBtn);
        actionPanel.add(refreshBtn);
        headerPanel.add(actionPanel, BorderLayout.EAST);
        
        // Main content area
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        // Create table for access logs
        String[] columnNames = {"Log ID", "User ID", "Username", "Action", "Details", "Timestamp"};
        accessLogsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        final JTable logsTable = new JTable(accessLogsTableModel);
        logsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        logsTable.setRowHeight(30);
        logsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        logsTable.getTableHeader().setBackground(new Color(240, 240, 240));
        logsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(logsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        // Stats panel
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        final JLabel totalLogsLabel = new JLabel("Total Logs: Loading...");
        final JLabel todayLogsLabel = new JLabel("Today's Logs: Loading...");
        
        totalLogsLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        todayLogsLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        statsPanel.add(totalLogsLabel);
        statsPanel.add(todayLogsLabel);
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(Color.WHITE);
        
        JLabel searchLabel = new JLabel("Search:");
        final JTextField searchField = new JTextField(20);
        JButton searchBtn = new JButton("🔍 Search");
        searchBtn.setBackground(SECONDARY_COLOR);
        searchBtn.setForeground(Color.WHITE);
        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchAccessLogs(searchField.getText());
            }
        });
        
        JButton clearSearchBtn = new JButton("❌ Clear");
        clearSearchBtn.setBackground(new Color(149, 165, 166));
        clearSearchBtn.setForeground(Color.WHITE);
        clearSearchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                refreshAccessLogsTable();
            }
        });
        
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(clearSearchBtn);
        
        contentPanel.add(statsPanel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(searchPanel, BorderLayout.SOUTH);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);
        
        // Load initial data
        refreshAccessLogsTable();
        loadAccessLogsStats(totalLogsLabel, todayLogsLabel);
        
        return panel;
    }
    
    private void refreshAccessLogsTable() {
        SwingWorker<List<Object[]>, Void> worker = new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() throws Exception {
                AccessLogDAO accessLogDAO = new AccessLogDAO();
                return accessLogDAO.getAllAccessLogs();
            }
            
            @Override
            protected void done() {
                try {
                    List<Object[]> logs = get();
                    accessLogsTableModel.setRowCount(0);
                    
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    
                    for (Object[] log : logs) {
                        Object[] row = new Object[6];
                        row[0] = log[0]; // LogID
                        row[1] = log[1] != null ? log[1] : "System"; // UserID
                        row[2] = log[2] != null ? log[2] : "System"; // Username
                        row[3] = log[3]; // Action
                        row[4] = log[4]; // Details
                        row[5] = log[5] != null ? sdf.format((Timestamp)log[5]) : "N/A";
                        accessLogsTableModel.addRow(row);
                    }
                    
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null, 
                        "Error loading access logs: " + e.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private void loadAccessLogsStats(final JLabel totalLogsLabel, final JLabel todayLogsLabel) {
        SwingWorker<Object[], Void> worker = new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() throws Exception {
                AccessLogDAO accessLogDAO = new AccessLogDAO();
                
                int totalLogs = accessLogDAO.getAccessLogCount();
                int todayLogs = getTodaysLogsCount();
                
                return new Object[]{totalLogs, todayLogs};
            }
            
            @Override
            protected void done() {
                try {
                    Object[] stats = get();
                    totalLogsLabel.setText("Total Logs: " + stats[0]);
                    todayLogsLabel.setText("Today's Logs: " + stats[1]);
                } catch (Exception e) {
                    totalLogsLabel.setText("Total Logs: Error");
                    todayLogsLabel.setText("Today's Logs: Error");
                }
            }
        };
        worker.execute();
    }
    
    private void searchAccessLogs(final String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            refreshAccessLogsTable();
            return;
        }
        
        SwingWorker<List<Object[]>, Void> worker = new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() throws Exception {
                Connection conn = null;
                PreparedStatement pstmt = null;
                ResultSet rs = null;
                List<Object[]> logs = new java.util.ArrayList<Object[]>();
                
                try {
                    conn = DatabaseConnection.getConnection();
                    String sql = "SELECT l.*, u.Username, u.FullName FROM logs l " +
                                 "LEFT JOIN users u ON l.UserID = u.UserID " +
                                 "WHERE l.Action LIKE ? OR l.Details LIKE ? OR u.Username LIKE ? OR u.FullName LIKE ? " +
                                 "ORDER BY l.CreatedAt DESC";
                    pstmt = conn.prepareStatement(sql);
                    String searchPattern = "%" + searchText + "%";
                    pstmt.setString(1, searchPattern);
                    pstmt.setString(2, searchPattern);
                    pstmt.setString(3, searchPattern);
                    pstmt.setString(4, searchPattern);
                    
                    rs = pstmt.executeQuery();
                    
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
                    System.err.println("Error searching access logs: " + e.getMessage());
                } finally {
                    try {
                        if (rs != null) rs.close();
                        if (pstmt != null) pstmt.close();
                        if (conn != null) conn.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
                return logs;
            }
            
            @Override
            protected void done() {
                try {
                    List<Object[]> logs = get();
                    accessLogsTableModel.setRowCount(0);
                    
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    
                    for (Object[] log : logs) {
                        Object[] row = new Object[6];
                        row[0] = log[0];
                        row[1] = log[1] != null ? log[1] : "System";
                        row[2] = log[2] != null ? log[2] : "System";
                        row[3] = log[3];
                        row[4] = log[4];
                        row[5] = log[5] != null ? sdf.format((Timestamp)log[5]) : "N/A";
                        accessLogsTableModel.addRow(row);
                    }
                    
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null, 
                        "Error searching logs: " + e.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private void clearOldAccessLogs() {
        if (!canPerformAction("delete", "log")) {
            JOptionPane.showMessageDialog(this,
                "You don't have permission to clear access logs.",
                "Permission Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String daysText = JOptionPane.showInputDialog(this,
            "Enter number of days (logs older than this will be deleted):",
            "Clear Old Logs",
            JOptionPane.QUESTION_MESSAGE);
        
        if (daysText != null && !daysText.trim().isEmpty()) {
            try {
                int days = Integer.parseInt(daysText.trim());
                
                int confirm = JOptionPane.showConfirmDialog(this,
                    "This will delete all access logs older than " + days + " days.\nThis action cannot be undone!",
                    "Confirm Clear Logs",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    Connection conn = null;
                    PreparedStatement pstmt = null;
                    
                    try {
                        conn = DatabaseConnection.getConnection();
                        String sql = "DELETE FROM logs WHERE CreatedAt < DATE_SUB(NOW(), INTERVAL ? DAY)";
                        pstmt = conn.prepareStatement(sql);
                        pstmt.setInt(1, days);
                        
                        int rowsAffected = pstmt.executeUpdate();
                        JOptionPane.showMessageDialog(this,
                            "✅ Deleted " + rowsAffected + " old access logs!",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                        refreshAccessLogsTable();
                        logAccess("Cleared Old Logs", "Deleted logs older than " + days + " days");
                    } catch (SQLException e) {
                        JOptionPane.showMessageDialog(this,
                            "Error clearing old logs: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    } finally {
                        try {
                            if (pstmt != null) pstmt.close();
                            if (conn != null) conn.close();
                        } catch (SQLException e) {
                            e.printStackTrace();
                        }
                    }
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Please enter a valid number of days",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private int getTodaysLogsCount() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        int count = 0;
        
        try {
            conn = DatabaseConnection.getConnection();
            String sql = "SELECT COUNT(*) as count FROM logs WHERE DATE(CreatedAt) = CURDATE()";
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            if (rs.next()) {
                count = rs.getInt("count");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting today's logs count: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
        
        return count;
    }
    
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(242, 238, 255));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(INFO_COLOR);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(INFO_COLOR.darker()),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        JLabel titleLabel = new JLabel("📊 Reports & Analytics");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Generate Report button
        JButton generateBtn = new JButton("📄 Generate Report");
        generateBtn.setBackground(INFO_COLOR.darker());
        generateBtn.setForeground(Color.WHITE);
        generateBtn.setFocusPainted(false);
        generateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateSystemReport();
            }
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(generateBtn);
        headerPanel.add(buttonPanel, BorderLayout.EAST);
        
        // Content
        JTextArea reportsArea = new JTextArea();
        reportsArea.setEditable(false);
        reportsArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        reportsArea.setText("=== AVAILABLE REPORTS ===\n\n" +
                           "1. 📈 SYSTEM OVERVIEW REPORT\n" +
                           "   • Complete system status\n" +
                           "   • User statistics\n" +
                           "   • Camera status summary\n" +
                           "   • Alert/Event statistics\n\n" +
                           "2. ⚠ SECURITY ALERT REPORT\n" +
                           "   • All security alerts\n" +
                           "   • Alert status distribution\n" +
                           "   • Resolution rates\n" +
                           "   • Time-based analysis\n\n" +
                           "3. 📅 EVENT MANAGEMENT REPORT\n" +
                           "   • Security events timeline\n" +
                           "   • Event status overview\n" +
                           "   • Camera-event correlations\n" +
                           "   • Performance metrics\n\n" +
                           "4. 👥 USER ACTIVITY REPORT\n" +
                           "   • Login history\n" +
                           "   • User actions audit\n" +
                           "   • Access patterns\n" +
                           "   • Permission usage\n\n" +
                           "5. 📷 CAMERA PERFORMANCE REPORT\n" +
                           "   • Uptime statistics\n" +
                           "   • Health status\n" +
                           "   • Maintenance schedule\n" +
                           "   • Event correlation\n\n" +
                           "6. 📋 SYSTEM LOGS REPORT\n" +
                           "   • Access log summary\n" +
                           "   • Error/Exception logs\n" +
                           "   • System performance\n" +
                           "   • Security audit trail");
        reportsArea.setBackground(Color.WHITE);
        reportsArea.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JScrollPane scrollPane = new JScrollPane(reportsArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void createFooter() {
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(DARK_BG);
        footerPanel.setPreferredSize(new Dimension(getWidth(), 40));
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(2, 0, 0, 0, SUCCESS_COLOR),
            BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        
        // Status indicators
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        statusPanel.setOpaque(false);
        
        JLabel dbStatus = createStatusIndicator("💾 Database", "Online", SUCCESS_COLOR);
        JLabel monitorStatus = createStatusIndicator("👁 Monitoring", "Active", SUCCESS_COLOR);
        JLabel systemStatus = createStatusIndicator("⚡ System", "Operational", SUCCESS_COLOR);
        
        statusInfoLabel = new JLabel("Ready • All systems normal");
        statusInfoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusInfoLabel.setForeground(new Color(200, 200, 200));
        
        statusPanel.add(dbStatus);
        statusPanel.add(monitorStatus);
        statusPanel.add(systemStatus);
        statusPanel.add(Box.createHorizontalStrut(20));
        statusPanel.add(statusInfoLabel);
        
        // Copyright
        JLabel copyrightLabel = new JLabel("© 2024 Security Automation System • v2.0 • Secure Monitoring Platform");
        copyrightLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        copyrightLabel.setForeground(new Color(200, 200, 200));
        
        footerPanel.add(statusPanel, BorderLayout.WEST);
        footerPanel.add(copyrightLabel, BorderLayout.EAST);
        
        add(footerPanel, BorderLayout.SOUTH);
    }
    
    private JLabel createStatusIndicator(String label, String status, Color color) {
        JLabel statusLabel = new JLabel(label + ": " + status);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(color);
        return statusLabel;
    }
    
    private void startClock() {
        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMMM dd, yyyy • HH:mm:ss");
                String time = sdf.format(new Date());
                timeLabel.setText(time);
                
                // Update status info periodically
                SimpleDateFormat timeOnly = new SimpleDateFormat("HH:mm:ss");
                statusInfoLabel.setText("Last updated: " + timeOnly.format(new Date()) + " • All systems normal");
            }
        });
        timer.start();
    }
    
    private void loadStatistics() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    // Load camera statistics
                    CameraDAO cameraDAO = new CameraDAO();
                    final int totalCameras = cameraDAO.getAllCameras().size();
                    final int activeCameras = cameraDAO.getActiveCameras().size();
                    
                    // Load user statistics (admin only)
                    final int totalUsers = canAccessModule("users") ? 
                        new UserDAO().getAllUsers().size() : 0;
                    
                    // Load alert statistics
                    AlertDAO alertDAO = new AlertDAO();
                    final List<Alert> allAlerts = alertDAO.getAllAlerts();
                    
                    int newAlertsCount = 0;
                    
                    for (Alert alert : allAlerts) {
                        String status = alert.getStatus();
                        if (status != null && "New".equalsIgnoreCase(status)) {
                            newAlertsCount++;
                        }
                    }
                    
                    // Load event statistics
                    EventDAO eventDAO = new EventDAO();
                    final int totalEvents = eventDAO.getAllEvents().size();
                    
                    final int finalNewAlerts = newAlertsCount;
                    
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            if (totalUsersLabel != null) {
                                totalUsersLabel.setText(String.valueOf(totalUsers));
                            }
                            if (totalCamerasLabel != null) {
                                totalCamerasLabel.setText(String.valueOf(totalCameras));
                            }
                            if (activeCamerasLabel != null) {
                                activeCamerasLabel.setText(String.valueOf(activeCameras));
                            }
                            if (newAlertsLabel != null) {
                                newAlertsLabel.setText(String.valueOf(finalNewAlerts));
                            }
                            if (totalEventsLabel != null) {
                                totalEventsLabel.setText(String.valueOf(totalEvents));
                            }
                        }
                    });
                    
                } catch (Exception e) {
                    System.err.println("Error loading statistics: " + e.getMessage());
                }
                return null;
            }
        };
        worker.execute();
    }
    
    private void loadDashboardStatistics(final JTextArea statsArea) {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    CameraDAO cameraDAO = new CameraDAO();
                    UserDAO userDAO = new UserDAO();
                    AlertDAO alertDAO = new AlertDAO();
                    EventDAO eventDAO = new EventDAO();
                    
                    int totalCameras = cameraDAO.getAllCameras().size();
                    int activeCameras = cameraDAO.getActiveCameras().size();
                    int inactiveCameras = cameraDAO.getCamerasByStatus("Inactive").size();
                    int maintenanceCameras = cameraDAO.getCamerasByStatus("Maintenance").size();
                    
                    int totalUsers = userDAO.getAllUsers().size();
                    int adminUsers = userDAO.getUsersCountByRole("Admin");
                    int operatorUsers = userDAO.getUsersCountByRole("Operator");
                    int viewerUsers = userDAO.getUsersCountByRole("Viewer");
                    
                    int totalAlerts = alertDAO.getAllAlerts().size();
                    int newAlerts = 0;
                    int acknowledgedAlerts = 0;
                    int resolvedAlerts = 0;
                    
                    List<Alert> alerts = alertDAO.getAllAlerts();
                    for (Alert alert : alerts) {
                        String status = alert.getStatus();
                        if ("New".equalsIgnoreCase(status)) {
                            newAlerts++;
                        } else if ("Acknowledged".equalsIgnoreCase(status)) {
                            acknowledgedAlerts++;
                        } else if ("Resolved".equalsIgnoreCase(status)) {
                            resolvedAlerts++;
                        }
                    }
                    
                    int totalEvents = eventDAO.getAllEvents().size();
                    int pendingEvents = 0;
                    int inProgressEvents = 0;
                    int resolvedEvents = 0;
                    
                    List<Event> events = eventDAO.getAllEvents();
                    for (Event event : events) {
                        String status = event.getStatus();
                        if ("Pending".equalsIgnoreCase(status)) {
                            pendingEvents++;
                        } else if ("In Progress".equalsIgnoreCase(status)) {
                            inProgressEvents++;
                        } else if ("Resolved".equalsIgnoreCase(status)) {
                            resolvedEvents++;
                        }
                    }
                    
                    final String statsText = 
                        "=== SYSTEM OVERVIEW REPORT ===\n" +
                        "Generated: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\n" +
                        "User: " + currentUser.getUsername() + " (" + currentUser.getRole() + ")\n" +
                        "System: Security Automation System v2.0\n\n" +
                        "📊 CAMERA STATISTICS:\n" +
                        "├─ Total Cameras: " + totalCameras + "\n" +
                        "├─ Active: " + activeCameras + " (" + (totalCameras > 0 ? (activeCameras * 100 / totalCameras) : 0) + "%)\n" +
                        "├─ Inactive: " + inactiveCameras + "\n" +
                        "└─ Maintenance: " + maintenanceCameras + "\n\n" +
                        "👥 USER STATISTICS:\n" +
                        "├─ Total Users: " + totalUsers + "\n" +
                        "├─ Administrators: " + adminUsers + "\n" +
                        "├─ Operators: " + operatorUsers + "\n" +
                        "└─ Viewers: " + viewerUsers + "\n\n" +
                        "⚠ ALERT STATISTICS:\n" +
                        "├─ Total Alerts: " + totalAlerts + "\n" +
                        "├─ New: " + newAlerts + "\n" +
                        "├─ Acknowledged: " + acknowledgedAlerts + "\n" +
                        "└─ Resolved: " + resolvedAlerts + "\n\n" +
                        "📅 EVENT STATISTICS:\n" +
                        "├─ Total Events: " + totalEvents + "\n" +
                        "├─ Pending: " + pendingEvents + "\n" +
                        "├─ In Progress: " + inProgressEvents + "\n" +
                        "└─ Resolved: " + resolvedEvents + "\n\n" +
                        "✅ SYSTEM STATUS:\n" +
                        "├─ Database: Online ✓\n" +
                        "├─ Monitoring: Active ✓\n" +
                        "├─ Security: Enabled ✓\n" +
                        "└─ Uptime: 24/7 ✓\n";
                    
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            statsArea.setText(statsText);
                        }
                    });
                    
                } catch (Exception e) {
                    final String errorText = "❌ Error loading statistics:\n" + e.getMessage();
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            statsArea.setText(errorText);
                        }
                    });
                }
                return null;
            }
        };
        worker.execute();
    }
    
    private void startMonitoring() {
        if (securityMonitor != null) {
            securityMonitor.startMonitoring();
        }
    }
    
    private void stopMonitoring() {
        if (securityMonitor != null) {
            securityMonitor.stopMonitoring();
        }
    }
    
    private boolean canAccessModule(String module) {
        return authService.canAccessModule(currentUser, module);
    }
    
    private boolean canPerformAction(String action, String resource) {
        return authService.canPerformAction(currentUser, action, resource);
    }
    
    private void openCamerasTab() {
        if (canAccessModule("cameras")) {
            for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                String title = tabbedPane.getTitleAt(i);
                if (title.contains("Camera")) {
                    tabbedPane.setSelectedIndex(i);
                    return;
                }
            }
        }
    }
    
    private void openUsersTab() {
        if (canAccessModule("users")) {
            for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                if (tabbedPane.getTitleAt(i).contains("User")) {
                    tabbedPane.setSelectedIndex(i);
                    return;
                }
            }
        }
    }
    
    private void openAlertsTab() {
        if (canAccessModule("alerts")) {
            for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                if (tabbedPane.getTitleAt(i).contains("Alert")) {
                    tabbedPane.setSelectedIndex(i);
                    return;
                }
            }
        }
    }
    
    private void openEventsTab() {
        if (canAccessModule("events")) {
            for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                if (tabbedPane.getTitleAt(i).contains("Event")) {
                    tabbedPane.setSelectedIndex(i);
                    return;
                }
            }
        }
    }
    
    private void openAccessLogsTab() {
        if (canAccessModule("logs")) {
            for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                if (tabbedPane.getTitleAt(i).contains("Log")) {
                    tabbedPane.setSelectedIndex(i);
                    return;
                }
            }
        }
    }
    
    private void showAddCameraDialog() {
        if (canPerformAction("create", "camera")) {
            final JDialog dialogWindow = new JDialog(this, "➕ Add New Camera", true);
            dialogWindow.setSize(400, 350);
            dialogWindow.setLocationRelativeTo(this);
            dialogWindow.getContentPane().setBackground(LIGHT_BG);
            
            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBackground(CARD_BG);
            panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SECONDARY_COLOR),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            ));
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(8, 8, 8, 8);
            
            // Title
            gbc.gridx = 0; gbc.gridy = 0;
            gbc.gridwidth = 2;
            JLabel titleLabel = new JLabel("Add New Security Camera");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            titleLabel.setForeground(DARK_BG);
            titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(titleLabel, gbc);
            
            gbc.gridwidth = 1;
            gbc.gridy++;
            
            // Camera Name
            gbc.gridx = 0; gbc.gridy = 1;
            JLabel nameLabel = new JLabel("Camera Name:");
            nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            panel.add(nameLabel, gbc);
            
            gbc.gridx = 1;
            final JTextField nameField = new JTextField(20);
            nameField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            panel.add(nameField, gbc);
            
            // Location
            gbc.gridx = 0; gbc.gridy = 2;
            JLabel locationLabel = new JLabel("Location:");
            locationLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            panel.add(locationLabel, gbc);
            
            gbc.gridx = 1;
            final JTextField locationField = new JTextField(20);
            locationField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            panel.add(locationField, gbc);
            
            // Status
            gbc.gridx = 0; gbc.gridy = 3;
            JLabel statusLabel = new JLabel("Status:");
            statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            panel.add(statusLabel, gbc);
            
            gbc.gridx = 1;
            final JComboBox<String> statusCombo = new JComboBox<String>(
                new String[]{"Active", "Inactive", "Maintenance"}
            );
            statusCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            panel.add(statusCombo, gbc);
            
            // Buttons
            gbc.gridx = 0; gbc.gridy = 4;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            gbc.fill = GridBagConstraints.NONE;
            
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
            buttonPanel.setBackground(CARD_BG);
            
            // Save button
            final JButton saveButton = new JButton("💾 Save Camera");
            saveButton.setBackground(SUCCESS_COLOR);
            saveButton.setForeground(Color.WHITE);
            saveButton.setFocusPainted(false);
            saveButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
            saveButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
            
            saveButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    saveButton.setBackground(SUCCESS_COLOR.darker());
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    saveButton.setBackground(SUCCESS_COLOR);
                }
            });
            
            saveButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String name = nameField.getText().trim();
                    String location = locationField.getText().trim();
                    String status = (String) statusCombo.getSelectedItem();
                    
                    if (name.isEmpty() || location.isEmpty()) {
                        JOptionPane.showMessageDialog(dialogWindow, 
                            "⚠ Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    CameraDAO dao = new CameraDAO();
                    if (dao.addCamera(name, location, status)) {
                        JOptionPane.showMessageDialog(dialogWindow, 
                            "✅ Camera added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        dialogWindow.dispose();
                        refreshAll();
                    } else {
                        JOptionPane.showMessageDialog(dialogWindow, 
                            "❌ Failed to add camera", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            
            // Cancel button
            final JButton cancelButton = new JButton("❌ Cancel");
            cancelButton.setBackground(DANGER_COLOR);
            cancelButton.setForeground(Color.WHITE);
            cancelButton.setFocusPainted(false);
            cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
            cancelButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
            
            cancelButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    cancelButton.setBackground(DANGER_COLOR.darker());
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    cancelButton.setBackground(DANGER_COLOR);
                }
            });
            
            cancelButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    dialogWindow.dispose();
                }
            });
            
            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);
            panel.add(buttonPanel, gbc);
            
            dialogWindow.add(panel);
            dialogWindow.setVisible(true);
        }
    }
    
    private void showAddUserDialog() {
        if (canPerformAction("create", "user")) {
            JOptionPane.showMessageDialog(this, 
                "👥 Please use the User Management tab to add new users.", 
                "Add User", JOptionPane.INFORMATION_MESSAGE);
            openUsersTab();
        }
    }
    
    private void generateSystemReport() {
        if (canAccessModule("reports")) {
            String report = "=== SYSTEM REPORT ===\n"
                + "Generated: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\n"
                + "User: " + currentUser.getFullName() + "\n"
                + "Role: " + currentUser.getRole() + "\n"
                + "System: Security Automation System v2.0\n\n"
                + "📊 STATISTICS:\n"
                + "• Total Users: Loading...\n"
                + "• Total Cameras: Loading...\n"
                + "• Active Cameras: Loading...\n"
                + "• Total Alerts: Loading...\n"
                + "• Total Events: Loading...\n\n"
                + "✅ SYSTEM STATUS:\n"
                + "• Database: Online\n"
                + "• Monitoring: Active\n"
                + "• Security: Enabled\n"
                + "• Last Backup: " + new SimpleDateFormat("yyyy-MM-dd").format(new Date()) + "\n\n"
                + "📋 RECOMMENDATIONS:\n"
                + "• Regular system audits recommended\n"
                + "• Backup database weekly\n"
                + "• Review security logs daily\n"
                + "• Update camera firmware monthly\n";
            
            JTextArea reportArea = new JTextArea(report, 20, 50);
            reportArea.setEditable(false);
            reportArea.setFont(new Font("Consolas", Font.PLAIN, 12));
            reportArea.setBackground(new Color(250, 250, 250));
            reportArea.setBorder(new EmptyBorder(10, 10, 10, 10));
            
            JScrollPane scrollPane = new JScrollPane(reportArea);
            scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
            
            JOptionPane.showMessageDialog(this, scrollPane, "📊 System Report", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void refreshAll() {
        loadStatistics();
        if (cameraPanel != null) {
            cameraPanel.refreshCameras();
        }
        if (cameraManagementFrame != null) {
            cameraManagementFrame.getPanel().repaint();
        }
        if (userManagementFrame != null) {
            userManagementFrame.getPanel().repaint();
        }
        
        // Refresh alert panel if it exists
        refreshAlertsTable();
        refreshEventsTable();
        refreshAccessLogsTable();
        
        JOptionPane.showMessageDialog(this, 
            "🔄 All data refreshed successfully!", "Refresh Complete", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void handleQuickAction(String action) {
        if ("Manage Alerts".equals(action) || "View Alerts".equals(action)) {
            openAlertsTab();
        } else if ("Manage Events".equals(action) || "View Events".equals(action)) {
            openEventsTab();
        } else if ("Manage Cameras".equals(action) || "View Cameras".equals(action)) {
            openCamerasTab();
        } else if ("Manage Users".equals(action)) {
            openUsersTab();
        } else if ("Add Camera".equals(action) || "➕ Add Camera".equals(action)) {
            showAddCameraDialog();
        } else if ("View Logs".equals(action) || "📋 View Logs".equals(action)) {
            openAccessLogsTab();
        } else if ("System Reports".equals(action) || "Generate Reports".equals(action) || "View Reports".equals(action)) {
            generateSystemReport();
        } else if ("Refresh All".equals(action) || "Refresh".equals(action) || "Refresh Data".equals(action)) {
            refreshAll();
        } else if ("Activity Logs".equals(action) || "System Info".equals(action)) {
            viewSystemLogs();
        } else if ("My Profile".equals(action) || "👤 My Profile".equals(action)) {
            openUserProfile();
        } else if ("Settings".equals(action) || "Help".equals(action) || "Notifications".equals(action) || "🆘 Help".equals(action)) {
            JOptionPane.showMessageDialog(this, 
                "⚙️ This feature is under development.", 
                "Feature Preview", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void viewSystemLogs() {
        if (canAccessModule("logs")) {
            String logs = "=== SYSTEM ACTIVITY LOG ===\n"
                + "Date/Time: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\n"
                + "User: " + currentUser.getUsername() + " (" + currentUser.getRole() + ")\n"
                + "System: Security Automation System v2.0\n"
                + "--------------------------------------------------\n"
                + "[INFO] System started\n"
                + "[INFO] User logged in: " + currentUser.getUsername() + "\n"
                + "[INFO] Dashboard loaded successfully\n"
                + "[INFO] Camera monitoring initialized\n"
                + "[INFO] Statistics updated\n"
                + "[INFO] System security checks completed\n";
            
            JTextArea logsArea = new JTextArea(logs, 15, 60);
            logsArea.setEditable(false);
            logsArea.setFont(new Font("Consolas", Font.PLAIN, 11));
            logsArea.setBackground(new Color(250, 250, 250));
            
            JScrollPane scrollPane = new JScrollPane(logsArea);
            scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
            
            JOptionPane.showMessageDialog(this, scrollPane, "📋 System Activity Log", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void openUserProfile() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        String createdAt = currentUser.getCreatedAt() != null ? 
            sdf.format(currentUser.getCreatedAt()) : "Unknown";
        
        String profile = "<html><div style='font-family: Segoe UI; padding: 15px; background-color: #f8f9fa; border-radius: 5px;'>"
            + "<h2 style='color: #2c3e50; border-bottom: 2px solid #3498db; padding-bottom: 10px;'>👤 User Profile</h2>"
            + "<table border='0' cellpadding='8' style='width: 100%;'>"
            + "<tr style='background-color: #e8f4fc;'><td><b>Full Name:</b></td><td>" + currentUser.getFullName() + "</td></tr>"
            + "<tr><td><b>Username:</b></td><td>" + currentUser.getUsername() + "</td></tr>"
            + "<tr style='background-color: #e8f4fc;'><td><b>Email:</b></td><td>" + currentUser.getEmail() + "</td></tr>"
            + "<tr><td><b>Role:</b></td><td><span style='background-color: #" + 
                String.format("%02x%02x%02x", 
                    getRoleColor(currentUser.getRole()).getRed(),
                    getRoleColor(currentUser.getRole()).getGreen(),
                    getRoleColor(currentUser.getRole()).getBlue()) + 
                "; color: white; padding: 4px 12px; border-radius: 4px; font-weight: bold;'>" + 
                currentUser.getRole().toUpperCase() + "</span></td></tr>"
            + "<tr style='background-color: #e8f4fc;'><td><b>Account Created:</b></td><td>" + createdAt + "</td></tr>"
            + "</table></div></html>";
        
        JOptionPane.showMessageDialog(this, profile, "👤 My Profile", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void changePassword() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("🔒 Change Password");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(DARK_BG);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(titleLabel, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridy++;
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Current Password:"), gbc);
        gbc.gridx = 1;
        JPasswordField currentField = new JPasswordField(15);
        panel.add(currentField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("New Password:"), gbc);
        gbc.gridx = 1;
        JPasswordField newField = new JPasswordField(15);
        panel.add(newField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Confirm New Password:"), gbc);
        gbc.gridx = 1;
        JPasswordField confirmField = new JPasswordField(15);
        panel.add(confirmField, gbc);
        
        int result = JOptionPane.showConfirmDialog(this, panel, 
            "🔒 Change Password", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            JOptionPane.showMessageDialog(this, 
                "✅ Password change functionality will be implemented in the next update.", 
                "Password Change", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "🚪 Are you sure you want to logout from the system?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            stopMonitoring();
            logAccess("User Logout", "User logged out: " + currentUser.getUsername());
            dispose();
            
            // Return to login screen
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    new LoginFrame().setVisible(true);
                }
            });
        }
    }
    
    private void logAccess(final String action, final String details) {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                AccessLogDAO accessLogDAO = new AccessLogDAO();
                accessLogDAO.addAccessLog(currentUser.getUserId(), action, details);
                return null;
            }
        };
        worker.execute();
    }
    
    @Override
    public void dispose() {
        stopMonitoring();
        super.dispose();
    }
}