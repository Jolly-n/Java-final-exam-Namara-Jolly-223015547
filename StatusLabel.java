package com.securitysystem.ui.components;

import com.securitysystem.utils.AppColors;
import javax.swing.*;
import java.awt.*;

public class StatusLabel extends JLabel {
    private String status;
    private Color statusColor;
    
    public StatusLabel(String status) {
        super();
        this.status = status;
        this.statusColor = AppColors.getStatusColor(status);
        initLabel();
    }
    
    private void initLabel() {
        setText(status);
        setOpaque(true);
        setBackground(statusColor);
        setForeground(getContrastColor(statusColor));
        setFont(new Font("Segoe UI", Font.BOLD, 11));
        setHorizontalAlignment(SwingConstants.CENTER);
        setVerticalAlignment(SwingConstants.CENTER);
        setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        
        // Make it rounded
        setUI(new RoundedLabelUI());
    }
    
    public void setStatus(String status) {
        this.status = status;
        this.statusColor = AppColors.getStatusColor(status);
        setText(status);
        setBackground(statusColor);
        setForeground(getContrastColor(statusColor));
        repaint();
    }
    
    public String getStatus() {
        return status;
    }
    
    private Color getContrastColor(Color color) {
        // Calculate luminance
        double luminance = (0.299 * color.getRed() + 0.587 * color.getGreen() + 0.114 * color.getBlue()) / 255;
        return luminance > 0.5 ? Color.BLACK : Color.WHITE;
    }
    
    // Custom UI for rounded label
    private static class RoundedLabelUI extends javax.swing.plaf.basic.BasicLabelUI {
        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw rounded background
            g2.setColor(c.getBackground());
            g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 20, 20);
            
            // Draw text
            super.paint(g2, c);
            
            g2.dispose();
        }
        
        @Override
        protected void paintEnabledText(JLabel l, Graphics g, String s, int textX, int textY) {
            g.setColor(l.getForeground());
            super.paintEnabledText(l, g, s, textX, textY);
        }
    }
    
    // Factory methods for common status labels
    public static StatusLabel createActiveLabel() {
        return new StatusLabel("ACTIVE");
    }
    
    public static StatusLabel createInactiveLabel() {
        return new StatusLabel("INACTIVE");
    }
    
    public static StatusLabel createNewLabel() {
        return new StatusLabel("NEW");
    }
    
    public static StatusLabel createResolvedLabel() {
        return new StatusLabel("RESOLVED");
    }
    
    public static StatusLabel createCriticalLabel() {
        StatusLabel label = new StatusLabel("CRITICAL");
        label.setBackground(AppColors.DANGER);
        label.setForeground(Color.WHITE);
        return label;
    }
    
    public static StatusLabel createHighLabel() {
        StatusLabel label = new StatusLabel("HIGH");
        label.setBackground(AppColors.WARNING);
        label.setForeground(Color.WHITE);
        return label;
    }
    
    public static StatusLabel createMediumLabel() {
        StatusLabel label = new StatusLabel("MEDIUM");
        label.setBackground(AppColors.INFO);
        label.setForeground(Color.WHITE);
        return label;
    }
    
    public static StatusLabel createLowLabel() {
        StatusLabel label = new StatusLabel("LOW");
        label.setBackground(AppColors.SUCCESS);
        label.setForeground(Color.WHITE);
        return label;
    }
}