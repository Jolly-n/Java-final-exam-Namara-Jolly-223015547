package com.securitysystem.ui.frames;

import com.securitysystem.dao.UserDAO;
import com.securitysystem.models.User;
import com.securitysystem.ui.components.*;
import com.securitysystem.ui.dialogs.MessageDialog;
import com.securitysystem.utils.AppColors;
import com.securitysystem.utils.PasswordHasher;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;

public class UserManagementFrame {
    private JPanel mainPanel;
    private JTable userTable;
    private UserDAO userDAO;
    
    public UserManagementFrame() {
        this.userDAO = new UserDAO();
        initUI();
        loadUsers();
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
        
        // Create user table
        createUserTable();
    }
    
    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setBackground(AppColors.BACKGROUND);
        
        // Add User Button
        CustomButton addButton = CustomButton.createSuccessButton("Add User");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addUser();
            }
        });
        toolbar.add(addButton);
        
        // Edit Button
        CustomButton editButton = CustomButton.createPrimaryButton("Edit");
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editUser();
            }
        });
        toolbar.add(editButton);
        
        // Delete Button
        CustomButton deleteButton = CustomButton.createDangerButton("Delete");
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteUser();
            }
        });
        toolbar.add(deleteButton);
        
        // Reset Password Button
        CustomButton resetButton = CustomButton.createWarningButton("Reset Password");
        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetPassword();
            }
        });
        toolbar.add(resetButton);
        
        // Refresh Button
        CustomButton refreshButton = CustomButton.createInfoButton("Refresh");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshUsers();
            }
        });
        toolbar.add(refreshButton);
        
        return toolbar;
    }
    
    private void createUserTable() {
        // Your database has: UserID, Username, PasswordHash, Email, FullName, Role, CreatedAt, LastLogin
        String[] columns = {"ID", "Username", "Full Name", "Email", "Role", "Created At", "Last Login"};
        
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class; // ID
                return String.class; // All other columns
            }
        };
        
        userTable = new JTable(model);
        userTable.setRowHeight(30);
        userTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        // Set column widths
        userTable.getColumnModel().getColumn(0).setPreferredWidth(50);   // ID
        userTable.getColumnModel().getColumn(1).setPreferredWidth(120);  // Username
        userTable.getColumnModel().getColumn(2).setPreferredWidth(150);  // Full Name
        userTable.getColumnModel().getColumn(3).setPreferredWidth(180);  // Email
        userTable.getColumnModel().getColumn(4).setPreferredWidth(100);  // Role
        userTable.getColumnModel().getColumn(5).setPreferredWidth(150);  // Created At
        userTable.getColumnModel().getColumn(6).setPreferredWidth(150);  // Last Login
        
        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(AppColors.BORDER_LIGHT),
            "User Management",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14),
            AppColors.PRIMARY
        ));
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadUsers() {
        SwingWorker<java.util.List<User>, Void> worker = new SwingWorker<java.util.List<User>, Void>() {
            @Override
            protected java.util.List<User> doInBackground() throws Exception {
                return userDAO.getAllUsers();
            }
            
            @Override
            protected void done() {
                try {
                    java.util.List<User> users = get();
                    updateUserTable(users);
                } catch (Exception e) {
                    e.printStackTrace();
                    MessageDialog.showErrorDialog(mainPanel, "Error", 
                        "Failed to load users: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }
    
    private void updateUserTable(java.util.List<User> users) {
        DefaultTableModel model = (DefaultTableModel) userTable.getModel();
        model.setRowCount(0);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        for (User user : users) {
            String createdAt = "";
            if (user.getCreatedAt() != null) {
                createdAt = sdf.format(user.getCreatedAt());
            }
            
            String lastLogin = "";
            if (user.getLastLogin() != null) {
                lastLogin = sdf.format(user.getLastLogin());
            } else {
                lastLogin = "Never";
            }
            
            Object[] row = {
                user.getUserId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                createdAt,
                lastLogin
            };
            model.addRow(row);
        }
    }
    
    private void addUser() {
        Frame parentFrame = null;
        try {
            parentFrame = (Frame) SwingUtilities.getWindowAncestor(mainPanel);
        } catch (Exception e) {
            // Handle exception if needed
        }
        
        final JDialog dialog = new JDialog(parentFrame, "Add New User", true);
        dialog.setSize(400, 450); // Reduced height since no Department/Phone fields
        dialog.setLocationRelativeTo(mainPanel);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Username*:"), gbc);
        gbc.gridx = 1;
        final JTextField usernameField = new JTextField(20);
        panel.add(usernameField, gbc);
        
        // Password
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Password*:"), gbc);
        gbc.gridx = 1;
        final JPasswordField passwordField = new JPasswordField(20);
        panel.add(passwordField, gbc);
        
        // Confirm Password
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Confirm Password*:"), gbc);
        gbc.gridx = 1;
        final JPasswordField confirmField = new JPasswordField(20);
        panel.add(confirmField, gbc);
        
        // Full Name
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Full Name*:"), gbc);
        gbc.gridx = 1;
        final JTextField fullNameField = new JTextField(20);
        panel.add(fullNameField, gbc);
        
        // Email
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Email*:"), gbc);
        gbc.gridx = 1;
        final JTextField emailField = new JTextField(20);
        panel.add(emailField, gbc);
        
        // Role
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Role*:"), gbc);
        gbc.gridx = 1;
        final JComboBox<String> roleCombo = new JComboBox<>(new String[]{"Admin", "Operator", "Viewer"});
        panel.add(roleCombo, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        CustomButton saveButton = CustomButton.createSuccessButton("Save");
        CustomButton cancelButton = CustomButton.createDangerButton("Cancel");
        
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (validateUserInput(usernameField, passwordField, confirmField, 
                                     fullNameField, emailField)) {
                    
                    // Check if username exists
                    if (userDAO.usernameExists(usernameField.getText().trim())) {
                        MessageDialog.showErrorDialog(dialog, "Error", "Username already exists!");
                        return;
                    }
                    
                    // Check if email exists
                    if (userDAO.emailExists(emailField.getText().trim())) {
                        MessageDialog.showErrorDialog(dialog, "Error", "Email already exists!");
                        return;
                    }
                    
                    // Create user object
                    User user = new User();
                    user.setUsername(usernameField.getText().trim());
                    
                    // Hash password
                    String password = new String(passwordField.getPassword());
                    String hashedPassword = PasswordHasher.hashPassword(password);
                    user.setPasswordHash(hashedPassword);
                    
                    user.setFullName(fullNameField.getText().trim());
                    user.setEmail(emailField.getText().trim());
                    user.setRole((String) roleCombo.getSelectedItem());
                    
                    // Add user to database
                    if (userDAO.addUser(user)) {
                        MessageDialog.showSuccessDialog(dialog, "Success", "User added successfully!");
                        dialog.dispose();
                        refreshUsers();
                    } else {
                        MessageDialog.showErrorDialog(dialog, "Error", "Failed to add user!");
                    }
                }
            }
        });
        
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
    
    private boolean validateUserInput(JTextField usernameField, JPasswordField passwordField,
                                     JPasswordField confirmField, JTextField fullNameField,
                                     JTextField emailField) {
        
        if (usernameField.getText().trim().isEmpty()) {
            MessageDialog.showErrorDialog(mainPanel, "Validation Error", "Username is required!");
            usernameField.requestFocus();
            return false;
        }
        
        if (passwordField.getPassword().length == 0) {
            MessageDialog.showErrorDialog(mainPanel, "Validation Error", "Password is required!");
            passwordField.requestFocus();
            return false;
        }
        
        String password = new String(passwordField.getPassword());
        if (password.length() < 6) {
            MessageDialog.showErrorDialog(mainPanel, "Validation Error", "Password must be at least 6 characters!");
            passwordField.requestFocus();
            return false;
        }
        
        if (!password.equals(new String(confirmField.getPassword()))) {
            MessageDialog.showErrorDialog(mainPanel, "Validation Error", "Passwords do not match!");
            passwordField.requestFocus();
            return false;
        }
        
        if (fullNameField.getText().trim().isEmpty()) {
            MessageDialog.showErrorDialog(mainPanel, "Validation Error", "Full name is required!");
            fullNameField.requestFocus();
            return false;
        }
        
        if (emailField.getText().trim().isEmpty()) {
            MessageDialog.showErrorDialog(mainPanel, "Validation Error", "Email is required!");
            emailField.requestFocus();
            return false;
        }
        
        // Simple email validation
        String email = emailField.getText().trim();
        if (!email.contains("@") || !email.contains(".")) {
            MessageDialog.showErrorDialog(mainPanel, "Validation Error", "Please enter a valid email address!");
            emailField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void editUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            MessageDialog.showWarningDialog(mainPanel, "No Selection", "Please select a user to edit.");
            return;
        }
        
        final int userId = (int) userTable.getValueAt(selectedRow, 0);
        final User user = userDAO.getUserById(userId);
        
        if (user != null) {
            // Create edit dialog
            Frame parentFrame = null;
            try {
                parentFrame = (Frame) SwingUtilities.getWindowAncestor(mainPanel);
            } catch (Exception e) {
                // Handle exception if needed
            }
            
            final JDialog dialog = new JDialog(parentFrame, "Edit User", true);
            dialog.setSize(400, 350);
            dialog.setLocationRelativeTo(mainPanel);
            
            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(5, 5, 5, 5);
            
            // Full Name
            gbc.gridx = 0; gbc.gridy = 0;
            panel.add(new JLabel("Full Name:"), gbc);
            gbc.gridx = 1;
            final JTextField fullNameField = new JTextField(user.getFullName(), 20);
            panel.add(fullNameField, gbc);
            
            // Email
            gbc.gridx = 0; gbc.gridy = 1;
            panel.add(new JLabel("Email:"), gbc);
            gbc.gridx = 1;
            final JTextField emailField = new JTextField(user.getEmail(), 20);
            panel.add(emailField, gbc);
            
            // Role
            gbc.gridx = 0; gbc.gridy = 2;
            panel.add(new JLabel("Role:"), gbc);
            gbc.gridx = 1;
            final JComboBox<String> roleCombo = new JComboBox<>(new String[]{"Admin", "Operator", "Viewer"});
            roleCombo.setSelectedItem(user.getRole());
            panel.add(roleCombo, gbc);
            
            // Buttons
            gbc.gridx = 0; gbc.gridy = 3;
            gbc.gridwidth = 2;
            gbc.fill = GridBagConstraints.NONE;
            gbc.anchor = GridBagConstraints.CENTER;
            
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            CustomButton saveButton = CustomButton.createSuccessButton("Save");
            CustomButton cancelButton = CustomButton.createDangerButton("Cancel");
            
            saveButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    // Validate inputs
                    if (fullNameField.getText().trim().isEmpty()) {
                        MessageDialog.showErrorDialog(dialog, "Error", "Full name is required!");
                        return;
                    }
                    
                    if (emailField.getText().trim().isEmpty()) {
                        MessageDialog.showErrorDialog(dialog, "Error", "Email is required!");
                        return;
                    }
                    
                    // Update user
                    user.setFullName(fullNameField.getText().trim());
                    user.setEmail(emailField.getText().trim());
                    user.setRole((String) roleCombo.getSelectedItem());
                    
                    if (userDAO.updateUser(user)) {
                        MessageDialog.showSuccessDialog(dialog, "Success", "User updated successfully!");
                        dialog.dispose();
                        refreshUsers();
                    } else {
                        MessageDialog.showErrorDialog(dialog, "Error", "Failed to update user!");
                    }
                }
            });
            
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
    }
    
    private void deleteUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            MessageDialog.showWarningDialog(mainPanel, "No Selection", "Please select a user to delete.");
            return;
        }
        
        final int userId = (int) userTable.getValueAt(selectedRow, 0);
        final String username = (String) userTable.getValueAt(selectedRow, 1);
        
        int confirm = MessageDialog.showConfirmDialog(mainPanel, 
            "Confirm Delete", 
            "Are you sure you want to delete user: " + username + "?\n" +
            "This action cannot be undone.");
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (userDAO.deleteUser(userId)) {
                MessageDialog.showSuccessDialog(mainPanel, "Success", "User deleted successfully!");
                refreshUsers();
            } else {
                MessageDialog.showErrorDialog(mainPanel, "Error", "Failed to delete user!");
            }
        }
    }
    
    private void resetPassword() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            MessageDialog.showWarningDialog(mainPanel, "No Selection", "Please select a user to reset password.");
            return;
        }
        
        final int userId = (int) userTable.getValueAt(selectedRow, 0);
        final String username = (String) userTable.getValueAt(selectedRow, 1);
        
        // Show password dialog
        Frame parentFrame = null;
        try {
            parentFrame = (Frame) SwingUtilities.getWindowAncestor(mainPanel);
        } catch (Exception e) {
            // Handle exception if needed
        }
        
        final JDialog dialog = new JDialog(parentFrame, "Reset Password", true);
        dialog.setSize(300, 200);
        dialog.setLocationRelativeTo(mainPanel);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel messageLabel = new JLabel("Set new password for: " + username);
        panel.add(messageLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(new JLabel("New Password:"), gbc);
        
        gbc.gridx = 1;
        final JPasswordField passwordField = new JPasswordField(15);
        panel.add(passwordField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Confirm Password:"), gbc);
        
        gbc.gridx = 1;
        final JPasswordField confirmField = new JPasswordField(15);
        panel.add(confirmField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        CustomButton okButton = CustomButton.createSuccessButton("OK");
        CustomButton cancelButton = CustomButton.createDangerButton("Cancel");
        
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String password = new String(passwordField.getPassword());
                String confirm = new String(confirmField.getPassword());
                
                if (password.isEmpty()) {
                    MessageDialog.showErrorDialog(dialog, "Error", "Password cannot be empty!");
                    return;
                }
                
                if (password.length() < 6) {
                    MessageDialog.showErrorDialog(dialog, "Error", "Password must be at least 6 characters!");
                    return;
                }
                
                if (!password.equals(confirm)) {
                    MessageDialog.showErrorDialog(dialog, "Error", "Passwords do not match!");
                    return;
                }
                
                String hashedPassword = PasswordHasher.hashPassword(password);
                if (userDAO.changePassword(userId, hashedPassword)) {
                    MessageDialog.showSuccessDialog(dialog, "Success", "Password reset successfully!");
                    dialog.dispose();
                } else {
                    MessageDialog.showErrorDialog(dialog, "Error", "Failed to reset password!");
                }
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void refreshUsers() {
        loadUsers();
    }
}