package com.securitysystem.ui.components;

import com.securitysystem.utils.AppColors;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class CustomButton extends JButton {
    private Color defaultBackground;
    private Color hoverBackground;
    private Color pressedBackground;
    private Color defaultForeground;
    private boolean isRounded;
    private int borderRadius;
    
    public CustomButton(String text) {
        super(text);
        initButton();
        setupDefaults();
    }
    
    public CustomButton(String text, Color bgColor, Color fgColor) {
        super(text);
        initButton();
        setBackground(bgColor);
        setForeground(fgColor);
        defaultBackground = bgColor;
        defaultForeground = fgColor;
        calculateHoverColors();
    }
    
    public CustomButton(String text, boolean rounded) {
        super(text);
        this.isRounded = rounded;
        this.borderRadius = rounded ? 25 : 0;
        initButton();
        setupDefaults();
    }
    
    private void initButton() {
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(true);
        setFont(new Font("Segoe UI", Font.BOLD, 14));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effects
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(hoverBackground);
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(defaultBackground);
                }
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(pressedBackground);
                }
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(hoverBackground);
                }
            }
        });
    }
    
    private void setupDefaults() {
        if (defaultBackground == null) {
            defaultBackground = AppColors.BTN_PRIMARY;
            defaultForeground = Color.WHITE;
            calculateHoverColors();
        }
        
        setBackground(defaultBackground);
        setForeground(defaultForeground);
        setBorder(new EmptyBorder(10, 20, 10, 20));
    }
    
    private void calculateHoverColors() {
        if (defaultBackground != null) {
            // Lighten color for hover
            float[] hsb = Color.RGBtoHSB(
                defaultBackground.getRed(),
                defaultBackground.getGreen(),
                defaultBackground.getBlue(),
                null
            );
            hoverBackground = Color.getHSBColor(
                hsb[0],
                Math.min(1.0f, hsb[1] * 0.8f),
                Math.min(1.0f, hsb[2] * 1.2f)
            );
            
            // Darken color for pressed
            pressedBackground = Color.getHSBColor(
                hsb[0],
                Math.min(1.0f, hsb[1] * 1.2f),
                Math.max(0.0f, hsb[2] * 0.8f)
            );
        }
    }
    
    @Override
    public void setBackground(Color bg) {
        super.setBackground(bg);
        if (defaultBackground == null) {
            defaultBackground = bg;
            calculateHoverColors();
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        if (isRounded) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Paint rounded background
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), borderRadius, borderRadius);
            
            // Paint text
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(getText());
            int textHeight = fm.getHeight();
            
            g2.setColor(getForeground());
            g2.drawString(
                getText(),
                (getWidth() - textWidth) / 2,
                (getHeight() + textHeight) / 2 - fm.getDescent()
            );
        } else {
            super.paintComponent(g);
        }
    }
    
    @Override
    protected void paintBorder(Graphics g) {
        if (isRounded) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(AppColors.BORDER_MEDIUM);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, borderRadius, borderRadius);
        } else {
            super.paintBorder(g);
        }
    }
    
    // Factory methods for different button types
    public static CustomButton createPrimaryButton(String text) {
        CustomButton btn = new CustomButton(text);
        btn.setBackground(AppColors.BTN_PRIMARY);
        btn.setForeground(Color.WHITE);
        return btn;
    }
    
    public static CustomButton createSuccessButton(String text) {
        CustomButton btn = new CustomButton(text);
        btn.setBackground(AppColors.BTN_SUCCESS);
        btn.setForeground(Color.WHITE);
        return btn;
    }
    
    public static CustomButton createDangerButton(String text) {
        CustomButton btn = new CustomButton(text);
        btn.setBackground(AppColors.BTN_DANGER);
        btn.setForeground(Color.WHITE);
        return btn;
    }
    
    public static CustomButton createWarningButton(String text) {
        CustomButton btn = new CustomButton(text);
        btn.setBackground(AppColors.BTN_WARNING);
        btn.setForeground(Color.WHITE);
        return btn;
    }
    
    public static CustomButton createInfoButton(String text) {
        CustomButton btn = new CustomButton(text);
        btn.setBackground(AppColors.BTN_INFO);
        btn.setForeground(Color.WHITE);
        return btn;
    }
}