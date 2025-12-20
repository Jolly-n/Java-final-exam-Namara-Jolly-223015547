package com.securitysystem.ui.dialogs;

import com.securitysystem.ui.components.CustomButton;
import com.securitysystem.utils.AppColors;
import javax.swing.*;
import java.awt.*;

public class MessageDialog {
    public static void showInfoDialog(Component parent, String title, String message) {
        showDialog(parent, title, message, JOptionPane.INFORMATION_MESSAGE);
    }
    
    public static void showWarningDialog(Component parent, String title, String message) {
        showDialog(parent, title, message, JOptionPane.WARNING_MESSAGE);
    }
    
    public static void showErrorDialog(Component parent, String title, String message) {
        showDialog(parent, title, message, JOptionPane.ERROR_MESSAGE);
    }
    
    public static void showSuccessDialog(Component parent, String title, String message) {
        showDialog(parent, title, message, JOptionPane.PLAIN_MESSAGE, "SUCCESS");
    }
    
    public static int showConfirmDialog(Component parent, String title, String message) {
        return JOptionPane.showConfirmDialog(
            parent,
            createMessagePanel(message),
            title,
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
    }
    
    public static String showInputDialog(Component parent, String title, String message) {
        return JOptionPane.showInputDialog(parent, message, title, JOptionPane.QUESTION_MESSAGE);
    }
    
    private static void showDialog(Component parent, String title, String message, int messageType) {
        showDialog(parent, title, message, messageType, null);
    }
    
    private static void showDialog(Component parent, String title, String message, int messageType, String customType) {
        JOptionPane.showMessageDialog(
            parent,
            createMessagePanel(message, customType),
            title,
            messageType
        );
    }
    
    private static JPanel createMessagePanel(String message) {
        return createMessagePanel(message, null);
    }
    
    private static JPanel createMessagePanel(String message, String type) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Icon based on type
        JLabel iconLabel = new JLabel();
        if (type != null) {
            switch (type) {
                case "SUCCESS":
                    iconLabel.setText("✓");
                    iconLabel.setForeground(AppColors.SUCCESS);
                    break;
                default:
                    iconLabel.setText("ℹ");
                    iconLabel.setForeground(AppColors.INFO);
            }
        } else {
            iconLabel.setText("ℹ");
            iconLabel.setForeground(AppColors.INFO);
        }
        
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        
        // Message label
        JLabel messageLabel = new JLabel("<html><div style='width: 300px;'>" + message + "</div></html>");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        messageLabel.setForeground(AppColors.TEXT_PRIMARY);
        
        panel.add(iconLabel, BorderLayout.WEST);
        panel.add(messageLabel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // Custom dialog with buttons
    public static int showCustomConfirmDialog(Component parent, String title, String message, 
                                              String[] options, String defaultOption) {
        Object[] buttonLabels = new Object[options.length];
        for (int i = 0; i < options.length; i++) {
            CustomButton btn = new CustomButton(options[i]);
            if (options[i].equals(defaultOption)) {
                btn.setBackground(AppColors.PRIMARY);
            } else {
                btn.setBackground(AppColors.BACKGROUND);
                btn.setForeground(AppColors.TEXT_PRIMARY);
            }
            buttonLabels[i] = btn;
        }
        
        return JOptionPane.showOptionDialog(
            parent,
            createMessagePanel(message),
            title,
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.PLAIN_MESSAGE,
            null,
            buttonLabels,
            defaultOption
        );
    }
}