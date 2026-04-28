// SalesDashboard.java - COMPLETELY FIXED Line Chart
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

public class SalesDashboard extends JPanel {
    private CardLayout cardLayout;
    private JPanel contentArea;
    private JPanel chartsPanel;
    
    // Store references to sub-panels
    private SalesOrdersPanel ordersPanel;
    private SalesAnalyticsPanel analyticsPanel;
    private SalesPromotionsPanel promotionsPanel;
    
    // Chart filter components
    private JComboBox<String> statusFilterCombo;
    private JComboBox<String> periodFilterCombo;
    private JButton applyFilterBtn;
    private JButton resetFilterBtn;
    
    // Current filter values
    private String currentStatusFilter = "All Statuses";
    private String currentPeriodFilter = "Last 6 Months";
    
    // Colors for stat cards
    private final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private final Color WARNING_COLOR = new Color(241, 196, 15);
    private final Color PURPLE_COLOR = new Color(155, 89, 182);
    private final Color DARK_COLOR = new Color(31, 41, 55);
    private final Color GRAY_COLOR = new Color(107, 114, 128);
    private final Color LIGHT_BG = new Color(249, 250, 251);
    
    // Store references to stat cards
    private JLabel totalSalesValueLabel;
    private JLabel totalOrdersValueLabel;
    private JLabel avgOrderValueLabel;
    private JLabel activePromosValueLabel;
    
