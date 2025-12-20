package com.securitysystem.ui.frames;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.TitledBorder;

import com.securitysystem.dao.CameraDAO;
import com.securitysystem.models.Camera;  // ADD THIS IMPORT
import com.securitysystem.ui.components.CustomPanel;
import com.securitysystem.utils.AppColors;

public class CameraPanel extends JPanel {
    private CameraDAO cameraDAO;
    private JPanel camerasGridPanel;
    private JLabel statusLabel;
    
    public CameraPanel() {
        this.cameraDAO = new CameraDAO();
        initUI();
        loadCameras();
    }
    
    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(AppColors.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Create header panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // Create cameras grid
        camerasGridPanel = new JPanel(new GridLayout(0, 3, 10, 10));
        camerasGridPanel.setBackground(AppColors.BACKGROUND);
        camerasGridPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JScrollPane scrollPane = new JScrollPane(camerasGridPanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(AppColors.BORDER_LIGHT),
            "Camera Live Feed",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14),
            AppColors.PRIMARY
        ));
        
        add(scrollPane, BorderLayout.CENTER);
        
        // Create status panel
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setBackground(Color.WHITE);
        statusPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        statusLabel = new JLabel("Loading cameras...");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(AppColors.TEXT_SECONDARY);
        
        statusPanel.add(statusLabel);
        add(statusPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(AppColors.BACKGROUND);
        
        // Title
        JLabel titleLabel = new JLabel("Camera Monitoring Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(AppColors.PRIMARY);
        
        // Control buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(AppColors.BACKGROUND);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshCameras();
            }
        });
        
        JButton addButton = new JButton("Add Camera");
        addButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        addButton.setBackground(AppColors.SUCCESS);
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addCamera();
            }
        });
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(addButton);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(buttonPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    public void refreshCameras() {
        statusLabel.setText("Refreshing...");
        loadCameras();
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
                    updateCameraGrid(cameras);
                } catch (Exception e) {
                    statusLabel.setText("Error loading cameras: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }
    
    private void updateCameraGrid(List<Camera> cameras) {
        camerasGridPanel.removeAll();
        
        if (cameras.isEmpty()) {
            JLabel noCamerasLabel = new JLabel("No cameras found. Add your first camera!");
            noCamerasLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            noCamerasLabel.setHorizontalAlignment(SwingConstants.CENTER);
            noCamerasLabel.setForeground(AppColors.TEXT_SECONDARY);
            camerasGridPanel.add(noCamerasLabel);
        } else {
            for (final Camera camera : cameras) {
                JPanel cameraCard = createCameraCard(camera);
                camerasGridPanel.add(cameraCard);
            }
        }
        
        updateStatusLabel(cameras);
        camerasGridPanel.revalidate();
        camerasGridPanel.repaint();
    }
    
    private JPanel createCameraCard(final Camera camera) {
        final CustomPanel card = CustomPanel.createCardPanel();
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Camera header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        // Status indicator
        JLabel statusIndicator = new JLabel("●");
        statusIndicator.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        Color statusColor = Color.GRAY;
        if ("Active".equalsIgnoreCase(camera.getStatus())) {
            statusColor = AppColors.SUCCESS;
        } else if ("Inactive".equalsIgnoreCase(camera.getStatus())) {
            statusColor = AppColors.WARNING;
        } else if ("Maintenance".equalsIgnoreCase(camera.getStatus())) {
            statusColor = AppColors.DANGER;
        }
        statusIndicator.setForeground(statusColor);
        
        // Camera name
        JLabel nameLabel = new JLabel(camera.getCameraName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(AppColors.PRIMARY);
        
        headerPanel.add(statusIndicator, BorderLayout.WEST);
        headerPanel.add(nameLabel, BorderLayout.CENTER);
        
        // Camera details
        JPanel detailsPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        detailsPanel.setOpaque(false);
        
        JLabel locationLabel = new JLabel("📍 " + camera.getLocation());
        locationLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JLabel statusTextLabel = new JLabel("Status: " + camera.getStatus());
        statusTextLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        statusTextLabel.setForeground(statusColor);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String installedDate = camera.getCreatedAt() != null ? 
            "Installed: " + sdf.format(camera.getCreatedAt()) : "Date unknown";
        JLabel dateLabel = new JLabel(installedDate);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        dateLabel.setForeground(AppColors.TEXT_SECONDARY);
        
        detailsPanel.add(locationLabel);
        detailsPanel.add(statusTextLabel);
        detailsPanel.add(dateLabel);
        
        // Preview image (placeholder)
        JPanel previewPanel = new JPanel();
        previewPanel.setBackground(new Color(240, 240, 240));
        previewPanel.setPreferredSize(new Dimension(180, 120));
        previewPanel.setBorder(BorderFactory.createLineBorder(AppColors.BORDER_LIGHT));
        
        // Add camera ID text
        JLabel previewLabel = new JLabel("CAM " + camera.getCameraId(), SwingConstants.CENTER);
        previewLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        previewLabel.setForeground(new Color(150, 150, 150));
        previewPanel.add(previewLabel);
        
        // Action buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        buttonPanel.setOpaque(false);
        
        JButton viewButton = new JButton("View");
        viewButton.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        viewButton.setPreferredSize(new Dimension(60, 25));
        
        viewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                viewCameraDetails(camera);
            }
        });
        
        JButton controlButton = new JButton("Control");
        controlButton.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        controlButton.setPreferredSize(new Dimension(70, 25));
        
        controlButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                controlCamera(camera);
            }
        });
        
        buttonPanel.add(viewButton);
        buttonPanel.add(controlButton);
        
        // Add all components to card
        card.add(headerPanel, BorderLayout.NORTH);
        card.add(previewPanel, BorderLayout.CENTER);
        card.add(detailsPanel, BorderLayout.SOUTH);
        card.add(buttonPanel, BorderLayout.EAST);
        
        // Add click handler
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                viewCameraDetails(camera);
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppColors.PRIMARY_LIGHT, 2),
                    BorderFactory.createEmptyBorder(13, 13, 13, 13)
                ));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppColors.BORDER_LIGHT),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
            }
        });
        
        return card;
    }
    
    private void updateStatusLabel(List<Camera> cameras) {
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
        
        statusLabel.setText(String.format(
            "Total: %d | Active: %d | Inactive: %d | Maintenance: %d",
            total, active, inactive, maintenance
        ));
    }
    
    private void addCamera() {
        final JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            "Add New Camera", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Camera Name
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Camera Name:"), gbc);
        gbc.gridx = 1;
        final JTextField nameField = new JTextField(20);
        panel.add(nameField, gbc);
        
        // Location
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Location:"), gbc);
        gbc.gridx = 1;
        final JTextField locationField = new JTextField(20);
        panel.add(locationField, gbc);
        
        // Status
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        final JComboBox statusCombo = new JComboBox(
            new String[]{"Active", "Inactive", "Maintenance"}
        );
        panel.add(statusCombo, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton saveButton = new JButton("Save");
        saveButton.setBackground(AppColors.SUCCESS);
        saveButton.setForeground(Color.WHITE);
        
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = nameField.getText().trim();
                String location = locationField.getText().trim();
                String status = (String) statusCombo.getSelectedItem();
                
                if (name.isEmpty() || location.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (cameraDAO.addCamera(name, location, status)) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Camera added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshCameras();
                } else {
                    JOptionPane.showMessageDialog(dialog, 
                        "Failed to add camera", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBackground(AppColors.DANGER);
        cancelButton.setForeground(Color.WHITE);
        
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
    
    private void viewCameraDetails(Camera camera) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            "Camera Details: " + camera.getCameraName(), true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel(camera.getCameraName());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(AppColors.PRIMARY);
        
        JLabel statusLabel = new JLabel("Status: " + camera.getStatus());
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        Color statusColor = Color.GRAY;
        if ("Active".equalsIgnoreCase(camera.getStatus())) {
            statusColor = AppColors.SUCCESS;
        } else if ("Inactive".equalsIgnoreCase(camera.getStatus())) {
            statusColor = AppColors.WARNING;
        } else if ("Maintenance".equalsIgnoreCase(camera.getStatus())) {
            statusColor = AppColors.DANGER;
        }
        statusLabel.setForeground(statusColor);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(statusLabel, BorderLayout.EAST);
        
        // Details
        JPanel detailsPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        detailsPanel.add(createDetailRow("Camera ID:", String.valueOf(camera.getCameraId())));
        detailsPanel.add(createDetailRow("Location:", camera.getLocation()));
        detailsPanel.add(createDetailRow("Status:", camera.getStatus()));
        
        if (camera.getCreatedAt() != null) {
            detailsPanel.add(createDetailRow("Installed:", sdf.format(camera.getCreatedAt())));
        }
        
        // Preview panel
        JPanel previewPanel = new JPanel(new BorderLayout());
        previewPanel.setBorder(BorderFactory.createTitledBorder("Live Preview"));
        previewPanel.setPreferredSize(new Dimension(450, 200));
        
        JLabel previewLabel = new JLabel("Camera Feed - " + camera.getCameraName(), SwingConstants.CENTER);
        previewLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        previewLabel.setForeground(new Color(100, 100, 100));
        
        previewPanel.setBackground(new Color(240, 240, 240));
        previewPanel.add(previewLabel, BorderLayout.CENTER);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(detailsPanel, BorderLayout.CENTER);
        panel.add(previewPanel, BorderLayout.SOUTH);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private JPanel createDetailRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        
        JLabel labelLabel = new JLabel(label);
        labelLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        row.add(labelLabel, BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);
        
        return row;
    }
    
    private void controlCamera(Camera camera) {
        String[] options = {"Activate", "Deactivate", "Maintenance Mode", "Restart", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this,
            "Control Camera: " + camera.getCameraName(),
            "Camera Control",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[4]);
        
        if (choice >= 0 && choice < 4) {
            String newStatus = camera.getStatus();
            
            switch (choice) {
                case 0: newStatus = "Active"; break;
                case 1: newStatus = "Inactive"; break;
                case 2: newStatus = "Maintenance"; break;
                case 3: 
                    // Simulate restart
                    JOptionPane.showMessageDialog(this,
                        "Camera " + camera.getCameraName() + " is restarting...",
                        "Restarting",
                        JOptionPane.INFORMATION_MESSAGE);
                    break;
            }
            
            if (choice != 3) { // If not restart
                if (cameraDAO.updateCameraStatus(camera.getCameraId(), newStatus)) {
                    JOptionPane.showMessageDialog(this,
                        "Camera status updated to: " + newStatus,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    refreshCameras();
                }
            }
        }
    }
    
    // Get panel for embedding
    public JPanel getPanel() {
        return this;
    }
}