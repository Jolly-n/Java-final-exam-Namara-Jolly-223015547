package com.securitysystem.ui.frames;

import com.securitysystem.models.User;
import com.securitysystem.services.AuthService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton cancelButton;
    private JButton registerButton;
    private JLabel statusLabel;
    private JLabel modeLabel;
    private JPanel formPanel;
    private JTextField fullNameField;
    private JTextField emailField;
    private JComboBox<String> roleComboBox;
    private JPasswordField confirmPasswordField;
    private boolean isRegisterMode = false;
    
    public LoginFrame() {
        initComponents();
        setupFrame();
    }
    
    private void initComponents() {
        setTitle("Security Automation System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(248, 249, 250));
        
        // Title
        JLabel titleLabel = new JLabel("SECURITY AUTOMATION SYSTEM", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(0, 102, 204));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Mode label (Login/Register)
        modeLabel = new JLabel("LOGIN", SwingConstants.CENTER);
        modeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        modeLabel.setForeground(new Color(0, 102, 204));
        
        // Create form panel (will be populated based on mode)
        formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Initially show login form
        createLoginForm();
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        loginButton = new JButton("Login");
        loginButton.setBackground(new Color(0, 102, 204));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setPreferredSize(new Dimension(120, 35));
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        cancelButton = new JButton("Cancel");
        cancelButton.setBackground(new Color(108, 117, 125));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFont(new Font("Arial", Font.PLAIN, 14));
        cancelButton.setPreferredSize(new Dimension(100, 35));
        cancelButton.setFocusPainted(false);
        cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        registerButton = new JButton("Switch to Register");
        registerButton.setForeground(new Color(40, 167, 69));
        registerButton.setContentAreaFilled(false);
        registerButton.setBorderPainted(false);
        registerButton.setFont(new Font("Arial", Font.PLAIN, 12));
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        buttonPanel.add(loginButton);
        buttonPanel.add(cancelButton);
        
        // Register button panel
        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        registerPanel.setBackground(Color.WHITE);
        registerPanel.add(new JLabel("Don't have an account?"));
        registerPanel.add(registerButton);
        
        // Status label
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setForeground(Color.RED);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        // Add Enter key support for login/register
        KeyAdapter enterKeyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    if (isRegisterMode) {
                        performRegistration();
                    } else {
                        performLogin();
                    }
                }
            }
        };
        
        // Add action listeners
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isRegisterMode) {
                    performRegistration();
                } else {
                    performLogin();
                }
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isRegisterMode) {
                    toggleMode(); // Switch back to login
                } else {
                    int confirm = JOptionPane.showConfirmDialog(
                        LoginFrame.this,
                        "Are you sure you want to exit?",
                        "Confirm Exit",
                        JOptionPane.YES_NO_OPTION
                    );
                    if (confirm == JOptionPane.YES_OPTION) {
                        System.exit(0);
                    }
                }
            }
        });
        
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleMode();
            }
        });
        
        // Create a container for form components
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.add(modeLabel, BorderLayout.NORTH);
        formContainer.add(formPanel, BorderLayout.CENTER);
        
        // Add components to main panel
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(formContainer, BorderLayout.CENTER);
        
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(registerPanel, BorderLayout.NORTH);
        southPanel.add(buttonPanel, BorderLayout.CENTER);
        southPanel.add(statusLabel, BorderLayout.SOUTH);
        southPanel.setBackground(Color.WHITE);
        
        mainPanel.add(southPanel, BorderLayout.SOUTH);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void createLoginForm() {
        formPanel.removeAll();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Username
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(userLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(usernameField, gbc);
        
        // Password
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(passLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(passwordField, gbc);
        
        // Add key listener for Enter key
        usernameField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        });
        
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        });
        
        formPanel.revalidate();
        formPanel.repaint();
    }
    
    private void createRegisterForm() {
        formPanel.removeAll();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Full Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel fullNameLabel = new JLabel("Full Name:");
        fullNameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(fullNameLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        fullNameField = new JTextField(20);
        fullNameField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(fullNameField, gbc);
        
        // Email
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(emailLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        emailField = new JTextField(20);
        emailField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(emailField, gbc);
        
        // Username
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(userLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.WEST;
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(usernameField, gbc);
        
        // Role
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(roleLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.WEST;
        String[] roles = {"Viewer", "Operator", "Admin"};
        roleComboBox = new JComboBox<>(roles);
        roleComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        roleComboBox.setPreferredSize(new Dimension(200, 25));
        formPanel.add(roleComboBox, gbc);
        
        // Password
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(passLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.WEST;
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(passwordField, gbc);
        
        // Confirm Password
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel confirmPassLabel = new JLabel("Confirm Password:");
        confirmPassLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(confirmPassLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.WEST;
        confirmPasswordField = new JPasswordField(20);
        confirmPasswordField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(confirmPasswordField, gbc);
        
        formPanel.revalidate();
        formPanel.repaint();
    }
    
    private void toggleMode() {
        isRegisterMode = !isRegisterMode;
        
        if (isRegisterMode) {
            modeLabel.setText("REGISTER");
            loginButton.setText("Register");
            cancelButton.setText("Back to Login");
            registerButton.setText("Already have an account? Login");
            createRegisterForm();
        } else {
            modeLabel.setText("LOGIN");
            loginButton.setText("Login");
            cancelButton.setText("Cancel");
            registerButton.setText("Switch to Register");
            createLoginForm();
        }
        
        statusLabel.setText(" ");
        formPanel.revalidate();
        formPanel.repaint();
    }
    
    private void setupFrame() {
        setSize(550, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
        
        if (isRegisterMode) {
            fullNameField.requestFocusInWindow();
        } else {
            usernameField.requestFocusInWindow();
        }
    }
    
    private void performLogin() {
        final String username = usernameField.getText().trim();
        final String password = new String(passwordField.getPassword());
        
        // Basic validation
        if (username.isEmpty()) {
            statusLabel.setText("Please enter username");
            usernameField.requestFocus();
            return;
        }
        
        if (password.isEmpty()) {
            statusLabel.setText("Please enter password");
            passwordField.requestFocus();
            return;
        }
        
        // Disable UI during login attempt
        setLoginUIEnabled(false);
        statusLabel.setText("Authenticating...");
        statusLabel.setForeground(new Color(0, 102, 204));
        
        // Perform login in background thread
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final AuthService authService = new AuthService();
                    final boolean authenticated = authService.authenticate(username, password);
                    
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            if (authenticated) {
                                statusLabel.setText("Login successful!");
                                statusLabel.setForeground(new Color(40, 167, 69));
                                
                                // Get user details and open dashboard
                                final User user = getUserFromDatabase(username);
                                if (user != null) {
                                    openDashboard(user);
                                } else {
                                    // Create basic user object if database query fails
                                    final User basicUser = new User();
                                    basicUser.setUsername(username);
                                    basicUser.setFullName(username);
                                    basicUser.setRole("User");
                                    openDashboard(basicUser);
                                }
                                
                            } else {
                                statusLabel.setText("Invalid username or password");
                                statusLabel.setForeground(Color.RED);
                                passwordField.setText("");
                                passwordField.requestFocus();
                                setLoginUIEnabled(true);
                            }
                        }
                    });
                    
                } catch (final Exception e) {
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            statusLabel.setText("Error: " + e.getMessage());
                            statusLabel.setForeground(Color.RED);
                            setLoginUIEnabled(true);
                            e.printStackTrace();
                        }
                    });
                }
            }
        }).start();
    }
    
    private void performRegistration() {
        final String fullName = fullNameField.getText().trim();
        final String email = emailField.getText().trim();
        final String username = usernameField.getText().trim();
        final String role = (String) roleComboBox.getSelectedItem();
        final String password = new String(passwordField.getPassword());
        final String confirmPassword = new String(confirmPasswordField.getPassword());
        
        // Validation
        if (fullName.isEmpty()) {
            statusLabel.setText("Please enter full name");
            fullNameField.requestFocus();
            return;
        }
        
        if (email.isEmpty()) {
            statusLabel.setText("Please enter email");
            emailField.requestFocus();
            return;
        }
        
        if (!email.contains("@") || !email.contains(".")) {
            statusLabel.setText("Please enter a valid email address");
            emailField.requestFocus();
            return;
        }
        
        if (username.isEmpty()) {
            statusLabel.setText("Please enter username");
            usernameField.requestFocus();
            return;
        }
        
        if (password.isEmpty()) {
            statusLabel.setText("Please enter password");
            passwordField.requestFocus();
            return;
        }
        
        if (password.length() < 6) {
            statusLabel.setText("Password must be at least 6 characters");
            passwordField.requestFocus();
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            statusLabel.setText("Passwords do not match");
            confirmPasswordField.requestFocus();
            return;
        }
        
        // Disable UI during registration
        setLoginUIEnabled(false);
        statusLabel.setText("Registering user...");
        statusLabel.setForeground(new Color(0, 102, 204));
        
        // Perform registration in background thread
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final boolean registered = registerUser(fullName, email, username, password, role);
                    
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            if (registered) {
                                statusLabel.setText("Registration successful! You can now login.");
                                statusLabel.setForeground(new Color(40, 167, 69));
                                
                                // Switch back to login mode after successful registration
                                JOptionPane.showMessageDialog(LoginFrame.this,
                                    "Registration successful!\n\n" +
                                    "User: " + username + "\n" +
                                    "Role: " + role + "\n\n" +
                                    "You can now login with your credentials.",
                                    "Registration Success",
                                    JOptionPane.INFORMATION_MESSAGE);
                                
                                // Clear fields and switch to login
                                clearRegistrationFields();
                                toggleMode();
                                setLoginUIEnabled(true);
                                
                            } else {
                                statusLabel.setText("Registration failed. Username or email may already exist.");
                                statusLabel.setForeground(Color.RED);
                                setLoginUIEnabled(true);
                            }
                        }
                    });
                    
                } catch (final Exception e) {
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            statusLabel.setText("Error: " + e.getMessage());
                            statusLabel.setForeground(Color.RED);
                            setLoginUIEnabled(true);
                            e.printStackTrace();
                        }
                    });
                }
            }
        }).start();
    }
    
    private boolean registerUser(String fullName, String email, String username, String password, String role) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            // Load MySQL driver
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                Class.forName("com.mysql.jdbc.Driver");
            }
            
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/security_automation_system", 
                "root", 
                ""
            );
            
            // First check if username or email already exists
            String checkSql = "SELECT COUNT(*) as count FROM users WHERE Username = ? OR Email = ?";
            pstmt = conn.prepareStatement(checkSql);
            pstmt.setString(1, username);
            pstmt.setString(2, email);
            rs = pstmt.executeQuery();
            
            if (rs.next() && rs.getInt("count") > 0) {
                return false; // Username or email already exists
            }
            rs.close();
            pstmt.close();
            
            // Insert new user
            String insertSql = "INSERT INTO users (Username, PasswordHash, Email, FullName, Role, CreatedAt) " +
                              "VALUES (?, ?, ?, ?, ?, NOW())";
            pstmt = conn.prepareStatement(insertSql);
            pstmt.setString(1, username);
            pstmt.setString(2, password); // In real app, you should hash the password
            pstmt.setString(3, email);
            pstmt.setString(4, fullName);
            pstmt.setString(5, role);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (Exception e) {
            System.err.println("Error registering user: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (rs != null) rs.close();
            } catch (SQLException e) {
                System.err.println("Error closing ResultSet: " + e.getMessage());
            }
            try {
                if (pstmt != null) pstmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing PreparedStatement: " + e.getMessage());
            }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing Connection: " + e.getMessage());
            }
        }
    }
    
    private void clearRegistrationFields() {
        if (fullNameField != null) fullNameField.setText("");
        if (emailField != null) emailField.setText("");
        if (usernameField != null) usernameField.setText("");
        if (passwordField != null) passwordField.setText("");
        if (confirmPasswordField != null) confirmPasswordField.setText("");
        if (roleComboBox != null) roleComboBox.setSelectedIndex(0);
    }
    
    private User getUserFromDatabase(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            // Load MySQL driver
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                Class.forName("com.mysql.jdbc.Driver");
            }
            
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/security_automation_system", 
                "root", 
                ""
            );
            
            String sql = "SELECT UserID, Username, Email, FullName, Role, LastLogin FROM users WHERE Username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("UserID"));
                user.setUsername(rs.getString("Username"));
                user.setEmail(rs.getString("Email"));
                user.setFullName(rs.getString("FullName"));
                user.setRole(rs.getString("Role"));
                
                Timestamp lastLogin = rs.getTimestamp("LastLogin");
                if (lastLogin != null && !rs.wasNull()) {
                    user.setLastLogin(new java.util.Date(lastLogin.getTime()));
                }
                
                updateLastLogin(conn, user.getUserId());
                
                return user;
            }
            
        } catch (Exception e) {
            System.err.println("Error getting user from database: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
            } catch (SQLException e) {
                System.err.println("Error closing ResultSet: " + e.getMessage());
            }
            try {
                if (pstmt != null) pstmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing PreparedStatement: " + e.getMessage());
            }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing Connection: " + e.getMessage());
            }
        }
        return null;
    }
    
    private void updateLastLogin(Connection conn, int userId) {
        PreparedStatement pstmt = null;
        try {
            String sql = "UPDATE users SET LastLogin = NOW() WHERE UserID = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.err.println("Error updating last login: " + e.getMessage());
        } finally {
            try {
                if (pstmt != null) pstmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing statement: " + e.getMessage());
            }
        }
    }
    
    private void setLoginUIEnabled(boolean enabled) {
        if (isRegisterMode) {
            if (fullNameField != null) fullNameField.setEnabled(enabled);
            if (emailField != null) emailField.setEnabled(enabled);
            if (usernameField != null) usernameField.setEnabled(enabled);
            if (roleComboBox != null) roleComboBox.setEnabled(enabled);
            if (confirmPasswordField != null) confirmPasswordField.setEnabled(enabled);
        } else {
            usernameField.setEnabled(enabled);
        }
        passwordField.setEnabled(enabled);
        loginButton.setEnabled(enabled);
        cancelButton.setEnabled(enabled);
        registerButton.setEnabled(enabled);
        
        if (isRegisterMode) {
            loginButton.setText(enabled ? "Register" : "Registering...");
        } else {
            loginButton.setText(enabled ? "Login" : "Logging in...");
        }
    }
    
    private void openDashboard(final User user) {
        dispose(); // Close login window
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    com.securitysystem.ui.frames.DashboardFrame dashboard = new com.securitysystem.ui.frames.DashboardFrame(user);
                    dashboard.setVisible(true);
                    
                    String displayName = user.getFullName();
                    if (displayName == null || displayName.trim().isEmpty()) {
                        displayName = user.getUsername();
                    }
                    
                    JOptionPane.showMessageDialog(
                        null,
                        "Welcome " + displayName + "!\nYou have successfully logged in.",
                        "Login Successful",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(
                        null,
                        "Error opening dashboard: " + e.getMessage() + 
                        "\nPlease restart the application.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                    e.printStackTrace();
                }
            }
        });
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    try {
                        Class.forName("com.mysql.cj.jdbc.Driver");
                    } catch (ClassNotFoundException e) {
                        Class.forName("com.mysql.jdbc.Driver");
                    }
                    
                    Connection testConn = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/security_automation_system", 
                        "root", 
                        ""
                    );
                    System.out.println("Database connection test: SUCCESS");
                    
                    Statement stmt = testConn.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM users");
                    if (rs.next()) {
                        int count = rs.getInt("count");
                        System.out.println("Users in database: " + count);
                        
                        if (count == 0) {
                            System.out.println("No users found. Creating default admin...");
                            AuthService authService = new AuthService();
                            authService.createDefaultAdmin();
                        }
                    }
                    
                    rs.close();
                    stmt.close();
                    testConn.close();
                    
                    new LoginFrame();
                    
                } catch (ClassNotFoundException e) {
                    JOptionPane.showMessageDialog(
                        null,
                        "MySQL Driver not found.\nAdd mysql-connector-java.jar to your project.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                    e.printStackTrace();
                    System.exit(1);
                } catch (SQLException e) {
                    int option = JOptionPane.showConfirmDialog(
                        null,
                        "Cannot connect to database.\n\n" +
                        "Error: " + e.getMessage() + "\n\n" +
                        "Do you want to continue in offline mode?\n" +
                        "(You can still test the login interface)",
                        "Database Connection Error",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                    );
                    
                    if (option == JOptionPane.YES_OPTION) {
                        new LoginFrame();
                    } else {
                        System.exit(0);
                    }
                }
            }
        });
    }
}