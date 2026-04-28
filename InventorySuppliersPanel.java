// InventorySuppliersPanel.java
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

public class InventorySuppliersPanel extends JPanel {
    private JTable supplierTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private java.util.ArrayList<Integer> supplierIds = new java.util.ArrayList<>();
    
    private InventoryDashboard parentDashboard;
    
    private JButton addSupplierBtn;
    private JButton updateSupplierBtn;
    private JButton deleteSupplierBtn;
    
    private final Color PRIMARY_COLOR = new Color(67, 97, 238);
    private final Color SUCCESS_COLOR = new Color(16, 185, 129);
    private final Color WARNING_COLOR = new Color(245, 158, 11);
    private final Color DANGER_COLOR = new Color(239, 68, 68);
    private final Color LIGHT_BG = new Color(249, 250, 251);
    
    public InventorySuppliersPanel() {
        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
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
        JLabel titleLabel = new JLabel("Suppliers Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(31, 41, 55));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        northPanel.add(headerPanel);
        northPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JPanel searchPanel = createSearchPanel();
        northPanel.add(searchPanel);
        northPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        mainPanel.add(northPanel, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Supplier Name", "Contact", "Address"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        supplierTable = new JTable(tableModel);
        supplierTable.setRowHeight(35);
        supplierTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        supplierTable.setSelectionBackground(new Color(67, 97, 238, 50));
        supplierTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtonState();
            }
        });
        
        JTableHeader header = supplierTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(LIGHT_BG);
        header.setForeground(new Color(31, 41, 55));
        
        supplierTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        supplierTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        supplierTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        supplierTable.getColumnModel().getColumn(3).setPreferredWidth(300);
        
        JScrollPane scrollPane = new JScrollPane(supplierTable);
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
        
