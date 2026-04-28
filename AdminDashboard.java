import java.awt.*;
import javax.swing.*;
import java.util.*;

public class AdminDashboard extends JFrame {
    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    private JButton activeButton = null;
    private JPanel mainSidebar;
    private JPanel financeSidebar;
    private JPanel hrSidebar;
    private JPanel inventorySidebar;
    private JPanel salesSidebar;
    private JPanel sidebarContainer;
    
    // Store references to panels for refreshing
    private HRDashboard hrDashboard;
    private DashboardPanel financeDashboard;
    private TransactionPanel transactionPanel;
    private BudgetPanel budgetPanel;
    private ReportsPanel reportsPanel;
    private InventoryDashboard inventoryDashboard;
    private SalesDashboard salesDashboard;
    
    // Reference to the main dashboard panel for refreshing stats
    private AdminDashboardPanel adminDashboardPanel;
    
    // RBAC Fields
    private String currentUserRole;
    private String currentUsername;
    private Map<String, String[]> rolePermissions;
    
    public AdminDashboard() {
        // Get current user session
        UserSession session = UserSession.getInstance();
        this.currentUserRole = session.getRole();
        this.currentUsername = session.getUsername();
        
        setTitle(getWindowTitle());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 750);
        setLocationRelativeTo(null);
        
        // Check if user has any access
        if (!hasAnyAccess()) {
            JOptionPane.showMessageDialog(this, 
                "You don't have permission to access this system!",
                "Access Denied",
                JOptionPane.ERROR_MESSAGE);
            logout();
            return;
        }
        
