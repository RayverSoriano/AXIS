import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.Timer;

public class AdminDashboardPanel extends JPanel {
    
    // Labels for dynamic statistics
    private JLabel totalEmployeesLabel;
    private JLabel totalIncomeLabel;
    private JLabel totalProductsLabel;
    private JLabel totalSalesLabel;
    
    // Timer for auto-refresh (every 30 seconds)
    private Timer refreshTimer;
    
    // Reference to parent dashboard
    private AdminDashboard parentDashboard;
    
    // Constructor with AdminDashboard parameter
    public AdminDashboardPanel(AdminDashboard parent) {
        this.parentDashboard = parent;
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        initComponents();
        
        // Initial data load
        refreshAllStats();
        
        // Set up auto-refresh timer
        refreshTimer = new Timer(30000, e -> refreshAllStats());
        refreshTimer.start();
    }
    
    public AdminDashboardPanel() {
        this(null);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(0, 20));
        
        // TOP SECTION
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(new Color(245, 245, 245));
        
        JLabel welcomeLabel = new JLabel("Welcome, Head Admin!");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcomeLabel.setForeground(new Color(44, 62, 80));
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        welcomeLabel.setBorder(new EmptyBorder(0, 0, 10, 0));
        topPanel.add(welcomeLabel);
        
        JLabel subtitleLabel = new JLabel("System Overview & Real-time Statistics");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitleLabel.setBorder(new EmptyBorder(0, 0, 30, 0));
        topPanel.add(subtitleLabel);
        
        add(topPanel, BorderLayout.NORTH);
        
