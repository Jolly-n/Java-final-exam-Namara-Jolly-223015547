package com.securitysystem.ui.components;

import com.securitysystem.utils.AppColors;
import javax.swing.*;
import java.awt.*;

public class LoadingPanel extends JPanel {
    private JLabel loadingLabel;
    private JProgressBar progressBar;
    private boolean indeterminate;
    private String message;
    
    public LoadingPanel() {
        this("Loading...", true);
    }
    
    public LoadingPanel(String message, boolean indeterminate) {
        this.message = message;
        this.indeterminate = indeterminate;
        initPanel();
    }
    
    private void initPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(255, 255, 255, 200)); // Semi-transparent white
        
        // Center panel for loading content
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 20, 5, 20);
        
        // Loading label
        loadingLabel = new JLabel(message, SwingConstants.CENTER);
        loadingLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loadingLabel.setForeground(AppColors.PRIMARY);
        gbc.gridy = 0;
        centerPanel.add(loadingLabel, gbc);
        
        // Progress bar
        progressBar = new JProgressBar();
        progressBar.setIndeterminate(indeterminate);
        progressBar.setPreferredSize(new Dimension(200, 20));
        progressBar.setStringPainted(!indeterminate);
        progressBar.setForeground(AppColors.PRIMARY);
        gbc.gridy = 1;
        centerPanel.add(progressBar, gbc);
        
        add(centerPanel, BorderLayout.CENTER);
        
        // Set size
        setPreferredSize(new Dimension(300, 100));
    }
    
    public void setMessage(String message) {
        this.message = message;
        loadingLabel.setText(message);
    }
    
    public void setProgress(int value) {
        if (!indeterminate) {
            progressBar.setIndeterminate(false);
            progressBar.setValue(value);
            progressBar.setString(value + "%");
        }
    }
    
    public void setIndeterminate(boolean indeterminate) {
        this.indeterminate = indeterminate;
        progressBar.setIndeterminate(indeterminate);
        progressBar.setStringPainted(!indeterminate);
    }
    
    public void start() {
        setVisible(true);
        progressBar.setIndeterminate(true);
    }
    
    public void stop() {
        setVisible(false);
    }
    
    // Show loading overlay on a component
    public static void showLoadingOverlay(JComponent parent, String message) {
        LoadingPanel loadingPanel = new LoadingPanel(message, true);
        loadingPanel.setBounds(0, 0, parent.getWidth(), parent.getHeight());
        parent.add(loadingPanel);
        parent.revalidate();
        parent.repaint();
    }
    
    public static void hideLoadingOverlay(JComponent parent) {
        for (Component comp : parent.getComponents()) {
            if (comp instanceof LoadingPanel) {
                parent.remove(comp);
                parent.revalidate();
                parent.repaint();
                break;
            }
        }
    }
}