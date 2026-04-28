import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class RecycleBinPanel extends JPanel {
    private JTable recycleTable;
    private DefaultTableModel tableModel;
    private java.util.List<Integer> recycleIds = new java.util.ArrayList<>();
    
    public RecycleBinPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        initComponents();
        refreshTable();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        
        // Title
        JLabel titleLabel = new JLabel("Recycle Bin");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        // Table
        String[] columns = {"Recycle ID", "Original ID", "Date", "Type", "Amount", "Description", "Deleted Date", "Deleted By"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        recycleTable = new JTable(tableModel);
        recycleTable.setFillsViewportHeight(true);
        recycleTable.setRowHeight(30);
        
        JScrollPane scrollPane = new JScrollPane(recycleTable);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton restoreBtn = createStyledButton("Restore Selected", new Color(46, 204, 113));
        JButton deletePermanentlyBtn = createStyledButton("Delete Permanently", new Color(231, 76, 60));
        JButton refreshBtn = createStyledButton("Refresh", new Color(52, 152, 219));
        
        restoreBtn.addActionListener(e -> restoreSelected());
        deletePermanentlyBtn.addActionListener(e -> deletePermanently());
        refreshBtn.addActionListener(e -> refreshTable());
        
        buttonPanel.add(restoreBtn);
        buttonPanel.add(deletePermanentlyBtn);
        buttonPanel.add(refreshBtn);
        
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void refreshTable() {
        tableModel.setRowCount(0);
        recycleIds.clear();
        
        String query = "SELECT * FROM recycle_bin ORDER BY deleted_datetime DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                recycleIds.add(rs.getInt("recycle_id"));
                Object[] row = {
                    rs.getInt("recycle_id"),
                    rs.getInt("transaction_id"),
                    rs.getDate("transaction_date"),
                    rs.getString("type"),
                    String.format("₱%,.2f", rs.getDouble("amount")),
                    rs.getString("description"),
                    rs.getTimestamp("deleted_datetime"),
                    rs.getString("deleted_by")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void restoreSelected() {
        int selectedRow = recycleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a record to restore!");
            return;
        }
        
        int recycleId = recycleIds.get(selectedRow);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to restore this record?",
            "Confirm Restore",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            Connection conn = null;
            PreparedStatement selectStmt = null;
            PreparedStatement insertStmt = null;
            PreparedStatement deleteStmt = null;
            ResultSet rs = null;
            
            try {
                conn = DatabaseConnection.getConnection();
                conn.setAutoCommit(false);
                
                String selectQuery = "SELECT * FROM recycle_bin WHERE recycle_id = ?";
                selectStmt = conn.prepareStatement(selectQuery);
                selectStmt.setInt(1, recycleId);
                rs = selectStmt.executeQuery();
                
                if (rs.next()) {
                    String checkQuery = "SELECT id FROM transactions WHERE id = ?";
                    PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
                    checkStmt.setInt(1, rs.getInt("transaction_id"));
                    ResultSet checkRs = checkStmt.executeQuery();
                    
                    if (checkRs.next()) {
                        JOptionPane.showMessageDialog(this, 
                            "Cannot restore: The original record ID " + rs.getInt("transaction_id") + " already exists in transactions!", 
                            "Restore Failed", 
                            JOptionPane.ERROR_MESSAGE);
                        conn.rollback();
                        return;
                    }
                    checkRs.close();
                    checkStmt.close();
                    
                    String insertQuery = "INSERT INTO transactions (id, transaction_date, type, amount, description) VALUES (?, ?, ?, ?, ?)";
                    insertStmt = conn.prepareStatement(insertQuery);
                    insertStmt.setInt(1, rs.getInt("transaction_id"));
                    insertStmt.setDate(2, rs.getDate("transaction_date"));
                    insertStmt.setString(3, rs.getString("type"));
                    insertStmt.setDouble(4, rs.getDouble("amount"));
                    insertStmt.setString(5, rs.getString("description"));
                    insertStmt.executeUpdate();
                    
                    String deleteQuery = "DELETE FROM recycle_bin WHERE recycle_id = ?";
                    deleteStmt = conn.prepareStatement(deleteQuery);
                    deleteStmt.setInt(1, recycleId);
                    deleteStmt.executeUpdate();
                    
                    conn.commit();
                    JOptionPane.showMessageDialog(this, "Record restored successfully!");
                    refreshTable();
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
                    if (conn != null) conn.setAutoCommit(true);
                    if (conn != null) conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    private void deletePermanently() {
        int selectedRow = recycleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a record to delete permanently!");
            return;
        }
        
        int recycleId = recycleIds.get(selectedRow);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to permanently delete this record?\nThis action cannot be undone!",
            "Confirm Permanent Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            String query = "DELETE FROM recycle_bin WHERE recycle_id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setInt(1, recycleId);
                pstmt.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Record permanently deleted!");
                refreshTable();
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(150, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
}
