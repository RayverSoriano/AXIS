// DashboardPanel.java - Updated with chart filtering for Finance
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

public class DashboardPanel extends JPanel {
    private JLabel totalIncomeLabel, totalExpenseLabel, balanceLabel;
    private JPanel chartsPanel;
    
    // Chart filter components
    private JComboBox<String> periodFilterCombo;
    private JComboBox<String> categoryFilterCombo;
    private JButton applyFilterBtn;
    private JButton resetFilterBtn;
    
    // Current filter values
    private String currentPeriodFilter = "Last 6 Months";
    private String currentCategoryFilter = "All Categories";
    
    // Available periods for filtering
    private final String[] periods = {"Last 3 Months", "Last 6 Months", "This Year", "All Time"};
    
    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        initComponents();
        refreshData();
    }
    
    private void initComponents() {
        // Top panel with title and filters
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        JLabel titleLabel = new JLabel("Finance Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(44, 62, 80));
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        // Filter panel
        JPanel filterPanel = createFilterPanel();
        topPanel.add(filterPanel, BorderLayout.EAST);
        
        // Summary Cards
        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        summaryPanel.setBackground(Color.WHITE);
        summaryPanel.setPreferredSize(new Dimension(0, 120));
        
        // Income Card
        JPanel incomeCard = createSummaryCard("Total Income", "₱0.00", new Color(46, 204, 113));
        totalIncomeLabel = (JLabel) ((JPanel) incomeCard.getComponent(1)).getComponent(0);
        
        // Expense Card
        JPanel expenseCard = createSummaryCard("Total Expenses", "₱0.00", new Color(231, 76, 60));
        totalExpenseLabel = (JLabel) ((JPanel) expenseCard.getComponent(1)).getComponent(0);
        
        // Balance Card
        JPanel balanceCard = createSummaryCard("Net Balance", "₱0.00", new Color(52, 152, 219));
        balanceLabel = (JLabel) ((JPanel) balanceCard.getComponent(1)).getComponent(0);
        
        summaryPanel.add(incomeCard);
        summaryPanel.add(expenseCard);
        summaryPanel.add(balanceCard);
        
        // Charts Panel
        chartsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        chartsPanel.setBackground(Color.WHITE);
        chartsPanel.setPreferredSize(new Dimension(0, 350));
        
        // Layout
        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(summaryPanel, BorderLayout.NORTH);
        centerPanel.add(chartsPanel, BorderLayout.CENTER);
        
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }
    
    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setBackground(Color.WHITE);
        
        JLabel filterLabel = new JLabel("Chart Filters:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterLabel.setForeground(new Color(44, 62, 80));
        panel.add(filterLabel);
        
        // Period filter
        periodFilterCombo = new JComboBox<>(periods);
        periodFilterCombo.setPreferredSize(new Dimension(140, 30));
        periodFilterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        panel.add(periodFilterCombo);
        
        // Category filter for pie chart
        String[] categories = {"All Categories", "Raw Materials", "Labor", "Utilities", "Maintenance", "Other"};
        categoryFilterCombo = new JComboBox<>(categories);
        categoryFilterCombo.setPreferredSize(new Dimension(130, 30));
        categoryFilterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        panel.add(categoryFilterCombo);
        
        // Apply button
        applyFilterBtn = new JButton("Apply");
        applyFilterBtn.setBackground(new Color(52, 152, 219));
        applyFilterBtn.setForeground(Color.WHITE);
        applyFilterBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        applyFilterBtn.setFocusPainted(false);
        applyFilterBtn.setBorderPainted(false);
        applyFilterBtn.setPreferredSize(new Dimension(80, 30));
        applyFilterBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        applyFilterBtn.addActionListener(e -> {
            currentPeriodFilter = (String) periodFilterCombo.getSelectedItem();
            currentCategoryFilter = (String) categoryFilterCombo.getSelectedItem();
            refreshData();
        });
        panel.add(applyFilterBtn);
        
        // Reset button
        resetFilterBtn = new JButton("Reset");
        resetFilterBtn.setBackground(new Color(107, 114, 128));
        resetFilterBtn.setForeground(Color.WHITE);
        resetFilterBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        resetFilterBtn.setFocusPainted(false);
        resetFilterBtn.setBorderPainted(false);
        resetFilterBtn.setPreferredSize(new Dimension(80, 30));
        resetFilterBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resetFilterBtn.addActionListener(e -> {
            periodFilterCombo.setSelectedIndex(1); // Last 6 Months
            categoryFilterCombo.setSelectedIndex(0); // All Categories
            currentPeriodFilter = "Last 6 Months";
            currentCategoryFilter = "All Categories";
            refreshData();
        });
        panel.add(resetFilterBtn);
        
        return panel;
    }
    
    private String getDateConditionForPeriod(String period) {
        switch (period) {
            case "Last 3 Months":
                return "transaction_date >= DATE_SUB(CURDATE(), INTERVAL 3 MONTH)";
            case "Last 6 Months":
                return "transaction_date >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH)";
            case "This Year":
                return "YEAR(transaction_date) = YEAR(CURDATE())";
            case "All Time":
                return "1=1";
            default:
                return "transaction_date >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH)";
        }
    }
    
    private JPanel createSummaryCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createLineBorder(color.darker(), 1));
        
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        
        JPanel valuePanel = new JPanel(new FlowLayout());
        valuePanel.setBackground(color);
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(Color.WHITE);
        valuePanel.add(valueLabel);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valuePanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void refreshCharts() {
        chartsPanel.removeAll();
        chartsPanel.add(createIncomeExpenseChart());
        chartsPanel.add(createExpenseDistributionChart());
        chartsPanel.revalidate();
        chartsPanel.repaint();
    }
    
    private JPanel createIncomeExpenseChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        String dateCondition = getDateConditionForPeriod(currentPeriodFilter);
        
        // Determine group by based on period
        String groupBy;
        if (currentPeriodFilter.equals("Last 3 Months") || currentPeriodFilter.equals("Last 6 Months")) {
            groupBy = "DATE_FORMAT(transaction_date, '%b')";
        } else if (currentPeriodFilter.equals("This Year")) {
            groupBy = "DATE_FORMAT(transaction_date, '%b')";
        } else {
            groupBy = "DATE_FORMAT(transaction_date, '%Y-%m')";
        }
        
        String query = "SELECT " + groupBy + " as period, " +
                      "SUM(CASE WHEN type = 'Income' THEN amount ELSE 0 END) as income, " +
                      "SUM(CASE WHEN type = 'Expense' THEN amount ELSE 0 END) as expense " +
                      "FROM transactions " +
                      "WHERE " + dateCondition + " " +
                      "GROUP BY " + groupBy + " " +
                      "ORDER BY MIN(transaction_date)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                String period = rs.getString("period");
                double income = rs.getDouble("income");
                double expense = rs.getDouble("expense");
                
                dataset.addValue(income, "Income", period);
                dataset.addValue(expense, "Expense", period);
            }
            
            if (!hasData) {
                dataset.addValue(0, "Income", "No Data");
                dataset.addValue(0, "Expense", "No Data");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            dataset.addValue(0, "Income", "Error");
            dataset.addValue(0, "Expense", "Error");
        }
        
        JFreeChart chart = ChartFactory.createBarChart(
            "Income vs Expenses (" + currentPeriodFilter + ")", 
            "Period",
            "Amount (₱)",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );
        
        chart.setBackgroundPaint(Color.WHITE);
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(400, 280));
        chartPanel.setBackground(Color.WHITE);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)), 
            "Income vs Expenses",
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        panel.setBackground(Color.WHITE);
        panel.add(chartPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createExpenseDistributionChart() {
        DefaultPieDataset dataset = new DefaultPieDataset();
        
        String dateCondition = getDateConditionForPeriod(currentPeriodFilter);
        
        String categoryCondition = "";
        if (!currentCategoryFilter.equals("All Categories")) {
            categoryCondition = " AND description LIKE '" + currentCategoryFilter + "%'";
        }
        
        String query = "SELECT " +
                      "CASE " +
                      "  WHEN description LIKE 'Raw Materials%' THEN 'Raw Materials' " +
                      "  WHEN description LIKE 'Labor%' THEN 'Labor' " +
                      "  WHEN description LIKE 'Utilities%' THEN 'Utilities' " +
                      "  WHEN description LIKE 'Maintenance%' THEN 'Maintenance' " +
                      "  ELSE 'Other' " +
                      "END as category, " +
                      "SUM(amount) as total " +
                      "FROM transactions " +
                      "WHERE type = 'Expense' AND " + dateCondition + " " +
                      categoryCondition + " " +
                      "GROUP BY category";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                dataset.setValue(rs.getString("category"), rs.getDouble("total"));
            }
            
            if (!hasData) {
                dataset.setValue("No Data", 1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            dataset.setValue("Error", 1);
        }
        
        JFreeChart chart = ChartFactory.createPieChart(
            "Expense Categories" + (currentCategoryFilter.equals("All Categories") ? "" : " (Filtered: " + currentCategoryFilter + ")"),
            dataset,
            true,
            true,
            false
        );
        
        chart.setBackgroundPaint(Color.WHITE);
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(400, 280));
        chartPanel.setBackground(Color.WHITE);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Expense Categories",
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        panel.setBackground(Color.WHITE);
        panel.add(chartPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    public void refreshData() {
        String dateCondition = getDateConditionForPeriod(currentPeriodFilter);
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String incomeQuery = "SELECT COALESCE(SUM(amount), 0) as total FROM transactions WHERE type = 'Income' AND " + dateCondition;
            String expenseQuery = "SELECT COALESCE(SUM(amount), 0) as total FROM transactions WHERE type = 'Expense' AND " + dateCondition;
            
            Statement stmt = conn.createStatement();
            
            ResultSet rs = stmt.executeQuery(incomeQuery);
            if (rs.next()) {
                double totalIncome = rs.getDouble("total");
                totalIncomeLabel.setText(String.format("₱%,.2f", totalIncome));
            }
            
            rs = stmt.executeQuery(expenseQuery);
            if (rs.next()) {
                double totalExpense = rs.getDouble("total");
                totalExpenseLabel.setText(String.format("₱%,.2f", totalExpense));
            }
            
            double income = Double.parseDouble(totalIncomeLabel.getText().replace("₱", "").replace(",", ""));
            double expense = Double.parseDouble(totalExpenseLabel.getText().replace("₱", "").replace(",", ""));
            double balance = income - expense;
            balanceLabel.setText(String.format("₱%,.2f", balance));
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        refreshCharts();
    }
}
