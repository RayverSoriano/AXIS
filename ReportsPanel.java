// ReportsPanel.java - Updated with Period and Reference ID
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.FontMetrics;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.PrintWriter;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class ReportsPanel extends JPanel {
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
    
    public ReportsPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        initComponents();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Financial Reports");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        JPanel generatePanel = createGeneratePanel();
        JPanel reviewPanel = createReviewPanel();
        
        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(generatePanel, BorderLayout.NORTH);
        centerPanel.add(reviewPanel, BorderLayout.CENTER);
        
        mainPanel.add(titleLabel, BorderLayout.NORTH);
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
        // Format: FIN-YYYYMMDD-XXXX (e.g., FIN-20241215-A3B9)
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        currentReferenceId = "FIN-" + datePart + "-" + randomPart;
        if (referenceIdField != null) {
            referenceIdField.setText(currentReferenceId);
        }
    }
    
    private void updateReferenceId() {
        // Generate new reference ID when report type or period changes
        String reportType = (String) reportTypeCombo.getSelectedItem();
        String period = (String) periodCombo.getSelectedItem();
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String typeCode = "";
        
        // Create code based on report type
        switch (reportType) {
            case "Income Statement":
                typeCode = "INC";
                break;
            case "Budget Sheet":
                typeCode = "BUD";
                break;
            case "Cash Flow":
                typeCode = "CFL";
                break;
            case "Expense Report":
                typeCode = "EXP";
                break;
            case "Budget vs Actual":
                typeCode = "BVA";
                break;
            default:
                typeCode = "FIN";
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
        
        // Use GridBagLayout for better control (same layout as SalesAnalyticsPanel)
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // ROW 0: Report Type, Period, Generate Report Button
        gbc.gridy = 0;
        
        // Report Type Label
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel typeLabel = new JLabel("Report Type:");
        typeLabel.setPreferredSize(new Dimension(100, 25));
        topPanel.add(typeLabel, gbc);
        
        // Report Type Combo
        gbc.gridx = 1;
        gbc.weightx = 0.3;
        String[] reportTypes = {"Income Statement", "Budget Sheet", "Cash Flow", "Expense Report", "Budget vs Actual"};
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
        String[] formats = {"PDF", "Image", "CSV", "Text"};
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
        String reportType = (String) reportTypeCombo.getSelectedItem();
        String period = (String) periodCombo.getSelectedItem();
        String dateCondition = getDateCondition(period);
        
        statusLabel.setText("Generating " + reportType + "...");
        
        // Generate a fresh reference ID for this report
        updateReferenceId();
        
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
                    JOptionPane.showMessageDialog(ReportsPanel.this, 
                        "Report generated successfully!\nReference ID: " + currentReferenceId,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    statusLabel.setText("Error: " + e.getMessage());
                    JOptionPane.showMessageDialog(ReportsPanel.this, 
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
        sb.append(String.format("%40s\n", "AXIS FINANCIAL REPORT"));
        sb.append(String.format("%42s\n", reportType));
        sb.append(String.format("%42s\n", "Period: " + period));
        sb.append(String.format("%42s\n", "Reference ID: " + currentReferenceId));
        sb.append("=".repeat(80)).append("\n\n");
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            
            switch (reportType) {
                case "Income Statement":
                    sb.append(generateIncomeStatement(stmt, dateCondition, period));
                    break;
                case "Expense Report":
                    sb.append(generateExpenseReport(stmt, dateCondition, period));
                    break;
                case "Budget vs Actual":
                    sb.append(generateBudgetReport(stmt, dateCondition, period));
                    break;
                case "Cash Flow":
                    sb.append(generateCashFlowReport(stmt, dateCondition, period));
                    break;
                case "Budget Sheet":
                    sb.append(generateBudgetSheet(stmt, dateCondition, period));
                    break;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            sb.append("Error generating report: ").append(e.getMessage());
        }
        
        sb.append("\n").append("=".repeat(80)).append("\n");
        sb.append(String.format("Report Generated: %s\n", 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        sb.append(String.format("Reference ID: %s\n", currentReferenceId));
        sb.append("Generated by: Head Admin\n");
        sb.append("=".repeat(80));
        
        return sb.toString();
    }
    
    private String getDateCondition(String period) {
        switch (period) {
            case "This Month":
                return "AND MONTH(transaction_date) = MONTH(CURDATE()) AND YEAR(transaction_date) = YEAR(CURDATE())";
            case "Last Month":
                return "AND MONTH(transaction_date) = MONTH(CURDATE() - INTERVAL 1 MONTH) AND YEAR(transaction_date) = YEAR(CURDATE() - INTERVAL 1 MONTH)";
            case "This Quarter":
                return "AND QUARTER(transaction_date) = QUARTER(CURDATE()) AND YEAR(transaction_date) = YEAR(CURDATE())";
            case "This Year":
                return "AND YEAR(transaction_date) = YEAR(CURDATE())";
            case "Last 30 Days":
                return "AND transaction_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)";
            default:
                return "";
        }
    }
    
    private String generateIncomeStatement(Statement stmt, String dateCondition, String period) throws SQLException {
        StringBuilder sb = new StringBuilder();
        
        String query = "SELECT COALESCE(SUM(amount), 0) as total FROM transactions WHERE type = 'Income' " + dateCondition;
        ResultSet rs = stmt.executeQuery(query);
        rs.next();
        double totalIncome = rs.getDouble("total");
        
        query = "SELECT COALESCE(SUM(amount), 0) as total FROM transactions WHERE type = 'Expense' " + dateCondition;
        rs = stmt.executeQuery(query);
        rs.next();
        double totalExpense = rs.getDouble("total");
        
        sb.append("INCOME STATEMENT\n");
        sb.append("For Period: ").append(period).append("\n\n");
        sb.append("INCOME:\n");
        sb.append(String.format("  Total Income: ₱%,.2f\n", totalIncome));
        sb.append("\nEXPENSES:\n");
        sb.append(String.format("  Total Expenses: ₱%,.2f\n", totalExpense));
        sb.append("\n").append("-".repeat(40)).append("\n");
        sb.append(String.format("NET INCOME: ₱%,.2f\n", totalIncome - totalExpense));
        
        if (totalIncome > 0) {
            double margin = ((totalIncome - totalExpense) / totalIncome) * 100;
            sb.append(String.format("Net Profit Margin: %.2f%%\n", margin));
        }
        
        return sb.toString();
    }
    
    private String generateExpenseReport(Statement stmt, String dateCondition, String period) throws SQLException {
        StringBuilder sb = new StringBuilder();
        
        sb.append("EXPENSE REPORT\n");
        sb.append("By Category\n");
        sb.append("Period: ").append(period).append("\n\n");
        
        String query = "SELECT " +
                      "CASE " +
                      "  WHEN description LIKE 'Raw Materials%' THEN 'Raw Materials' " +
                      "  WHEN description LIKE 'Labor%' THEN 'Labor' " +
                      "  WHEN description LIKE 'Utilities%' THEN 'Utilities' " +
                      "  WHEN description LIKE 'Maintenance%' THEN 'Maintenance' " +
                      "  ELSE 'Other' " +
                      "END as category, " +
                      "COUNT(*) as count, " +
                      "SUM(amount) as total " +
                      "FROM transactions " +
                      "WHERE type = 'Expense' " + dateCondition +
                      "GROUP BY category " +
                      "ORDER BY total DESC";
        
        ResultSet rs = stmt.executeQuery(query);
        
        sb.append(String.format("%-20s %-10s %15s\n", "Category", "Transactions", "Amount"));
        sb.append("-".repeat(50)).append("\n");
        
        double grandTotal = 0;
        while (rs.next()) {
            String category = rs.getString("category");
            int count = rs.getInt("count");
            double total = rs.getDouble("total");
            grandTotal += total;
            
            sb.append(String.format("%-20s %-10d ₱%,12.2f\n", category, count, total));
        }
        
        sb.append("-".repeat(50)).append("\n");
        sb.append(String.format("%-20s %-10s ₱%,12.2f\n", "TOTAL", "", grandTotal));
        
        return sb.toString();
    }
    
    private String generateBudgetReport(Statement stmt, String dateCondition, String period) throws SQLException {
        StringBuilder sb = new StringBuilder();
        
        sb.append("BUDGET VS ACTUAL REPORT\n");
        sb.append("Period: ").append(period).append("\n\n");
        
        double monthlyBudget = getBudgetFromSettings("Monthly");
        
        String query = "SELECT COALESCE(SUM(amount), 0) as total FROM transactions WHERE type = 'Expense' " + dateCondition;
        ResultSet rs = stmt.executeQuery(query);
        rs.next();
        double actualExpenses = rs.getDouble("total");
        
        double variance = monthlyBudget - actualExpenses;
        double percentUsed = monthlyBudget > 0 ? (actualExpenses / monthlyBudget) * 100 : 0;
        
        sb.append(String.format("%-20s %15s %15s %15s %10s\n", "Category", "Budget", "Actual", "Variance", "% Used"));
        sb.append("-".repeat(75)).append("\n");
        sb.append(String.format("%-20s ₱%,12.2f ₱%,12.2f ₱%,12.2f %8.1f%%\n", 
            "Monthly Budget", monthlyBudget, actualExpenses, variance, percentUsed));
        
        if (percentUsed > 100) {
            sb.append("\n⚠️ WARNING: Expenses exceed budget by ₱").append(String.format("%,.2f", variance * -1)).append("\n");
        } else if (percentUsed > 90) {
            sb.append("\n⚠️ CAUTION: Expenses are at ").append(String.format("%.1f%%", percentUsed)).append(" of budget\n");
        } else {
            sb.append("\n✓ Budget is on track (").append(String.format("%.1f%%", percentUsed)).append(" used)\n");
        }
        
        return sb.toString();
    }
    
    private String generateCashFlowReport(Statement stmt, String dateCondition, String period) throws SQLException {
        StringBuilder sb = new StringBuilder();
        
        sb.append("CASH FLOW REPORT\n");
        sb.append("Period: ").append(period).append("\n\n");
        
        String query = "SELECT " +
                      "SUM(CASE WHEN type = 'Income' THEN amount ELSE 0 END) as inflows, " +
                      "SUM(CASE WHEN type = 'Expense' THEN amount ELSE 0 END) as outflows " +
                      "FROM transactions WHERE 1=1 " + dateCondition;
        
        ResultSet rs = stmt.executeQuery(query);
        
        rs.next();
        double inflows = rs.getDouble("inflows");
        double outflows = rs.getDouble("outflows");
        double netCashFlow = inflows - outflows;
        
        sb.append(String.format("CASH INFLOWS:  ₱%,.2f\n", inflows));
        sb.append(String.format("CASH OUTFLOWS: ₱%,.2f\n", outflows));
        sb.append("-".repeat(40)).append("\n");
        sb.append(String.format("NET CASH FLOW: ₱%,.2f\n", netCashFlow));
        
        if (netCashFlow > 0) {
            sb.append("\n✓ Positive cash flow - Good liquidity position\n");
        } else if (netCashFlow < 0) {
            sb.append("\n⚠️ Negative cash flow - Monitor closely\n");
        }
        
        return sb.toString();
    }
    
    private String generateBudgetSheet(Statement stmt, String dateCondition, String period) throws SQLException {
        StringBuilder sb = new StringBuilder();
        
        sb.append("BUDGET SHEET\n");
        sb.append("Budget Overview\n");
        sb.append("Period: ").append(period).append("\n\n");
        
        double monthlyBudget = getBudgetFromSettings("Monthly");
        double quarterlyBudget = getBudgetFromSettings("Quarterly");
        double annualBudget = getBudgetFromSettings("Annual");
        
        String monthlyCondition = dateCondition.isEmpty() ? "" : dateCondition;
        String monthlyQuery = "SELECT COALESCE(SUM(amount), 0) as total FROM transactions WHERE type = 'Expense' " + monthlyCondition;
        ResultSet rs = stmt.executeQuery(monthlyQuery);
        rs.next();
        double monthlyActual = rs.getDouble("total");
        
        String quarterlyCondition = dateCondition.contains("QUARTER") ? dateCondition : 
            "AND QUARTER(transaction_date) = QUARTER(CURDATE()) AND YEAR(transaction_date) = YEAR(CURDATE())";
        rs = stmt.executeQuery("SELECT COALESCE(SUM(amount), 0) as total FROM transactions WHERE type = 'Expense' " + quarterlyCondition);
        rs.next();
        double quarterlyActual = rs.getDouble("total");
        
        String annualCondition = dateCondition.contains("YEAR") ? dateCondition : 
            "AND YEAR(transaction_date) = YEAR(CURDATE())";
        rs = stmt.executeQuery("SELECT COALESCE(SUM(amount), 0) as total FROM transactions WHERE type = 'Expense' " + annualCondition);
        rs.next();
        double annualActual = rs.getDouble("total");
        
        sb.append(String.format("%-20s %15s %15s %15s %10s\n", "Period", "Budget", "Actual", "Remaining", "% Used"));
        sb.append("-".repeat(75)).append("\n");
        
        double monthlyRemaining = monthlyBudget - monthlyActual;
        double monthlyPercent = monthlyBudget > 0 ? (monthlyActual / monthlyBudget) * 100 : 0;
        sb.append(String.format("%-20s ₱%,12.2f ₱%,12.2f ₱%,12.2f %8.1f%%\n", 
            "Monthly", monthlyBudget, monthlyActual, monthlyRemaining, monthlyPercent));
        
        double quarterlyRemaining = quarterlyBudget - quarterlyActual;
        double quarterlyPercent = quarterlyBudget > 0 ? (quarterlyActual / quarterlyBudget) * 100 : 0;
        sb.append(String.format("%-20s ₱%,12.2f ₱%,12.2f ₱%,12.2f %8.1f%%\n", 
            "Quarterly", quarterlyBudget, quarterlyActual, quarterlyRemaining, quarterlyPercent));
        
        double annualRemaining = annualBudget - annualActual;
        double annualPercent = annualBudget > 0 ? (annualActual / annualBudget) * 100 : 0;
        sb.append(String.format("%-20s ₱%,12.2f ₱%,12.2f ₱%,12.2f %8.1f%%\n", 
            "Annual", annualBudget, annualActual, annualRemaining, annualPercent));
        
        sb.append("\n").append("PERFORMANCE INDICATORS:\n");
        sb.append("-".repeat(60)).append("\n");
        
        String status;
        if (monthlyPercent > 100) {
            status = "⚠️ OVER BUDGET";
        } else if (monthlyPercent > 90) {
            status = "⚠️ NEAR LIMIT";
        } else {
            status = "✓ ON TRACK";
        }
        sb.append(String.format("Monthly Status: %s\n", status));
        
        if (monthlyActual > monthlyBudget && monthlyBudget > 0) {
            sb.append(String.format("  → Overspent by ₱%,.2f\n", monthlyActual - monthlyBudget));
        } else if (monthlyBudget > 0) {
            sb.append(String.format("  → Underspent by ₱%,.2f\n", monthlyBudget - monthlyActual));
        }
        
        return sb.toString();
    }
    
    private double getBudgetFromSettings(String budgetType) {
        String query = "SELECT amount FROM budget_settings WHERE budget_type = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, budgetType);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("amount");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0;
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
        String fileName = "Finance_" + reportType.replace(" ", "_") + "_" + period.replace(" ", "_") + 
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
                    case "Image":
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
        fileChooser.setDialogTitle("Save Financial Report as PDF");
        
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
                        JOptionPane.showMessageDialog(ReportsPanel.this, 
                            "Report exported successfully as PDF to:\n" + finalFilePath, 
                            "Export Successful", 
                            JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(ReportsPanel.this, 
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
        fileChooser.setDialogTitle("Save Financial Report as CSV");
        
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
        fileChooser.setDialogTitle("Save Financial Report as Text");
        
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
        fileChooser.setDialogTitle("Save Financial Report as Image");
        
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
                        JOptionPane.showMessageDialog(ReportsPanel.this, 
                            "Report exported successfully as PNG image to:\n" + finalFilePath, 
                            "Export Successful", 
                            JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(ReportsPanel.this, 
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
            com.itextpdf.text.Paragraph title = new com.itextpdf.text.Paragraph("AXIS Financial Report", titleFont);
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
    
    public void refreshPanel() {
        reportArea.setText("");
        currentReportContent = null;
        generateReferenceId();
        statusLabel.setText("Ready");
    }
}
