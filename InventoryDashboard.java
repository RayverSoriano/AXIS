// InventoryDashboard.java - Updated with colored scoreboard boxes and chart filtering
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class InventoryDashboard extends JPanel {
    private CardLayout cardLayout;
    private JPanel contentArea;
    private JPanel chartsPanel;
    
    // Store references to sub-panels
    private InventoryProductsPanel productsPanel;
    private InventorySuppliersPanel suppliersPanel;
    private InventoryReportPanel reportPanel;
    
    // Chart filter components
    private JComboBox<String> categoryFilterCombo;
    private JComboBox<String> stockRangeFilterCombo;
    private JButton applyFilterBtn;
    private JButton resetFilterBtn;
    
    // Current filter values
    private String currentCategoryFilter = "All Categories";
    private String currentStockFilter = "All Stock Levels";
    
    // Colors for stat cards
    private final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private final Color WARNING_COLOR = new Color(241, 196, 15);
    private final Color DANGER_COLOR = new Color(231, 76, 60);
    private final Color PURPLE_COLOR = new Color(155, 89, 182);
    private final Color DARK_COLOR = new Color(31, 41, 55);
    private final Color GRAY_COLOR = new Color(107, 114, 128);
    private final Color LIGHT_BG = new Color(249, 250, 251);
    
    // Store references to stat cards
    private JLabel totalProductsValueLabel;
    private JLabel lowStockValueLabel;
    private JLabel suppliersValueLabel;
    private JLabel totalValueValueLabel;
    
    public InventoryDashboard() {
        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);
        initComponents();
        refreshAll();
    }
    
    public void showPanel(String panelName) {
        if (cardLayout != null && contentArea != null) {
            cardLayout.show(contentArea, panelName);
            if (panelName.equals("dashboard")) {
                refreshDashboardStats();
                refreshCharts();
            } else if (panelName.equals("report")) {
                if (reportPanel != null) reportPanel.refreshReport();
            }
        }
    }
    
    public void refreshProducts() {
        if (productsPanel != null) {
            productsPanel.refreshTable();
        }
    }
    
    public void refreshSuppliers() {
        if (suppliersPanel != null) {
            suppliersPanel.refreshTable();
        }
    }
    
    public void refreshAll() {
        refreshProducts();
        refreshSuppliers();
        refreshDashboardStats();
        refreshCharts();
    }
    
    public void refreshCharts() {
        if (chartsPanel == null) return;
        
        chartsPanel.removeAll();
        chartsPanel.add(createStockLevelChart());
        chartsPanel.add(createCategoryDistributionChart());
        chartsPanel.revalidate();
        chartsPanel.repaint();
    }
    
    public void refreshDashboardStats() {
        if (totalProductsValueLabel != null) {
            totalProductsValueLabel.setText(getTotalProducts());
        }
        if (lowStockValueLabel != null) {
            lowStockValueLabel.setText(getLowStockCount());
        }
        if (suppliersValueLabel != null) {
            suppliersValueLabel.setText(getTotalSuppliers());
        }
        if (totalValueValueLabel != null) {
            totalValueValueLabel.setText(getTotalInventoryValue());
        }
    }
    
    private String getFilterInfo() {
        String info = "";
        if (!currentCategoryFilter.equals("All Categories")) {
            info += "Category: " + currentCategoryFilter;
        }
        if (!currentStockFilter.equals("All Stock Levels")) {
            if (!info.isEmpty()) info += " | ";
            info += "Stock: " + currentStockFilter;
        }
        if (!info.isEmpty()) {
            info = " (" + info + ")";
        }
        return info;
    }
    
    private JPanel createStockLevelChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        StringBuilder query = new StringBuilder("SELECT product_name, stock, category FROM products WHERE 1=1");
        
        if (!currentCategoryFilter.equals("All Categories")) {
            query.append(" AND category = '").append(currentCategoryFilter).append("'");
        }
        
        if (currentStockFilter.equals("Low Stock (<20)")) {
            query.append(" AND stock < 20");
        } else if (currentStockFilter.equals("Medium Stock (20-50)")) {
            query.append(" AND stock BETWEEN 20 AND 50");
        } else if (currentStockFilter.equals("High Stock (>50)")) {
            query.append(" AND stock > 50");
        }
        
        query.append(" ORDER BY stock DESC LIMIT 10");
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query.toString())) {
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                String name = rs.getString("product_name");
                if (name.length() > 15) name = name.substring(0, 12) + "...";
                dataset.addValue(rs.getInt("stock"), "Stock", name);
            }
            
            if (!hasData) {
                dataset.addValue(0, "Stock", "No Data");
            }
        } catch (SQLException e) {
            dataset.addValue(0, "Stock", "Error");
        }
        
        String filterInfo = getFilterInfo();
        
        JFreeChart chart = ChartFactory.createBarChart(
            "Current Stock Levels" + filterInfo, 
            "Product",
            "Quantity",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );
        
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(400, 250));
        chartPanel.setBackground(Color.WHITE);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)), 
            "Stock Levels by Product" + filterInfo,
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Segoe UI", Font.BOLD, 12)
        ));
        panel.setBackground(Color.WHITE);
        panel.add(chartPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createCategoryDistributionChart() {
        DefaultPieDataset dataset = new DefaultPieDataset();
        
        StringBuilder query = new StringBuilder("SELECT category, COUNT(*) as count FROM products WHERE 1=1");
        
        if (!currentCategoryFilter.equals("All Categories")) {
            query.append(" AND category = '").append(currentCategoryFilter).append("'");
        }
        
        if (currentStockFilter.equals("Low Stock (<20)")) {
            query.append(" AND stock < 20");
        } else if (currentStockFilter.equals("Medium Stock (20-50)")) {
            query.append(" AND stock BETWEEN 20 AND 50");
        } else if (currentStockFilter.equals("High Stock (>50)")) {
            query.append(" AND stock > 50");
        }
        
        query.append(" GROUP BY category");
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query.toString())) {
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                dataset.setValue(rs.getString("category"), rs.getInt("count"));
            }
            
            if (!hasData) {
                dataset.setValue("No Data", 1);
            }
        } catch (SQLException e) {
            dataset.setValue("Error", 1);
        }
        
        String filterInfo = getFilterInfo();
        
        JFreeChart chart = ChartFactory.createPieChart(
            "Products by Category" + filterInfo,
            dataset,
            true,
            true,
            false
        );
        
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(400, 250));
        chartPanel.setBackground(Color.WHITE);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Category Distribution" + filterInfo,
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Segoe UI", Font.BOLD, 12)
        ));
        panel.setBackground(Color.WHITE);
        panel.add(chartPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createChartFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setOpaque(false);
        
        JLabel filterLabel = new JLabel("Chart Filters:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterLabel.setForeground(DARK_COLOR);
        panel.add(filterLabel);
        
        // Category filter
        String[] categories = {"All Categories", "Electronics", "Accessories", "Furniture", "Tools", "Other"};
        categoryFilterCombo = new JComboBox<>(categories);
        categoryFilterCombo.setPreferredSize(new Dimension(140, 30));
        categoryFilterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        panel.add(categoryFilterCombo);
        
        // Stock range filter
        String[] stockRanges = {"All Stock Levels", "Low Stock (<20)", "Medium Stock (20-50)", "High Stock (>50)"};
        stockRangeFilterCombo = new JComboBox<>(stockRanges);
        stockRangeFilterCombo.setPreferredSize(new Dimension(140, 30));
        stockRangeFilterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        panel.add(stockRangeFilterCombo);
        
        // Apply button
        applyFilterBtn = new JButton("Apply");
        applyFilterBtn.setBackground(PRIMARY_COLOR);
        applyFilterBtn.setForeground(Color.WHITE);
        applyFilterBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        applyFilterBtn.setFocusPainted(false);
        applyFilterBtn.setBorderPainted(false);
        applyFilterBtn.setPreferredSize(new Dimension(80, 30));
        applyFilterBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        applyFilterBtn.addActionListener(e -> {
            currentCategoryFilter = (String) categoryFilterCombo.getSelectedItem();
            currentStockFilter = (String) stockRangeFilterCombo.getSelectedItem();
            refreshCharts();
        });
        panel.add(applyFilterBtn);
        
        // Reset button
        resetFilterBtn = new JButton("Reset");
        resetFilterBtn.setBackground(GRAY_COLOR);
        resetFilterBtn.setForeground(Color.WHITE);
        resetFilterBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        resetFilterBtn.setFocusPainted(false);
        resetFilterBtn.setBorderPainted(false);
        resetFilterBtn.setPreferredSize(new Dimension(80, 30));
        resetFilterBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resetFilterBtn.addActionListener(e -> {
            categoryFilterCombo.setSelectedIndex(0);
            stockRangeFilterCombo.setSelectedIndex(0);
            currentCategoryFilter = "All Categories";
            currentStockFilter = "All Stock Levels";
            refreshCharts();
        });
        panel.add(resetFilterBtn);
        
        return panel;
    }
    
    private void initComponents() {
        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(LIGHT_BG);
        
        productsPanel = new InventoryProductsPanel();
        suppliersPanel = new InventorySuppliersPanel();
        reportPanel = new InventoryReportPanel();
        
        productsPanel.setParentDashboard(this);
        suppliersPanel.setParentDashboard(this);
        
        contentArea.add(createDashboardPanel(), "dashboard");
        contentArea.add(productsPanel, "products");
        contentArea.add(suppliersPanel, "suppliers");
        contentArea.add(reportPanel, "report");
        
        add(contentArea, BorderLayout.CENTER);
        cardLayout.show(contentArea, "dashboard");
    }
    
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        // Header with filter panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JLabel titleLabel = new JLabel("Inventory Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(DARK_COLOR);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Add filter panel to header
        JPanel filterPanel = createChartFilterPanel();
        headerPanel.add(filterPanel, BorderLayout.EAST);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        
        // Stats cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        
        // Total Products - BLUE
        JPanel totalProductsCard = createColoredStatCard("Total Products", "📦", PRIMARY_COLOR);
        JPanel totalProductsContent = (JPanel) totalProductsCard.getComponent(1);
        totalProductsValueLabel = (JLabel) totalProductsContent.getComponent(1);
        statsPanel.add(totalProductsCard);
        
        // Low Stock - RED
        JPanel lowStockCard = createColoredStatCard("Low Stock", "⚠️", DANGER_COLOR);
        JPanel lowStockContent = (JPanel) lowStockCard.getComponent(1);
        lowStockValueLabel = (JLabel) lowStockContent.getComponent(1);
        statsPanel.add(lowStockCard);
        
        // Suppliers - PURPLE
        JPanel suppliersCard = createColoredStatCard("Suppliers", "🏭", PURPLE_COLOR);
        JPanel suppliersContent = (JPanel) suppliersCard.getComponent(1);
        suppliersValueLabel = (JLabel) suppliersContent.getComponent(1);
        statsPanel.add(suppliersCard);
        
        // Total Value - GREEN
        JPanel totalValueCard = createColoredStatCard("Total Value", "💰", SUCCESS_COLOR);
        JPanel totalValueContent = (JPanel) totalValueCard.getComponent(1);
        totalValueValueLabel = (JLabel) totalValueContent.getComponent(1);
        statsPanel.add(totalValueCard);
        
        // Charts Panel
        chartsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        chartsPanel.setOpaque(false);
        chartsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        chartsPanel.setPreferredSize(new Dimension(0, 300));
        
        refreshCharts();
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(statsPanel, BorderLayout.NORTH);
        centerPanel.add(chartsPanel, BorderLayout.CENTER);
        
        panel.add(centerPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createColoredStatCard(String title, String icon, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconLabel.setForeground(Color.WHITE);
        card.add(iconLabel, BorderLayout.WEST);
        
        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 0, 3));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titleLabel.setForeground(new Color(255, 255, 255, 200));
        contentPanel.add(titleLabel);
        
        JLabel valueLabel = new JLabel("0");
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(Color.WHITE);
        contentPanel.add(valueLabel);
        
        card.add(contentPanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private String getTotalProducts() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM products");
            if (rs.next()) return String.valueOf(rs.getInt(1));
        } catch (SQLException e) {
            // Silent catch
        }
        return "0";
    }
    
    private String getTotalInventoryValue() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COALESCE(SUM(stock * price), 0) FROM products");
            if (rs.next()) return String.format("₱%,.2f", rs.getDouble(1));
        } catch (SQLException e) {
            // Silent catch
        }
        return "₱0.00";
    }
    
    private String getLowStockCount() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM products WHERE stock < 20");
            if (rs.next()) return String.valueOf(rs.getInt(1));
        } catch (SQLException e) {
            // Silent catch
        }
        return "0";
    }
    
    private String getTotalSuppliers() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM suppliers");
            if (rs.next()) return String.valueOf(rs.getInt(1));
        } catch (SQLException e) {
            // Silent catch
        }
        return "0";
    }
}
