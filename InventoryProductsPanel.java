// InventoryProductsPanel.java
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

public class InventoryProductsPanel extends JPanel {
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JTextField searchField;
    private JComboBox<String> categoryFilterCombo;
    private java.util.ArrayList<Integer> productIds = new java.util.ArrayList<>();
    
    private InventoryDashboard parentDashboard;
    
    private JButton addProductBtn;
    private JButton updateProductBtn;
    private JButton deleteProductBtn;
    
    private final Color PASTEL_RED = new Color(255, 205, 210);
    private final Color NORMAL_COLOR = Color.WHITE;
    
    private final Color PRIMARY_COLOR = new Color(67, 97, 238);
    private final Color SUCCESS_COLOR = new Color(16, 185, 129);
    private final Color WARNING_COLOR = new Color(245, 158, 11);
    private final Color DANGER_COLOR = new Color(239, 68, 68);
    private final Color LIGHT_BG = new Color(249, 250, 251);
    
    public InventoryProductsPanel() {
        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        String[] columns = {"ID", "Product Name", "Category", "Stock", "Price"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        initComponents();
    }
    
    public void setParentDashboard(InventoryDashboard dashboard) {
        this.parentDashboard = dashboard;
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(LIGHT_BG);
        
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));
        northPanel.setBackground(LIGHT_BG);
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("Products Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(31, 41, 55));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        northPanel.add(headerPanel);
        northPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JPanel searchPanel = createSearchPanel();
        northPanel.add(searchPanel);
        northPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        mainPanel.add(northPanel, BorderLayout.NORTH);
        
        productTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    if (column == 3) {
                        try {
                            int stock = Integer.parseInt(getValueAt(row, column).toString());
                            if (stock < 20) {
                                c.setBackground(PASTEL_RED);
                                c.setForeground(Color.BLACK);
                            } else {
                                c.setBackground(NORMAL_COLOR);
                                c.setForeground(Color.BLACK);
                            }
                        } catch (NumberFormatException e) {
                            c.setBackground(NORMAL_COLOR);
                            c.setForeground(Color.BLACK);
                        }
                    } else {
                        c.setBackground(NORMAL_COLOR);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        };
        
        productTable.setRowHeight(35);
        productTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        productTable.setSelectionBackground(new Color(67, 97, 238, 50));
        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtonState();
            }
        });
        
        JTableHeader header = productTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(LIGHT_BG);
        header.setForeground(new Color(31, 41, 55));
        
        productTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        productTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        productTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        productTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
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
        
        loadCategories();
        refreshTable();
    }
    
    private void updateButtonState() {
        boolean hasSelection = productTable.getSelectedRow() != -1;
        if (updateProductBtn != null) {
            updateProductBtn.setEnabled(hasSelection);
        }
        if (deleteProductBtn != null) {
            deleteProductBtn.setEnabled(hasSelection);
        }
    }
    
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JPanel searchLeftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchLeftPanel.setOpaque(false);
        
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchLeftPanel.add(searchLabel);
        
        searchField = new JTextField(25);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(250, 32));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { performRealTimeSearch(); }
            @Override
            public void removeUpdate(DocumentEvent e) { performRealTimeSearch(); }
            @Override
            public void changedUpdate(DocumentEvent e) { performRealTimeSearch(); }
        });
        searchLeftPanel.add(searchField);
        
        JPanel searchRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchRightPanel.setOpaque(false);
        
        JLabel filterLabel = new JLabel("Category:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchRightPanel.add(filterLabel);
        
        categoryFilterCombo = new JComboBox<>();
        categoryFilterCombo.setPreferredSize(new Dimension(150, 32));
        categoryFilterCombo.addActionListener(e -> performRealTimeSearch());
        searchRightPanel.add(categoryFilterCombo);
        
        JButton resetBtn = createStyledButton("Reset Filters", new Color(107, 114, 128));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            if (categoryFilterCombo != null && categoryFilterCombo.getItemCount() > 0) {
                categoryFilterCombo.setSelectedIndex(0);
            }
        });
        searchRightPanel.add(resetBtn);
        
        panel.add(searchLeftPanel, BorderLayout.WEST);
        panel.add(searchRightPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private void loadCategories() {
        if (categoryFilterCombo == null) return;
        
        categoryFilterCombo.removeAllItems();
        categoryFilterCombo.addItem("All Categories");
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT DISTINCT category FROM products ORDER BY category");
            while (rs.next()) {
                categoryFilterCombo.addItem(rs.getString("category"));
            }
        } catch (SQLException e) {
            // Silent catch
        }
    }
    
    private void performRealTimeSearch() {
        if (tableModel == null) return;
        
        String searchText = searchField != null ? searchField.getText().trim().toLowerCase() : "";
        String selectedCategory = (categoryFilterCombo != null && categoryFilterCombo.getSelectedItem() != null) 
                ? (String) categoryFilterCombo.getSelectedItem() : "All Categories";
        
        tableModel.setRowCount(0);
        productIds.clear();
        
        StringBuilder query = new StringBuilder("SELECT * FROM products WHERE 1=1");
        java.util.ArrayList<String> params = new java.util.ArrayList<>();
        
        if (!searchText.isEmpty()) {
            query.append(" AND (LOWER(product_name) LIKE ? OR LOWER(category) LIKE ?)");
            params.add("%" + searchText + "%");
            params.add("%" + searchText + "%");
        }
        
        if (selectedCategory != null && !selectedCategory.equals("All Categories")) {
            query.append(" AND category = ?");
            params.add(selectedCategory);
        }
        
        query.append(" ORDER BY id");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                pstmt.setString(i + 1, params.get(i));
            }
            
            ResultSet rs = pstmt.executeQuery();
            int count = 0;
            int displayId = 1;
            
            while (rs.next()) {
                int dbId = rs.getInt("id");
                productIds.add(dbId);
                Object[] row = {
                    displayId++,  // Display sequential ID starting from 1
                    rs.getString("product_name"),
                    rs.getString("category"),
                    rs.getInt("stock"),
                    String.format("₱%,.2f", rs.getDouble("price"))
                };
                tableModel.addRow(row);
                count++;
            }
            
            String filterInfo = "";
            if (!searchText.isEmpty()) filterInfo += " search: '" + searchText + "'";
            if (selectedCategory != null && !selectedCategory.equals("All Categories")) filterInfo += " category: " + selectedCategory;
            if (statusLabel != null) {
                statusLabel.setText("Found " + count + " product(s)" + (filterInfo.isEmpty() ? "" : " (" + filterInfo + ")"));
            }
            updateButtonState();
            
        } catch (SQLException e) {
            if (statusLabel != null) {
                statusLabel.setText("Error: " + e.getMessage());
            }
        }
    }
    
    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235)),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        addProductBtn = createActionButton("➕ ADD PRODUCT", SUCCESS_COLOR);
        updateProductBtn = createActionButton("✏️ UPDATE PRODUCT", WARNING_COLOR);
        deleteProductBtn = createActionButton("🗑️ DELETE PRODUCT", DANGER_COLOR);
        JButton refreshBtn = createActionButton("🔄 REFRESH", PRIMARY_COLOR);
        
        updateProductBtn.setEnabled(false);
        deleteProductBtn.setEnabled(false);
        
        addProductBtn.addActionListener(e -> showAddProductDialog());
        updateProductBtn.addActionListener(e -> showUpdateProductDialog());
        deleteProductBtn.addActionListener(e -> deleteProduct());
        refreshBtn.addActionListener(e -> {
            loadCategories();
            refreshTable();
        });
        
        panel.add(addProductBtn);
        panel.add(updateProductBtn);
        panel.add(deleteProductBtn);
        panel.add(refreshBtn);
        
        return panel;
    }
    
    private JButton createActionButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            public void setEnabled(boolean enabled) {
                super.setEnabled(enabled);
                if (!enabled) {
                    setBackground(bgColor.darker());
                } else {
                    setBackground(bgColor);
                }
            }
        };
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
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
        button.setPreferredSize(new Dimension(120, 32));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    public void refreshTable() {
        if (searchField != null) {
            searchField.setText("");
        }
        if (categoryFilterCombo != null && categoryFilterCombo.getItemCount() > 0) {
            categoryFilterCombo.setSelectedIndex(0);
        }
        performRealTimeSearch();
        if (parentDashboard != null) {
            parentDashboard.refreshDashboardStats();
            parentDashboard.refreshCharts();
        }
    }
    
    private void showAddProductDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Product", true);
        dialog.setSize(500, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = createProductFormPanel(null);
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JButton saveBtn = createDialogButton("Save", SUCCESS_COLOR);
        JButton cancelBtn = createDialogButton("Cancel", new Color(107, 114, 128));
        
        saveBtn.addActionListener(e -> {
            if (saveProductFromForm(formPanel)) {
                loadCategories();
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
    
    private void showUpdateProductDialog() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to update!");
            return;
        }
        
        // Get the actual database ID from our stored list
        int actualDbId = productIds.get(selectedRow);
        String name = (String) tableModel.getValueAt(selectedRow, 1);
        String category = (String) tableModel.getValueAt(selectedRow, 2);
        int stock = (int) tableModel.getValueAt(selectedRow, 3);
        String priceStr = ((String) tableModel.getValueAt(selectedRow, 4)).replace("₱", "").replace(",", "");
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Update Product", true);
        dialog.setSize(500, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = createProductFormPanelForUpdate(actualDbId, name, category, stock, priceStr);
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JButton updateBtn = createDialogButton("Update", WARNING_COLOR);
        JButton cancelBtn = createDialogButton("Cancel", new Color(107, 114, 128));
        
        updateBtn.addActionListener(e -> {
            if (updateProductFromForm(formPanel, actualDbId)) {
                loadCategories();
                refreshTable();
                dialog.dispose();
            }
        });
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(updateBtn);
        buttonPanel.add(cancelBtn);
        
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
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
    
    private JPanel createProductFormPanel(Object[] productData) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        JTextField nameField = new JTextField(15);
        nameField.setPreferredSize(new Dimension(250, 32));
        String[] categories = {"Electronics", "Accessories", "Furniture", "Tools", "Other"};
        JComboBox<String> categoryCombo = new JComboBox<>(categories);
        categoryCombo.setPreferredSize(new Dimension(250, 32));
        JTextField stockField = new JTextField(15);
        stockField.setPreferredSize(new Dimension(250, 32));
        JTextField priceField = new JTextField(15);
        priceField.setPreferredSize(new Dimension(250, 32));
        
        if (productData != null) {
            nameField.setText((String) productData[0]);
            categoryCombo.setSelectedItem(productData[1]);
            stockField.setText(String.valueOf(productData[2]));
            priceField.setText(String.valueOf(productData[3]));
        }
        
        gbc.gridy = 0;
        panel.add(new JLabel("Product Name:"), gbc);
        gbc.gridy = 1;
        panel.add(nameField, gbc);
        gbc.gridy = 2;
        panel.add(new JLabel("Category:"), gbc);
        gbc.gridy = 3;
        panel.add(categoryCombo, gbc);
        gbc.gridy = 4;
        panel.add(new JLabel("Stock Quantity:"), gbc);
        gbc.gridy = 5;
        panel.add(stockField, gbc);
        gbc.gridy = 6;
        panel.add(new JLabel("Price (₱):"), gbc);
        gbc.gridy = 7;
        panel.add(priceField, gbc);
        
        gbc.gridy = 8;
        JLabel noteLabel = new JLabel("Note: Products with stock below 20 will appear in pastel red");
        noteLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        noteLabel.setForeground(new Color(107, 114, 128));
        panel.add(noteLabel, gbc);
        
        panel.putClientProperty("nameField", nameField);
        panel.putClientProperty("categoryCombo", categoryCombo);
        panel.putClientProperty("stockField", stockField);
        panel.putClientProperty("priceField", priceField);
        
        return panel;
    }
    
    private JPanel createProductFormPanelForUpdate(int id, String name, String category, int stock, String price) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        JTextField idField = new JTextField(String.valueOf(id));
        idField.setEnabled(false);
        idField.setPreferredSize(new Dimension(250, 32));
        JTextField nameField = new JTextField(name);
        nameField.setPreferredSize(new Dimension(250, 32));
        String[] categories = {"Electronics", "Accessories", "Furniture", "Tools", "Other"};
        JComboBox<String> categoryCombo = new JComboBox<>(categories);
        categoryCombo.setPreferredSize(new Dimension(250, 32));
        categoryCombo.setSelectedItem(category);
        JTextField stockField = new JTextField(String.valueOf(stock));
        stockField.setPreferredSize(new Dimension(250, 32));
        JTextField priceField = new JTextField(price);
        priceField.setPreferredSize(new Dimension(250, 32));
        
        gbc.gridy = 0;
        panel.add(new JLabel("Product ID:"), gbc);
        gbc.gridy = 1;
        panel.add(idField, gbc);
        gbc.gridy = 2;
        panel.add(new JLabel("Product Name:"), gbc);
        gbc.gridy = 3;
        panel.add(nameField, gbc);
        gbc.gridy = 4;
        panel.add(new JLabel("Category:"), gbc);
        gbc.gridy = 5;
        panel.add(categoryCombo, gbc);
        gbc.gridy = 6;
        panel.add(new JLabel("Stock Quantity:"), gbc);
        gbc.gridy = 7;
        panel.add(stockField, gbc);
        gbc.gridy = 8;
        panel.add(new JLabel("Price (₱):"), gbc);
        gbc.gridy = 9;
        panel.add(priceField, gbc);
        
        gbc.gridy = 10;
        JLabel noteLabel = new JLabel("Note: Products with stock below 20 will appear in pastel red");
        noteLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        noteLabel.setForeground(new Color(107, 114, 128));
        panel.add(noteLabel, gbc);
        
        panel.putClientProperty("nameField", nameField);
        panel.putClientProperty("categoryCombo", categoryCombo);
        panel.putClientProperty("stockField", stockField);
        panel.putClientProperty("priceField", priceField);
        
        return panel;
    }
    
    private boolean saveProductFromForm(JPanel formPanel) {
        JTextField nameField = (JTextField) formPanel.getClientProperty("nameField");
        @SuppressWarnings("unchecked")
        JComboBox<String> categoryCombo = (JComboBox<String>) formPanel.getClientProperty("categoryCombo");
        JTextField stockField = (JTextField) formPanel.getClientProperty("stockField");
        JTextField priceField = (JTextField) formPanel.getClientProperty("priceField");
        
        try {
            String name = nameField.getText().trim();
            String category = (String) categoryCombo.getSelectedItem();
            int stock = Integer.parseInt(stockField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());
            
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(formPanel, "Product name is required!");
                return false;
            }
            
            if (stock < 0) {
                JOptionPane.showMessageDialog(formPanel, "Stock cannot be negative!");
                return false;
            }
            
            if (price < 0) {
                JOptionPane.showMessageDialog(formPanel, "Price cannot be negative!");
                return false;
            }
            
            if (stock < 20) {
                int confirm = JOptionPane.showConfirmDialog(formPanel,
                    "Warning: Stock level (" + stock + ") is below 20. This product will be highlighted in pastel red.\nContinue?",
                    "Low Stock Warning",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                if (confirm != JOptionPane.YES_OPTION) {
                    return false;
                }
            }
            
            String query = "INSERT INTO products (product_name, category, stock, price) VALUES (?, ?, ?, ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, name);
                pstmt.setString(2, category);
                pstmt.setInt(3, stock);
                pstmt.setDouble(4, price);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(formPanel, "Product added successfully!");
                
                if (parentDashboard != null) {
                    parentDashboard.refreshDashboardStats();
                    parentDashboard.refreshCharts();
                }
                
                return true;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(formPanel, "Please enter valid numbers for stock and price!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(formPanel, "Error: " + e.getMessage());
        }
        return false;
    }
    
    private boolean updateProductFromForm(JPanel formPanel, int id) {
        JTextField nameField = (JTextField) formPanel.getClientProperty("nameField");
        @SuppressWarnings("unchecked")
        JComboBox<String> categoryCombo = (JComboBox<String>) formPanel.getClientProperty("categoryCombo");
        JTextField stockField = (JTextField) formPanel.getClientProperty("stockField");
        JTextField priceField = (JTextField) formPanel.getClientProperty("priceField");
        
        try {
            String name = nameField.getText().trim();
            String category = (String) categoryCombo.getSelectedItem();
            int stock = Integer.parseInt(stockField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());
            
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(formPanel, "Product name is required!");
                return false;
            }
            
            if (stock < 0) {
                JOptionPane.showMessageDialog(formPanel, "Stock cannot be negative!");
                return false;
            }
            
            if (price < 0) {
                JOptionPane.showMessageDialog(formPanel, "Price cannot be negative!");
                return false;
            }
            
            if (stock < 20) {
                int confirm = JOptionPane.showConfirmDialog(formPanel,
                    "Warning: Stock level (" + stock + ") is below 20. This product will be highlighted in pastel red.\nContinue?",
                    "Low Stock Warning",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                if (confirm != JOptionPane.YES_OPTION) {
                    return false;
                }
            }
            
            String query = "UPDATE products SET product_name=?, category=?, stock=?, price=? WHERE id=?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, name);
                pstmt.setString(2, category);
                pstmt.setInt(3, stock);
                pstmt.setDouble(4, price);
                pstmt.setInt(5, id);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(formPanel, "Product updated successfully!");
                
                if (parentDashboard != null) {
                    parentDashboard.refreshDashboardStats();
                    parentDashboard.refreshCharts();
                }
                
                return true;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(formPanel, "Please enter valid numbers for stock and price!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(formPanel, "Error: " + e.getMessage());
        }
        return false;
    }
    
    private void deleteProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to delete!");
            return;
        }
        
        int actualDbId = productIds.get(selectedRow);
        String name = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete product: " + name + "?\nThis will also delete all related sales records.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                PreparedStatement deleteSalesStmt = conn.prepareStatement("DELETE FROM sales WHERE product_id=?");
                deleteSalesStmt.setInt(1, actualDbId);
                deleteSalesStmt.executeUpdate();
                
                PreparedStatement pstmt = conn.prepareStatement("DELETE FROM products WHERE id=?");
                pstmt.setInt(1, actualDbId);
                pstmt.executeUpdate();
                
                loadCategories();
                refreshTable();
                JOptionPane.showMessageDialog(this, "Product deleted successfully!");
                
                if (parentDashboard != null) {
                    parentDashboard.refreshDashboardStats();
                    parentDashboard.refreshCharts();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
}
