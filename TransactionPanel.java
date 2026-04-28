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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class TransactionPanel extends JPanel {
    private JTable transactionTable;
    private DefaultTableModel tableModel;
    
    // Store actual database IDs separately
    private java.util.List<Integer> transactionIds = new java.util.ArrayList<>();
    
    // Reference to BudgetPanel for real-time refresh
    private BudgetPanel budgetPanel;
    
    public TransactionPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        initComponents();
        refreshTable();
    }
    
    // Constructor with BudgetPanel reference for real-time updates
    public TransactionPanel(BudgetPanel budgetPanel) {
        this.budgetPanel = budgetPanel;
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        initComponents();
        refreshTable();
    }
    
    // Method to set BudgetPanel reference after construction
    public void setBudgetPanel(BudgetPanel budgetPanel) {
        this.budgetPanel = budgetPanel;
    }
    
    private void initComponents() {
        // Main panel with BorderLayout - fixed parts at NORTH and SOUTH, scrollable in CENTER
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 245, 245));
        
        // ===== NORTH SECTION (Fixed - Never Scrolls) =====
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));
        northPanel.setBackground(new Color(245, 245, 245));
        
        // Title
        JLabel titleLabel = new JLabel("Transaction");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        northPanel.add(titleLabel);
        
        mainPanel.add(northPanel, BorderLayout.NORTH);
        
        // ===== CENTER SECTION (Only Table Scrolls) =====
        // Transaction Record Section (Table only - scrollable)
        JPanel recordPanel = createRecordPanel();
        mainPanel.add(recordPanel, BorderLayout.CENTER);
        
        // ===== SOUTH SECTION (Fixed - Never Scrolls) =====
        JPanel southPanel = new JPanel();
        southPanel.setLayout(new BoxLayout(southPanel, BoxLayout.Y_AXIS));
        southPanel.setBackground(new Color(245, 245, 245));
        
        // Buttons Panel - Fixed at bottom
        JPanel buttonPanel = createButtonPanel();
        southPanel.add(buttonPanel);
        southPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        mainPanel.add(southPanel, BorderLayout.SOUTH);
        
        // Wrap main panel in scroll pane (only the table area will scroll because of the BorderLayout setup)
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(new Color(245, 245, 245));
        
        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createRecordPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Filter panel on top of table
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(new EmptyBorder(0, 0, 10, 0));
        
        JLabel filterLabel = new JLabel("Filter by Type:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterPanel.add(filterLabel);
        
        String[] filters = {"All", "Income", "Expense"};
        JComboBox<String> filterCombo = new JComboBox<>(filters);
        filterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterCombo.setPreferredSize(new Dimension(120, 30));
        filterCombo.addActionListener(e -> filterTable((String) filterCombo.getSelectedItem()));
        filterPanel.add(filterCombo);
        
        panel.add(filterPanel, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"No.", "Date", "Type", "Amount", "Description"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        transactionTable = new JTable(tableModel);
        transactionTable.setFillsViewportHeight(true);
        transactionTable.setRowHeight(35);
        transactionTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        transactionTable.setSelectionBackground(new Color(52, 152, 219, 50));
        
        // Table header styling
        JTableHeader header = transactionTable.getTableHeader();
        header.setBackground(new Color(52, 73, 94));
        header.setForeground(Color.BLACK);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        
        // Set column widths
        transactionTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        transactionTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        transactionTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        transactionTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        transactionTable.getColumnModel().getColumn(4).setPreferredWidth(350);
        
        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setPreferredSize(new Dimension(0, 350));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(20, 20, 15, 20)
        ));
        
        JButton addBtn = createStyledButton("ADD", new Color(46, 204, 113));
        JButton updateBtn = createStyledButton("UPDATE", new Color(241, 196, 15));
        JButton deleteBtn = createStyledButton("DELETE", new Color(231, 76, 60));
        JButton refreshBtn = createStyledButton("REFRESH", new Color(52, 152, 219));
        
        addBtn.addActionListener(e -> showAddTransactionDialog());
        updateBtn.addActionListener(e -> showUpdateTransactionDialog());
        deleteBtn.addActionListener(e -> showDeleteConfirmationDialog());
        refreshBtn.addActionListener(e -> refreshTable());
        
        panel.add(addBtn);
        panel.add(updateBtn);
        panel.add(deleteBtn);
        panel.add(refreshBtn);
        
        return panel;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(110, 40));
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
    
    // ==================== ADD TRANSACTION DIALOG ====================
    
    private void showAddTransactionDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Transaction", true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = createTransactionFormPanel(null);
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JButton saveBtn = createDialogButton("Save", new Color(46, 204, 113));
        JButton cancelBtn = createDialogButton("Cancel", new Color(149, 165, 166));
        
        saveBtn.addActionListener(e -> {
            if (saveTransactionFromForm(formPanel)) {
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
    
    // ==================== UPDATE TRANSACTION DIALOG ====================
    
    private void showUpdateTransactionDialog() {
        int selectedRow = transactionTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a transaction to update!");
            return;
        }
        
        int actualId = transactionIds.get(selectedRow);
        String currentDate = tableModel.getValueAt(selectedRow, 1).toString();
        String currentType = tableModel.getValueAt(selectedRow, 2).toString();
        String currentAmountStr = tableModel.getValueAt(selectedRow, 3).toString().replace("₱", "").replace(",", "");
        String currentDesc = tableModel.getValueAt(selectedRow, 4).toString();
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Update Transaction", true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        Object[] transactionData = {currentDate, currentType, Double.parseDouble(currentAmountStr), currentDesc};
        JPanel formPanel = createTransactionFormPanel(transactionData);
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JButton updateBtn = createDialogButton("Update", new Color(241, 196, 15));
        JButton cancelBtn = createDialogButton("Cancel", new Color(149, 165, 166));
        
        updateBtn.addActionListener(e -> {
            if (updateTransactionFromForm(formPanel, actualId)) {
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
    
    // ==================== DELETE TRANSACTION DIALOG ====================
    
    private void showDeleteConfirmationDialog() {
        int selectedRow = transactionTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a transaction to delete!");
            return;
        }
        
        int actualId = transactionIds.get(selectedRow);
        String date = tableModel.getValueAt(selectedRow, 1).toString();
        String type = tableModel.getValueAt(selectedRow, 2).toString();
        String amount = tableModel.getValueAt(selectedRow, 3).toString();
        String description = tableModel.getValueAt(selectedRow, 4).toString();
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this transaction?\n\n" +
            "Date: " + date + "\n" +
            "Type: " + type + "\n" +
            "Amount: " + amount + "\n" +
            "Description: " + description,
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            deleteTransaction(actualId);
        }
    }
    
    // ==================== FORM PANEL CREATION ====================
    
    private JPanel createTransactionFormPanel(Object[] transactionData) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Date field
        JTextField dateField = new JTextField(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE), 15);
        dateField.setPreferredSize(new Dimension(250, 35));
        
        // Type combo
        String[] types = {"Income", "Expense"};
        JComboBox<String> typeCombo = new JComboBox<>(types);
        typeCombo.setPreferredSize(new Dimension(250, 35));
        
        // Amount fields (with quick select dropdown)
        JPanel amountPanel = new JPanel(new BorderLayout(5, 0));
        amountPanel.setBackground(Color.WHITE);
        Integer[] quickAmounts = {1000, 2000, 3000, 4000, 5000, 10000};
        JComboBox<Integer> amountCombo = new JComboBox<>(quickAmounts);
        amountCombo.setPreferredSize(new Dimension(100, 35));
        JTextField amountField = new JTextField(15);
        amountField.setPreferredSize(new Dimension(150, 35));
        amountCombo.addActionListener(e -> {
            if (amountCombo.getSelectedItem() != null) {
                amountField.setText(amountCombo.getSelectedItem().toString());
            }
        });
        amountPanel.add(amountCombo, BorderLayout.WEST);
        amountPanel.add(amountField, BorderLayout.CENTER);
        
        // Description fields (with dropdown)
        JPanel descPanel = new JPanel(new BorderLayout(5, 0));
        descPanel.setBackground(Color.WHITE);
        String[] incomeDescs = {"Salary", "Sales", "Investment", "Other Income"};
        String[] expenseDescs = {"Raw Materials", "Labor", "Utilities", "Maintenance", "Transportation", "Other Expense"};
        JComboBox<String> descCombo = new JComboBox<>(incomeDescs);
        descCombo.setPreferredSize(new Dimension(150, 35));
        JTextField descField = new JTextField(15);
        descField.setPreferredSize(new Dimension(250, 35));
        descCombo.addActionListener(e -> {
            if (descCombo.getSelectedItem() != null) {
                descField.setText(descCombo.getSelectedItem().toString());
            }
        });
        descPanel.add(descCombo, BorderLayout.WEST);
        descPanel.add(descField, BorderLayout.CENTER);
        
        // Update description combo when type changes
        typeCombo.addActionListener(e -> {
            descCombo.removeAllItems();
            if ("Income".equals(typeCombo.getSelectedItem())) {
                for (String desc : incomeDescs) {
                    descCombo.addItem(desc);
                }
            } else {
                for (String desc : expenseDescs) {
                    descCombo.addItem(desc);
                }
            }
        });
        
        // If updating existing transaction, populate fields
        if (transactionData != null) {
            dateField.setText((String) transactionData[0]);
            typeCombo.setSelectedItem(transactionData[1]);
            amountField.setText(String.valueOf(transactionData[2]));
            descField.setText((String) transactionData[3]);
            
            // Update description combo based on type and set selected value
            if ("Income".equals(transactionData[1])) {
                descCombo.removeAllItems();
                for (String desc : incomeDescs) {
                    descCombo.addItem(desc);
                }
            } else {
                descCombo.removeAllItems();
                for (String desc : expenseDescs) {
                    descCombo.addItem(desc);
                }
            }
            
            // Try to match the description with an item in the combo
            String currentDesc = (String) transactionData[3];
            for (int i = 0; i < descCombo.getItemCount(); i++) {
                if (descCombo.getItemAt(i).equals(currentDesc)) {
                    descCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        
        // Layout the form
        gbc.gridy = 0;
        panel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridy = 1;
        panel.add(dateField, gbc);
        
        gbc.gridy = 2;
        panel.add(new JLabel("Transaction Type:"), gbc);
        gbc.gridy = 3;
        panel.add(typeCombo, gbc);
        
        gbc.gridy = 4;
        panel.add(new JLabel("Amount (₱):"), gbc);
        gbc.gridy = 5;
        panel.add(amountPanel, gbc);
        
        gbc.gridy = 6;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridy = 7;
        panel.add(descPanel, gbc);
        
        // Store references in panel client properties for later retrieval
        panel.putClientProperty("dateField", dateField);
        panel.putClientProperty("typeCombo", typeCombo);
        panel.putClientProperty("amountField", amountField);
        panel.putClientProperty("descField", descField);
        
        return panel;
    }
    
    // ==================== SAVE TRANSACTION ====================
    
    private boolean saveTransactionFromForm(JPanel formPanel) {
        JTextField dateField = (JTextField) formPanel.getClientProperty("dateField");
        JComboBox<String> typeCombo = (JComboBox<String>) formPanel.getClientProperty("typeCombo");
        JTextField amountField = (JTextField) formPanel.getClientProperty("amountField");
        JTextField descField = (JTextField) formPanel.getClientProperty("descField");
        
        String date = dateField.getText().trim();
        String type = (String) typeCombo.getSelectedItem();
        String amountStr = amountField.getText().trim();
        String description = descField.getText().trim();
        
        if (date.isEmpty() || amountStr.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(formPanel, "All fields are required!");
            return false;
        }
        
        try {
            double amount = Double.parseDouble(amountStr);
            
            String query = "INSERT INTO transactions (transaction_date, type, amount, description) VALUES (?, ?, ?, ?)";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setString(1, date);
                pstmt.setString(2, type);
                pstmt.setDouble(3, amount);
                pstmt.setString(4, description);
                
                pstmt.executeUpdate();
                
                // Success message with appropriate feedback
                if (type.equals("Expense")) {
                    JOptionPane.showMessageDialog(formPanel, 
                        "Expense transaction added successfully!\n\n" +
                        "Amount: ₱" + String.format("%,.2f", amount) + "\n" +
                        "Category: " + description + "\n\n" +
                        "This expense has been automatically recorded in the Budget panel.",
                        "Expense Added",
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(formPanel, 
                        "Income transaction added successfully!\n\n" +
                        "Amount: ₱" + String.format("%,.2f", amount),
                        "Income Added",
                        JOptionPane.INFORMATION_MESSAGE);
                }
                
                // Refresh BudgetPanel if it exists
                if (budgetPanel != null) {
                    SwingUtilities.invokeLater(() -> {
                        budgetPanel.refreshBudgetData();
                    });
                }
                
                return true;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(formPanel, "Invalid amount! Please enter a valid number.");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(formPanel, "Error: " + e.getMessage());
        }
        return false;
    }
    
    // ==================== UPDATE TRANSACTION ====================
    
    private boolean updateTransactionFromForm(JPanel formPanel, int transactionId) {
        JTextField dateField = (JTextField) formPanel.getClientProperty("dateField");
        JComboBox<String> typeCombo = (JComboBox<String>) formPanel.getClientProperty("typeCombo");
        JTextField amountField = (JTextField) formPanel.getClientProperty("amountField");
        JTextField descField = (JTextField) formPanel.getClientProperty("descField");
        
        String date = dateField.getText().trim();
        String type = (String) typeCombo.getSelectedItem();
        String amountStr = amountField.getText().trim();
        String description = descField.getText().trim();
        
        if (date.isEmpty() || amountStr.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(formPanel, "All fields are required!");
            return false;
        }
        
        try {
            double amount = Double.parseDouble(amountStr);
            
            String query = "UPDATE transactions SET transaction_date = ?, type = ?, amount = ?, description = ? WHERE id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setString(1, date);
                pstmt.setString(2, type);
                pstmt.setDouble(3, amount);
                pstmt.setString(4, description);
                pstmt.setInt(5, transactionId);
                
                int rowsUpdated = pstmt.executeUpdate();
                if (rowsUpdated > 0) {
                    JOptionPane.showMessageDialog(formPanel, "Transaction updated successfully!");
                    
                    // Refresh BudgetPanel if it exists and it's an expense
                    if (budgetPanel != null && type.equals("Expense")) {
                        SwingUtilities.invokeLater(() -> {
                            budgetPanel.refreshBudgetData();
                        });
                    }
                    
                    return true;
                } else {
                    JOptionPane.showMessageDialog(formPanel, "Transaction not found!");
                    return false;
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(formPanel, "Invalid amount! Please enter a valid number.");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(formPanel, "Error: " + e.getMessage());
        }
        return false;
    }
    
    // ==================== DELETE TRANSACTION ====================
    
    private void deleteTransaction(int transactionId) {
        String selectQuery = "SELECT * FROM transactions WHERE id = ?";
        String insertBinQuery = "INSERT INTO recycle_bin (transaction_id, transaction_date, type, amount, description, deleted_datetime, deleted_by) VALUES (?, ?, ?, ?, ?, NOW(), ?)";
        String deleteQuery = "DELETE FROM transactions WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement selectStmt = null;
        PreparedStatement insertStmt = null;
        PreparedStatement deleteStmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            
            selectStmt = conn.prepareStatement(selectQuery);
            selectStmt.setInt(1, transactionId);
            rs = selectStmt.executeQuery();
            
            if (rs.next()) {
                insertStmt = conn.prepareStatement(insertBinQuery);
                insertStmt.setInt(1, transactionId);
                insertStmt.setDate(2, rs.getDate("transaction_date"));
                insertStmt.setString(3, rs.getString("type"));
                insertStmt.setDouble(4, rs.getDouble("amount"));
                insertStmt.setString(5, rs.getString("description"));
                insertStmt.setString(6, getCurrentUser());
                insertStmt.executeUpdate();
                
                deleteStmt = conn.prepareStatement(deleteQuery);
                deleteStmt.setInt(1, transactionId);
                int rowsDeleted = deleteStmt.executeUpdate();
                
                if (rowsDeleted > 0) {
                    conn.commit();
                    JOptionPane.showMessageDialog(this, "Transaction moved to recycle bin successfully!");
                    refreshTable();
                    
                    // Refresh BudgetPanel if it exists
                    if (budgetPanel != null) {
                        SwingUtilities.invokeLater(() -> {
                            budgetPanel.refreshBudgetData();
                        });
                    }
                } else {
                    conn.rollback();
                    JOptionPane.showMessageDialog(this, "Transaction not found!");
                }
            } else {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "Transaction not found!");
            }
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (selectStmt != null) selectStmt.close();
                if (insertStmt != null) insertStmt.close();
                if (deleteStmt != null) deleteStmt.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    // ==================== HELPER METHODS ====================
    
    private String getCurrentUser() {
        return "Admin";
    }
    
    private void filterTable(String filter) {
        tableModel.setRowCount(0);
        transactionIds.clear();
        
        String query;
        if ("All".equals(filter)) {
            query = "SELECT * FROM transactions ORDER BY id ASC";
        } else {
            query = "SELECT * FROM transactions WHERE type = ? ORDER BY id ASC";
        }
        
        int sequenceNumber = 1;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            if (!"All".equals(filter)) {
                pstmt.setString(1, filter);
            }
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                int actualId = rs.getInt("id");
                transactionIds.add(actualId);
                
                Object[] row = {
                    sequenceNumber++,
                    rs.getDate("transaction_date"),
                    rs.getString("type"),
                    String.format("₱%,.2f", rs.getDouble("amount")),
                    rs.getString("description")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void refreshTable() {
        filterTable("All");
    }
}
