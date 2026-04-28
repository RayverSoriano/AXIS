// SalesOrdersPanel.java - FIXED: Proper ID handling and real-time dashboard refresh
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

public class SalesOrdersPanel extends JPanel {
    private JTable orderTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private java.util.ArrayList<Integer> orderIds = new java.util.ArrayList<>();
    private SalesDashboard parentDashboard;
    
    // Buttons for CRUD operations
    private JButton addOrderBtn;
    private JButton updateOrderBtn;
    private JButton deleteOrderBtn;
    
    // Pastel Colors for Status
    private final Color PASTEL_GREEN = new Color(200, 230, 201);
    private final Color PASTEL_YELLOW = new Color(255, 241, 184);
    private final Color PASTEL_BLUE = new Color(187, 222, 251);
    private final Color PASTEL_ORANGE = new Color(255, 224, 178);
    private final Color PASTEL_RED = new Color(255, 205, 210);
    
    private final Color PRIMARY_COLOR = new Color(67, 97, 238);
    private final Color SUCCESS_COLOR = new Color(34, 197, 94);
    private final Color WARNING_COLOR = new Color(245, 158, 11);
    private final Color DANGER_COLOR = new Color(239, 68, 68);
    private final Color LIGHT_BG = new Color(249, 250, 251);
    
    public SalesOrdersPanel() {
        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        initComponents();
        ensureAutoIncrementCorrect();
    }
    
    public void setParentDashboard(SalesDashboard dashboard) {
        this.parentDashboard = dashboard;
    }
    
    private void ensureAutoIncrementCorrect() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Get the maximum ID currently in the table
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COALESCE(MAX(id), 0) as max_id FROM sales_orders");
            int maxId = 0;
            if (rs.next()) {
                maxId = rs.getInt("max_id");
            }
            
            // Reset AUTO_INCREMENT to max_id + 1
            String resetQuery = "ALTER TABLE sales_orders AUTO_INCREMENT = " + (maxId + 1);
            stmt.executeUpdate(resetQuery);
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(LIGHT_BG);
        
