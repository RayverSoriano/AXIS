// InventoryReportPanel.java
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

public class InventoryReportPanel extends JPanel {
    private JTextArea reportArea;
    private JComboBox<String> reportTypeCombo;
    private JComboBox<String> periodCombo;
    private JComboBox<String> formatCombo;
    private JTextField referenceIdField;
    private String currentReportContent;
    private JLabel statusLabel;
    private String currentReferenceId;
    
    private final Color PRIMARY_COLOR = new Color(67, 97, 238);
    private final Color PURPLE_COLOR = new Color(155, 89, 182);
    private final Color LIGHT_BG = new Color(249, 250, 251);
    
    public InventoryReportPanel() {
        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        initComponents();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(LIGHT_BG);
        
        // Title
        JLabel titleLabel = new JLabel("Inventory Reports & Analytics");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Generate Panel
        JPanel generatePanel = createGeneratePanel();
        
        // Report Review Panel
        JPanel reviewPanel = createReviewPanel();
        
        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setBackground(LIGHT_BG);
        centerPanel.add(generatePanel, BorderLayout.NORTH);
        centerPanel.add(reviewPanel, BorderLayout.CENTER);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);
        
        generateReferenceId();
    }
    
    private void generateReferenceId() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        currentReferenceId = "INV-" + datePart + "-" + randomPart;
        if (referenceIdField != null) {
            referenceIdField.setText(currentReferenceId);
        }
    }
    
    private void updateReferenceId() {
        String reportType = (String) reportTypeCombo.getSelectedItem();
        String period = (String) periodCombo.getSelectedItem();
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String typeCode = "";
        
        switch (reportType) {
            case "Stock Summary":
                typeCode = "STK";
                break;
            case "Low Stock Alert":
                typeCode = "LOW";
                break;
            case "Inventory Value":
                typeCode = "VAL";
                break;
            case "Product Performance":
                typeCode = "PRF";
                break;
            case "Complete Report":
                typeCode = "ALL";
                break;
            default:
                typeCode = "INV";
        }
        
        String periodCode = "";
        switch (period) {
            case "This Month":
                periodCode = "TM";
                break;
            case "Last Month":
                periodCode = "LM";
                break;
            case "This Year":
                periodCode = "TY";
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
        
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // ROW 0: Report Type, Period, Generate Report Button
        gbc.gridy = 0;
        
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel typeLabel = new JLabel("Report Type:");
        typeLabel.setPreferredSize(new Dimension(100, 25));
        topPanel.add(typeLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.3;
        String[] reportTypes = {"Stock Summary", "Low Stock Alert", "Inventory Value", "Product Performance", "Complete Report"};
        reportTypeCombo = new JComboBox<>(reportTypes);
        reportTypeCombo.setPreferredSize(new Dimension(200, 32));
        reportTypeCombo.addActionListener(e -> updateReferenceId());
        topPanel.add(reportTypeCombo, gbc);
        
        gbc.gridx = 2;
        gbc.weightx = 0;
        JLabel periodLabel = new JLabel("Period:");
        periodLabel.setPreferredSize(new Dimension(60, 25));
        topPanel.add(periodLabel, gbc);
        
        gbc.gridx = 3;
        gbc.weightx = 0.2;
        String[] periods = {"All Time", "This Month", "Last Month", "This Year"};
        periodCombo = new JComboBox<>(periods);
        periodCombo.setPreferredSize(new Dimension(140, 32));
        periodCombo.addActionListener(e -> updateReferenceId());
        topPanel.add(periodCombo, gbc);
        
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
        
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel exportLabel = new JLabel("Export as:");
        exportLabel.setPreferredSize(new Dimension(100, 25));
        topPanel.add(exportLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.3;
        String[] formats = {"PDF", "Image (PNG)", "CSV", "Text"};
        formatCombo = new JComboBox<>(formats);
        formatCombo.setPreferredSize(new Dimension(140, 32));
        topPanel.add(formatCombo, gbc);
        
        gbc.gridx = 2;
        gbc.weightx = 0;
        JLabel refLabel = new JLabel("Reference ID:");
        refLabel.setPreferredSize(new Dimension(90, 25));
        topPanel.add(refLabel, gbc);
        
        gbc.gridx = 3;
        gbc.weightx = 0.2;
        referenceIdField = new JTextField();
        referenceIdField.setPreferredSize(new Dimension(180, 32));
        referenceIdField.setEditable(false);
        referenceIdField.setBackground(new Color(245, 245, 245));
        referenceIdField.setFont(new Font("Segoe UI", Font.BOLD, 12));
        referenceIdField.setForeground(new Color(52, 73, 94));
        referenceIdField.setHorizontalAlignment(JTextField.CENTER);
        topPanel.add(referenceIdField, gbc);
        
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
        String reportType = (String) reportTypeCombo.getSelectedItem();
        String period = (String) periodCombo.getSelectedItem();
        
        statusLabel.setText("Generating " + reportType + "...");
        
        updateReferenceId();
        
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return buildReport(reportType, period);
            }
            
            @Override
            protected void done() {
                try {
                    currentReportContent = get();
                    reportArea.setText(currentReportContent);
                    reportArea.setCaretPosition(0);
                    statusLabel.setText("Report generated successfully - Reference ID: " + currentReferenceId);
                    JOptionPane.showMessageDialog(InventoryReportPanel.this, 
                        "Report generated successfully!\nReference ID: " + currentReferenceId,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    statusLabel.setText("Error: " + e.getMessage());
                    JOptionPane.showMessageDialog(InventoryReportPanel.this, 
                        "Error generating report: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private String buildReport(String reportType, String period) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("=".repeat(80)).append("\n");
        sb.append(String.format("%40s\n", "INVENTORY REPORT"));
        sb.append(String.format("%42s\n", reportType));
        sb.append(String.format("%42s\n", "Period: " + period));
        sb.append(String.format("%42s\n", "Reference ID: " + currentReferenceId));
        sb.append("=".repeat(80)).append("\n\n");
        
        switch (reportType) {
            case "Stock Summary":
                generateStockSummary(sb);
                break;
            case "Low Stock Alert":
                generateLowStockAlert(sb);
                break;
            case "Inventory Value":
                generateInventoryValue(sb);
                break;
            case "Product Performance":
                generateProductPerformance(sb, period);
                break;
            case "Complete Report":
                generateCompleteReport(sb, period);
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
    
    private void generateStockSummary(StringBuilder sb) {
        sb.append("STOCK SUMMARY\n\n");
        sb.append(String.format("%-5s %-25s %-15s %-10s %-12s\n", 
            "ID", "Product Name", "Category", "Stock", "Status"));
        sb.append("-".repeat(67)).append("\n");
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, product_name, category, stock FROM products ORDER BY stock ASC");
            
            int totalItems = 0;
            int lowStock = 0;
            
            while (rs.next()) {
                int stock = rs.getInt("stock");
                String status = stock < 20 ? "⚠️ LOW STOCK" : (stock < 50 ? "⚠️ Moderate" : "✓ Healthy");
                if (stock < 20) lowStock++;
                totalItems += stock;
                
                sb.append(String.format("%-5d %-25s %-15s %-10d %-12s\n",
                    rs.getInt("id"),
                    truncateString(rs.getString("product_name"), 23),
                    rs.getString("category"),
                    stock,
                    status));
            }
            
            sb.append("\n").append("SUMMARY:\n");
            sb.append("-".repeat(40)).append("\n");
            sb.append(String.format("Total Products: %d\n", getProductCount()));
            sb.append(String.format("Total Inventory Items: %d\n", totalItems));
            sb.append(String.format("Low Stock Products (<20): %d\n", lowStock));
            sb.append(String.format("Average Stock per Product: %.1f\n", 
                getProductCount() > 0 ? (double) totalItems / getProductCount() : 0));
            
        } catch (SQLException e) {
            sb.append("Error: ").append(e.getMessage());
        }
    }
    
    private void generateLowStockAlert(StringBuilder sb) {
        sb.append("LOW STOCK ALERT\n");
        sb.append("Products with stock below 20\n\n");
        sb.append(String.format("%-5s %-25s %-15s %-10s %-12s\n", 
            "ID", "Product Name", "Category", "Stock", "Reorder Status"));
        sb.append("-".repeat(67)).append("\n");
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, product_name, category, stock FROM products WHERE stock < 20 ORDER BY stock ASC");
            
            boolean hasLowStock = false;
            while (rs.next()) {
                hasLowStock = true;
                int stock = rs.getInt("stock");
                String reorderStatus = stock <= 5 ? "URGENT REORDER" : (stock <= 10 ? "REORDER SOON" : "Monitor");
                
                sb.append(String.format("%-5d %-25s %-15s %-10d %-12s\n",
                    rs.getInt("id"),
                    truncateString(rs.getString("product_name"), 23),
                    rs.getString("category"),
                    stock,
                    reorderStatus));
            }
            
            if (!hasLowStock) {
                sb.append("No products with low stock found.\n");
            }
            
            sb.append("\n").append("RECOMMENDATIONS:\n");
            sb.append("-".repeat(40)).append("\n");
            sb.append("• Review products with stock below 10 immediately\n");
            sb.append("• Place orders for products with 'URGENT REORDER' status\n");
            sb.append("• Consider safety stock levels for frequently sold items\n");
            
        } catch (SQLException e) {
            sb.append("Error: ").append(e.getMessage());
        }
    }
    
    private void generateInventoryValue(StringBuilder sb) {
        sb.append("INVENTORY VALUATION\n\n");
        sb.append(String.format("%-5s %-25s %-10s %-12s %-15s\n", 
            "ID", "Product Name", "Stock", "Unit Price", "Total Value"));
        sb.append("-".repeat(67)).append("\n");
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, product_name, stock, price FROM products ORDER BY (stock * price) DESC");
            
            double grandTotal = 0;
            
            while (rs.next()) {
                int stock = rs.getInt("stock");
                double price = rs.getDouble("price");
                double totalValue = stock * price;
                grandTotal += totalValue;
                
                sb.append(String.format("%-5d %-25s %-10d ₱%,-11.2f ₱%,-13.2f\n",
                    rs.getInt("id"),
                    truncateString(rs.getString("product_name"), 23),
                    stock,
                    price,
                    totalValue));
            }
            
            sb.append("\n").append("VALUATION SUMMARY:\n");
            sb.append("-".repeat(40)).append("\n");
            sb.append(String.format("Total Inventory Value: ₱%,.2f\n", grandTotal));
            sb.append(String.format("Number of Products: %d\n", getProductCount()));
            sb.append(String.format("Average Product Value: ₱%,.2f\n", 
                getProductCount() > 0 ? grandTotal / getProductCount() : 0));
            
            sb.append("\n").append("VALUE BY CATEGORY:\n");
            sb.append("-".repeat(40)).append("\n");
            ResultSet rs2 = stmt.executeQuery(
                "SELECT category, SUM(stock * price) as total_value FROM products GROUP BY category ORDER BY total_value DESC");
            while (rs2.next()) {
                sb.append(String.format("  %s: ₱%,.2f\n", rs2.getString("category"), rs2.getDouble("total_value")));
            }
            
        } catch (SQLException e) {
            sb.append("Error: ").append(e.getMessage());
        }
    }
    
    private void generateProductPerformance(StringBuilder sb, String period) {
        sb.append("PRODUCT SALES PERFORMANCE\n");
        sb.append("Period: ").append(period).append("\n\n");
        sb.append(String.format("%-5s %-25s %-10s %-15s %-12s\n", 
            "Rank", "Product Name", "Units Sold", "Total Revenue", "Stock Left"));
        sb.append("-".repeat(67)).append("\n");
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String dateCondition = getDateCondition(period);
            String query = "SELECT p.id, p.product_name, p.stock, " +
                          "COALESCE(SUM(s.quantity), 0) as units_sold, " +
                          "COALESCE(SUM(s.total_price), 0) as revenue " +
                          "FROM products p " +
                          "LEFT JOIN sales s ON p.id = s.product_id " +
                          dateCondition +
                          "GROUP BY p.id, p.product_name, p.stock " +
                          "ORDER BY revenue DESC";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            int rank = 1;
            while (rs.next() && rank <= 20) {
                sb.append(String.format("%-5d %-25s %-10d ₱%,-13.2f %-12d\n",
                    rank++,
                    truncateString(rs.getString("product_name"), 23),
                    rs.getInt("units_sold"),
                    rs.getDouble("revenue"),
                    rs.getInt("stock")));
            }
            
        } catch (SQLException e) {
            sb.append("Error: ").append(e.getMessage());
        }
    }
    
    private void generateCompleteReport(StringBuilder sb, String period) {
        sb.append("COMPLETE INVENTORY REPORT\n\n");
        
        sb.append("1. STOCK SUMMARY\n");
        sb.append("-".repeat(40)).append("\n");
        generateStockSummary(sb);
        
        sb.append("\n\n");
        
        sb.append("2. LOW STOCK ITEMS\n");
        sb.append("-".repeat(40)).append("\n");
        generateLowStockAlert(sb);
        
        sb.append("\n\n");
        
        sb.append("3. INVENTORY VALUE\n");
        sb.append("-".repeat(40)).append("\n");
        generateInventoryValue(sb);
        
        sb.append("\n\n");
        
        sb.append("4. TOP PERFORMING PRODUCTS\n");
        sb.append("-".repeat(40)).append("\n");
        generateProductPerformance(sb, period);
    }
    
    private String getDateCondition(String period) {
        switch (period) {
            case "This Month":
                return "WHERE MONTH(s.date) = MONTH(CURDATE()) AND YEAR(s.date) = YEAR(CURDATE())";
            case "Last Month":
                return "WHERE MONTH(s.date) = MONTH(CURDATE() - INTERVAL 1 MONTH) AND YEAR(s.date) = YEAR(CURDATE() - INTERVAL 1 MONTH)";
            case "This Year":
                return "WHERE YEAR(s.date) = YEAR(CURDATE())";
            default:
                return "";
        }
    }
    
    private int getProductCount() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM products");
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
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
        String fileName = "Inventory_" + reportType.replace(" ", "_") + "_" + period.replace(" ", "_") + 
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
                    case "Text":
                        exportToText(fileName);
                        break;
                    case "Image (PNG)":
                        exportAsImage(fileName);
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
        fileChooser.setDialogTitle("Save Inventory Report as PDF");
        
        String userHome = System.getProperty("user.home");
        File defaultDir = new File(userHome, "Desktop");
        if (!defaultDir.exists()) {
            defaultDir = new File(userHome, "Documents");
        }
        fileChooser.setCurrentDirectory(defaultDir);
        
        String defaultFileName = fileName + ".pdf";
        fileChooser.setSelectedFile(new File(defaultFileName));
        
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
                        JOptionPane.showMessageDialog(InventoryReportPanel.this, 
                            "Report exported successfully as PDF to:\n" + finalFilePath, 
                            "Export Successful", 
                            JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(InventoryReportPanel.this, 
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
        fileChooser.setDialogTitle("Save Inventory Report as CSV");
        
        String userHome = System.getProperty("user.home");
        File defaultDir = new File(userHome, "Desktop");
        if (!defaultDir.exists()) {
            defaultDir = new File(userHome, "Documents");
        }
        fileChooser.setCurrentDirectory(defaultDir);
        
        String defaultFileName = fileName + ".csv";
        fileChooser.setSelectedFile(new File(defaultFileName));
        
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
        fileChooser.setDialogTitle("Save Inventory Report as Text");
        
        String userHome = System.getProperty("user.home");
        File defaultDir = new File(userHome, "Desktop");
        if (!defaultDir.exists()) {
            defaultDir = new File(userHome, "Documents");
        }
        fileChooser.setCurrentDirectory(defaultDir);
        
        String defaultFileName = fileName + ".txt";
        fileChooser.setSelectedFile(new File(defaultFileName));
        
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
        fileChooser.setDialogTitle("Save Inventory Report as Image");
        
        String userHome = System.getProperty("user.home");
        File defaultDir = new File(userHome, "Desktop");
        if (!defaultDir.exists()) {
            defaultDir = new File(userHome, "Documents");
        }
        fileChooser.setCurrentDirectory(defaultDir);
        
        String defaultFileName = fileName + ".png";
        fileChooser.setSelectedFile(new File(defaultFileName));
        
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
                        JOptionPane.showMessageDialog(InventoryReportPanel.this, 
                            "Report exported successfully as PNG image to:\n" + finalFilePath, 
                            "Export Successful", 
                            JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(InventoryReportPanel.this, 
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
            com.itextpdf.text.Paragraph title = new com.itextpdf.text.Paragraph("AXIS Inventory Report", titleFont);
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
    
    public void refreshReport() {
        if (reportArea != null) {
            reportArea.setText("");
        }
        currentReportContent = null;
        generateReferenceId();
        statusLabel.setText("Ready");
    }
}