        // CENTER SECTION - Cards
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(new Color(245, 245, 245));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 25, 25));
        cardsPanel.setBackground(new Color(245, 245, 245));
        
        // HR Card
        cardsPanel.add(createStatCard(
            "HR", 
            "Total Employees", 
            "0",
            new Color(52, 152, 219)
        ));
        
        // Finance Card
        cardsPanel.add(createStatCard(
            "Finance", 
            "Total Income", 
            "₱0.00",
            new Color(46, 204, 113)
        ));
        
        // Inventory Card
        cardsPanel.add(createStatCard(
            "Inventory", 
            "Total Products", 
            "0",
            new Color(155, 89, 182)
        ));
        
        // Sales Card
        cardsPanel.add(createStatCard(
            "Sales", 
            "Total Sales", 
            "₱0.00",
            new Color(241, 196, 15)
        ));
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(cardsPanel, gbc);
        
        add(centerPanel, BorderLayout.CENTER);
        
        // BOTTOM SECTION
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(new Color(245, 245, 245));
        bottomPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        JLabel updateLabel = new JLabel("🔄 Auto-refreshes every 30 seconds");
        updateLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        updateLabel.setForeground(new Color(150, 150, 150));
        bottomPanel.add(updateLabel);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createStatCard(String moduleName, String statTitle, String initialValue, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // TOP - Module name and icon
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setOpaque(false);
        
        JLabel moduleLabel = new JLabel(moduleName);
        moduleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        moduleLabel.setForeground(color);
        topPanel.add(moduleLabel, BorderLayout.WEST);
        
        JLabel iconLabel = new JLabel(getModuleIcon(moduleName));
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 32));
        iconLabel.setForeground(color);
        topPanel.add(iconLabel, BorderLayout.EAST);
        
        card.add(topPanel, BorderLayout.NORTH);
        
        // CENTER - Stat title (moved up) and value
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(new EmptyBorder(15, 0, 15, 0));
        
        // Stat title - moved higher, smaller font
        JLabel titleLabel = new JLabel(statTitle);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        titleLabel.setForeground(new Color(120, 120, 120));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(titleLabel);
        
        centerPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        // Stat Value - LARGE and BOLD for visibility
        JLabel valueLabel = new JLabel(initialValue);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 52));
        valueLabel.setForeground(color);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(valueLabel);
        
        // Store reference
        if (moduleName.equals("HR")) {
            totalEmployeesLabel = valueLabel;
        } else if (moduleName.equals("Finance")) {
            totalIncomeLabel = valueLabel;
        } else if (moduleName.equals("Inventory")) {
            totalProductsLabel = valueLabel;
        } else if (moduleName.equals("Sales")) {
            totalSalesLabel = valueLabel;
        }
        
        card.add(centerPanel, BorderLayout.CENTER);
        
        // NO BUTTON - removed completely
        
        return card;
    }
    
    private String getModuleIcon(String moduleName) {
        if (moduleName.equals("HR")) return "👥";
        if (moduleName.equals("Finance")) return "💰";
        if (moduleName.equals("Inventory")) return "📦";
        if (moduleName.equals("Sales")) return "📈";
        return "📊";
    }
    
    public void refreshAllStats() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                refreshTotalEmployees();
                refreshTotalIncome();
                refreshTotalProducts();
                refreshTotalSales();
                return null;
            }
            @Override
            protected void done() {}
        };
        worker.execute();
    }
    
    private void refreshTotalEmployees() {
        String query = "SELECT COUNT(*) as total FROM employees";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                int count = rs.getInt("total");
                SwingUtilities.invokeLater(() -> {
                    if (totalEmployeesLabel != null) {
                        totalEmployeesLabel.setText(String.valueOf(count));
                    }
                });
            }
        } catch (SQLException e) {
            SwingUtilities.invokeLater(() -> {
                if (totalEmployeesLabel != null) {
                    totalEmployeesLabel.setText("0");
                }
            });
        }
    }
    
    private void refreshTotalIncome() {
        String query = "SELECT COALESCE(SUM(amount), 0) as total FROM transactions WHERE type = 'Income'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                double total = rs.getDouble("total");
                SwingUtilities.invokeLater(() -> {
                    if (totalIncomeLabel != null) {
                        totalIncomeLabel.setText(String.format("₱%,.2f", total));
                    }
                });
            }
        } catch (SQLException e) {
            SwingUtilities.invokeLater(() -> {
                if (totalIncomeLabel != null) {
                    totalIncomeLabel.setText("₱0.00");
                }
            });
        }
    }
    
    private void refreshTotalProducts() {
        String query = "SELECT COUNT(*) as total FROM products";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                int count = rs.getInt("total");
                SwingUtilities.invokeLater(() -> {
                    if (totalProductsLabel != null) {
                        totalProductsLabel.setText(String.valueOf(count));
                    }
                });
            }
        } catch (SQLException e) {
            SwingUtilities.invokeLater(() -> {
                if (totalProductsLabel != null) {
                    totalProductsLabel.setText("0");
                }
            });
        }
    }
    
    private void refreshTotalSales() {
        String query = "SELECT COALESCE(SUM(total_price), 0) as total FROM sales_orders";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                double total = rs.getDouble("total");
                SwingUtilities.invokeLater(() -> {
                    if (totalSalesLabel != null) {
                        totalSalesLabel.setText(String.format("₱%,.2f", total));
                    }
                });
            }
        } catch (SQLException e) {
            try (Connection conn2 = DatabaseConnection.getConnection();
                 Statement stmt2 = conn2.createStatement()) {
                String altQuery = "SELECT COALESCE(SUM(total_price), 0) as total FROM sales";
                ResultSet rs2 = stmt2.executeQuery(altQuery);
                if (rs2.next()) {
                    double total = rs2.getDouble("total");
                    SwingUtilities.invokeLater(() -> {
                        if (totalSalesLabel != null) {
                            totalSalesLabel.setText(String.format("₱%,.2f", total));
                        }
                    });
                }
                rs2.close();
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    if (totalSalesLabel != null) {
                        totalSalesLabel.setText("₱0.00");
                    }
                });
            }
        }
    }
    
    public void stopAutoRefresh() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
    }
}