        refreshTable();
    }
    
    private void updateButtonState() {
        boolean hasSelection = supplierTable.getSelectedRow() != -1;
        if (updateSupplierBtn != null) {
            updateSupplierBtn.setEnabled(hasSelection);
        }
        if (deleteSupplierBtn != null) {
            deleteSupplierBtn.setEnabled(hasSelection);
        }
    }
    
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setOpaque(false);
        
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(searchLabel);
        
        JComboBox<String> searchTypeCombo = new JComboBox<>(new String[]{"By Name", "By Contact"});
        searchTypeCombo.setPreferredSize(new Dimension(100, 32));
        panel.add(searchTypeCombo);
        
        JTextField searchField = new JTextField(20);
        searchField.setPreferredSize(new Dimension(200, 32));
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
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235)),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        addSupplierBtn = createActionButton("➕ ADD SUPPLIER", SUCCESS_COLOR);
        updateSupplierBtn = createActionButton("✏️ UPDATE SUPPLIER", WARNING_COLOR);
        deleteSupplierBtn = createActionButton("🗑️ DELETE SUPPLIER", DANGER_COLOR);
        JButton refreshBtn = createActionButton("🔄 REFRESH", PRIMARY_COLOR);
        
        updateSupplierBtn.setEnabled(false);
        deleteSupplierBtn.setEnabled(false);
        
        addSupplierBtn.addActionListener(e -> showAddSupplierDialog());
        updateSupplierBtn.addActionListener(e -> showUpdateSupplierDialog());
        deleteSupplierBtn.addActionListener(e -> deleteSupplier());
        refreshBtn.addActionListener(e -> refreshTable());
        
        panel.add(addSupplierBtn);
        panel.add(updateSupplierBtn);
        panel.add(deleteSupplierBtn);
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
        supplierIds.clear();
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM suppliers ORDER BY id");
            
            int displayId = 1;
            
            while (rs.next()) {
                int dbId = rs.getInt("id");
                supplierIds.add(dbId);
                Object[] row = {
                    displayId++,  // Display sequential ID starting from 1
                    rs.getString("supplier_name"),
                    rs.getString("contact"),
                    rs.getString("address")
                };
                tableModel.addRow(row);
            }
            statusLabel.setText("Loaded " + tableModel.getRowCount() + " suppliers");
            updateButtonState();
            
            if (parentDashboard != null) {
                parentDashboard.refreshDashboardStats();
            }
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading suppliers: " + e.getMessage());
        }
    }
    
    private void performSearch(String searchText, String searchType) {
        if (searchText.trim().isEmpty()) {
            refreshTable();
            return;
        }
        
        tableModel.setRowCount(0);
        supplierIds.clear();
        String query = "SELECT * FROM suppliers WHERE " + 
                      (searchType.equals("By Name") ? "supplier_name LIKE ?" : "contact LIKE ?");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, "%" + searchText + "%");
            ResultSet rs = pstmt.executeQuery();
            
            int displayId = 1;
            
            while (rs.next()) {
                supplierIds.add(rs.getInt("id"));
                Object[] row = {
                    displayId++,  // Display sequential ID starting from 1
                    rs.getString("supplier_name"),
                    rs.getString("contact"),
                    rs.getString("address")
                };
                tableModel.addRow(row);
            }
            statusLabel.setText("Found " + tableModel.getRowCount() + " supplier(s)");
            updateButtonState();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching: " + e.getMessage());
        }
    }
    
    private void showAddSupplierDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Supplier", true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = createSupplierFormPanel(null);
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JButton saveBtn = createDialogButton("Save", SUCCESS_COLOR);
        JButton cancelBtn = createDialogButton("Cancel", new Color(107, 114, 128));
        
        saveBtn.addActionListener(e -> {
            if (saveSupplierFromForm(formPanel)) {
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
    
    private void showUpdateSupplierDialog() {
        int selectedRow = supplierTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a supplier to update!");
            return;
        }
        
        // Get the actual database ID from our stored list
        int actualDbId = supplierIds.get(selectedRow);
        String name = (String) tableModel.getValueAt(selectedRow, 1);
        String contact = (String) tableModel.getValueAt(selectedRow, 2);
        String address = (String) tableModel.getValueAt(selectedRow, 3);
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Update Supplier", true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = createSupplierFormPanelForUpdate(actualDbId, name, contact, address);
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JButton updateBtn = createDialogButton("Update", WARNING_COLOR);
        JButton cancelBtn = createDialogButton("Cancel", new Color(107, 114, 128));
        
        updateBtn.addActionListener(e -> {
            if (updateSupplierFromForm(formPanel, actualDbId)) {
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
    
    private JPanel createSupplierFormPanel(Object[] supplierData) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        JTextField nameField = new JTextField(15);
        nameField.setPreferredSize(new Dimension(250, 32));
        JTextField contactField = new JTextField(15);
        contactField.setPreferredSize(new Dimension(250, 32));
        JTextArea addressArea = new JTextArea(3, 20);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setPreferredSize(new Dimension(250, 60));
        addressScroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        if (supplierData != null) {
            nameField.setText((String) supplierData[0]);
            contactField.setText((String) supplierData[1]);
            addressArea.setText((String) supplierData[2]);
        }
        
        gbc.gridy = 0;
        panel.add(new JLabel("Supplier Name:"), gbc);
        gbc.gridy = 1;
        panel.add(nameField, gbc);
        gbc.gridy = 2;
        panel.add(new JLabel("Contact Number/Email:"), gbc);
        gbc.gridy = 3;
        panel.add(contactField, gbc);
        gbc.gridy = 4;
        panel.add(new JLabel("Address:"), gbc);
        gbc.gridy = 5;
        panel.add(addressScroll, gbc);
        
        panel.putClientProperty("nameField", nameField);
        panel.putClientProperty("contactField", contactField);
        panel.putClientProperty("addressArea", addressArea);
        
        return panel;
    }
    
    private JPanel createSupplierFormPanelForUpdate(int id, String name, String contact, String address) {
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
        JTextField contactField = new JTextField(contact);
        contactField.setPreferredSize(new Dimension(250, 32));
        JTextArea addressArea = new JTextArea(address, 3, 20);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setPreferredSize(new Dimension(250, 60));
        addressScroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        gbc.gridy = 0;
        panel.add(new JLabel("Supplier ID:"), gbc);
        gbc.gridy = 1;
        panel.add(idField, gbc);
        gbc.gridy = 2;
        panel.add(new JLabel("Supplier Name:"), gbc);
        gbc.gridy = 3;
        panel.add(nameField, gbc);
        gbc.gridy = 4;
        panel.add(new JLabel("Contact Number/Email:"), gbc);
        gbc.gridy = 5;
        panel.add(contactField, gbc);
        gbc.gridy = 6;
        panel.add(new JLabel("Address:"), gbc);
        gbc.gridy = 7;
        panel.add(addressScroll, gbc);
        
        panel.putClientProperty("nameField", nameField);
        panel.putClientProperty("contactField", contactField);
        panel.putClientProperty("addressArea", addressArea);
        
        return panel;
    }
    
    private boolean saveSupplierFromForm(JPanel formPanel) {
        JTextField nameField = (JTextField) formPanel.getClientProperty("nameField");
        JTextField contactField = (JTextField) formPanel.getClientProperty("contactField");
        JTextArea addressArea = (JTextArea) formPanel.getClientProperty("addressArea");
        
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(formPanel, "Supplier name is required!");
            return false;
        }
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "INSERT INTO suppliers (supplier_name, contact, address) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, name);
            pstmt.setString(2, contactField.getText().trim());
            pstmt.setString(3, addressArea.getText().trim());
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(formPanel, "Supplier added successfully!");
            
            if (parentDashboard != null) {
                parentDashboard.refreshDashboardStats();
            }
            
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(formPanel, "Error: " + e.getMessage());
            return false;
        }
    }
    
    private boolean updateSupplierFromForm(JPanel formPanel, int id) {
        JTextField nameField = (JTextField) formPanel.getClientProperty("nameField");
        JTextField contactField = (JTextField) formPanel.getClientProperty("contactField");
        JTextArea addressArea = (JTextArea) formPanel.getClientProperty("addressArea");
        
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(formPanel, "Supplier name is required!");
            return false;
        }
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "UPDATE suppliers SET supplier_name=?, contact=?, address=? WHERE id=?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, name);
            pstmt.setString(2, contactField.getText().trim());
            pstmt.setString(3, addressArea.getText().trim());
            pstmt.setInt(4, id);
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(formPanel, "Supplier updated successfully!");
            
            if (parentDashboard != null) {
                parentDashboard.refreshDashboardStats();
            }
            
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(formPanel, "Error: " + e.getMessage());
            return false;
        }
    }
    
    private void deleteSupplier() {
        int selectedRow = supplierTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a supplier to delete!");
            return;
        }
        
        int actualDbId = supplierIds.get(selectedRow);
        String name = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete supplier: " + name + "?\nThis action cannot be undone.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                PreparedStatement pstmt = conn.prepareStatement("DELETE FROM suppliers WHERE id=?");
                pstmt.setInt(1, actualDbId);
                int rowsDeleted = pstmt.executeUpdate();
                if (rowsDeleted > 0) {
                    refreshTable();
                    JOptionPane.showMessageDialog(this, "Supplier deleted successfully!");
                    
                    if (parentDashboard != null) {
                        parentDashboard.refreshDashboardStats();
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Supplier not found!");
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
}
