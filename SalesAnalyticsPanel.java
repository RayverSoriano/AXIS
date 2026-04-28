// SalesAnalyticsPanel.java - With Reference ID
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

public class SalesAnalyticsPanel extends JPanel {
    private JTextArea reportArea;
    private JComboBox<String> reportTypeCombo;
    private JComboBox<String> periodCombo;
    private JComboBox<String> formatCombo;
    private JTextField referenceIdField;
    private String currentReportContent;
    private JLabel statusLabel;
    private String currentReferenceId;
    
    private final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private final Color PURPLE_COLOR = new Color(155, 89, 182);
    private final Color INFO_COLOR = new Color(52, 73, 94);
    
    public SalesAnalyticsPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(20, 20, 20, 20));
        initComponents();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        
        // Title
        JLabel titleLabel = new JLabel("Sales Analytics & Reports");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Generate Panel (like Finance Reports)
        JPanel generatePanel = createGeneratePanel();
        
        // Report Review Panel
        JPanel reviewPanel = createReviewPanel();
        
        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(generatePanel, BorderLayout.NORTH);
        centerPanel.add(reviewPanel, BorderLayout.CENTER);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);
        
        // Generate initial reference ID
        generateReferenceId();
    }
    
    private void generateReferenceId() {
        // Format: SAL-YYYYMMDD-XXXX (e.g., SAL-20241215-A3B9)
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        currentReferenceId = "SAL-" + datePart + "-" + randomPart;
        if (referenceIdField != null) {
            referenceIdField.setText(currentReferenceId);
        }
    }
    
    private void updateReferenceId() {
        // Generate new reference ID when analytics type or period changes
        String reportType = (String) reportTypeCombo.getSelectedItem();
        String period = (String) periodCombo.getSelectedItem();
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String typeCode = "";
        
        // Create code based on report type
        switch (reportType) {
            case "Orders Report":
                typeCode = "ORD";
                break;
            case "Customer Report":
                typeCode = "CUST";
                break;
            case "Sales Performance":
                typeCode = "PERF";
                break;
            case "Top Products":
                typeCode = "PROD";
                break;
            case "Revenue Analysis":
                typeCode = "REV";
                break;
            case "Complete Report":
                typeCode = "COMP";
                break;
            default:
                typeCode = "SAL";
        }
        
        // Add period code
        String periodCode = "";
        switch (period) {
            case "This Month":
                periodCode = "TM";
                break;
            case "Last Month":
                periodCode = "LM";
                break;
            case "This Quarter":
                periodCode = "TQ";
                break;
            case "This Year":
                periodCode = "TY";
                break;
            case "Last 30 Days":
                periodCode = "L30";
                break;
            default:
                periodCode = "ALL";
        }
        
        String randomPart = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        currentReferenceId = typeCode + "-" + periodCode + "-" + datePart + "-" + randomPart;
        referenceIdField.setText(currentReferenceId);
    }
    
    private JPanel createGeneratePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Generate Report",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        
        // Use GridBagLayout for better control
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // ROW 0: Analytics Type, Period, Generate Report Button
        gbc.gridy = 0;
        
        // Analytics Type Label
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel typeLabel = new JLabel("Analytics Type:");
        typeLabel.setPreferredSize(new Dimension(100, 25));
        topPanel.add(typeLabel, gbc);
        
        // Analytics Type Combo
        gbc.gridx = 1;
        gbc.weightx = 0.3;
        String[] reportTypes = {
            "Orders Report",
            "Customer Report", 
            "Sales Performance",
            "Top Products",
            "Revenue Analysis",
            "Complete Report"
        };
        reportTypeCombo = new JComboBox<>(reportTypes);
        reportTypeCombo.setPreferredSize(new Dimension(180, 32));
        reportTypeCombo.addActionListener(e -> updateReferenceId());
        topPanel.add(reportTypeCombo, gbc);
        
        // Period Label
        gbc.gridx = 2;
        gbc.weightx = 0;
        JLabel periodLabel = new JLabel("Period:");
        periodLabel.setPreferredSize(new Dimension(60, 25));
        topPanel.add(periodLabel, gbc);
        
        // Period Combo
        gbc.gridx = 3;
        gbc.weightx = 0.2;
        String[] periods = {"All Time", "This Month", "Last Month", "This Quarter", "This Year", "Last 30 Days"};
        periodCombo = new JComboBox<>(periods);
        periodCombo.setPreferredSize(new Dimension(140, 32));
        periodCombo.addActionListener(e -> updateReferenceId());
        topPanel.add(periodCombo, gbc);
        
        // Generate Report Button
        gbc.gridx = 4;
        gbc.weightx = 0;
        JButton generateBtn = new JButton("Generate Report");
        generateBtn.setBackground(PRIMARY_COLOR);
        generateBtn.setForeground(Color.WHITE);
        generateBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        generateBtn.setFocusPainted(false);
        generateBtn.setBorderPainted(false);
        generateBtn.setPreferredSize(new Dimension(150, 35));
        generateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        generateBtn.addActionListener(e -> generateReport());
        topPanel.add(generateBtn, gbc);
        
        // ROW 1: Export as, Reference ID, Export Report Button
        gbc.gridy = 1;
        
        // Export as Label
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel exportLabel = new JLabel("Export as:");
        exportLabel.setPreferredSize(new Dimension(100, 25));
        topPanel.add(exportLabel, gbc);
        
        // Export Format Combo
        gbc.gridx = 1;
        gbc.weightx = 0.3;
        String[] formats = {"PDF", "Image (PNG)", "CSV", "Text"};
        formatCombo = new JComboBox<>(formats);
        formatCombo.setPreferredSize(new Dimension(140, 32));
        topPanel.add(formatCombo, gbc);
        
        // Reference ID Label
        gbc.gridx = 2;
        gbc.weightx = 0;
        JLabel refLabel = new JLabel("Reference ID:");
        refLabel.setPreferredSize(new Dimension(90, 25));
        topPanel.add(refLabel, gbc);
        
        // Reference ID Field (non-editable, auto-generated)
        gbc.gridx = 3;
        gbc.weightx = 0.2;
        referenceIdField = new JTextField();
        referenceIdField.setPreferredSize(new Dimension(160, 32));
        referenceIdField.setEditable(false);
        referenceIdField.setBackground(new Color(245, 245, 245));
        referenceIdField.setFont(new Font("Segoe UI", Font.BOLD, 12));
        referenceIdField.setForeground(INFO_COLOR);
        referenceIdField.setHorizontalAlignment(JTextField.CENTER);
        topPanel.add(referenceIdField, gbc);
        
        // Export Report Button (same size as Generate Report)
        gbc.gridx = 4;
        gbc.weightx = 0;
        JButton exportBtn = new JButton("Export Report");
        exportBtn.setBackground(PURPLE_COLOR);
        exportBtn.setForeground(Color.WHITE);
        exportBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        exportBtn.setFocusPainted(false);
        exportBtn.setBorderPainted(false);
        exportBtn.setPreferredSize(new Dimension(150, 35));
        exportBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        exportBtn.addActionListener(e -> exportReport());
        topPanel.add(exportBtn, gbc);
        
        panel.add(topPanel, BorderLayout.NORTH);
        
        return panel;
    }
    
    private JPanel createReviewPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Report Review",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        
        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        reportArea.setMargin(new Insets(10, 10, 10, 10));
        reportArea.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setPreferredSize(new Dimension(0, 400));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Status label at bottom
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusPanel.setBackground(Color.WHITE);
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(new Color(100, 100, 100));
        statusPanel.add(statusLabel);
        panel.add(statusPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void generateReport() {
        String period = (String) periodCombo.getSelectedItem();
        String reportType = (String) reportTypeCombo.getSelectedItem();
        String dateCondition = getDateCondition(period);
        
        statusLabel.setText("Generating " + reportType + "...");
        
        // Generate a fresh reference ID for this report
        generateReferenceId();
        
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return buildReport(reportType, dateCondition, period);
            }
            
            @Override
            protected void done() {
                try {
                    currentReportContent = get();
                    reportArea.setText(currentReportContent);
                    reportArea.setCaretPosition(0);
                    statusLabel.setText("Report generated successfully - Reference ID: " + currentReferenceId);
                    JOptionPane.showMessageDialog(SalesAnalyticsPanel.this, 
                        "Report generated successfully!\nReference ID: " + currentReferenceId,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    statusLabel.setText("Error: " + e.getMessage());
                    JOptionPane.showMessageDialog(SalesAnalyticsPanel.this, 
                        "Error generating report: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private String buildReport(String reportType, String dateCondition, String period) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("=".repeat(80)).append("\n");
        sb.append(String.format("%40s\n", "AXIS SALES ANALYTICS REPORT"));
        sb.append(String.format("%42s\n", reportType));
        sb.append(String.format("%42s\n", "Period: " + period));
        sb.append(String.format("%42s\n", "Reference ID: " + currentReferenceId));
        sb.append("=".repeat(80)).append("\n\n");
        
        switch (reportType) {
            case "Orders Report":
                generateOrdersReport(sb, dateCondition);
                break;
            case "Customer Report":
                generateCustomerReport(sb, dateCondition);
                break;
            case "Sales Performance":
                generateSalesPerformanceReport(sb, dateCondition);
                break;
            case "Top Products":
                generateTopProductsReport(sb, dateCondition);
                break;
            case "Revenue Analysis":
                generateRevenueAnalysisReport(sb, dateCondition);
                break;
            case "Complete Report":
                generateCompleteReport(sb, dateCondition);
                break;
        }
        
        sb.append("\n").append("=".repeat(80)).append("\n");
        sb.append(String.format("Report Generated: %s\n", 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        sb.append(String.format("Reference ID: %s\n", currentReferenceId));
        sb.append("Generated by: Head Admin\n");
        sb.append("=".repeat(80));
        
        return sb.toString();
    }
    
    private void generateOrdersReport(StringBuilder sb, String dateCondition) {
        sb.append("ORDERS SUMMARY REPORT\n\n");
        sb.append(String.format("%-5s %-20s %-20s %-8s %-10s %-12s %-10s\n", 
            "ID", "Customer", "Product", "Qty", "Price", "Total", "Status"));
        sb.append("-".repeat(85)).append("\n");
        
        String query = "SELECT id, customer_name, product_name, quantity, price, total_price, order_status " +
                      "FROM sales_orders " + dateCondition + " ORDER BY id DESC LIMIT 100";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            double totalRevenue = 0;
            int orderCount = 0;
            int delivered = 0, pending = 0, processing = 0, shipped = 0, cancelled = 0;
            
            while (rs.next()) {
                sb.append(String.format("%-5d %-20s %-20s %-8d ₱%-8.2f ₱%-10.2f %-10s\n",
                    rs.getInt("id"),
                    truncateString(rs.getString("customer_name"), 18),
                    truncateString(rs.getString("product_name"), 18),
                    rs.getInt("quantity"),
                    rs.getDouble("price"),
                    rs.getDouble("total_price"),
                    rs.getString("order_status")));
                
                totalRevenue += rs.getDouble("total_price");
                orderCount++;
                
                String status = rs.getString("order_status");
                switch (status) {
                    case "Delivered": delivered++; break;
                    case "Pending": pending++; break;
                    case "Processing": processing++; break;
                    case "Shipped": shipped++; break;
                    case "Cancelled": cancelled++; break;
                }
            }
            
            sb.append("\n").append("SUMMARY STATISTICS:\n");
            sb.append("-".repeat(40)).append("\n");
            sb.append(String.format("Total Orders: %d\n", orderCount));
            sb.append(String.format("Total Revenue: ₱%,.2f\n", totalRevenue));
            sb.append(String.format("Average Order Value: ₱%,.2f\n", orderCount > 0 ? totalRevenue / orderCount : 0));
            sb.append("\n").append("ORDER STATUS BREAKDOWN:\n");
            sb.append(String.format("  Delivered: %d (%.1f%%)\n", delivered, orderCount > 0 ? (delivered * 100.0 / orderCount) : 0));
            sb.append(String.format("  Shipped: %d (%.1f%%)\n", shipped, orderCount > 0 ? (shipped * 100.0 / orderCount) : 0));
            sb.append(String.format("  Processing: %d (%.1f%%)\n", processing, orderCount > 0 ? (processing * 100.0 / orderCount) : 0));
            sb.append(String.format("  Pending: %d (%.1f%%)\n", pending, orderCount > 0 ? (pending * 100.0 / orderCount) : 0));
            sb.append(String.format("  Cancelled: %d (%.1f%%)\n", cancelled, orderCount > 0 ? (cancelled * 100.0 / orderCount) : 0));
            
        } catch (SQLException e) {
            sb.append("Error loading orders: ").append(e.getMessage());
        }
    }
    
    private void generateCustomerReport(StringBuilder sb, String dateCondition) {
        sb.append("CUSTOMER ANALYSIS REPORT\n\n");
        sb.append(String.format("%-25s %-10s %-15s %-15s\n", 
            "Customer Name", "Orders", "Total Spent", "Average Order"));
        sb.append("-".repeat(65)).append("\n");
        
        String query = "SELECT customer_name, COUNT(*) as order_count, SUM(total_price) as total_spent, AVG(total_price) as avg_order " +
                       "FROM sales_orders " + dateCondition +
                       "GROUP BY customer_name ORDER BY total_spent DESC LIMIT 50";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            int totalCustomers = 0;
            double grandTotal = 0;
            
            while (rs.next()) {
                sb.append(String.format("%-25s %-10d ₱%,-13.2f ₱%,-13.2f\n",
                    truncateString(rs.getString("customer_name"), 23),
                    rs.getInt("order_count"),
                    rs.getDouble("total_spent"),
                    rs.getDouble("avg_order")));
                
                totalCustomers++;
                grandTotal += rs.getDouble("total_spent");
            }
            
            sb.append("\n").append("CUSTOMER INSIGHTS:\n");
            sb.append("-".repeat(40)).append("\n");
            sb.append(String.format("Total Unique Customers: %d\n", totalCustomers));
            sb.append(String.format("Total Customer Spend: ₱%,.2f\n", grandTotal));
            sb.append(String.format("Average Spend per Customer: ₱%,.2f\n", 
                totalCustomers > 0 ? grandTotal / totalCustomers : 0));
            
            // Top 5 Customers
            sb.append("\n").append("TOP 5 CUSTOMERS BY SPENDING:\n");
            sb.append("-".repeat(40)).append("\n");
            rs.beforeFirst();
            int rank = 1;
            while (rs.next() && rank <= 5) {
                sb.append(String.format("  %d. %s - ₱%,.2f (%d orders)\n",
                    rank++,
                    truncateString(rs.getString("customer_name"), 20),
                    rs.getDouble("total_spent"),
                    rs.getInt("order_count")));
            }
            
        } catch (SQLException e) {
            sb.append("Error loading customers: ").append(e.getMessage());
        }
    }
    
    private void generateSalesPerformanceReport(StringBuilder sb, String dateCondition) {
        sb.append("SALES PERFORMANCE REPORT\n\n");
        
        String groupBy = "DATE_FORMAT(order_date, '%Y-%m')";
        String query = "SELECT " + groupBy + " as period, COUNT(*) as orders, SUM(total_price) as revenue " +
                       "FROM sales_orders " + dateCondition +
                       "GROUP BY period ORDER BY period DESC LIMIT 12";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            sb.append(String.format("%-15s %-10s %-15s\n", "Period", "Orders", "Revenue"));
            sb.append("-".repeat(40)).append("\n");
            
            while (rs.next()) {
                sb.append(String.format("%-15s %-10d ₱%,-13.2f\n",
                    rs.getString("period"),
                    rs.getInt("orders"),
                    rs.getDouble("revenue")));
            }
            
        } catch (SQLException e) {
            sb.append("Error: ").append(e.getMessage());
        }
    }
    
    private void generateTopProductsReport(StringBuilder sb, String dateCondition) {
        sb.append("TOP SELLING PRODUCTS\n\n");
        sb.append(String.format("%-5s %-25s %-10s %-12s %-15s\n", 
            "Rank", "Product Name", "Qty Sold", "Orders", "Revenue"));
        sb.append("-".repeat(67)).append("\n");
        
        String query = "SELECT product_name, SUM(quantity) as total_quantity, COUNT(*) as order_count, SUM(total_price) as revenue " +
                       "FROM sales_orders " + dateCondition +
                       "GROUP BY product_name ORDER BY revenue DESC LIMIT 10";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            int rank = 1;
            double totalRevenue = 0;
            
            while (rs.next()) {
                sb.append(String.format("%-5d %-25s %-10d %-12d ₱%,-13.2f\n",
                    rank++,
                    truncateString(rs.getString("product_name"), 23),
                    rs.getInt("total_quantity"),
                    rs.getInt("order_count"),
                    rs.getDouble("revenue")));
                totalRevenue += rs.getDouble("revenue");
            }
            
            sb.append("\n").append("PRODUCT INSIGHTS:\n");
            sb.append("-".repeat(40)).append("\n");
            sb.append(String.format("Top 10 Products Revenue: ₱%,.2f\n", totalRevenue));
            
            String totalQuery = "SELECT SUM(total_price) as total FROM sales_orders " + dateCondition;
            Statement stmt2 = conn.createStatement();
            ResultSet rs2 = stmt2.executeQuery(totalQuery);
            if (rs2.next()) {
                double grandTotal = rs2.getDouble("total");
                if (grandTotal > 0) {
                    sb.append(String.format("Top 10 Products Contribution: %.1f%%\n", 
                        (totalRevenue / grandTotal) * 100));
                }
            }
            
        } catch (SQLException e) {
            sb.append("Error: ").append(e.getMessage());
        }
    }
    
    private void generateRevenueAnalysisReport(StringBuilder sb, String dateCondition) {
        sb.append("REVENUE ANALYSIS\n\n");
        
        String query = "SELECT SUM(total_price) as total, COUNT(*) as orders, AVG(total_price) as avg, " +
                       "MAX(total_price) as max_val, MIN(total_price) as min_val " +
                       "FROM sales_orders " + dateCondition;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            if (rs.next()) {
                sb.append("REVENUE OVERVIEW:\n");
                sb.append("-".repeat(40)).append("\n");
                sb.append(String.format("Total Revenue: ₱%,.2f\n", rs.getDouble("total")));
                sb.append(String.format("Total Orders: %d\n", rs.getInt("orders")));
                sb.append(String.format("Average Order Value: ₱%,.2f\n", rs.getDouble("avg")));
                sb.append(String.format("Highest Order: ₱%,.2f\n", rs.getDouble("max_val")));
                sb.append(String.format("Lowest Order: ₱%,.2f\n", rs.getDouble("min_val")));
            }
            
            sb.append("\n").append("REVENUE BY ORDER STATUS:\n");
            sb.append("-".repeat(40)).append("\n");
            String statusQuery = "SELECT order_status, COUNT(*) as orders, SUM(total_price) as revenue " +
                                "FROM sales_orders " + dateCondition + " GROUP BY order_status";
            ResultSet rs2 = stmt.executeQuery(statusQuery);
            while (rs2.next()) {
                sb.append(String.format("  %-12s: %3d orders - ₱%,.2f\n",
                    rs2.getString("order_status"),
                    rs2.getInt("orders"),
                    rs2.getDouble("revenue")));
            }
            
        } catch (SQLException e) {
            sb.append("Error: ").append(e.getMessage());
        }
    }
    
    private void generateCompleteReport(StringBuilder sb, String dateCondition) {
        sb.append("COMPLETE SALES REPORT\n\n");
        
        // Overview
        String query = "SELECT SUM(total_price) as total, COUNT(*) as orders, AVG(total_price) as avg " +
                       "FROM sales_orders " + dateCondition;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            if (rs.next()) {
                sb.append("1. OVERVIEW\n");
                sb.append("-".repeat(40)).append("\n");
                sb.append(String.format("Total Revenue: ₱%,.2f\n", rs.getDouble("total")));
                sb.append(String.format("Total Orders: %d\n", rs.getInt("orders")));
                sb.append(String.format("Average Order: ₱%,.2f\n\n", rs.getDouble("avg")));
            }
            
            // Top Products
            sb.append("2. TOP 5 PRODUCTS\n");
            sb.append("-".repeat(40)).append("\n");
            String productQuery = "SELECT product_name, SUM(quantity) as qty, SUM(total_price) as revenue " +
                                 "FROM sales_orders " + dateCondition + 
                                 "GROUP BY product_name ORDER BY revenue DESC LIMIT 5";
            ResultSet rs2 = stmt.executeQuery(productQuery);
            int rank = 1;
            while (rs2.next()) {
                sb.append(String.format("  %d. %s - %d units - ₱%,.2f\n",
                    rank++, rs2.getString("product_name"), rs2.getInt("qty"), rs2.getDouble("revenue")));
            }
            
            // Top Customers
            sb.append("\n3. TOP 5 CUSTOMERS\n");
            sb.append("-".repeat(40)).append("\n");
            String customerQuery = "SELECT customer_name, COUNT(*) as orders, SUM(total_price) as total " +
                                  "FROM sales_orders " + dateCondition +
                                  "GROUP BY customer_name ORDER BY total DESC LIMIT 5";
            ResultSet rs3 = stmt.executeQuery(customerQuery);
            rank = 1;
            while (rs3.next()) {
                sb.append(String.format("  %d. %s - %d orders - ₱%,.2f\n",
                    rank++, rs3.getString("customer_name"), rs3.getInt("orders"), rs3.getDouble("total")));
            }
            
            // Status Distribution
            sb.append("\n4. ORDER STATUS DISTRIBUTION\n");
            sb.append("-".repeat(40)).append("\n");
            String statusQuery = "SELECT order_status, COUNT(*) as count FROM sales_orders " + dateCondition + 
                                "GROUP BY order_status";
            ResultSet rs4 = stmt.executeQuery(statusQuery);
            while (rs4.next()) {
                sb.append(String.format("  %s: %d orders\n", rs4.getString("order_status"), rs4.getInt("count")));
            }
            
        } catch (SQLException e) {
            sb.append("Error: ").append(e.getMessage());
        }
    }
    
    private String getDateCondition(String period) {
        switch (period) {
            case "This Month":
                return "WHERE MONTH(order_date) = MONTH(CURDATE()) AND YEAR(order_date) = YEAR(CURDATE())";
            case "Last Month":
                return "WHERE MONTH(order_date) = MONTH(CURDATE() - INTERVAL 1 MONTH) AND YEAR(order_date) = YEAR(CURDATE() - INTERVAL 1 MONTH)";
            case "This Quarter":
                return "WHERE QUARTER(order_date) = QUARTER(CURDATE()) AND YEAR(order_date) = YEAR(CURDATE())";
            case "This Year":
                return "WHERE YEAR(order_date) = YEAR(CURDATE())";
            case "Last 30 Days":
                return "WHERE order_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)";
            default:
                return "";
        }
    }
    
    private String truncateString(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }
    
    private void exportReport() {
        if (currentReportContent == null || currentReportContent.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please generate a report first before exporting!", 
                "No Report", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String format = (String) formatCombo.getSelectedItem();
        String reportType = (String) reportTypeCombo.getSelectedItem();
        String period = (String) periodCombo.getSelectedItem();
        String fileName = "Sales_" + reportType.replace(" ", "_") + "_" + period.replace(" ", "_") + 
                          "_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + 
                          "_" + currentReferenceId;
        
        statusLabel.setText("Exporting as " + format + "...");
        
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                switch (format) {
                    case "PDF":
                        exportToPDF(fileName);
                        break;
                    case "CSV":
                        exportToCSV(fileName);
                        break;
                    case "Image (PNG)":
                        exportAsImage(fileName);
                        break;
                    case "Text":
                        exportToText(fileName);
                        break;
                }
                return null;
            }
            
            @Override
            protected void done() {
                statusLabel.setText("Export completed");
            }
        };
        worker.execute();
    }
    
    private void exportToPDF(String fileName) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Sales Report as PDF");
        
        String userHome = System.getProperty("user.home");
        File defaultDir = new File(userHome, "Desktop");
        if (!defaultDir.exists()) {
            defaultDir = new File(userHome, "Documents");
        }
        fileChooser.setCurrentDirectory(defaultDir);
        
        String defaultFileName = fileName + ".pdf";
        fileChooser.setSelectedFile(new File(defaultFileName));
        fileChooser.setFileFilter(new FileNameExtensionFilter("PDF Files (*.pdf)", "pdf"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".pdf")) {
                filePath += ".pdf";
            }
            
            final String finalFilePath = filePath;
            
            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    createPDFReport(finalFilePath, currentReportContent);
                    return null;
                }
                
                @Override
                protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(SalesAnalyticsPanel.this, 
                            "Report exported successfully as PDF to:\n" + finalFilePath, 
                            "Export Successful", 
                            JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(SalesAnalyticsPanel.this, 
                            "Error exporting to PDF: " + e.getMessage(), 
                            "Export Error", 
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }
    
    private void exportToCSV(String fileName) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Sales Report as CSV");
        
        String userHome = System.getProperty("user.home");
        File defaultDir = new File(userHome, "Desktop");
        if (!defaultDir.exists()) {
            defaultDir = new File(userHome, "Documents");
        }
        fileChooser.setCurrentDirectory(defaultDir);
        
        String defaultFileName = fileName + ".csv";
        fileChooser.setSelectedFile(new File(defaultFileName));
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".csv")) {
                filePath += ".csv";
            }
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
                writer.print(currentReportContent);
                JOptionPane.showMessageDialog(this, 
                    "Report exported successfully as CSV to:\n" + filePath, 
                    "Export Successful", 
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Error exporting to CSV: " + e.getMessage(), 
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void exportToText(String fileName) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Sales Report as Text");
        
        String userHome = System.getProperty("user.home");
        File defaultDir = new File(userHome, "Desktop");
        if (!defaultDir.exists()) {
            defaultDir = new File(userHome, "Documents");
        }
        fileChooser.setCurrentDirectory(defaultDir);
        
        String defaultFileName = fileName + ".txt";
        fileChooser.setSelectedFile(new File(defaultFileName));
        fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".txt")) {
                filePath += ".txt";
            }
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
                writer.print(currentReportContent);
                JOptionPane.showMessageDialog(this, 
                    "Report exported successfully as Text to:\n" + filePath, 
                    "Export Successful", 
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Error exporting to Text: " + e.getMessage(), 
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void exportAsImage(String fileName) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Sales Report as Image");
        
        String userHome = System.getProperty("user.home");
        File defaultDir = new File(userHome, "Desktop");
        if (!defaultDir.exists()) {
            defaultDir = new File(userHome, "Documents");
        }
        fileChooser.setCurrentDirectory(defaultDir);
        
        String defaultFileName = fileName + ".png";
        fileChooser.setSelectedFile(new File(defaultFileName));
        fileChooser.setFileFilter(new FileNameExtensionFilter("PNG Images (*.png)", "png"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".png")) {
                filePath += ".png";
            }
            
            final String finalFilePath = filePath;
            
            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    createImageReport(finalFilePath, currentReportContent);
                    return null;
                }
                
                @Override
                protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(SalesAnalyticsPanel.this, 
                            "Report exported successfully as PNG image to:\n" + finalFilePath, 
                            "Export Successful", 
                            JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(SalesAnalyticsPanel.this, 
                            "Error exporting to image: " + e.getMessage(), 
                            "Export Error", 
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }
    
    private void createPDFReport(String filePath, String content) throws Exception {
        try {
            com.itextpdf.text.Document document = new com.itextpdf.text.Document(com.itextpdf.text.PageSize.A4.rotate());
            com.itextpdf.text.pdf.PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();
            
            com.itextpdf.text.Font titleFont = com.itextpdf.text.FontFactory.getFont(com.itextpdf.text.FontFactory.HELVETICA_BOLD, 16);
            com.itextpdf.text.Paragraph title = new com.itextpdf.text.Paragraph("AXIS Sales Analytics Report", titleFont);
            title.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            document.add(title);
            
            document.add(new com.itextpdf.text.Paragraph(" "));
            document.add(new com.itextpdf.text.Paragraph("Generated: " + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))));
            document.add(new com.itextpdf.text.Paragraph("Reference ID: " + currentReferenceId));
            document.add(new com.itextpdf.text.Paragraph(" "));
            
            com.itextpdf.text.Font contentFont = com.itextpdf.text.FontFactory.getFont(com.itextpdf.text.FontFactory.COURIER, 8);
            String[] lines = content.split("\n");
            
            for (String line : lines) {
                com.itextpdf.text.Paragraph para = new com.itextpdf.text.Paragraph(line, contentFont);
                para.setSpacingAfter(2);
                document.add(para);
            }
            
            document.close();
            
        } catch (Exception e) {
            throw new Exception("Error creating PDF: " + e.getMessage(), e);
        }
    }
    
    private void createImageReport(String filePath, String content) throws Exception {
        try {
            JTextArea tempTextArea = new JTextArea(content);
            tempTextArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
            tempTextArea.setMargin(new Insets(15, 15, 15, 15));
            tempTextArea.setBackground(Color.WHITE);
            tempTextArea.setForeground(Color.BLACK);
            
            FontMetrics fm = tempTextArea.getFontMetrics(tempTextArea.getFont());
            String[] lines = content.split("\n");
            int maxWidth = 0;
            for (String line : lines) {
                int width = fm.stringWidth(line);
                if (width > maxWidth) maxWidth = width;
            }
            
            int lineHeight = fm.getHeight();
            int height = lines.length * lineHeight + 30;
            int width = maxWidth + 30;
            
            width = Math.max(width, 800);
            height = Math.max(height, 400);
            
            tempTextArea.setSize(width, height);
            
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = image.createGraphics();
            
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, width, height);
            
            tempTextArea.paint(g2d);
            
            g2d.setColor(new Color(100, 100, 100));
            g2d.drawRect(0, 0, width - 1, height - 1);
            
            g2d.dispose();
            
            File outputFile = new File(filePath);
            File parentDir = outputFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            ImageIO.write(image, "png", outputFile);
            
        } catch (Exception e) {
            throw new Exception("Error creating image: " + e.getMessage(), e);
        }
    }
    
    public void refreshAnalytics() {
        reportArea.setText("");
        currentReportContent = null;
        generateReferenceId();
        statusLabel.setText("Ready");
    }
}
