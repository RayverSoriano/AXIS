import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

public class BudgetPanel extends JPanel {
    private JTable expenseTable;
    private DefaultTableModel tableModel;
    private JLabel monthlyBudgetLabel, quarterlyBudgetLabel, annualBudgetLabel;
    private JPanel monthlyCard, quarterlyCard, annualCard;
    
    // Status card components
    private JLabel monthlyStatusAmount, quarterlyStatusAmount, annualStatusAmount;
    private JLabel monthlyStatusUsed, quarterlyStatusUsed, annualStatusUsed;
    private JProgressBar monthlyProgress, quarterlyProgress, annualProgress;
    
    // Store actual expense IDs
    private java.util.List<Integer> expenseIds = new java.util.ArrayList<>();
    
    public BudgetPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        initComponents();
        refreshTable();
        loadBudgetValues();
    }
    
    // Public method to refresh all budget data (called from TransactionPanel)
    public void refreshBudgetData() {
        // Refresh the expense records table
        refreshTable();
        
        // Update the budget status cards
        updateBudgetStatus();
        
        // Reload budget values from database
        loadBudgetValues();
        
        // Repaint the panel
        revalidate();
        repaint();
    }
    
    private void initComponents() {
        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(245, 245, 245));
        
        // Title
        JLabel titleLabel = new JLabel("Budget Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        mainPanel.add(titleLabel);
        
        // Budget Settings Section
        JPanel budgetSection = createBudgetSettingsPanel();
        mainPanel.add(budgetSection);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Budget Status Section
        JPanel statusSection = createBudgetStatusPanel();
        mainPanel.add(statusSection);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Expense Records Section
        JPanel recordsSection = createRecordsPanel();
        mainPanel.add(recordsSection);
        
        // Wrap in JScrollPane
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(new Color(245, 245, 245));
        
        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createBudgetSettingsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Header
        JLabel headerLabel = new JLabel("Budget Settings");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerLabel.setForeground(new Color(44, 62, 80));
        headerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(headerLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Three cards in a row
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        cardsPanel.setBackground(Color.WHITE);
        
        // Monthly Budget Card
        monthlyCard = createBudgetCard("Monthly", "monthly");
        cardsPanel.add(monthlyCard);
        
        // Quarterly Budget Card
        quarterlyCard = createBudgetCard("Quarterly", "quarterly");
        cardsPanel.add(quarterlyCard);
        
        // Annual Budget Card
        annualCard = createBudgetCard("Annual", "annual");
        cardsPanel.add(annualCard);
        
        panel.add(cardsPanel);
        
        return panel;
    }
    
    private JPanel createBudgetCard(String title, String type) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(new Color(52, 73, 94));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Amount Display (with CardLayout for editing)
        JPanel amountPanel = new JPanel(new CardLayout());
        amountPanel.setBackground(Color.WHITE);
        
        // Display mode
        JPanel displayPanel = new JPanel(new BorderLayout());
        displayPanel.setBackground(Color.WHITE);
        
        JLabel amountLabel = new JLabel("₱0.00");
        amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        amountLabel.setForeground(new Color(46, 204, 113));
        amountLabel.setHorizontalAlignment(SwingConstants.CENTER);
        displayPanel.add(amountLabel, BorderLayout.CENTER);
        
        // Edit mode
        JPanel editPanel = new JPanel(new BorderLayout(5, 0));
        editPanel.setBackground(Color.WHITE);
        JTextField editField = new JTextField();
        editField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        editField.setHorizontalAlignment(JTextField.CENTER);
        editPanel.add(editField, BorderLayout.CENTER);
        
        amountPanel.add(displayPanel, "display");
        amountPanel.add(editPanel, "edit");
        
        card.add(amountPanel);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton editBtn = new JButton("Edit");
        editBtn.setBackground(new Color(52, 152, 219));
        editBtn.setForeground(Color.WHITE);
        editBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        editBtn.setFocusPainted(false);
        editBtn.setBorderPainted(false);
        editBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        editBtn.setPreferredSize(new Dimension(80, 30));
        
        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        saveBtn.setFocusPainted(false);
        saveBtn.setBorderPainted(false);
        saveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveBtn.setPreferredSize(new Dimension(80, 30));
        saveBtn.setVisible(false);
        
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(231, 76, 60));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorderPainted(false);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.setPreferredSize(new Dimension(80, 30));
        cancelBtn.setVisible(false);
        
        buttonPanel.add(editBtn);
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        card.add(buttonPanel);
        
        // Store references
        if (type.equals("monthly")) {
            monthlyBudgetLabel = amountLabel;
        } else if (type.equals("quarterly")) {
            quarterlyBudgetLabel = amountLabel;
        } else {
            annualBudgetLabel = amountLabel;
        }
        
        // Action listeners
        CardLayout cl = (CardLayout) amountPanel.getLayout();
        
        editBtn.addActionListener(e -> {
            editField.setText(amountLabel.getText().replace("₱", "").replace(",", ""));
            cl.show(amountPanel, "edit");
            editBtn.setVisible(false);
            saveBtn.setVisible(true);
            cancelBtn.setVisible(true);
            editField.requestFocus();
        });
        
        saveBtn.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(editField.getText());
                String budgetType = "";
                if (type.equals("monthly")) budgetType = "Monthly";
                else if (type.equals("quarterly")) budgetType = "Quarterly";
                else budgetType = "Annual";
                
                saveBudgetValue(budgetType, amount);
                amountLabel.setText(String.format("₱%,.2f", amount));
                cl.show(amountPanel, "display");
                editBtn.setVisible(true);
                saveBtn.setVisible(false);
                cancelBtn.setVisible(false);
                updateBudgetStatus(); // Update status after saving
                JOptionPane.showMessageDialog(this, budgetType + " budget updated successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid amount!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelBtn.addActionListener(e -> {
            cl.show(amountPanel, "display");
            editBtn.setVisible(true);
            saveBtn.setVisible(false);
            cancelBtn.setVisible(false);
        });
        
        return card;
    }
    
    private JPanel createBudgetStatusPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel headerLabel = new JLabel("Budget Overview");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerLabel.setForeground(new Color(44, 62, 80));
        headerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(headerLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JPanel statusCardsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statusCardsPanel.setBackground(Color.WHITE);
        
        // Monthly Status Card
        JPanel monthlyStatusCard = createStatusCard("Monthly Budget", "monthly");
        statusCardsPanel.add(monthlyStatusCard);
        
        // Quarterly Status Card
        JPanel quarterlyStatusCard = createStatusCard("Quarterly Budget", "quarterly");
        statusCardsPanel.add(quarterlyStatusCard);
        
        // Annual Status Card
        JPanel annualStatusCard = createStatusCard("Annual Budget", "annual");
        statusCardsPanel.add(annualStatusCard);
        
        panel.add(statusCardsPanel);
        
        return panel;
    }
    
    private JPanel createStatusCard(String title, String type) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(248, 249, 250));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(new Color(52, 73, 94));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        
        JLabel amountLabel = new JLabel("₱0.00");
        amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        amountLabel.setForeground(new Color(46, 204, 113));
        amountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(amountLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        
        JLabel usedLabel = new JLabel("Used: ₱0.00 (0%)");
        usedLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        usedLabel.setForeground(new Color(100, 100, 100));
        usedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(usedLabel);
        
        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setPreferredSize(new Dimension(150, 8));
        progressBar.setForeground(new Color(46, 204, 113));
        progressBar.setBackground(new Color(220, 220, 220));
        progressBar.setBorderPainted(false);
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(progressBar);
        
        // Store references based on type
        if (type.equals("monthly")) {
            monthlyStatusAmount = amountLabel;
            monthlyStatusUsed = usedLabel;
            monthlyProgress = progressBar;
        } else if (type.equals("quarterly")) {
            quarterlyStatusAmount = amountLabel;
            quarterlyStatusUsed = usedLabel;
            quarterlyProgress = progressBar;
        } else {
            annualStatusAmount = amountLabel;
            annualStatusUsed = usedLabel;
            annualProgress = progressBar;
        }
        
        return card;
    }
    
    private JPanel createRecordsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Header panel with title and delete button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        JLabel headerLabel = new JLabel("Expense Records");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerLabel.setForeground(new Color(44, 62, 80));
        headerPanel.add(headerLabel, BorderLayout.WEST);
        
        // Delete button
        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.setBackground(new Color(231, 76, 60));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        deleteBtn.setFocusPainted(false);
        deleteBtn.setBorderPainted(false);
        deleteBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        deleteBtn.setPreferredSize(new Dimension(120, 32));
        deleteBtn.addActionListener(e -> deleteSelectedExpense());
        headerPanel.add(deleteBtn, BorderLayout.EAST);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"ID", "Date", "Category", "Amount", "Description"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        expenseTable = new JTable(tableModel);
        expenseTable.setFillsViewportHeight(true);
        expenseTable.setRowHeight(35);
        expenseTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        expenseTable.setSelectionBackground(new Color(52, 152, 219, 50));
        expenseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Table header styling
        JTableHeader header = expenseTable.getTableHeader();
        header.setBackground(new Color(52, 73, 94));
        header.setForeground(Color.BLACK);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        
        // Set column widths
        expenseTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        expenseTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        expenseTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        expenseTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        expenseTable.getColumnModel().getColumn(4).setPreferredWidth(300);
        
        JScrollPane scrollPane = new JScrollPane(expenseTable);
        scrollPane.setPreferredSize(new Dimension(0, 300));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void deleteSelectedExpense() {
        int selectedRow = expenseTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select an expense to delete!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get the actual expense ID from the table (first column)
        int expenseId = (int) tableModel.getValueAt(selectedRow, 0);
        String expenseAmount = tableModel.getValueAt(selectedRow, 3).toString();
        String expenseDate = tableModel.getValueAt(selectedRow, 1).toString();
        String expenseCategory = tableModel.getValueAt(selectedRow, 2).toString();
        String expenseDesc = tableModel.getValueAt(selectedRow, 4).toString();
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this expense?\n\n" +
            "ID: " + expenseId + "\n" +
            "Date: " + expenseDate + "\n" +
            "Category: " + expenseCategory + "\n" +
            "Amount: " + expenseAmount + "\n" +
            "Description: " + expenseDesc,
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            Connection conn = null;
            PreparedStatement selectStmt = null;
            PreparedStatement insertStmt = null;
            PreparedStatement deleteStmt = null;
            ResultSet rs = null;
            
            try {
                conn = DatabaseConnection.getConnection();
                conn.setAutoCommit(false);
                
                String selectQuery = "SELECT * FROM transactions WHERE id = ? AND type = 'Expense'";
                selectStmt = conn.prepareStatement(selectQuery);
                selectStmt.setInt(1, expenseId);
                rs = selectStmt.executeQuery();
                
                if (rs.next()) {
                    String insertBinQuery = "INSERT INTO recycle_bin (transaction_id, transaction_date, type, amount, description, deleted_datetime, deleted_by) VALUES (?, ?, ?, ?, ?, NOW(), ?)";
                    insertStmt = conn.prepareStatement(insertBinQuery);
                    insertStmt.setInt(1, expenseId);
                    insertStmt.setDate(2, rs.getDate("transaction_date"));
                    insertStmt.setString(3, rs.getString("type"));
                    insertStmt.setDouble(4, rs.getDouble("amount"));
                    insertStmt.setString(5, rs.getString("description"));
                    insertStmt.setString(6, getCurrentUser());
                    insertStmt.executeUpdate();
                    
                    String deleteQuery = "DELETE FROM transactions WHERE id = ? AND type = 'Expense'";
                    deleteStmt = conn.prepareStatement(deleteQuery);
                    deleteStmt.setInt(1, expenseId);
                    int rowsDeleted = deleteStmt.executeUpdate();
                    
                    if (rowsDeleted > 0) {
                        conn.commit();
                        JOptionPane.showMessageDialog(this, 
                            "Expense moved to recycle bin successfully!", 
                            "Success", 
                            JOptionPane.INFORMATION_MESSAGE);
                        refreshTable();
                        updateBudgetStatus();
                    } else {
                        conn.rollback();
                        JOptionPane.showMessageDialog(this, 
                            "Failed to delete expense!", 
                            "Error", 
                            JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "This record is not an expense or has already been deleted!", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    refreshTable();
                    conn.rollback();
                }
            } catch (SQLException e) {
                try {
                    if (conn != null) conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Error deleting expense: " + e.getMessage(), 
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            } finally {
                try {
                    if (rs != null) rs.close();
                    if (selectStmt != null) selectStmt.close();
                    if (insertStmt != null) insertStmt.close();
                    if (deleteStmt != null) deleteStmt.close();
                    if (conn != null) conn.setAutoCommit(true);
                    if (conn != null) conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    private String getCurrentUser() {
        return "Admin";
    }
    
    private void refreshTable() {
        tableModel.setRowCount(0);
        expenseIds.clear();
        
        String query = "SELECT * FROM transactions WHERE type = 'Expense' ORDER BY id ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                int actualId = rs.getInt("id");
                expenseIds.add(actualId);
                
                String description = rs.getString("description");
                String category = "Other";
                String desc = description;
                
                if (description.contains(":")) {
                    String[] parts = description.split(":", 2);
                    category = parts[0].trim();
                    desc = parts[1].trim();
                }
                
                Object[] row = {
                    actualId,  // This is the actual database ID
                    rs.getDate("transaction_date"),
                    category,
                    String.format("₱%,.2f", rs.getDouble("amount")),
                    desc
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void saveBudgetValue(String type, double amount) {
        String query = "INSERT INTO budget_settings (budget_type, amount) VALUES (?, ?) " +
                      "ON DUPLICATE KEY UPDATE amount = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, type);
            pstmt.setDouble(2, amount);
            pstmt.setDouble(3, amount);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadBudgetValues() {
        String query = "SELECT budget_type, amount FROM budget_settings";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                String type = rs.getString("budget_type");
                double amount = rs.getDouble("amount");
                
                switch (type) {
                    case "Monthly":
                        if (monthlyBudgetLabel != null) {
                            monthlyBudgetLabel.setText(String.format("₱%,.2f", amount));
                        }
                        break;
                    case "Quarterly":
                        if (quarterlyBudgetLabel != null) {
                            quarterlyBudgetLabel.setText(String.format("₱%,.2f", amount));
                        }
                        break;
                    case "Annual":
                        if (annualBudgetLabel != null) {
                            annualBudgetLabel.setText(String.format("₱%,.2f", amount));
                        }
                        break;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        updateBudgetStatus();
    }
    
    private void updateBudgetStatus() {
        // Get budget amounts
        double monthlyBudget = 0;
        double quarterlyBudget = 0;
        double annualBudget = 0;
        
        try {
            if (monthlyBudgetLabel != null) {
                monthlyBudget = Double.parseDouble(monthlyBudgetLabel.getText().replace("₱", "").replace(",", ""));
            }
            if (quarterlyBudgetLabel != null) {
                quarterlyBudget = Double.parseDouble(quarterlyBudgetLabel.getText().replace("₱", "").replace(",", ""));
            }
            if (annualBudgetLabel != null) {
                annualBudget = Double.parseDouble(annualBudgetLabel.getText().replace("₱", "").replace(",", ""));
            }
        } catch (NumberFormatException e) {
            // Handle error
        }
        
        // Get total expenses
        double totalExpenses = getTotalExpenses();
        
        // Update monthly status
        updateSingleStatus(monthlyStatusAmount, monthlyStatusUsed, monthlyProgress, monthlyBudget, totalExpenses);
        
        // Update quarterly status
        updateSingleStatus(quarterlyStatusAmount, quarterlyStatusUsed, quarterlyProgress, quarterlyBudget, totalExpenses);
        
        // Update annual status
        updateSingleStatus(annualStatusAmount, annualStatusUsed, annualProgress, annualBudget, totalExpenses);
    }
    
    private void updateSingleStatus(JLabel amountLabel, JLabel usedLabel, JProgressBar progressBar, double budget, double expenses) {
        if (amountLabel == null) return;
        
        double used = Math.min(expenses, budget);
        int percentage = budget > 0 ? (int) ((used / budget) * 100) : 0;
        
        amountLabel.setText(String.format("₱%,.2f", budget));
        usedLabel.setText(String.format("Used: ₱%,.2f (%d%%)", used, percentage));
        progressBar.setValue(Math.min(percentage, 100));
        
        // Change color based on usage
        if (percentage >= 100) {
            progressBar.setForeground(new Color(231, 76, 60));
            amountLabel.setForeground(new Color(231, 76, 60));
        } else if (percentage >= 80) {
            progressBar.setForeground(new Color(241, 196, 15));
            amountLabel.setForeground(new Color(241, 196, 15));
        } else {
            progressBar.setForeground(new Color(46, 204, 113));
            amountLabel.setForeground(new Color(46, 204, 113));
        }
    }
    
    private double getTotalExpenses() {
        double total = 0;
        String query = "SELECT COALESCE(SUM(amount), 0) as total FROM transactions WHERE type = 'Expense'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            if (rs.next()) {
                total = rs.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return total;
    }
}