        // NORTH SECTION
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));
        northPanel.setBackground(LIGHT_BG);
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("Orders Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(31, 41, 55));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        northPanel.add(headerPanel);
        northPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JPanel searchPanel = createSearchPanel();
        northPanel.add(searchPanel);
        northPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        mainPanel.add(northPanel, BorderLayout.NORTH);
        
        // CENTER SECTION - Table
        String[] columns = {"ID", "Customer", "Product", "Quantity", "Price", "Total", "Status", "Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        orderTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    if (column == 6) {
                        String status = (String) getValueAt(row, column);
                        c.setBackground(getStatusColor(status));
                        c.setForeground(Color.BLACK);
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        };
        
        orderTable.setRowHeight(35);
        orderTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        orderTable.setSelectionBackground(new Color(67, 97, 238, 50));
        orderTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtonState();
            }
        });
        
        JTableHeader header = orderTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(LIGHT_BG);
        header.setForeground(new Color(31, 41, 55));
        
        orderTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        orderTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        orderTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        orderTable.getColumnModel().getColumn(3).setPreferredWidth(70);
        orderTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        orderTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        orderTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        orderTable.getColumnModel().getColumn(7).setPreferredWidth(130);
        
        JScrollPane scrollPane = new JScrollPane(orderTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // SOUTH SECTION
        JPanel southPanel = new JPanel();
        southPanel.setLayout(new BoxLayout(southPanel, BoxLayout.Y_AXIS));
        southPanel.setBackground(LIGHT_BG);
        
        JPanel actionPanel = createActionPanel();
        southPanel.add(actionPanel);
        southPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusPanel.setOpaque(false);
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(new Color(107, 114, 128));
        statusPanel.add(statusLabel);
        southPanel.add(statusPanel);
        
        mainPanel.add(southPanel, BorderLayout.SOUTH);
        
        setLayout(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);
        
        refreshTable();
        updateButtonState();
    }
    
    private void updateButtonState() {
        boolean hasSelection = orderTable.getSelectedRow() != -1;
        if (updateOrderBtn != null) {
            updateOrderBtn.setEnabled(hasSelection);
        }
        if (deleteOrderBtn != null) {
            deleteOrderBtn.setEnabled(hasSelection);
        }
    }
    
    private Color getStatusColor(String status) {
        if (status == null) return Color.WHITE;
        switch (status) {
            case "Delivered": return PASTEL_GREEN;
            case "Pending": return PASTEL_YELLOW;
            case "Shipped": return PASTEL_BLUE;
            case "Processing": return PASTEL_ORANGE;
            case "Cancelled": return PASTEL_RED;
            default: return Color.WHITE;
        }
    }
    
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setOpaque(false);
        
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(searchLabel);
        
        JComboBox<String> searchTypeCombo = new JComboBox<>(new String[]{"By Customer", "By Product", "By Status"});
        panel.add(searchTypeCombo);
        
        JTextField searchField = new JTextField(20);
        panel.add(searchField);
        
        JButton searchBtn = createStyledButton("Search", PRIMARY_COLOR);
        searchBtn.addActionListener(e -> performSearch(searchField.getText(), (String) searchTypeCombo.getSelectedItem()));
        panel.add(searchBtn);
        
        JButton resetBtn = createStyledButton("Reset", new Color(107, 114, 128));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });
        panel.add(resetBtn);
        
        return panel;
    }
    
    private JPanel createActionPanel() {
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        actionPanel.setBackground(Color.WHITE);
        actionPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235)),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        addOrderBtn = createActionButton("➕ ADD ORDER", SUCCESS_COLOR);
        updateOrderBtn = createActionButton("✏️ UPDATE STATUS", WARNING_COLOR);
        deleteOrderBtn = createActionButton("🗑️ DELETE ORDER", DANGER_COLOR);
        
        updateOrderBtn.setEnabled(false);
        deleteOrderBtn.setEnabled(false);
        
        addOrderBtn.addActionListener(e -> showAddOrderDialog());
        updateOrderBtn.addActionListener(e -> showUpdateStatusDialog());
        deleteOrderBtn.addActionListener(e -> deleteOrder());
        
        actionPanel.add(addOrderBtn);
        actionPanel.add(updateOrderBtn);
        actionPanel.add(deleteOrderBtn);
        
        JButton refreshBtn = createActionButton("🔄 REFRESH", PRIMARY_COLOR);
        refreshBtn.addActionListener(e -> refreshTable());
        actionPanel.add(refreshBtn);
        
        return actionPanel;
    }
    
    private JButton createActionButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor.darker());
                }
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor);
                }
            }
        });
        
        return button;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(100, 32));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    private JButton createDialogButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(100, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        return button;
    }
    
    public void refreshTable() {
        tableModel.setRowCount(0);
        orderIds.clear();
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM sales_orders ORDER BY id DESC");
            
            while (rs.next()) {
                orderIds.add(rs.getInt("id"));
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("customer_name"),
                    rs.getString("product_name"),
                    rs.getInt("quantity"),
                    String.format("₱%,.2f", rs.getDouble("price")),
                    String.format("₱%,.2f", rs.getDouble("total_price")),
                    rs.getString("order_status"),
                    rs.getTimestamp("order_date")
                };
                tableModel.addRow(row);
            }
            if (statusLabel != null) {
                statusLabel.setText("Loaded " + tableModel.getRowCount() + " orders");
            }
            updateButtonState();
            
            // Refresh dashboard stats
            if (parentDashboard != null) {
                parentDashboard.refreshDashboardStats();
            }
        } catch (SQLException e) {
            if (statusLabel != null) {
                statusLabel.setText("Error: " + e.getMessage());
            }
            JOptionPane.showMessageDialog(this, "Error loading orders: " + e.getMessage());
        }
    }
    
    private void performSearch(String searchText, String searchType) {
        if (searchText.trim().isEmpty()) {
            refreshTable();
            return;
        }
        
        tableModel.setRowCount(0);
        orderIds.clear();
        String query = "";
        switch (searchType) {
            case "By Customer":
                query = "SELECT * FROM sales_orders WHERE customer_name LIKE ? ORDER BY id DESC";
                break;
            case "By Product":
                query = "SELECT * FROM sales_orders WHERE product_name LIKE ? ORDER BY id DESC";
                break;
            default:
                query = "SELECT * FROM sales_orders WHERE order_status LIKE ? ORDER BY id DESC";
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, "%" + searchText + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                orderIds.add(rs.getInt("id"));
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("customer_name"),
                    rs.getString("product_name"),
                    rs.getInt("quantity"),
                    String.format("₱%,.2f", rs.getDouble("price")),
                    String.format("₱%,.2f", rs.getDouble("total_price")),
                    rs.getString("order_status"),
                    rs.getTimestamp("order_date")
                };
                tableModel.addRow(row);
            }
            if (statusLabel != null) {
                statusLabel.setText("Found " + tableModel.getRowCount() + " order(s)");
            }
            updateButtonState();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching: " + e.getMessage());
        }
    }
    
    // ==================== ADD ORDER DIALOG WITH STOCK REDUCTION ====================
    
    private void showAddOrderDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Order", true);
        dialog.setSize(550, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = createOrderFormPanel(null);
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JButton saveBtn = createDialogButton("Save", SUCCESS_COLOR);
        JButton cancelBtn = createDialogButton("Cancel", new Color(107, 114, 128));
        
        saveBtn.addActionListener(e -> {
            if (saveOrderFromForm(formPanel)) {
                refreshTable();
                dialog.dispose();
            }
        });
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private void loadProductsIntoCombo(JComboBox<ProductItem> productCombo) {
        productCombo.removeAllItems();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT id, product_name, price, stock FROM products WHERE stock > 0 ORDER BY product_name";
            PreparedStatement pstmt = conn.prepareStatement(query);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("product_name");
                double price = rs.getDouble("price");
                int stock = rs.getInt("stock");
                productCombo.addItem(new ProductItem(id, name, price, stock));
            }
            
            if (productCombo.getItemCount() == 0) {
                productCombo.addItem(new ProductItem(-1, "No products available - please add products in Inventory", 0.0, 0));
                productCombo.setEnabled(false);
            } else {
                productCombo.setEnabled(true);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading products: " + e.getMessage());
        }
    }
    
    private class ProductItem {
        int id;
        String name;
        double price;
        int stock;
        
        ProductItem(int id, String name, double price, int stock) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.stock = stock;
        }
        
        @Override
        public String toString() {
            return name + " - ₱" + String.format("%,.2f", price) + " (Stock: " + stock + ")";
        }
        
        public int getId() { return id; }
        public String getName() { return name; }
        public double getPrice() { return price; }
        public int getStock() { return stock; }
    }
    
    private JPanel createOrderFormPanel(Object[] orderData) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        JTextField customerField = new JTextField(15);
        customerField.setPreferredSize(new Dimension(250, 32));
        
        JComboBox<ProductItem> productCombo = new JComboBox<>();
        productCombo.setPreferredSize(new Dimension(250, 32));
        productCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                if (value instanceof ProductItem) {
                    ProductItem item = (ProductItem) value;
                    return super.getListCellRendererComponent(list, item.toString(), index, isSelected, cellHasFocus);
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });
        productCombo.addActionListener(e -> updatePriceAndStockFromProduct(productCombo, null, null));
        
        loadProductsIntoCombo(productCombo);
        
        JTextField quantityField = new JTextField(15);
        quantityField.setPreferredSize(new Dimension(250, 32));
        
        JTextField priceField = new JTextField(15);
        priceField.setPreferredSize(new Dimension(250, 32));
        priceField.setEditable(true);
        
        JLabel stockWarningLabel = new JLabel(" ");
        stockWarningLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        stockWarningLabel.setForeground(DANGER_COLOR);
        
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Pending", "Processing", "Shipped", "Delivered", "Cancelled"});
        statusCombo.setPreferredSize(new Dimension(250, 32));
        
        JLabel totalLabel = new JLabel("Total: ₱0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        totalLabel.setForeground(SUCCESS_COLOR);
        
        java.awt.event.KeyAdapter updateTotalListener = new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                updateTotal(quantityField, priceField, totalLabel);
                checkStockAvailability(productCombo, quantityField, stockWarningLabel);
            }
        };
        quantityField.addKeyListener(updateTotalListener);
        priceField.addKeyListener(updateTotalListener);
        
        productCombo.addActionListener(e -> {
            updatePriceAndStockFromProduct(productCombo, priceField, stockWarningLabel);
            updateTotal(quantityField, priceField, totalLabel);
            checkStockAvailability(productCombo, quantityField, stockWarningLabel);
        });
        
        if (orderData != null) {
            customerField.setText((String) orderData[0]);
            String productName = (String) orderData[1];
            for (int i = 0; i < productCombo.getItemCount(); i++) {
                ProductItem item = productCombo.getItemAt(i);
                if (item.getName().equals(productName)) {
                    productCombo.setSelectedIndex(i);
                    break;
                }
            }
            quantityField.setText(String.valueOf(orderData[2]));
            priceField.setText(String.valueOf(orderData[3]));
            statusCombo.setSelectedItem(orderData[4]);
        }
        
        gbc.gridy = 0;
        panel.add(new JLabel("Customer Name:"), gbc);
        gbc.gridy = 1;
        panel.add(customerField, gbc);
        
        gbc.gridy = 2;
        panel.add(new JLabel("Product Name (Select from list):"), gbc);
        gbc.gridy = 3;
        panel.add(productCombo, gbc);
        
        gbc.gridy = 4;
        panel.add(new JLabel("Quantity:"), gbc);
        gbc.gridy = 5;
        panel.add(quantityField, gbc);
        
        gbc.gridy = 6;
        panel.add(stockWarningLabel, gbc);
        
        gbc.gridy = 7;
        panel.add(new JLabel("Price per unit (₱):"), gbc);
        gbc.gridy = 8;
        panel.add(priceField, gbc);
        
        gbc.gridy = 9;
        panel.add(new JLabel("Order Status:"), gbc);
        gbc.gridy = 10;
        panel.add(statusCombo, gbc);
        
        gbc.gridy = 11;
        panel.add(totalLabel, gbc);
        
        panel.putClientProperty("customerField", customerField);
        panel.putClientProperty("productCombo", productCombo);
        panel.putClientProperty("quantityField", quantityField);
        panel.putClientProperty("priceField", priceField);
        panel.putClientProperty("statusCombo", statusCombo);
        panel.putClientProperty("totalLabel", totalLabel);
        panel.putClientProperty("stockWarningLabel", stockWarningLabel);
        
        return panel;
    }
    
    private void updatePriceAndStockFromProduct(JComboBox<ProductItem> productCombo, JTextField priceField, JLabel stockWarningLabel) {
        ProductItem selected = (ProductItem) productCombo.getSelectedItem();
        if (selected != null && selected.getId() != -1 && priceField != null) {
            priceField.setText(String.valueOf(selected.getPrice()));
        }
        if (stockWarningLabel != null && selected != null && selected.getId() != -1) {
            if (selected.getStock() < 20) {
                stockWarningLabel.setText("⚠️ Warning: Only " + selected.getStock() + " items left in stock!");
            } else {
                stockWarningLabel.setText(" ");
            }
        }
    }
    
    private void checkStockAvailability(JComboBox<ProductItem> productCombo, JTextField quantityField, JLabel stockWarningLabel) {
        ProductItem selected = (ProductItem) productCombo.getSelectedItem();
        if (selected != null && selected.getId() != -1 && stockWarningLabel != null) {
            try {
                String qtyText = quantityField.getText().trim();
                if (!qtyText.isEmpty()) {
                    int qty = Integer.parseInt(qtyText);
                    if (qty > selected.getStock()) {
                        stockWarningLabel.setText("❌ ERROR: Requested quantity exceeds available stock (" + selected.getStock() + ")!");
                        stockWarningLabel.setForeground(DANGER_COLOR);
                    } else if (qty > selected.getStock() - 5 && qty <= selected.getStock()) {
                        stockWarningLabel.setText("⚠️ Warning: Only " + (selected.getStock() - qty) + " items left after this order!");
                        stockWarningLabel.setForeground(WARNING_COLOR);
                    } else {
                        stockWarningLabel.setText("✓ Stock available: " + selected.getStock() + " units");
                        stockWarningLabel.setForeground(SUCCESS_COLOR);
                    }
                }
            } catch (NumberFormatException e) {
                // Ignore
            }
        }
    }
    
    private void updateTotal(JTextField quantityField, JTextField priceField, JLabel totalLabel) {
        try {
            String qtyText = quantityField.getText().trim();
            String priceText = priceField.getText().trim();
            
            if (!qtyText.isEmpty() && !priceText.isEmpty()) {
                int qty = Integer.parseInt(qtyText);
                double price = Double.parseDouble(priceText);
                double total = qty * price;
                totalLabel.setText(String.format("Total: ₱%,.2f", total));
            } else {
                totalLabel.setText("Total: ₱0.00");
            }
        } catch (NumberFormatException e) {
            totalLabel.setText("Total: ₱0.00");
        }
    }
    
    private boolean saveOrderFromForm(JPanel formPanel) {
        JTextField customerField = (JTextField) formPanel.getClientProperty("customerField");
        JComboBox<ProductItem> productCombo = (JComboBox<ProductItem>) formPanel.getClientProperty("productCombo");
        JTextField quantityField = (JTextField) formPanel.getClientProperty("quantityField");
        JTextField priceField = (JTextField) formPanel.getClientProperty("priceField");
        JComboBox<String> statusCombo = (JComboBox<String>) formPanel.getClientProperty("statusCombo");
        
        String customer = customerField.getText().trim();
        ProductItem selectedProduct = (ProductItem) productCombo.getSelectedItem();
        
        if (customer.isEmpty()) {
            JOptionPane.showMessageDialog(formPanel, "Customer name is required!");
            return false;
        }
        
        if (selectedProduct == null || selectedProduct.getId() == -1) {
            JOptionPane.showMessageDialog(formPanel, "Please select a valid product from the list!");
            return false;
        }
        
        String productName = selectedProduct.getName();
        int productId = selectedProduct.getId();
        int availableStock = selectedProduct.getStock();
        
        try {
            int quantity = Integer.parseInt(quantityField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());
            
            if (quantity <= 0) {
                JOptionPane.showMessageDialog(formPanel, "Quantity must be greater than 0!");
                return false;
            }
            
            if (quantity > availableStock) {
                JOptionPane.showMessageDialog(formPanel, 
                    "Insufficient stock!\nAvailable: " + availableStock + "\nRequested: " + quantity +
                    "\n\nPlease reduce the quantity or add more stock in Inventory.");
                return false;
            }
            
            if (price <= 0) {
                JOptionPane.showMessageDialog(formPanel, "Price must be greater than 0!");
                return false;
            }
            
            double total = quantity * price;
            String status = (String) statusCombo.getSelectedItem();
            
            Connection conn = null;
            PreparedStatement insertOrderStmt = null;
            PreparedStatement updateStockStmt = null;
            
            try {
                conn = DatabaseConnection.getConnection();
                conn.setAutoCommit(false);
                
                String orderQuery = "INSERT INTO sales_orders (customer_name, product_id, product_name, quantity, price, total_price, order_status) VALUES (?, ?, ?, ?, ?, ?, ?)";
                insertOrderStmt = conn.prepareStatement(orderQuery, Statement.RETURN_GENERATED_KEYS);
                insertOrderStmt.setString(1, customer);
                insertOrderStmt.setInt(2, productId);
                insertOrderStmt.setString(3, productName);
                insertOrderStmt.setInt(4, quantity);
                insertOrderStmt.setDouble(5, price);
                insertOrderStmt.setDouble(6, total);
                insertOrderStmt.setString(7, status);
                insertOrderStmt.executeUpdate();
                
                ResultSet generatedKeys = insertOrderStmt.getGeneratedKeys();
                int orderId = -1;
                if (generatedKeys.next()) {
                    orderId = generatedKeys.getInt(1);
                }
                
                // REDUCE STOCK IN INVENTORY
                String stockQuery = "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";
                updateStockStmt = conn.prepareStatement(stockQuery);
                updateStockStmt.setInt(1, quantity);
                updateStockStmt.setInt(2, productId);
                updateStockStmt.setInt(3, quantity);
                int stockUpdated = updateStockStmt.executeUpdate();
                
                if (stockUpdated == 0) {
                    conn.rollback();
                    JOptionPane.showMessageDialog(formPanel, "Stock update failed! The product may have insufficient stock.");
                    return false;
                }
                
                conn.commit();
                
                String message = "Order added successfully!\n\n" +
                                "Order ID: " + orderId + "\n" +
                                "Product: " + productName + "\n" +
                                "Quantity: " + quantity + "\n" +
                                "Total: ₱" + String.format("%,.2f", total) + "\n" +
                                "Stock reduced by " + quantity + " units.";
                
                JOptionPane.showMessageDialog(formPanel, message);
                return true;
                
            } catch (SQLException e) {
                if (conn != null) {
                    try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
                }
                JOptionPane.showMessageDialog(formPanel, "Database error: " + e.getMessage());
                return false;
            } finally {
                try {
                    if (insertOrderStmt != null) insertOrderStmt.close();
                    if (updateStockStmt != null) updateStockStmt.close();
                    if (conn != null) {
                        conn.setAutoCommit(true);
                        conn.close();
                    }
                } catch (SQLException e) { e.printStackTrace(); }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(formPanel, "Please enter valid numbers for quantity and price!");
            return false;
        }
    }
    
    // ==================== UPDATE STATUS WITH INCOME TRANSACTION ====================
    
    private void showUpdateStatusDialog() {
        int selectedRow = orderTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order to update!");
            return;
        }
        
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 6);
        String customerName = (String) tableModel.getValueAt(selectedRow, 1);
        String productName = (String) tableModel.getValueAt(selectedRow, 2);
        int quantity = (int) tableModel.getValueAt(selectedRow, 3);
        String totalStr = ((String) tableModel.getValueAt(selectedRow, 5)).replace("₱", "").replace(",", "");
        double total = Double.parseDouble(totalStr);
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Update Order Status", true);
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Order ID:"), gbc);
        gbc.gridx = 1;
        JLabel idLabel = new JLabel(String.valueOf(id));
        idLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(idLabel, gbc);
        
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Customer:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(customerName), gbc);
        
        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Product:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(productName + " x" + quantity), gbc);
        
        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(new JLabel("Amount:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(String.format("₱%,.2f", total)), gbc);
        
        gbc.gridy = 4;
        gbc.gridx = 0;
        panel.add(new JLabel("Current Status:"), gbc);
        gbc.gridx = 1;
        JLabel currentStatusLabel = new JLabel(currentStatus);
        currentStatusLabel.setForeground(getStatusTextColor(currentStatus));
        currentStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(currentStatusLabel, gbc);
        
        gbc.gridy = 5;
        gbc.gridx = 0;
        panel.add(new JLabel("New Status:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Pending", "Processing", "Shipped", "Delivered", "Cancelled"});
        statusCombo.setSelectedItem(currentStatus);
        statusCombo.setPreferredSize(new Dimension(180, 32));
        panel.add(statusCombo, gbc);
        
        if (currentStatus.equals("Delivered")) {
            JLabel warningLabel = new JLabel("⚠️ This order is already delivered. Changing status will not affect finance.");
            warningLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            warningLabel.setForeground(WARNING_COLOR);
            gbc.gridy = 6;
            gbc.gridx = 0;
            gbc.gridwidth = 2;
            panel.add(warningLabel, gbc);
        }
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JButton updateBtn = createDialogButton("Update", WARNING_COLOR);
        JButton cancelBtn = createDialogButton("Cancel", new Color(107, 114, 128));
        
        updateBtn.addActionListener(e -> {
            String newStatus = (String) statusCombo.getSelectedItem();
            if (updateOrderStatus(id, newStatus, customerName, productName, quantity, total)) {
                refreshTable();
                dialog.dispose();
            }
        });
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(updateBtn);
        buttonPanel.add(cancelBtn);
        
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private Color getStatusTextColor(String status) {
        if (status == null) return Color.BLACK;
        switch (status) {
            case "Delivered": return new Color(22, 163, 74);
            case "Pending": return new Color(161, 98, 7);
            case "Shipped": return new Color(37, 99, 235);
            case "Processing": return new Color(194, 65, 12);
            case "Cancelled": return new Color(220, 38, 38);
            default: return Color.BLACK;
        }
    }
    
    private boolean updateOrderStatus(int id, String newStatus, String customerName, String productName, int quantity, double total) {
        // First get the current status
        String currentStatus = "";
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement checkStmt = conn.prepareStatement("SELECT order_status FROM sales_orders WHERE id = ?");
            checkStmt.setInt(1, id);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                currentStatus = rs.getString("order_status");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error checking current status: " + e.getMessage());
            return false;
        }
        
        // If status is changing TO "Delivered" and wasn't delivered before, add income transaction
        if (newStatus.equals("Delivered") && !currentStatus.equals("Delivered")) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "This order will be marked as DELIVERED.\n\n" +
                "Order Details:\n" +
                "Customer: " + customerName + "\n" +
                "Product: " + productName + " x" + quantity + "\n" +
                "Amount: ₱" + String.format("%,.2f", total) + "\n\n" +
                "This will automatically add an INCOME transaction to the Finance module.\n\n" +
                "Proceed?",
                "Confirm Delivery & Income Recording",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            
            if (confirm != JOptionPane.YES_OPTION) {
                return false;
            }
            
            // Update order status AND add income transaction
            Connection conn = null;
            PreparedStatement updateStmt = null;
            PreparedStatement insertIncomeStmt = null;
            
            try {
                conn = DatabaseConnection.getConnection();
                conn.setAutoCommit(false);
                
                // Update order status
                String updateQuery = "UPDATE sales_orders SET order_status = ? WHERE id = ?";
                updateStmt = conn.prepareStatement(updateQuery);
                updateStmt.setString(1, newStatus);
                updateStmt.setInt(2, id);
                updateStmt.executeUpdate();
                
                // Add income transaction to finance
                String description = "Sales Income: Order #" + id + " - " + customerName + " (" + productName + " x" + quantity + ")";
                String incomeQuery = "INSERT INTO transactions (transaction_date, type, amount, description) VALUES (CURDATE(), 'Income', ?, ?)";
                insertIncomeStmt = conn.prepareStatement(incomeQuery);
                insertIncomeStmt.setDouble(1, total);
                insertIncomeStmt.setString(2, description);
                insertIncomeStmt.executeUpdate();
                
                conn.commit();
                
                JOptionPane.showMessageDialog(this, 
                    "Order status updated to: " + newStatus + "\n\n" +
                    "✅ Income transaction of ₱" + String.format("%,.2f", total) + " has been added to Finance.\n" +
                    "You can view it in Finance > Transaction panel.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                return true;
                
            } catch (SQLException e) {
                try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
                return false;
            } finally {
                try {
                    if (updateStmt != null) updateStmt.close();
                    if (insertIncomeStmt != null) insertIncomeStmt.close();
                    if (conn != null) {
                        conn.setAutoCommit(true);
                        conn.close();
                    }
                } catch (SQLException e) { e.printStackTrace(); }
            }
        } 
        // If status is changing FROM "Delivered" to something else, warn but don't remove transaction
        else if (currentStatus.equals("Delivered") && !newStatus.equals("Delivered")) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "⚠️ WARNING: This order was previously marked as DELIVERED.\n\n" +
                "An income transaction of ₱" + String.format("%,.2f", total) + " was already recorded in Finance.\n\n" +
                "Changing status to '" + newStatus + "' will NOT remove that transaction.\n" +
                "You may need to manually adjust it in the Finance module if needed.\n\n" +
                "Continue?",
                "Warning - Income Already Recorded",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm != JOptionPane.YES_OPTION) {
                return false;
            }
            
            // Just update status without affecting finance
            String updateQuery = "UPDATE sales_orders SET order_status = ? WHERE id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
                pstmt.setString(1, newStatus);
                pstmt.setInt(2, id);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Order status updated to: " + newStatus);
                return true;
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
                return false;
            }
        }
        else {
            // Just update status without affecting finance
            String updateQuery = "UPDATE sales_orders SET order_status = ? WHERE id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
                pstmt.setString(1, newStatus);
                pstmt.setInt(2, id);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Order status updated to: " + newStatus);
                return true;
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
                return false;
            }
        }
    }
    
    private void deleteOrder() {
        int selectedRow = orderTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order to delete!");
            return;
        }
        
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String customer = (String) tableModel.getValueAt(selectedRow, 1);
        String product = (String) tableModel.getValueAt(selectedRow, 2);
        int quantity = (int) tableModel.getValueAt(selectedRow, 3);
        String status = (String) tableModel.getValueAt(selectedRow, 6);
        
        StringBuilder message = new StringBuilder();
        message.append("Delete order:\n\n");
        message.append("Order ID: ").append(id).append("\n");
        message.append("Customer: ").append(customer).append("\n");
        message.append("Product: ").append(product).append(" x").append(quantity).append("\n");
        message.append("Status: ").append(status).append("\n\n");
        
        if (status.equals("Delivered")) {
            message.append("⚠️ WARNING: This order was already delivered!\n");
            message.append("An income transaction was recorded in Finance.\n");
            message.append("Deleting this order will NOT remove that transaction.\n");
            message.append("You may need to manually delete it from the Finance module.\n\n");
        }
        
        message.append("This action cannot be undone.");
        
        int confirm = JOptionPane.showConfirmDialog(this,
            message.toString(),
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            String query = "DELETE FROM sales_orders WHERE id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, id);
                int rowsDeleted = pstmt.executeUpdate();
                if (rowsDeleted > 0) {
                    refreshTable();
                    JOptionPane.showMessageDialog(this, "Order deleted successfully!");
                    
                    // After deletion, reset AUTO_INCREMENT to maintain proper IDs
                    ensureAutoIncrementCorrect();
                    
                    if (parentDashboard != null) {
                        parentDashboard.refreshDashboardStats();
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Order not found!");
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
}