        initComponents();
    }
    
    private String getWindowTitle() {
        UserSession session = UserSession.getInstance();
        return "AXIS - " + session.getDisplayRole() + " Dashboard";
    }
    
    private boolean hasAnyAccess() {
        return UserSession.getInstance().isLoggedIn();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Initialize RBAC permissions
        initRBPermissions();
        
        // Create sidebar container that will switch between main, finance, HR, inventory, and sales sidebar
        sidebarContainer = new JPanel(new CardLayout());
        sidebarContainer.setPreferredSize(new Dimension(240, 0));
        
        // Create sidebars
        mainSidebar = createMainSidebar();
        financeSidebar = createFinanceSidebar();
        hrSidebar = createHRSidebar();
        inventorySidebar = createInventorySidebar();
        salesSidebar = createSalesSidebar();
        
        sidebarContainer.add(mainSidebar, "MAIN");
        sidebarContainer.add(financeSidebar, "FINANCE");
        sidebarContainer.add(hrSidebar, "HR");
        sidebarContainer.add(inventorySidebar, "INVENTORY");
        sidebarContainer.add(salesSidebar, "SALES");
        
        add(sidebarContainer, BorderLayout.WEST);
        
        // Main content with CardLayout
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(Color.WHITE);
        
        // Create and store panel instances
        hrDashboard = new HRDashboard();
        financeDashboard = new DashboardPanel();
        
        // IMPORTANT: Create BudgetPanel first, then TransactionPanel with reference
        budgetPanel = new BudgetPanel();
        transactionPanel = new TransactionPanel(budgetPanel);
        
        reportsPanel = new ReportsPanel();
        inventoryDashboard = new InventoryDashboard();
        salesDashboard = new SalesDashboard();
        
        // Create the main dashboard panel with real-time stats
        adminDashboardPanel = new AdminDashboardPanel(this);
        
        // Add all panels
        mainContentPanel.add(adminDashboardPanel, "AdminDashboard");
        mainContentPanel.add(hrDashboard, "HR");
        mainContentPanel.add(financeDashboard, "FinanceDashboard");
        mainContentPanel.add(inventoryDashboard, "Inventory");
        mainContentPanel.add(salesDashboard, "Sales");
        mainContentPanel.add(transactionPanel, "Transaction");
        mainContentPanel.add(budgetPanel, "Budget");
        mainContentPanel.add(reportsPanel, "Reports");
        
        add(mainContentPanel, BorderLayout.CENTER);
        
        // Apply RBAC restrictions
        applyRBACRestrictions();
        
        // Show default panel based on role
        showDefaultPanel();
        
        // Set the appropriate button as active
        SwingUtilities.invokeLater(() -> {
            Component[] components = getSidebarButtons(mainSidebar);
            for (Component comp : components) {
                if (comp instanceof JButton) {
                    JButton btn = (JButton) comp;
                    if (shouldBeActiveButton(btn.getText())) {
                        setActiveButton(btn);
                        break;
                    }
                }
            }
        });
    }
    
    private void initRBPermissions() {
        // Define which modules each role can access
        rolePermissions = new HashMap<>();
        
        // Head Admin - can access everything
        rolePermissions.put("admin", new String[]{"Dashboard", "HR", "Finance", "Inventory", "Sales"});
        
        // HR Manager - can only access HR module
        rolePermissions.put("hrmanager", new String[]{"HR"});
        
        // Finance Manager - can only access Finance module
        rolePermissions.put("financemanager", new String[]{"Finance"});
        
        // Inventory Manager - can only access Inventory module
        rolePermissions.put("inventorymanager", new String[]{"Inventory"});
        
        // Sales Manager - can only access Sales module
        rolePermissions.put("salesmanager", new String[]{"Sales"});
    }
    
    private void applyRBACRestrictions() {
        String[] allowedModules = rolePermissions.get(currentUserRole);
        if (allowedModules == null) return;
        
        Set<String> allowedSet = new HashSet<>(Arrays.asList(allowedModules));
        
        // Hide sidebar buttons that the user shouldn't see
        hideUnauthorizedSidebarButtons(mainSidebar, allowedSet);
        
        // Update user info display
        updateUserInfoDisplay();
    }
    
    private void hideUnauthorizedSidebarButtons(JPanel sidebar, Set<String> allowedModules) {
        for (Component comp : sidebar.getComponents()) {
            if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                String btnText = btn.getText();
                
                // Don't hide Dashboard, Logout, or user info
                if (btnText.contains("Logout") || btnText.contains("👤")) {
                    continue;
                }
                
                // Handle Dashboard button specially
                if (btnText.contains("Dashboard")) {
                    // Only show Dashboard for admin
                    if (!currentUserRole.equals("admin")) {
                        btn.setVisible(false);
                    }
                    continue;
                }
                
                // Check if this button's module is allowed
                boolean isAllowed = false;
                for (String module : allowedModules) {
                    if (btnText.contains(module)) {
                        isAllowed = true;
                        break;
                    }
                }
                
                if (!isAllowed && !btnText.equals("AXIS")) {
                    btn.setVisible(false);
                }
            }
        }
    }
    
    private void updateUserInfoDisplay() {
        // Update the admin info panel in all sidebars
        updateSidebarUserInfo(mainSidebar);
        updateSidebarUserInfo(financeSidebar);
        updateSidebarUserInfo(hrSidebar);
        updateSidebarUserInfo(inventorySidebar);
        updateSidebarUserInfo(salesSidebar);
    }
    
    private void updateSidebarUserInfo(JPanel sidebar) {
        for (Component comp : sidebar.getComponents()) {
            if (comp instanceof JPanel) {
                JPanel adminPanel = (JPanel) comp;
                if (adminPanel.getComponentCount() >= 2) {
                    Component nameComp = adminPanel.getComponent(1);
                    if (nameComp instanceof JLabel) {
                        JLabel nameLabel = (JLabel) nameComp;
                        nameLabel.setText(currentUsername);
                    }
                }
            }
        }
    }
    
    private boolean shouldBeActiveButton(String buttonText) {
        if (currentUserRole.equals("admin")) {
            return buttonText.contains("Dashboard");
        } else if (currentUserRole.equals("hrmanager")) {
            return buttonText.contains("HR");
        } else if (currentUserRole.equals("financemanager")) {
            return buttonText.contains("Finance");
        } else if (currentUserRole.equals("inventorymanager")) {
            return buttonText.contains("Inventory");
        } else if (currentUserRole.equals("salesmanager")) {
            return buttonText.contains("Sales");
        }
        return false;
    }
    
    private void showDefaultPanel() {
        if (currentUserRole.equals("admin")) {
            cardLayout.show(mainContentPanel, "AdminDashboard");
            showMainSidebar();
        } else if (currentUserRole.equals("hrmanager")) {
            cardLayout.show(mainContentPanel, "HR");
            showHRSidebar();
            if (hrDashboard != null) {
                hrDashboard.refreshAll();
                hrDashboard.showPanel("dashboard");
            }
        } else if (currentUserRole.equals("financemanager")) {
            cardLayout.show(mainContentPanel, "FinanceDashboard");
            showFinanceSidebar();
            if (financeDashboard != null) {
                financeDashboard.refreshData();
            }
        } else if (currentUserRole.equals("inventorymanager")) {
            cardLayout.show(mainContentPanel, "Inventory");
            showInventorySidebar();
            if (inventoryDashboard != null) {
                inventoryDashboard.refreshAll();
                inventoryDashboard.showPanel("dashboard");
            }
        } else if (currentUserRole.equals("salesmanager")) {
            cardLayout.show(mainContentPanel, "Sales");
            showSalesSidebar();
            if (salesDashboard != null) {
                salesDashboard.refreshAll();
                salesDashboard.showPanel("dashboard");
            }
        }
    }
    
    // Public methods to show specific panels from dashboard cards
    public void showHRPanel() {
        if (currentUserRole.equals("admin") || currentUserRole.equals("hrmanager")) {
            cardLayout.show(mainContentPanel, "HR");
            if (hrDashboard != null) {
                hrDashboard.refreshAll();
                hrDashboard.showPanel("dashboard");
            }
        }
    }
    
    public void showFinancePanel() {
        if (currentUserRole.equals("admin") || currentUserRole.equals("financemanager")) {
            cardLayout.show(mainContentPanel, "FinanceDashboard");
            if (financeDashboard != null) {
                financeDashboard.refreshData();
            }
        }
    }
    
    public void showInventoryPanel() {
        if (currentUserRole.equals("admin") || currentUserRole.equals("inventorymanager")) {
            cardLayout.show(mainContentPanel, "Inventory");
            if (inventoryDashboard != null) {
                inventoryDashboard.refreshAll();
                inventoryDashboard.showPanel("dashboard");
            }
        }
    }
    
    public void showSalesPanel() {
        if (currentUserRole.equals("admin") || currentUserRole.equals("salesmanager")) {
            cardLayout.show(mainContentPanel, "Sales");
            if (salesDashboard != null) {
                salesDashboard.refreshAll();
                salesDashboard.showPanel("dashboard");
            }
        }
    }
    
    // Method to refresh the main dashboard stats
    public void refreshMainDashboardStats() {
        if (adminDashboardPanel != null && (currentUserRole.equals("admin"))) {
            adminDashboardPanel.refreshAllStats();
        }
    }
    
    private Component[] getSidebarButtons(JPanel sidebar) {
        java.util.ArrayList<Component> buttons = new java.util.ArrayList<>();
        for (Component comp : sidebar.getComponents()) {
            if (comp instanceof JButton) {
                buttons.add(comp);
            } else if (comp instanceof JPanel) {
                for (Component innerComp : ((JPanel) comp).getComponents()) {
                    if (innerComp instanceof JButton) {
                        buttons.add(innerComp);
                    }
                }
            }
        }
        return buttons.toArray(new Component[0]);
    }
    
    private JPanel createMainSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(44, 62, 80));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        
        // Logo
        JLabel logo = new JLabel("AXIS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        sidebar.add(logo);
        
        // Dashboard button (only for admin)
        if (currentUserRole.equals("admin")) {
            JButton dashboardBtn = createSidebarButton("📊 Dashboard");
            dashboardBtn.addActionListener(e -> {
                setActiveButton(dashboardBtn);
                cardLayout.show(mainContentPanel, "AdminDashboard");
                showMainSidebar();
                if (adminDashboardPanel != null) {
                    adminDashboardPanel.refreshAllStats();
                }
            });
            sidebar.add(dashboardBtn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        
        // HR button
        if (currentUserRole.equals("admin") || currentUserRole.equals("hrmanager")) {
            JButton hrBtn = createSidebarButton("👥 HR");
            hrBtn.addActionListener(e -> {
                setActiveButton(hrBtn);
                showHRSidebar();
                cardLayout.show(mainContentPanel, "HR");
                if (hrDashboard != null) {
                    hrDashboard.refreshAll();
                    hrDashboard.showPanel("dashboard");
                }
            });
            sidebar.add(hrBtn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        
        // Finance button
        if (currentUserRole.equals("admin") || currentUserRole.equals("financemanager")) {
            JButton financeBtn = createSidebarButton("💰 Finance");
            financeBtn.addActionListener(e -> {
                setActiveButton(financeBtn);
                showFinanceSidebar();
                cardLayout.show(mainContentPanel, "FinanceDashboard");
                if (financeDashboard != null) {
                    financeDashboard.refreshData();
                }
            });
            sidebar.add(financeBtn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        
        // Inventory button
        if (currentUserRole.equals("admin") || currentUserRole.equals("inventorymanager")) {
            JButton inventoryBtn = createSidebarButton("📦 Inventory");
            inventoryBtn.addActionListener(e -> {
                setActiveButton(inventoryBtn);
                showInventorySidebar();
                cardLayout.show(mainContentPanel, "Inventory");
                if (inventoryDashboard != null) {
                    inventoryDashboard.refreshAll();
                    inventoryDashboard.showPanel("dashboard");
                }
            });
            sidebar.add(inventoryBtn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        
        // Sales button
        if (currentUserRole.equals("admin") || currentUserRole.equals("salesmanager")) {
            JButton salesBtn = createSidebarButton("📈 Sales");
            salesBtn.addActionListener(e -> {
                setActiveButton(salesBtn);
                showSalesSidebar();
                cardLayout.show(mainContentPanel, "Sales");
                if (salesDashboard != null) {
                    salesDashboard.refreshAll();
                    salesDashboard.showPanel("dashboard");
                }
            });
            sidebar.add(salesBtn);
        }
        
        sidebar.add(Box.createVerticalGlue());
        
        // User info panel
        JPanel adminPanel = new JPanel();
        adminPanel.setLayout(new BoxLayout(adminPanel, BoxLayout.Y_AXIS));
        adminPanel.setOpaque(false);
        adminPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JLabel adminLabel = new JLabel("👤 " + UserSession.getInstance().getDisplayRole());
        adminLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        adminLabel.setForeground(new Color(200, 200, 200));
        adminLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminPanel.add(adminLabel);
        
        JLabel adminNameLabel = new JLabel(currentUsername);
        adminNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        adminNameLabel.setForeground(Color.WHITE);
        adminNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminPanel.add(adminNameLabel);
        
        sidebar.add(adminPanel);
        
        // Logout button
        JButton logoutBtn = createSidebarButton("🚪 Logout");
        logoutBtn.setBackground(new Color(192, 57, 43));
        logoutBtn.addActionListener(e -> logout());
        sidebar.add(logoutBtn);
        
        return sidebar;
    }
    
    private JPanel createHRSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(44, 62, 80));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        
        // Logo
        JLabel logo = new JLabel("AXIS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        sidebar.add(logo);
        
        // Back button (only for admin, HR managers stay in HR view)
        if (currentUserRole.equals("admin")) {
            JButton backBtn = createBackButton("← Back");
            backBtn.addActionListener(e -> {
                showMainSidebar();
                cardLayout.show(mainContentPanel, "AdminDashboard");
                Component[] components = getSidebarButtons(mainSidebar);
                for (Component comp : components) {
                    if (comp instanceof JButton) {
                        JButton btn = (JButton) comp;
                        if (btn.getText().contains("Dashboard")) {
                            setActiveButton(btn);
                            break;
                        }
                    }
                }
                if (adminDashboardPanel != null) {
                    adminDashboardPanel.refreshAllStats();
                }
            });
            sidebar.add(backBtn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 15)));
        }
        
        // HR module label
        JLabel moduleLabel = new JLabel("HR MANAGEMENT");
        moduleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        moduleLabel.setForeground(new Color(100, 200, 100));
        moduleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        moduleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));
        sidebar.add(moduleLabel);
        
        // Dashboard button
        JButton dashboardBtn = createSidebarButton("📊 Dashboard");
        dashboardBtn.addActionListener(e -> {
            setActiveButton(dashboardBtn);
            if (hrDashboard != null) {
                hrDashboard.showPanel("dashboard");
            }
        });
        sidebar.add(dashboardBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Employees button
        JButton employeesBtn = createSidebarButton("👥 Employees");
        employeesBtn.addActionListener(e -> {
            setActiveButton(employeesBtn);
            if (hrDashboard != null) {
                hrDashboard.showPanel("employees");
                hrDashboard.refreshEmployees();
            }
        });
        sidebar.add(employeesBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Payroll button
        JButton payrollBtn = createSidebarButton("💰 Payroll");
        payrollBtn.addActionListener(e -> {
            setActiveButton(payrollBtn);
            if (hrDashboard != null) {
                hrDashboard.showPanel("payroll");
                hrDashboard.refreshPayroll();
            }
        });
        sidebar.add(payrollBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Analytics button
        JButton analyticsBtn = createSidebarButton("📈 Analytics");
        analyticsBtn.addActionListener(e -> {
            setActiveButton(analyticsBtn);
            if (hrDashboard != null) {
                hrDashboard.showPanel("analytics");
                hrDashboard.refreshAnalytics();
            }
        });
        sidebar.add(analyticsBtn);
        
        sidebar.add(Box.createVerticalGlue());
        
        // User info panel
        JPanel adminPanel = new JPanel();
        adminPanel.setLayout(new BoxLayout(adminPanel, BoxLayout.Y_AXIS));
        adminPanel.setOpaque(false);
        adminPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JLabel adminLabel = new JLabel("👤 " + UserSession.getInstance().getDisplayRole());
        adminLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        adminLabel.setForeground(new Color(200, 200, 200));
        adminLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminPanel.add(adminLabel);
        
        JLabel adminNameLabel = new JLabel(currentUsername);
        adminNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        adminNameLabel.setForeground(Color.WHITE);
        adminNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminPanel.add(adminNameLabel);
        
        sidebar.add(adminPanel);
        
        // Logout button
        JButton logoutBtn = createSidebarButton("🚪 Logout");
        logoutBtn.setBackground(new Color(192, 57, 43));
        logoutBtn.addActionListener(e -> logout());
        sidebar.add(logoutBtn);
        
        return sidebar;
    }
    
    private JPanel createFinanceSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(44, 62, 80));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        
        // Logo
        JLabel logo = new JLabel("AXIS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        sidebar.add(logo);
        
        // Back button (only for admin)
        if (currentUserRole.equals("admin")) {
            JButton backBtn = createBackButton("← Back");
            backBtn.addActionListener(e -> {
                showMainSidebar();
                cardLayout.show(mainContentPanel, "AdminDashboard");
                Component[] components = getSidebarButtons(mainSidebar);
                for (Component comp : components) {
                    if (comp instanceof JButton) {
                        JButton btn = (JButton) comp;
                        if (btn.getText().contains("Dashboard")) {
                            setActiveButton(btn);
                            break;
                        }
                    }
                }
                if (adminDashboardPanel != null) {
                    adminDashboardPanel.refreshAllStats();
                }
            });
            sidebar.add(backBtn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 15)));
        }
        
        // Finance module label
        JLabel moduleLabel = new JLabel("FINANCE");
        moduleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        moduleLabel.setForeground(new Color(100, 200, 100));
        moduleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        moduleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));
        sidebar.add(moduleLabel);
        
        // Dashboard button
        JButton dashboardBtn = createSidebarButton("📊 Dashboard");
        dashboardBtn.addActionListener(e -> {
            setActiveButton(dashboardBtn);
            cardLayout.show(mainContentPanel, "FinanceDashboard");
            if (financeDashboard != null) {
                financeDashboard.refreshData();
            }
        });
        sidebar.add(dashboardBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Transaction button
        JButton transactionBtn = createSidebarButton("💰 Transaction");
        transactionBtn.addActionListener(e -> {
            setActiveButton(transactionBtn);
            cardLayout.show(mainContentPanel, "Transaction");
            if (transactionPanel != null) {
                // TransactionPanel loads data on show
            }
        });
        sidebar.add(transactionBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Budget button
        JButton budgetBtn = createSidebarButton("📝 Budget");
        budgetBtn.addActionListener(e -> {
            setActiveButton(budgetBtn);
            cardLayout.show(mainContentPanel, "Budget");
            if (budgetPanel != null) {
                budgetPanel.refreshBudgetData();
                budgetPanel.revalidate();
                budgetPanel.repaint();
            }
        });
        sidebar.add(budgetBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Reports button
        JButton reportsBtn = createSidebarButton("📊 Reports");
        reportsBtn.addActionListener(e -> {
            setActiveButton(reportsBtn);
            cardLayout.show(mainContentPanel, "Reports");
            if (reportsPanel != null) {
                reportsPanel.revalidate();
                reportsPanel.repaint();
            }
        });
        sidebar.add(reportsBtn);
        
        sidebar.add(Box.createVerticalGlue());
        
        // User info panel
        JPanel adminPanel = new JPanel();
        adminPanel.setLayout(new BoxLayout(adminPanel, BoxLayout.Y_AXIS));
        adminPanel.setOpaque(false);
        adminPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JLabel adminLabel = new JLabel("👤 " + UserSession.getInstance().getDisplayRole());
        adminLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        adminLabel.setForeground(new Color(200, 200, 200));
        adminLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminPanel.add(adminLabel);
        
        JLabel adminNameLabel = new JLabel(currentUsername);
        adminNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        adminNameLabel.setForeground(Color.WHITE);
        adminNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminPanel.add(adminNameLabel);
        
        sidebar.add(adminPanel);
        
        // Logout button
        JButton logoutBtn = createSidebarButton("🚪 Logout");
        logoutBtn.setBackground(new Color(192, 57, 43));
        logoutBtn.addActionListener(e -> logout());
        sidebar.add(logoutBtn);
        
        return sidebar;
    }
    
    private JPanel createInventorySidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(44, 62, 80));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        
        // Logo
        JLabel logo = new JLabel("AXIS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        sidebar.add(logo);
        
        // Back button (only for admin)
        if (currentUserRole.equals("admin")) {
            JButton backBtn = createBackButton("← Back");
            backBtn.addActionListener(e -> {
                showMainSidebar();
                cardLayout.show(mainContentPanel, "AdminDashboard");
                Component[] components = getSidebarButtons(mainSidebar);
                for (Component comp : components) {
                    if (comp instanceof JButton) {
                        JButton btn = (JButton) comp;
                        if (btn.getText().contains("Dashboard")) {
                            setActiveButton(btn);
                            break;
                        }
                    }
                }
                if (adminDashboardPanel != null) {
                    adminDashboardPanel.refreshAllStats();
                }
            });
            sidebar.add(backBtn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 15)));
        }
        
        // Inventory module label
        JLabel moduleLabel = new JLabel("INVENTORY");
        moduleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        moduleLabel.setForeground(new Color(100, 200, 100));
        moduleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        moduleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));
        sidebar.add(moduleLabel);
        
        // Dashboard button
        JButton dashboardBtn = createSidebarButton("📊 Dashboard");
        dashboardBtn.addActionListener(e -> {
            setActiveButton(dashboardBtn);
            if (inventoryDashboard != null) {
                inventoryDashboard.showPanel("dashboard");
            }
        });
        sidebar.add(dashboardBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Products button
        JButton productsBtn = createSidebarButton("📦 Products");
        productsBtn.addActionListener(e -> {
            setActiveButton(productsBtn);
            if (inventoryDashboard != null) {
                inventoryDashboard.showPanel("products");
                inventoryDashboard.refreshProducts();
            }
        });
        sidebar.add(productsBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Suppliers button
        JButton suppliersBtn = createSidebarButton("🏭 Suppliers");
        suppliersBtn.addActionListener(e -> {
            setActiveButton(suppliersBtn);
            if (inventoryDashboard != null) {
                inventoryDashboard.showPanel("suppliers");
                inventoryDashboard.refreshSuppliers();
            }
        });
        sidebar.add(suppliersBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Report button
        JButton reportBtn = createSidebarButton("📊 Report");
        reportBtn.addActionListener(e -> {
            setActiveButton(reportBtn);
            if (inventoryDashboard != null) {
                inventoryDashboard.showPanel("report");
            }
        });
        sidebar.add(reportBtn);
        
        sidebar.add(Box.createVerticalGlue());
        
        // User info panel
        JPanel adminPanel = new JPanel();
        adminPanel.setLayout(new BoxLayout(adminPanel, BoxLayout.Y_AXIS));
        adminPanel.setOpaque(false);
        adminPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JLabel adminLabel = new JLabel("👤 " + UserSession.getInstance().getDisplayRole());
        adminLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        adminLabel.setForeground(new Color(200, 200, 200));
        adminLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminPanel.add(adminLabel);
        
        JLabel adminNameLabel = new JLabel(currentUsername);
        adminNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        adminNameLabel.setForeground(Color.WHITE);
        adminNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminPanel.add(adminNameLabel);
        
        sidebar.add(adminPanel);
        
        // Logout button
        JButton logoutBtn = createSidebarButton("🚪 Logout");
        logoutBtn.setBackground(new Color(192, 57, 43));
        logoutBtn.addActionListener(e -> logout());
        sidebar.add(logoutBtn);
        
        return sidebar;
    }
    
    private JPanel createSalesSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(44, 62, 80));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        
        // Logo
        JLabel logo = new JLabel("AXIS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        sidebar.add(logo);
        
        // Back button (only for admin)
        if (currentUserRole.equals("admin")) {
            JButton backBtn = createBackButton("← Back");
            backBtn.addActionListener(e -> {
                showMainSidebar();
                cardLayout.show(mainContentPanel, "AdminDashboard");
                Component[] components = getSidebarButtons(mainSidebar);
                for (Component comp : components) {
                    if (comp instanceof JButton) {
                        JButton btn = (JButton) comp;
                        if (btn.getText().contains("Dashboard")) {
                            setActiveButton(btn);
                            break;
                        }
                    }
                }
                if (adminDashboardPanel != null) {
                    adminDashboardPanel.refreshAllStats();
                }
            });
            sidebar.add(backBtn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 15)));
        }
        
        // Sales module label
        JLabel moduleLabel = new JLabel("SALES MANAGEMENT");
        moduleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        moduleLabel.setForeground(new Color(100, 200, 100));
        moduleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        moduleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));
        sidebar.add(moduleLabel);
        
        // Dashboard button
        JButton dashboardBtn = createSidebarButton("📊 Dashboard");
        dashboardBtn.addActionListener(e -> {
            setActiveButton(dashboardBtn);
            if (salesDashboard != null) {
                salesDashboard.showPanel("dashboard");
            }
        });
        sidebar.add(dashboardBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Orders button
        JButton ordersBtn = createSidebarButton("📋 Orders");
        ordersBtn.addActionListener(e -> {
            setActiveButton(ordersBtn);
            if (salesDashboard != null) {
                salesDashboard.showPanel("orders");
                salesDashboard.refreshOrders();
            }
        });
        sidebar.add(ordersBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Promotions & Discounts button
        JButton promotionsBtn = createSidebarButton("🎉 Promotions");
        promotionsBtn.addActionListener(e -> {
            setActiveButton(promotionsBtn);
            if (salesDashboard != null) {
                salesDashboard.showPanel("promotions");
            }
        });
        sidebar.add(promotionsBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Analytics button
        JButton analyticsBtn = createSidebarButton("📈 Analytics");
        analyticsBtn.addActionListener(e -> {
            setActiveButton(analyticsBtn);
            if (salesDashboard != null) {
                salesDashboard.showPanel("analytics");
                salesDashboard.refreshAnalytics();
            }
        });
        sidebar.add(analyticsBtn);
        
        sidebar.add(Box.createVerticalGlue());
        
        // User info panel
        JPanel adminPanel = new JPanel();
        adminPanel.setLayout(new BoxLayout(adminPanel, BoxLayout.Y_AXIS));
        adminPanel.setOpaque(false);
        adminPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JLabel adminLabel = new JLabel("👤 " + UserSession.getInstance().getDisplayRole());
        adminLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        adminLabel.setForeground(new Color(200, 200, 200));
        adminLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminPanel.add(adminLabel);
        
        JLabel adminNameLabel = new JLabel(currentUsername);
        adminNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        adminNameLabel.setForeground(Color.WHITE);
        adminNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminPanel.add(adminNameLabel);
        
        sidebar.add(adminPanel);
        
        // Logout button
        JButton logoutBtn = createSidebarButton("🚪 Logout");
        logoutBtn.setBackground(new Color(192, 57, 43));
        logoutBtn.addActionListener(e -> logout());
        sidebar.add(logoutBtn);
        
        return sidebar;
    }
    
    private JButton createBackButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(200, 30));
        btn.setMinimumSize(new Dimension(200, 30));
        btn.setPreferredSize(new Dimension(200, 30));
        btn.setBackground(new Color(52, 73, 94));
        btn.setForeground(new Color(200, 200, 200));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(64, 84, 104));
                btn.setForeground(Color.WHITE);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(52, 73, 94));
                btn.setForeground(new Color(200, 200, 200));
            }
        });
        
        return btn;
    }
    
    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(200, 45));
        btn.setMinimumSize(new Dimension(200, 45));
        btn.setPreferredSize(new Dimension(200, 45));
        btn.setBackground(new Color(52, 73, 94));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn != activeButton && !btn.getText().contains("Logout") && !btn.getText().contains("Back")) {
                    btn.setBackground(new Color(64, 84, 104));
                }
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn != activeButton && !btn.getText().contains("Logout") && !btn.getText().contains("Back")) {
                    btn.setBackground(new Color(52, 73, 94));
                }
            }
        });
        
        return btn;
    }
    
    private void showMainSidebar() {
        CardLayout cl = (CardLayout) sidebarContainer.getLayout();
        cl.show(sidebarContainer, "MAIN");
    }
    
    public void showFinanceSidebar() {
        CardLayout cl = (CardLayout) sidebarContainer.getLayout();
        cl.show(sidebarContainer, "FINANCE");
    }
    
    public void showHRSidebar() {
        CardLayout cl = (CardLayout) sidebarContainer.getLayout();
        cl.show(sidebarContainer, "HR");
    }
    
    public void showInventorySidebar() {
        CardLayout cl = (CardLayout) sidebarContainer.getLayout();
        cl.show(sidebarContainer, "INVENTORY");
    }
    
    public void showSalesSidebar() {
        CardLayout cl = (CardLayout) sidebarContainer.getLayout();
        cl.show(sidebarContainer, "SALES");
    }
    
    private void setActiveButton(JButton button) {
        if (activeButton != null) {
            activeButton.setBackground(new Color(52, 73, 94));
        }
        activeButton = button;
        activeButton.setBackground(new Color(41, 128, 185));
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            UserSession.getInstance().clearSession();
            dispose();
            new LoginGUI().setVisible(true);
        }
    }
}
