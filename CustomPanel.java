package com.securitysystem.ui.components;

import com.securitysystem.utils.AppColors;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class CustomPanel extends JPanel {
    private int borderRadius = 10;
    private boolean isRounded = false;
    private Color borderColor = AppColors.BORDER_LIGHT;
    private int borderThickness = 1;
    private boolean shadowEnabled = false;
    private GradientPaint gradientPaint = null;
    
    public CustomPanel() {
        super();
        initPanel();
    }
    
    public CustomPanel(LayoutManager layout) {
        super(layout);
        initPanel();
    }
    
    public CustomPanel(boolean isDoubleBuffered) {
        super(isDoubleBuffered);
        initPanel();
    }
    
    public CustomPanel(LayoutManager layout, boolean isDoubleBuffered) {
        super(layout, isDoubleBuffered);
        initPanel();
    }
    
    private void initPanel() {
        setBackground(Color.WHITE);
        setOpaque(false);
        setBorder(new EmptyBorder(10, 10, 10, 10));
    }
    
    // Set rounded corners
    public void setRounded(boolean rounded) {
        this.isRounded = rounded;
        repaint();
    }
    
    public void setBorderRadius(int radius) {
        this.borderRadius = radius;
        repaint();
    }
    
    public void setBorderColor(Color color) {
        this.borderColor = color;
        repaint();
    }
    
    public void setBorderThickness(int thickness) {
        this.borderThickness = thickness;
        repaint();
    }
    
    public void setShadowEnabled(boolean enabled) {
        this.shadowEnabled = enabled;
        repaint();
    }
    
    public void setGradient(Color startColor, Color endColor) {
        this.gradientPaint = new GradientPaint(0, 0, startColor, getWidth(), getHeight(), endColor);
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw shadow if enabled
        if (shadowEnabled) {
            g2.setColor(new Color(0, 0, 0, 30));
            g2.fillRoundRect(
                3, 3, 
                getWidth() - 6, getHeight() - 6, 
                borderRadius, borderRadius
            );
        }
        
        // Create shape for panel
        Shape shape;
        if (isRounded) {
            shape = new RoundRectangle2D.Float(
                borderThickness, borderThickness,
                getWidth() - borderThickness * 2, getHeight() - borderThickness * 2,
                borderRadius, borderRadius
            );
        } else {
            shape = new Rectangle(
                borderThickness, borderThickness,
                getWidth() - borderThickness * 2, getHeight() - borderThickness * 2
            );
        }
        
        // Set background or gradient
        if (gradientPaint != null) {
            g2.setPaint(gradientPaint);
        } else {
            g2.setColor(getBackground());
        }
        
        g2.fill(shape);
        
        // Draw border
        if (borderThickness > 0) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(borderThickness));
            g2.draw(shape);
        }
        
        g2.dispose();
        
        super.paintComponent(g);
    }
    
    @Override
    public void setBorder(Border border) {
        if (border instanceof LineBorder) {
            LineBorder lb = (LineBorder) border;
            setBorderColor(lb.getLineColor());
            setBorderThickness(lb.getThickness());
        } else {
            // Wrap the existing border with our custom painting
            super.setBorder(new CompoundBorder(
                new CustomBorder(),
                border
            ));
        }
    }
    
    // Custom border class for rounded borders
    private class CustomBorder implements Border {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (isRounded) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(borderThickness));
                g2.drawRoundRect(
                    x + borderThickness / 2, 
                    y + borderThickness / 2,
                    width - borderThickness, 
                    height - borderThickness,
                    borderRadius, borderRadius
                );
            }
            
            g2.dispose();
        }
        
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(borderThickness, borderThickness, borderThickness, borderThickness);
        }
        
        @Override
        public boolean isBorderOpaque() {
            return true;
        }
    }
    
    // Factory methods for different panel types
    public static CustomPanel createCardPanel() {
        CustomPanel panel = new CustomPanel();
        panel.setRounded(true);
        panel.setBorderRadius(15);
        panel.setBackground(Color.WHITE);
        panel.setBorderColor(AppColors.BORDER_LIGHT);
        panel.setShadowEnabled(true);
        return panel;
    }
    
    public static CustomPanel createPrimaryPanel() {
        CustomPanel panel = new CustomPanel();
        panel.setBackground(AppColors.PRIMARY);
        panel.setForeground(Color.WHITE);
        return panel;
    }
    
    public static CustomPanel createSecondaryPanel() {
        CustomPanel panel = new CustomPanel();
        panel.setBackground(AppColors.PRIMARY_LIGHT);
        panel.setForeground(Color.WHITE);
        return panel;
    }
    
    public static CustomPanel createSuccessPanel() {
        CustomPanel panel = new CustomPanel();
        panel.setBackground(AppColors.SUCCESS_LIGHT);
        panel.setBorderColor(AppColors.SUCCESS);
        panel.setBorderThickness(2);
        return panel;
    }
    
    public static CustomPanel createWarningPanel() {
        CustomPanel panel = new CustomPanel();
        panel.setBackground(AppColors.WARNING_LIGHT);
        panel.setBorderColor(AppColors.WARNING);
        panel.setBorderThickness(2);
        return panel;
    }
    
    public static CustomPanel createDangerPanel() {
        CustomPanel panel = new CustomPanel();
        panel.setBackground(AppColors.DANGER_LIGHT);
        panel.setBorderColor(AppColors.DANGER);
        panel.setBorderThickness(2);
        return panel;
    }


	public void add(JLabel statusLabel, GridBagConstraints gbc) {
		// TODO Auto-generated method stub
		
	}

	public void setLayout(GridBagLayout gridBagLayout) {
		// TODO Auto-generated method stub
		
	}
}