    public SalesDashboard() {
        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);
        initComponents();
        refreshAll();
        refreshDashboardStats();
    }
    
    public void showPanel(String panelName) {
        if (cardLayout != null && contentArea != null) {
            cardLayout.show(contentArea, panelName);
            if (panelName.equals("dashboard")) {
                refreshCharts();
                refreshDashboardStats();
            } else if (panelName.equals("orders") && ordersPanel != null) {
                ordersPanel.refreshTable();
            } else if (panelName.equals("promotions") && promotionsPanel != null) {
                promotionsPanel.refreshTable();
            } else if (panelName.equals("analytics") && analyticsPanel != null) {
                analyticsPanel.refreshAnalytics();
            }
        }
    }
    
    public void refreshOrders() {
        if (ordersPanel != null) {
            ordersPanel.refreshTable();
        }
        refreshDashboardStats();
    }
    
    public void refreshAnalytics() {
        if (analyticsPanel != null) {
            analyticsPanel.refreshAnalytics();
        }
    }
    
    public void refreshPromotions() {
        if (promotionsPanel != null) {
            promotionsPanel.refreshTable();
        }
        refreshDashboardStats();
    }
    
    public void refreshAll() {
        refreshOrders();
        refreshAnalytics();
        refreshPromotions();
        refreshCharts();
        refreshDashboardStats();
    }
    
    public void refreshDashboardStats() {
        if (totalSalesValueLabel != null) {
            totalSalesValueLabel.setText(getTotalSales());
        }
        if (totalOrdersValueLabel != null) {
            totalOrdersValueLabel.setText(getTotalOrders());
        }
        if (avgOrderValueLabel != null) {
            avgOrderValueLabel.setText(getAverageOrderValue());
        }
        if (activePromosValueLabel != null) {
            activePromosValueLabel.setText(getActivePromotions());
        }
    }
    
    private String getDateConditionForPeriod(String period) {
        switch (period) {
            case "Last 3 Months":
                return "DATE(order_date) >= DATE_SUB(CURDATE(), INTERVAL 3 MONTH)";
            case "Last 6 Months":
                return "DATE(order_date) >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH)";
            case "This Year":
                return "YEAR(order_date) = YEAR(CURDATE())";
            case "All Time":
                return "1=1";
            default:
                return "DATE(order_date) >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH)";
        }
    }
    
    private String getFilterInfo() {
        String info = "";
        if (!currentStatusFilter.equals("All Statuses")) {
            info += " Status: " + currentStatusFilter;
        }
        if (!info.isEmpty()) {
            info = " (" + info + ")";
        }
        return info;
    }
    
    // ============ FIXED: Sales Trend Line Chart ============
    private JPanel createSalesTrendLineChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        String dateCondition = getDateConditionForPeriod(currentPeriodFilter);
        
        // Better grouping based on period
        String groupBy;
        String orderBy;
        
        if (currentPeriodFilter.equals("Last 3 Months") || currentPeriodFilter.equals("Last 6 Months")) {
            // Group by month for recent periods
            groupBy = "DATE_FORMAT(order_date, '%b %Y')";
            orderBy = "MIN(order_date)";
        } else if (currentPeriodFilter.equals("This Year")) {
            // Group by month for current year
            groupBy = "DATE_FORMAT(order_date, '%b')";
            orderBy = "MIN(order_date)";
        } else {
            // Group by year-month for all time
            groupBy = "DATE_FORMAT(order_date, '%b %Y')";
            orderBy = "MIN(order_date)";
        }
        
        // Query to get monthly sales totals
        String query = "SELECT " + groupBy + " as period, " +
                      "COALESCE(SUM(total_price), 0) as total_sales, " +
                      "COUNT(*) as order_count " +
                      "FROM sales_orders " +
                      "WHERE " + dateCondition + " " +
                      "GROUP BY " + groupBy + " " +
                      "ORDER BY " + orderBy;
        
        System.out.println("=== SALES TREND QUERY ===");
        System.out.println(query);
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                String period = rs.getString("period");
                double sales = rs.getDouble("total_sales");
                int orderCount = rs.getInt("order_count");
                
                System.out.println("Period: " + period + " | Sales: ₱" + sales + " | Orders: " + orderCount);
                
                // Add data to dataset - use full period name
                dataset.addValue(sales, "Sales", period);
            }
            
            if (!hasData) {
                System.out.println("WARNING: No sales data found for period: " + currentPeriodFilter);
                dataset.addValue(0, "Sales", "No Data");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQL Error: " + e.getMessage());
            dataset.addValue(0, "Sales", "Error: " + e.getMessage());
        }
        
        String filterInfo = " (" + currentPeriodFilter + ")";
        
        // Create the line chart
        JFreeChart chart = ChartFactory.createLineChart(
            "Monthly Sales Trend" + filterInfo, 
            "Period",
            "Sales Amount (₱)",
            dataset,
            PlotOrientation.VERTICAL,
            true,   // legend
            true,   // tooltips
            false   // urls
        );
        
        // Customize chart appearance
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Customize the plot area
        org.jfree.chart.plot.CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(245, 245, 245));
        plot.setDomainGridlinePaint(new Color(200, 200, 200));
        plot.setRangeGridlinePaint(new Color(200, 200, 200));
        
        // Format the y-axis to show currency
        org.jfree.chart.axis.NumberAxis rangeAxis = (org.jfree.chart.axis.NumberAxis) plot.getRangeAxis();
        rangeAxis.setNumberFormatOverride(new java.text.DecimalFormat("₱#,##0.00"));
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(400, 280));
        chartPanel.setBackground(Color.WHITE);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)), 
            "Monthly Sales Trend" + filterInfo,
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Segoe UI", Font.BOLD, 12)
        ));
        panel.setBackground(Color.WHITE);
        panel.add(chartPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // ============ FIXED: Order Status Pie Chart ============
    private JPanel createOrderStatusPieChart() {
        DefaultPieDataset dataset = new DefaultPieDataset();
        
        String query = "SELECT order_status, COUNT(*) as count FROM sales_orders GROUP BY order_status";
        
        System.out.println("=== ORDER STATUS QUERY ===");
        System.out.println(query);
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                String status = rs.getString("order_status");
                int count = rs.getInt("count");
                System.out.println("Status: " + status + " | Count: " + count);
                dataset.setValue(status + " (" + count + ")", count);
            }
            
            if (!hasData) {
                System.out.println("WARNING: No order status data found");
                dataset.setValue("No Orders", 1);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQL Error: " + e.getMessage());
            dataset.setValue("Error: " + e.getMessage(), 1);
        }
        
        JFreeChart chart = ChartFactory.createPieChart(
            "Order Status Distribution",
            dataset,
            true,   // legend
            true,   // tooltips
            false   // urls
        );
        
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(400, 280));
        chartPanel.setBackground(Color.WHITE);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Order Status Distribution",
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Segoe UI", Font.BOLD, 12)
        ));
        panel.setBackground(Color.WHITE);
        panel.add(chartPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // ============ FIXED: Refresh Charts ============
    private void refreshCharts() {
        if (chartsPanel == null) return;
        
        // Use SwingUtilities.invokeLater to ensure UI updates happen on EDT
        SwingUtilities.invokeLater(() -> {
            chartsPanel.removeAll();
            
            // Create charts
            JPanel lineChartPanel = createSalesTrendLineChart();
            JPanel pieChartPanel = createOrderStatusPieChart();
            
            chartsPanel.add(lineChartPanel);
            chartsPanel.add(pieChartPanel);
            
            chartsPanel.revalidate();
            chartsPanel.repaint();
            
            System.out.println("=== CHARTS REFRESHED at: " + new java.util.Date() + " ===");
        });
    }
    
    private JPanel createChartFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setOpaque(false);
        
        JLabel filterLabel = new JLabel("Chart Filters:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterLabel.setForeground(DARK_COLOR);
        panel.add(filterLabel);
        
        // Status filter for pie chart
        String[] statuses = {"All Statuses", "Delivered", "Pending", "Processing", "Shipped", "Cancelled"};
        statusFilterCombo = new JComboBox<>(statuses);
        statusFilterCombo.setPreferredSize(new Dimension(130, 30));
        statusFilterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        panel.add(statusFilterCombo);
        
        // Period filter for trend chart
        String[] periods = {"Last 3 Months", "Last 6 Months", "This Year", "All Time"};
        periodFilterCombo = new JComboBox<>(periods);
        periodFilterCombo.setPreferredSize(new Dimension(130, 30));
        periodFilterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        panel.add(periodFilterCombo);
        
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
            currentStatusFilter = (String) statusFilterCombo.getSelectedItem();
            currentPeriodFilter = (String) periodFilterCombo.getSelectedItem();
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
            statusFilterCombo.setSelectedIndex(0);
            periodFilterCombo.setSelectedIndex(1); // Last 6 Months
            currentStatusFilter = "All Statuses";
            currentPeriodFilter = "Last 6 Months";
            refreshCharts();
        });
        panel.add(resetFilterBtn);
        
        return panel;
    }
    
    private void initComponents() {
        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(LIGHT_BG);
        
        ordersPanel = new SalesOrdersPanel();
        analyticsPanel = new SalesAnalyticsPanel();
        promotionsPanel = new SalesPromotionsPanel();
        
        ordersPanel.setParentDashboard(this);
        promotionsPanel.setParentDashboard(this);
        
        contentArea.add(createDashboardPanel(), "dashboard");
        contentArea.add(ordersPanel, "orders");
        contentArea.add(promotionsPanel, "promotions");
        contentArea.add(analyticsPanel, "analytics");
        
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
        
        JLabel titleLabel = new JLabel("Sales Dashboard");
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
        
        // Total Sales - GREEN
        JPanel totalSalesCard = createColoredStatCard("Total Sales", "💰", SUCCESS_COLOR);
        JPanel totalSalesContent = (JPanel) totalSalesCard.getComponent(1);
        totalSalesValueLabel = (JLabel) totalSalesContent.getComponent(1);
        statsPanel.add(totalSalesCard);
        
        // Total Orders - BLUE
        JPanel totalOrdersCard = createColoredStatCard("Total Orders", "📦", PRIMARY_COLOR);
        JPanel totalOrdersContent = (JPanel) totalOrdersCard.getComponent(1);
        totalOrdersValueLabel = (JLabel) totalOrdersContent.getComponent(1);
        statsPanel.add(totalOrdersCard);
        
        // Avg Order - YELLOW/GOLD
        JPanel avgOrderCard = createColoredStatCard("Avg Order", "📊", WARNING_COLOR);
        JPanel avgOrderContent = (JPanel) avgOrderCard.getComponent(1);
        avgOrderValueLabel = (JLabel) avgOrderContent.getComponent(1);
        statsPanel.add(avgOrderCard);
        
        // Active Promos - PURPLE
        JPanel activePromosCard = createColoredStatCard("Active Promos", "🎉", PURPLE_COLOR);
        JPanel activePromosContent = (JPanel) activePromosCard.getComponent(1);
        activePromosValueLabel = (JLabel) activePromosContent.getComponent(1);
        statsPanel.add(activePromosCard);
        
        // Charts Panel
        chartsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        chartsPanel.setOpaque(false);
        chartsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        chartsPanel.setPreferredSize(new Dimension(0, 320));
        
        // Initial chart loading
        SwingUtilities.invokeLater(() -> refreshCharts());
        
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
    
    private String getTotalSales() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COALESCE(SUM(total_price), 0) FROM sales_orders");
            if (rs.next()) return String.format("₱%,.2f", rs.getDouble(1));
        } catch (SQLException e) {
            System.err.println("Dashboard database error: " + e.getMessage());
        }
        return "₱0.00";
    }
    
    private String getTotalOrders() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM sales_orders");
            if (rs.next()) return String.valueOf(rs.getInt(1));
        } catch (SQLException e) {
            System.err.println("Dashboard database error: " + e.getMessage());
        }
        return "0";
    }
    
    private String getAverageOrderValue() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COALESCE(AVG(total_price), 0) FROM sales_orders");
            if (rs.next()) return String.format("₱%,.2f", rs.getDouble(1));
        } catch (SQLException e) {
            System.err.println("Dashboard database error: " + e.getMessage());
        }
        return "₱0.00";
    }
    
    private String getActivePromotions() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM promotions WHERE status = 'Active'");
            if (rs.next()) return String.valueOf(rs.getInt(1));
        } catch (SQLException e) {
            System.err.println("Dashboard database error: " + e.getMessage());
        }
        return "0";
    }
}
