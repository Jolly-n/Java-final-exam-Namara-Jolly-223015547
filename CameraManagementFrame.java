package com.securitysystem.ui.frames;

import com.securitysystem.dao.CameraDAO;
import com.securitysystem.models.Camera;
import com.securitysystem.models.User;
import com.securitysystem.ui.components.CustomButton;
import com.securitysystem.utils.AppColors;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class CameraManagementFrame {
    private JPanel mainPanel;
    private JTable cameraTable;
    private DefaultTableModel tableModel;
    private CameraDAO cameraDAO;
    private User currentUser;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    public CameraManagementFrame(User user) {
        this.currentUser = user;
        this.cameraDAO = new CameraDAO();
        initUI();
        loadCameras();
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
        
        // Create camera table
        createCameraTable();
        
        // Create status panel
        JPanel statusPanel = createStatusPanel();
        mainPanel.add(statusPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setBackground(AppColors.BACKGROUND);
        
        // Add Camera Button
        CustomButton addButton = new CustomButton("Add Camera");
        addButton.setBackground(AppColors.SUCCESS);
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addCamera();
            }
        });
        toolbar.add(addButton);
        
        // Edit Button
        CustomButton editButton = new CustomButton("Edit");
        editButton.setBackground(AppColors.PRIMARY);
        editButton.setForeground(Color.WHITE);
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editCamera();
            }
        });
        toolbar.add(editButton);
        
        // Delete Button
        CustomButton deleteButton = new CustomButton("Delete");
        deleteButton.setBackground(AppColors.DANGER);
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteCamera();
            }
        });
        toolbar.add(deleteButton);
        
        // Refresh Button
        CustomButton refreshButton = new CustomButton("Refresh");
        refreshButton.setBackground(AppColors.INFO);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshCameras();
            }
        });
        toolbar.add(refreshButton);
        
        // Filter buttons for status
        toolbar.add(new JSeparator(SwingConstants.VERTICAL));
        
        CustomButton activeButton = new CustomButton("Active");
        activeButton.setBackground(AppColors.SUCCESS);
        activeButton.setForeground(Color.WHITE);
        activeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                filterByStatus("Active");
            }
        });
        toolbar.add(activeButton);
        
        CustomButton inactiveButton = new CustomButton("Inactive");
        inactiveButton.setBackground(AppColors.WARNING);
        inactiveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                filterByStatus("Inactive");
            }
        });
        toolbar.add(inactiveButton);
        
        CustomButton maintenanceButton = new CustomButton("Maintenance");
        maintenanceButton.setBackground(AppColors.DANGER);
        maintenanceButton.setForeground(Color.WHITE);
        maintenanceButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                filterByStatus("Maintenance");
            }
        });
        toolbar.add(maintenanceButton);
        
        CustomButton allButton = new CustomButton("All");
        allButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadCameras();
            }
        });
        toolbar.add(allButton);
        
        return toolbar;
    }
    
    private void createCameraTable() {
        String[] columns = {"Camera ID", "Camera Name", "Location", "Status", "Created At"};
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                return String.class;
            }
        };
        
        cameraTable = new JTable(tableModel);
        
        // Apply styling
        cameraTable.setRowHeight(30);
        cameraTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cameraTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        cameraTable.getTableHeader().setBackground(AppColors.PRIMARY);
        cameraTable.getTableHeader().setForeground(Color.WHITE);
        cameraTable.setSelectionBackground(AppColors.HIGHLIGHT);
        cameraTable.setSelectionForeground(Color.WHITE);
        
        // Set column widths
        TableColumn column;
        
        column = cameraTable.getColumnModel().getColumn(0);
        column.setPreferredWidth(80);
        
        column = cameraTable.getColumnModel().getColumn(1);
        column.setPreferredWidth(200);
        
        column = cameraTable.getColumnModel().getColumn(2);
        column.setPreferredWidth(200);
        
        column = cameraTable.getColumnModel().getColumn(3);
        column.setPreferredWidth(100);
        
        column = cameraTable.getColumnModel().getColumn(4);
        column.setPreferredWidth(150);
        
        // Custom renderer for status column
        cameraTable.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    String status = value.toString();
                    Color statusColor = Color.GRAY;
                    
                    if ("Active".equalsIgnoreCase(status)) {
                        statusColor = AppColors.SUCCESS;
                        c.setForeground(Color.WHITE);
                    } else if ("Inactive".equalsIgnoreCase(status)) {
                        statusColor = AppColors.WARNING;
                        c.setForeground(Color.BLACK);
                    } else if ("Maintenance".equalsIgnoreCase(status)) {
                        statusColor = AppColors.DANGER;
                        c.setForeground(Color.WHITE);
                    }
                    
                    if (isSelected) {
                        c.setBackground(statusColor.darker());
                    } else {
                        c.setBackground(statusColor);
                    }
                    
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                    c.setFont(new Font("Segoe UI", Font.BOLD, 11));
                }
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(cameraTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(AppColors.BORDER_LIGHT),
            "Camera Management",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14),
            AppColors.PRIMARY
        ));
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setBackground(Color.WHITE);
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel statusLabel = new JLabel("Total Cameras: 0 | Active: 0 | Inactive: 0 | Maintenance: 0");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(AppColors.TEXT_SECONDARY);
        
        statusPanel.add(statusLabel);
        
        return statusPanel;
    }
    
    private void loadCameras() {
        SwingWorker<List<Camera>, Void> worker = new SwingWorker<List<Camera>, Void>() {
            @Override
            protected List<Camera> doInBackground() throws Exception {
                return cameraDAO.getAllCameras();
            }
            
            @Override
            protected void done() {
                try {
                    List<Camera> cameras = get();
                    updateCameraTable(cameras);
                    updateStatusPanel(cameras);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(mainPanel, 
                        "Failed to load cameras: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private void updateCameraTable(List<Camera> cameras) {
        tableModel.setRowCount(0);
        
        for (Camera camera : cameras) {
            Object[] row = {
                camera.getCameraId(),
                camera.getCameraName(),
                camera.getLocation(),
                camera.getStatus(),
                formatDate(camera.getCreatedAt())
            };
            tableModel.addRow(row);
        }
    }
    
    private String formatDate(Date date) {
        if (date == null) return "N/A";
        return dateFormat.format(date);
    }
    
    private void updateStatusPanel(List<Camera> cameras) {
        int total = cameras.size();
        int active = 0;
        int inactive = 0;
        int maintenance = 0;
        
        for (Camera camera : cameras) {
            String status = camera.getStatus();
            if (status != null) {
                if ("Active".equalsIgnoreCase(status)) {
                    active++;
                } else if ("Inactive".equalsIgnoreCase(status)) {
                    inactive++;
                } else if ("Maintenance".equalsIgnoreCase(status)) {
                    maintenance++;
                }
            }
        }
        
        // Find status label in status panel
        JPanel statusPanel = (JPanel) mainPanel.getComponent(2);
        for (Component comp : statusPanel.getComponents()) {
            if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                label.setText(String.format(
                    "Total Cameras: %d | Active: %d | Inactive: %d | Maintenance: %d",
                    total, active, inactive, maintenance
                ));
                break;
            }
        }
    }
    
    private void addCamera() {
        // Get parent frame
        Window window = SwingUtilities.getWindowAncestor(mainPanel);
        if (!(window instanceof Frame)) {
            return;
        }
        
        final Frame parentFrame = (Frame) window;
        
        // Create dialog for adding camera
        final JDialog dialog = new JDialog(parentFrame, "Add New Camera", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(mainPanel);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Camera Name
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Camera Name*:"), gbc);
        gbc.gridx = 1;
        final JTextField nameField = new JTextField(20);
        panel.add(nameField, gbc);
        
        // Location
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Location*:"), gbc);
        gbc.gridx = 1;
        final JTextField locationField = new JTextField(20);
        panel.add(locationField, gbc);
        
        // Status
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Status*:"), gbc);
        gbc.gridx = 1;
        final JComboBox<String> statusCombo = new JComboBox<String>(new String[]{"Active", "Inactive", "Maintenance"});
        panel.add(statusCombo, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton saveButton = new JButton("Save");
        saveButton.setBackground(AppColors.SUCCESS);
        saveButton.setForeground(Color.WHITE);
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBackground(AppColors.DANGER);
        cancelButton.setForeground(Color.WHITE);
        
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Validate and save camera
                if (validateCameraInput(nameField, locationField)) {
                    String cameraName = nameField.getText().trim();
                    String location = locationField.getText().trim();
                    String status = (String) statusCombo.getSelectedItem();
                    
                    boolean success = cameraDAO.addCamera(cameraName, location, status);
                    
                    if (success) {
                        JOptionPane.showMessageDialog(dialog, 
                            "Camera added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        refreshCameras();
                    } else {
                        JOptionPane.showMessageDialog(dialog, 
                            "Failed to add camera!", "Error", JOptionPane.ERROR_MESSAGE);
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
    
    private boolean validateCameraInput(JTextField nameField, JTextField locationField) {
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(mainPanel, 
                "Camera name is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            nameField.requestFocus();
            return false;
        }
        
        if (locationField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(mainPanel, 
                "Location is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            locationField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void editCamera() {
        int selectedRow = cameraTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainPanel, 
                "Please select a camera to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        final int cameraId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String cameraName = (String) tableModel.getValueAt(selectedRow, 1);
        
        // Get camera from database
        final Camera camera = cameraDAO.getCameraById(cameraId);
        
        if (camera != null) {
            // Get parent frame
            Window window = SwingUtilities.getWindowAncestor(mainPanel);
            if (!(window instanceof Frame)) {
                return;
            }
            
            final Frame parentFrame = (Frame) window;
            
            // Create edit dialog
            final JDialog dialog = new JDialog(parentFrame, "Edit Camera: " + cameraName, true);
            dialog.setSize(400, 350);
            dialog.setLocationRelativeTo(mainPanel);
            
            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(5, 5, 5, 5);
            
            // Camera Name
            gbc.gridx = 0; gbc.gridy = 0;
            panel.add(new JLabel("Camera Name*:"), gbc);
            gbc.gridx = 1;
            final JTextField nameField = new JTextField(camera.getCameraName(), 20);
            panel.add(nameField, gbc);
            
            // Location
            gbc.gridx = 0; gbc.gridy = 1;
            panel.add(new JLabel("Location*:"), gbc);
            gbc.gridx = 1;
            final JTextField locationField = new JTextField(camera.getLocation(), 20);
            panel.add(locationField, gbc);
            
            // Status
            gbc.gridx = 0; gbc.gridy = 2;
            panel.add(new JLabel("Status*:"), gbc);
            gbc.gridx = 1;
            final JComboBox<String> statusCombo = new JComboBox<String>(new String[]{"Active", "Inactive", "Maintenance"});
            statusCombo.setSelectedItem(camera.getStatus());
            panel.add(statusCombo, gbc);
            
            // Buttons
            gbc.gridx = 0; gbc.gridy = 3;
            gbc.gridwidth = 2;
            gbc.fill = GridBagConstraints.NONE;
            gbc.anchor = GridBagConstraints.CENTER;
            
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            JButton saveButton = new JButton("Save Changes");
            saveButton.setBackground(AppColors.SUCCESS);
            saveButton.setForeground(Color.WHITE);
            
            JButton cancelButton = new JButton("Cancel");
            cancelButton.setBackground(AppColors.DANGER);
            cancelButton.setForeground(Color.WHITE);
            
            saveButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (validateCameraInput(nameField, locationField)) {
                        String cameraName = nameField.getText().trim();
                        String location = locationField.getText().trim();
                        String status = (String) statusCombo.getSelectedItem();
                        
                        // Note: You need to add updateCamera method to CameraDAO
                        // For now, using updateCameraStatus
                        boolean success = cameraDAO.updateCameraStatus(cameraId, status);
                        
                        if (success) {
                            JOptionPane.showMessageDialog(dialog, 
                                "Camera updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                            dialog.dispose();
                            refreshCameras();
                        } else {
                            JOptionPane.showMessageDialog(dialog, 
                                "Failed to update camera!", "Error", JOptionPane.ERROR_MESSAGE);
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
    }
    
    private void deleteCamera() {
        int selectedRow = cameraTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainPanel, 
                "Please select a camera to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        final int cameraId = (Integer) tableModel.getValueAt(selectedRow, 0);
        final String cameraName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(mainPanel, 
            "Are you sure you want to delete camera: " + cameraName + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (cameraDAO.deleteCamera(cameraId)) {
                JOptionPane.showMessageDialog(mainPanel, 
                    "Camera deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshCameras();
            } else {
                JOptionPane.showMessageDialog(mainPanel, 
                    "Failed to delete camera!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void refreshCameras() {
        loadCameras();
    }
    
    private void filterByStatus(final String status) {
        SwingWorker<List<Camera>, Void> worker = new SwingWorker<List<Camera>, Void>() {
            @Override
            protected List<Camera> doInBackground() throws Exception {
                return cameraDAO.getCamerasByStatus(status);
            }
            
            @Override
            protected void done() {
                try {
                    List<Camera> cameras = get();
                    updateCameraTable(cameras);
                    
                    // Update status panel with filtered results
                    int total = cameras.size();
                    
                    // Find status label
                    JPanel statusPanel = (JPanel) mainPanel.getComponent(2);
                    for (Component comp : statusPanel.getComponents()) {
                        if (comp instanceof JLabel) {
                            JLabel label = (JLabel) comp;
                            label.setText(String.format(
                                "Filtered: %s cameras (%d total)", status, total
                            ));
                            break;
                        }
                    }
                    
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(mainPanel, 
                        "Failed to filter cameras: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}