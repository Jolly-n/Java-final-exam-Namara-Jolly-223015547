package com.securitysystem.ui.frames;

import com.securitysystem.utils.AppColors;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class CustomTable extends JTable {
    
    // Default colors for the table
    private Color headerBackground = AppColors.PRIMARY;
    private Color headerForeground = Color.WHITE;
    private Color rowBackground = Color.WHITE;
    private Color alternateRowBackground = new Color(248, 249, 250);
    private Color selectionBackground = AppColors.HIGHLIGHT;
    private Color selectionForeground = Color.WHITE;
    private Color gridColor = new Color(240, 240, 240);
    
    // Fonts
    private Font headerFont = new Font("Segoe UI", Font.BOLD, 12);
    private Font cellFont = new Font("Segoe UI", Font.PLAIN, 12);
    
    // Other settings
    private boolean showGrid = true;
    private boolean alternateRowColoring = true;
    private int rowHeight = 30;
    private Border cellBorder = BorderFactory.createEmptyBorder(0, 5, 0, 5);
    
    // Custom renderer
    private DefaultTableCellRenderer customRenderer;
    
    public CustomTable() {
        initTable();
    }
    
    public CustomTable(TableModel model) {
        super(model);
        initTable();
    }
    
    public CustomTable(Object[][] rowData, Object[] columnNames) {
        super(rowData, columnNames);
        initTable();
    }
    
    private void initTable() {
        // Basic table setup
        setRowHeight(rowHeight);
        setGridColor(gridColor);
        setShowGrid(showGrid);
        setShowHorizontalLines(showGrid);
        setShowVerticalLines(showGrid);
        setIntercellSpacing(new Dimension(1, 1));
        setFont(cellFont);
        
        // Selection settings
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setSelectionBackground(selectionBackground);
        setSelectionForeground(selectionForeground);
        
        // Customize table header
        customizeTableHeader();
        
        // Create custom renderer
        customRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Set alternate row coloring
                if (alternateRowColoring && !isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(rowBackground);
                    } else {
                        c.setBackground(alternateRowBackground);
                    }
                } else if (!isSelected) {
                    c.setBackground(rowBackground);
                }
                
                // Set text alignment
                if (value instanceof Number) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
                }
                
                // Set border
                ((JLabel) c).setBorder(cellBorder);
                
                return c;
            }
        };
        
        // Apply renderer to all columns
        setDefaultRenderer(Object.class, customRenderer);
        
        // Add hover effect
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });
    }
    
    private void customizeTableHeader() {
        JTableHeader header = getTableHeader();
        if (header != null) {
            header.setBackground(headerBackground);
            header.setForeground(headerForeground);
            header.setFont(headerFont);
            header.setReorderingAllowed(false);
            
            // Custom header renderer
            header.setDefaultRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                    
                    label.setBackground(headerBackground);
                    label.setForeground(headerForeground);
                    label.setFont(headerFont);
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, AppColors.PRIMARY_DARK),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                    ));
                    
                    return label;
                }
            });
        }
    }
    
    // Getters and setters for customization
    public Color getHeaderBackground() {
        return headerBackground;
    }
    
    public void setHeaderBackground(Color headerBackground) {
        this.headerBackground = headerBackground;
        customizeTableHeader();
    }
    
    public Color getHeaderForeground() {
        return headerForeground;
    }
    
    public void setHeaderForeground(Color headerForeground) {
        this.headerForeground = headerForeground;
        customizeTableHeader();
    }
    
    public Color getRowBackground() {
        return rowBackground;
    }
    
    public void setRowBackground(Color rowBackground) {
        this.rowBackground = rowBackground;
        repaint();
    }
    
    public Color getAlternateRowBackground() {
        return alternateRowBackground;
    }
    
    public void setAlternateRowBackground(Color alternateRowBackground) {
        this.alternateRowBackground = alternateRowBackground;
        repaint();
    }
    
    public Color getSelectionBackground() {
        return selectionBackground;
    }
    
    public void setSelectionBackground(Color selectionBackground) {
        this.selectionBackground = selectionBackground;
        setSelectionBackground(selectionBackground);
    }
    
    public Color getSelectionForeground() {
        return selectionForeground;
    }
    
    public void setSelectionForeground(Color selectionForeground) {
        this.selectionForeground = selectionForeground;
        setSelectionForeground(selectionForeground);
    }
    
    public Color getGridColor() {
        return gridColor;
    }
    
    public void setGridColor(Color gridColor) {
        this.gridColor = gridColor;
        setGridColor(gridColor);
    }
    
    public Font getHeaderFont() {
        return headerFont;
    }
    
    public void setHeaderFont(Font headerFont) {
        this.headerFont = headerFont;
        customizeTableHeader();
    }
    
    public Font getCellFont() {
        return cellFont;
    }
    
    public void setCellFont(Font cellFont) {
        this.cellFont = cellFont;
        setFont(cellFont);
    }
    
    public boolean isShowGrid() {
        return showGrid;
    }
    
    public void setShowGrid(boolean showGrid) {
        this.showGrid = showGrid;
        setShowGrid(showGrid);
        setShowHorizontalLines(showGrid);
        setShowVerticalLines(showGrid);
    }
    
    public boolean isAlternateRowColoring() {
        return alternateRowColoring;
    }
    
    public void setAlternateRowColoring(boolean alternateRowColoring) {
        this.alternateRowColoring = alternateRowColoring;
        repaint();
    }
    
    public int getCustomRowHeight() {
        return rowHeight;
    }
    
    public void setCustomRowHeight(int rowHeight) {
        this.rowHeight = rowHeight;
        setRowHeight(rowHeight);
    }
    
    public Border getCellBorder() {
        return cellBorder;
    }
    
    public void setCellBorder(Border cellBorder) {
        this.cellBorder = cellBorder;
        repaint();
    }
    
    // Convenience methods for common table operations
    public void addRow(Object[] rowData) {
        DefaultTableModel model = (DefaultTableModel) getModel();
        model.addRow(rowData);
    }
    
    public void removeSelectedRow() {
        int selectedRow = getSelectedRow();
        if (selectedRow != -1) {
            DefaultTableModel model = (DefaultTableModel) getModel();
            model.removeRow(selectedRow);
        }
    }
    
    public void clearTable() {
        DefaultTableModel model = (DefaultTableModel) getModel();
        model.setRowCount(0);
    }
    
    public void refreshTable(TableModel newModel) {
        setModel(newModel);
        customizeTableHeader();
    }
    
    public void setColumnWidth(int columnIndex, int width) {
        TableColumn column = getColumnModel().getColumn(columnIndex);
        column.setPreferredWidth(width);
        column.setMinWidth(width);
        column.setMaxWidth(width);
    }
    
    public void setColumnAlignment(int columnIndex, int alignment) {
        TableColumn column = getColumnModel().getColumn(columnIndex);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(alignment);
        column.setCellRenderer(renderer);
    }
    
    // Static factory methods for quick table creation
    public static CustomTable createDefaultTable(String[] columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        return new CustomTable(model);
    }
    
    public static CustomTable createDataTable(Object[][] data, String[] columns) {
        CustomTable table = new CustomTable(data, columns);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        for (Object[] row : data) {
            model.addRow(row);
        }
        return table;
    }
    
    // Method to apply predefined styles
    public void applyStyle(String styleName) {
        switch (styleName.toLowerCase()) {
            case "modern":
                setHeaderBackground(new Color(52, 152, 219));
                setHeaderForeground(Color.WHITE);
                setRowBackground(Color.WHITE);
                setAlternateRowBackground(new Color(248, 249, 250));
                setSelectionBackground(new Color(41, 128, 185));
                setSelectionForeground(Color.WHITE);
                setGridColor(new Color(230, 230, 230));
                setShowGrid(true);
                setAlternateRowColoring(true);
                setCustomRowHeight(30);
                break;
                
            case "dark":
                setHeaderBackground(new Color(44, 62, 80));
                setHeaderForeground(Color.WHITE);
                setRowBackground(new Color(52, 73, 94));
                setAlternateRowBackground(new Color(44, 62, 80));
                setSelectionBackground(new Color(41, 128, 185));
                setSelectionForeground(Color.WHITE);
                setGridColor(new Color(60, 80, 100));
                setShowGrid(true);
                setAlternateRowColoring(true);
                setCustomRowHeight(30);
                break;
                
            case "minimal":
                setHeaderBackground(new Color(245, 245, 245));
                setHeaderForeground(new Color(60, 60, 60));
                setRowBackground(Color.WHITE);
                setAlternateRowBackground(Color.WHITE);
                setSelectionBackground(new Color(240, 240, 240));
                setSelectionForeground(new Color(60, 60, 60));
                setGridColor(new Color(240, 240, 240));
                setShowGrid(false);
                setAlternateRowColoring(false);
                setCustomRowHeight(35);
                break;
                
            default:
                // Use default colors from AppColors
                setHeaderBackground(AppColors.PRIMARY);
                setHeaderForeground(Color.WHITE);
                setRowBackground(Color.WHITE);
                setAlternateRowBackground(new Color(248, 249, 250));
                setSelectionBackground(AppColors.HIGHLIGHT);
                setSelectionForeground(Color.WHITE);
                setGridColor(new Color(230, 230, 230));
                setShowGrid(true);
                setAlternateRowColoring(true);
                setCustomRowHeight(30);
        }
    }
    
    // Override to ensure custom renderer is used
    @Override
    public void setModel(TableModel dataModel) {
        super.setModel(dataModel);
        // Reapply custom renderer after model change
        setDefaultRenderer(Object.class, customRenderer);
        customizeTableHeader();
    }
    
    // Method to create a scrollable table panel
    public static JScrollPane createScrollableTable(CustomTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }
    
    // Method to set column renderers based on data type
    public void autoConfigureColumns() {
        TableModel model = getModel();
        for (int i = 0; i < model.getColumnCount(); i++) {
            TableColumn column = getColumnModel().getColumn(i);
            
            // Check data type in first few rows
            boolean isNumber = false;
            boolean isBoolean = false;
            
            for (int row = 0; row < Math.min(model.getRowCount(), 5); row++) {
                Object value = model.getValueAt(row, i);
                if (value instanceof Number) {
                    isNumber = true;
                    break;
                } else if (value instanceof Boolean) {
                    isBoolean = true;
                    break;
                }
            }
            
            if (isNumber) {
                DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
                renderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer(renderer);
            } else if (isBoolean) {
                column.setCellRenderer(new BooleanCellRenderer());
            }
        }
    }
    
    // Custom renderer for boolean values
    private class BooleanCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);
            
            if (value instanceof Boolean) {
                boolean boolValue = (Boolean) value;
                label.setText(boolValue ? "✓" : "✗");
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setForeground(boolValue ? new Color(39, 174, 96) : new Color(231, 76, 60));
                label.setFont(new Font("Segoe UI", Font.BOLD, 14));
            }
            
            return label;
        }
    }
    
    // Example of how to use the CustomTable
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // Create sample data
                String[] columns = {"ID", "Name", "Email", "Status", "Last Login"};
                Object[][] data = {
                    {1, "John Doe", "john@example.com", true, "2024-01-15"},
                    {2, "Jane Smith", "jane@example.com", false, "2024-01-14"},
                    {3, "Bob Johnson", "bob@example.com", true, "2024-01-13"},
                    {4, "Alice Brown", "alice@example.com", true, "2024-01-12"}
                };
                
                // Create custom table
                CustomTable table = CustomTable.createDataTable(data, columns);
                table.applyStyle("modern");
                table.autoConfigureColumns();
                
                // Set column widths
                table.setColumnWidth(0, 50);  // ID
                table.setColumnWidth(1, 150); // Name
                table.setColumnWidth(2, 200); // Email
                table.setColumnWidth(3, 80);  // Status
                table.setColumnWidth(4, 120); // Last Login
                
                // Create frame to display table
                JFrame frame = new JFrame("CustomTable Demo");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(800, 400);
                frame.setLocationRelativeTo(null);
                
                JScrollPane scrollPane = CustomTable.createScrollableTable(table);
                frame.add(scrollPane);
                
                frame.setVisible(true);
            }
        });
    }
}