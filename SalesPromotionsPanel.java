// SalesPromotionsPanel.java - FIXED delete method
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
import java.time.LocalDate;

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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

public class SalesPromotionsPanel extends JPanel {
    private JTable promotionTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private java.util.ArrayList<Integer> promotionIds = new java.util.ArrayList<>();
    private SalesDashboard parentDashboard;
    
    private JButton addPromoBtn;
    private JButton updatePromoBtn;
    private JButton deletePromoBtn;
    private JButton toggleStatusBtn;
    
    private final Color PASTEL_GREEN = new Color(200, 230, 201);
    private final Color PASTEL_RED = new Color(255, 205, 210);
    private final Color PASTEL_GRAY = new Color(230, 230, 230);
    
    private final Color PRIMARY_COLOR = new Color(67, 97, 238);
    private final Color SUCCESS_COLOR = new Color(34, 197, 94);
    private final Color WARNING_COLOR = new Color(245, 158, 11);
    private final Color DANGER_COLOR = new Color(239, 68, 68);
    private final Color INFO_COLOR = new Color(59, 130, 246);
    private final Color LIGHT_BG = new Color(249, 250, 251);
    
    public SalesPromotionsPanel() {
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
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COALESCE(MAX(id), 0) as max_id FROM promotions");
            int maxId = 0;
            if (rs.next()) {
                maxId = rs.getInt("max_id");
            }
            String resetQuery = "ALTER TABLE promotions AUTO_INCREMENT = " + (maxId + 1);
            stmt.executeUpdate(resetQuery);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(LIGHT_BG);
        
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));
        northPanel.setBackground(LIGHT_BG);
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("🎉 Promotions & Discounts");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(31, 41, 55));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        JLabel subtitleLabel = new JLabel("Manage sales promotions, discount codes, and special offers");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(107, 114, 128));
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        
        northPanel.add(headerPanel);
        northPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JPanel searchPanel = createSearchPanel();
        northPanel.add(searchPanel);
        northPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        mainPanel.add(northPanel, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Promotion Name", "Discount Type", "Discount Value", "Start Date", "End Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        promotionTable = new JTable(tableModel) {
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
        
        promotionTable.setRowHeight(35);
        promotionTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        promotionTable.setSelectionBackground(new Color(67, 97, 238, 50));
        promotionTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtonState();
            }
        });
        
        JTableHeader header = promotionTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(LIGHT_BG);
        header.setForeground(new Color(31, 41, 55));
        
        promotionTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        promotionTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        promotionTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        promotionTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        promotionTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        promotionTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        promotionTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        
        JScrollPane scrollPane = new JScrollPane(promotionTable);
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
        updateButtonState();
    }
    
    private void updateButtonState() {
        boolean hasSelection = promotionTable.getSelectedRow() != -1;
        if (updatePromoBtn != null) {
            updatePromoBtn.setEnabled(hasSelection);
        }
        if (deletePromoBtn != null) {
            deletePromoBtn.setEnabled(hasSelection);
        }
        if (toggleStatusBtn != null) {
            toggleStatusBtn.setEnabled(hasSelection);
        }
    }
    
    private Color getStatusColor(String status) {
        if (status == null) return Color.WHITE;
        switch (status) {
            case "Active": return PASTEL_GREEN;
            case "Expired": return PASTEL_RED;
            case "Inactive": return PASTEL_GRAY;
            default: return Color.WHITE;
        }
    }
    
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setOpaque(false);
        
        JLabel searchLabel = new JLabel("🔍 Search:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(searchLabel);
        
        JComboBox<String> searchTypeCombo = new JComboBox<>(new String[]{"By Name", "By Status"});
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
        
        addPromoBtn = createActionButton("➕ ADD PROMOTION", SUCCESS_COLOR);
        updatePromoBtn = createActionButton("✏️ UPDATE", WARNING_COLOR);
        deletePromoBtn = createActionButton("🗑️ DELETE", DANGER_COLOR);
        toggleStatusBtn = createActionButton("🔄 TOGGLE STATUS", INFO_COLOR);
        
        updatePromoBtn.setEnabled(false);
        deletePromoBtn.setEnabled(false);
        toggleStatusBtn.setEnabled(false);
        
        addPromoBtn.addActionListener(e -> showAddPromotionDialog());
        updatePromoBtn.addActionListener(e -> showUpdatePromotionDialog());
        deletePromoBtn.addActionListener(e -> deletePromotion());
        toggleStatusBtn.addActionListener(e -> togglePromotionStatus());
        
        actionPanel.add(addPromoBtn);
        actionPanel.add(updatePromoBtn);
        actionPanel.add(deletePromoBtn);
        actionPanel.add(toggleStatusBtn);
        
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
        promotionIds.clear();
        updatePromotionStatuses();
        
        String query = "SELECT * FROM promotions ORDER BY id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                int actualId = rs.getInt("id");
                promotionIds.add(actualId);
                String discountType = rs.getString("discount_type");
                String discountValue = discountType.equals("Percentage") ? 
                    rs.getDouble("discount_value") + "%" : 
                    String.format("₱%,.2f", rs.getDouble("discount_value"));
                
                Object[] row = {
                    actualId,
                    rs.getString("promotion_name"),
                    discountType,
                    discountValue,
                    rs.getDate("start_date"),
                    rs.getDate("end_date"),
                    rs.getString("status")
                };
                tableModel.addRow(row);
            }
            if (statusLabel != null) {
                statusLabel.setText("Loaded " + tableModel.getRowCount() + " promotions");
            }
            updateButtonState();
            
            if (parentDashboard != null) {
                parentDashboard.refreshDashboardStats();
            }
        } catch (SQLException e) {
            if (statusLabel != null) {
                statusLabel.setText("Error: " + e.getMessage());
            }
            JOptionPane.showMessageDialog(this, "Error loading promotions: " + e.getMessage());
        }
    }
    
    private void updatePromotionStatuses() {
        String query = "UPDATE promotions SET status = CASE " +
                      "WHEN CURDATE() > end_date THEN 'Expired' " +
                      "WHEN status = 'Active' AND CURDATE() BETWEEN start_date AND end_date THEN 'Active' " +
                      "WHEN status = 'Active' AND CURDATE() > end_date THEN 'Expired' " +
                      "ELSE status END";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(query);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void performSearch(String searchText, String searchType) {
        if (searchText.trim().isEmpty()) {
            refreshTable();
            return;
        }
        
        tableModel.setRowCount(0);
        promotionIds.clear();
        
        String query = searchType.equals("By Name") ? 
            "SELECT * FROM promotions WHERE promotion_name LIKE ? ORDER BY id" :
            "SELECT * FROM promotions WHERE status LIKE ? ORDER BY id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, "%" + searchText + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                promotionIds.add(rs.getInt("id"));
                String discountType = rs.getString("discount_type");
                String discountValue = discountType.equals("Percentage") ? 
                    rs.getDouble("discount_value") + "%" : 
                    String.format("₱%,.2f", rs.getDouble("discount_value"));
                
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("promotion_name"),
                    discountType,
                    discountValue,
                    rs.getDate("start_date"),
                    rs.getDate("end_date"),
                    rs.getString("status")
                };
                tableModel.addRow(row);
            }
            statusLabel.setText("Found " + tableModel.getRowCount() + " promotion(s)");
            updateButtonState();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching: " + e.getMessage());
        }
    }
    
    private void showAddPromotionDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Create New Promotion", true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = createPromotionFormPanel(null);
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JButton saveBtn = createDialogButton("Create", SUCCESS_COLOR);
        JButton cancelBtn = createDialogButton("Cancel", new Color(107, 114, 128));
        
        saveBtn.addActionListener(e -> {
            if (savePromotionFromForm(formPanel)) {
                ensureAutoIncrementCorrect();
                refreshTable();
                dialog.dispose();
                if (parentDashboard != null) {
                    parentDashboard.refreshDashboardStats();
                }
            }
        });
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private JPanel createPromotionFormPanel(Object[] promoData) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        JTextField nameField = new JTextField(15);
        nameField.setPreferredSize(new Dimension(250, 32));
        JComboBox<String> discountTypeCombo = new JComboBox<>(new String[]{"Percentage", "Fixed Amount"});
        discountTypeCombo.setPreferredSize(new Dimension(250, 32));
        JTextField discountValueField = new JTextField(15);
        discountValueField.setPreferredSize(new Dimension(250, 32));
        JTextField startDateField = new JTextField(LocalDate.now().toString(), 15);
        startDateField.setPreferredSize(new Dimension(250, 32));
        JTextField endDateField = new JTextField(LocalDate.now().plusDays(30).toString(), 15);
        endDateField.setPreferredSize(new Dimension(250, 32));
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Active", "Inactive"});
        statusCombo.setPreferredSize(new Dimension(250, 32));
        JTextArea descriptionArea = new JTextArea(3, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setPreferredSize(new Dimension(250, 60));
        descScroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        if (promoData != null) {
            nameField.setText((String) promoData[0]);
            discountTypeCombo.setSelectedItem(promoData[1]);
            discountValueField.setText(String.valueOf(promoData[2]));
            startDateField.setText((String) promoData[3]);
            endDateField.setText((String) promoData[4]);
            statusCombo.setSelectedItem(promoData[5]);
            descriptionArea.setText((String) promoData[6]);
        }
        
        gbc.gridy = 0;
        panel.add(new JLabel("Promotion Name:"), gbc);
        gbc.gridy = 1;
        panel.add(nameField, gbc);
        gbc.gridy = 2;
        panel.add(new JLabel("Discount Type:"), gbc);
        gbc.gridy = 3;
        panel.add(discountTypeCombo, gbc);
        gbc.gridy = 4;
        panel.add(new JLabel("Discount Value:"), gbc);
        gbc.gridy = 5;
        panel.add(discountValueField, gbc);
        gbc.gridy = 6;
        panel.add(new JLabel("Start Date (YYYY-MM-DD):"), gbc);
        gbc.gridy = 7;
        panel.add(startDateField, gbc);
        gbc.gridy = 8;
        panel.add(new JLabel("End Date (YYYY-MM-DD):"), gbc);
        gbc.gridy = 9;
        panel.add(endDateField, gbc);
        gbc.gridy = 10;
        panel.add(new JLabel("Status:"), gbc);
        gbc.gridy = 11;
        panel.add(statusCombo, gbc);
        gbc.gridy = 12;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridy = 13;
        panel.add(descScroll, gbc);
        
        panel.putClientProperty("nameField", nameField);
        panel.putClientProperty("discountTypeCombo", discountTypeCombo);
        panel.putClientProperty("discountValueField", discountValueField);
        panel.putClientProperty("startDateField", startDateField);
        panel.putClientProperty("endDateField", endDateField);
        panel.putClientProperty("statusCombo", statusCombo);
        panel.putClientProperty("descriptionArea", descriptionArea);
        
        return panel;
    }
    
    private boolean savePromotionFromForm(JPanel formPanel) {
        JTextField nameField = (JTextField) formPanel.getClientProperty("nameField");
        JComboBox<String> discountTypeCombo = (JComboBox<String>) formPanel.getClientProperty("discountTypeCombo");
        JTextField discountValueField = (JTextField) formPanel.getClientProperty("discountValueField");
        JTextField startDateField = (JTextField) formPanel.getClientProperty("startDateField");
        JTextField endDateField = (JTextField) formPanel.getClientProperty("endDateField");
        JComboBox<String> statusCombo = (JComboBox<String>) formPanel.getClientProperty("statusCombo");
        JTextArea descriptionArea = (JTextArea) formPanel.getClientProperty("descriptionArea");
        
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(formPanel, "Promotion name is required!");
            return false;
        }
        
        try {
            String discountType = (String) discountTypeCombo.getSelectedItem();
            double discountValue = Double.parseDouble(discountValueField.getText().trim());
            
            if (discountValue <= 0) {
                JOptionPane.showMessageDialog(formPanel, "Discount value must be greater than 0!");
                return false;
            }
            if (discountType.equals("Percentage") && discountValue > 100) {
                JOptionPane.showMessageDialog(formPanel, "Percentage discount cannot exceed 100%!");
                return false;
            }
            
            LocalDate startDate = LocalDate.parse(startDateField.getText().trim());
            LocalDate endDate = LocalDate.parse(endDateField.getText().trim());
            
            if (endDate.isBefore(startDate)) {
                JOptionPane.showMessageDialog(formPanel, "End date cannot be before start date!");
                return false;
            }
            
            String status = (String) statusCombo.getSelectedItem();
            String description = descriptionArea.getText().trim();
            
            LocalDate today = LocalDate.now();
            if (status.equals("Active")) {
                if (endDate.isBefore(today)) {
                    status = "Expired";
                } else if (startDate.isAfter(today)) {
                    status = "Inactive";
                }
            }
            
            String query = "INSERT INTO promotions (promotion_name, discount_type, discount_value, start_date, end_date, status, description) VALUES (?, ?, ?, ?, ?, ?, ?)";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, name);
                pstmt.setString(2, discountType);
                pstmt.setDouble(3, discountValue);
                pstmt.setDate(4, java.sql.Date.valueOf(startDate));
                pstmt.setDate(5, java.sql.Date.valueOf(endDate));
                pstmt.setString(6, status);
                pstmt.setString(7, description);
                int rowsInserted = pstmt.executeUpdate();
                
                if (rowsInserted > 0) {
                    JOptionPane.showMessageDialog(formPanel, "Promotion created successfully!");
                    return true;
                }
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(formPanel, "Please enter a valid discount value!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(formPanel, "Error: " + e.getMessage());
        }
        return false;
    }
    
    private void showUpdatePromotionDialog() {
        int selectedRow = promotionTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a promotion to update!");
            return;
        }
        
        // Get the actual database ID from our stored list
        int actualId = promotionIds.get(selectedRow);
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM promotions WHERE id = ?");
            pstmt.setInt(1, actualId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Update Promotion", true);
                dialog.setSize(500, 600);
                dialog.setLocationRelativeTo(this);
                dialog.setLayout(new BorderLayout());
                
                Object[] promoData = {
                    rs.getString("promotion_name"),
                    rs.getString("discount_type"),
                    rs.getDouble("discount_value"),
                    rs.getDate("start_date").toString(),
                    rs.getDate("end_date").toString(),
                    rs.getString("status"),
                    rs.getString("description")
                };
                
                JPanel formPanel = createPromotionFormPanel(promoData);
                JScrollPane scrollPane = new JScrollPane(formPanel);
                scrollPane.setBorder(null);
                
                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
                JButton updateBtn = createDialogButton("Update", WARNING_COLOR);
                JButton cancelBtn = createDialogButton("Cancel", new Color(107, 114, 128));
                
                updateBtn.addActionListener(e -> {
                    if (updatePromotionFromForm(formPanel, actualId)) {
                        refreshTable();
                        dialog.dispose();
                        if (parentDashboard != null) {
                            parentDashboard.refreshDashboardStats();
                        }
                    }
                });
                cancelBtn.addActionListener(e -> dialog.dispose());
                
                buttonPanel.add(updateBtn);
                buttonPanel.add(cancelBtn);
                
                dialog.add(scrollPane, BorderLayout.CENTER);
                dialog.add(buttonPanel, BorderLayout.SOUTH);
                dialog.setVisible(true);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private boolean updatePromotionFromForm(JPanel formPanel, int id) {
        JTextField nameField = (JTextField) formPanel.getClientProperty("nameField");
        JComboBox<String> discountTypeCombo = (JComboBox<String>) formPanel.getClientProperty("discountTypeCombo");
        JTextField discountValueField = (JTextField) formPanel.getClientProperty("discountValueField");
        JTextField startDateField = (JTextField) formPanel.getClientProperty("startDateField");
        JTextField endDateField = (JTextField) formPanel.getClientProperty("endDateField");
        JComboBox<String> statusCombo = (JComboBox<String>) formPanel.getClientProperty("statusCombo");
        JTextArea descriptionArea = (JTextArea) formPanel.getClientProperty("descriptionArea");
        
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(formPanel, "Promotion name is required!");
            return false;
        }
        
        try {
            String discountType = (String) discountTypeCombo.getSelectedItem();
            double discountValue = Double.parseDouble(discountValueField.getText().trim());
            
            if (discountValue <= 0) {
                JOptionPane.showMessageDialog(formPanel, "Discount value must be greater than 0!");
                return false;
            }
            if (discountType.equals("Percentage") && discountValue > 100) {
                JOptionPane.showMessageDialog(formPanel, "Percentage discount cannot exceed 100%!");
                return false;
            }
            
            LocalDate startDate = LocalDate.parse(startDateField.getText().trim());
            LocalDate endDate = LocalDate.parse(endDateField.getText().trim());
            
            if (endDate.isBefore(startDate)) {
                JOptionPane.showMessageDialog(formPanel, "End date cannot be before start date!");
                return false;
            }
            
            String status = (String) statusCombo.getSelectedItem();
            String description = descriptionArea.getText().trim();
            
            LocalDate today = LocalDate.now();
            if (status.equals("Active")) {
                if (endDate.isBefore(today)) {
                    status = "Expired";
                } else if (startDate.isAfter(today)) {
                    status = "Inactive";
                }
            }
            
            String query = "UPDATE promotions SET promotion_name=?, discount_type=?, discount_value=?, start_date=?, end_date=?, status=?, description=? WHERE id=?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, name);
                pstmt.setString(2, discountType);
                pstmt.setDouble(3, discountValue);
                pstmt.setDate(4, java.sql.Date.valueOf(startDate));
                pstmt.setDate(5, java.sql.Date.valueOf(endDate));
                pstmt.setString(6, status);
                pstmt.setString(7, description);
                pstmt.setInt(8, id);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(formPanel, "Promotion updated successfully!");
                return true;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(formPanel, "Please enter a valid discount value!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(formPanel, "Error: " + e.getMessage());
        }
        return false;
    }
    
    private void togglePromotionStatus() {
        int selectedRow = promotionTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a promotion to toggle!");
            return;
        }
        
        int actualId = promotionIds.get(selectedRow);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 6);
        String newStatus = currentStatus.equals("Active") ? "Inactive" : "Active";
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Change promotion status from '" + currentStatus + "' to '" + newStatus + "'?",
            "Toggle Status",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            String query = "UPDATE promotions SET status = ? WHERE id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, newStatus);
                pstmt.setInt(2, actualId);
                pstmt.executeUpdate();
                refreshTable();
                JOptionPane.showMessageDialog(this, "Status toggled to: " + newStatus);
                if (parentDashboard != null) {
                    parentDashboard.refreshDashboardStats();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
    
    // FIXED: deletePromotion method - gets the actual database ID from promotionIds list
    private void deletePromotion() {
        int selectedRow = promotionTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a promotion to delete!");
            return;
        }
        
        // Get the actual database ID from our stored list
        int actualId = promotionIds.get(selectedRow);
        String name = (String) tableModel.getValueAt(selectedRow, 1);
        
        // Double-check by getting the ID from the table display as well
        int displayId = (int) tableModel.getValueAt(selectedRow, 0);
        
        System.out.println("Deleting promotion - Display ID: " + displayId + ", Actual DB ID: " + actualId + ", Name: " + name);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete promotion: " + name + "?\n\n(ID: " + actualId + ")\n\nNote: This will not affect existing orders that used this promotion.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            String query = "DELETE FROM promotions WHERE id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, actualId);  // Use the actual database ID
                int rowsDeleted = pstmt.executeUpdate();
                if (rowsDeleted > 0) {
                    ensureAutoIncrementCorrect();
                    refreshTable();
                    JOptionPane.showMessageDialog(this, "Promotion deleted successfully!");
                    if (parentDashboard != null) {
                        parentDashboard.refreshDashboardStats();
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Promotion not found! (ID: " + actualId + ")");
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error deleting promotion: " + e.getMessage());
            }
        }
    }
}
