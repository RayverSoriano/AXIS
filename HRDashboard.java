// HRDashboard.java - Complete working version with all methods
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.*;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class HRDashboard extends JPanel {
    private static ArrayList<Employee> employeeList = new ArrayList<>();
    private JTable employeeTable;
    private EmployeeTableModel tableModel;
    private JLabel statusLabel;
    private JTextField searchField;
    private JComboBox<String> searchTypeCombo;
    private JLabel[] statValues;
    private CardLayout cardLayout;
    private JTextArea analyticsArea;
    private JPanel contentArea;
    
    // Chart filter components
    private JComboBox<String> deptFilterCombo;
    private JComboBox<String> salaryRangeFilterCombo;
    private JButton applyFilterBtn;
    private JButton resetFilterBtn;
    
    // Analytics export components
    private JComboBox<String> analyticsTypeCombo;
    private JComboBox<String> periodCombo;
    private JComboBox<String> exportFormatCombo;
    private JTextField referenceIdField;
    private JButton exportAnalyticsBtn;
    private String currentAnalyticsContent;
    private String currentReferenceId;
    
    // Chart panels
    private JPanel chartsPanel;
    
    // Employee action buttons
    private JButton addEmployeeBtn;
    private JButton updateEmployeeBtn;
    private JButton deleteEmployeeBtn;
    
    // Payroll components
    private JTable payrollTable;
    private PayrollTableModel payrollTableModel;
    private JLabel totalPayrollLabel;
    private JLabel avgSalaryLabel;
    private JLabel highestPaidLabel;
    private JLabel lowestPaidLabel;
    
    // Current filter values
    private String currentDeptFilter = "All Departments";
    private String currentSalaryFilter = "All Salaries";
    
    // Colors for stat cards
    private final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private final Color WARNING_COLOR = new Color(241, 196, 15);
    private final Color PURPLE_COLOR = new Color(155, 89, 182);
    private final Color DARK_COLOR = new Color(31, 41, 55);
    private final Color GRAY_COLOR = new Color(107, 114, 128);
    private final Color LIGHT_BG = new Color(249, 250, 251);
    
    public HRDashboard() {
        loadEmployeesFromDatabase();
        initComponents();
        refreshAll();
    }
    
    public void showPanel(String panelName) {
        if (cardLayout != null && contentArea != null) {
            cardLayout.show(contentArea, panelName);
            if (panelName.equals("dashboard")) {
                refreshCharts();
            } else if (panelName.equals("analytics")) {
                if (analyticsArea != null && analyticsArea.getText().isEmpty()) {
                    analyticsArea.setText("Select report type and period, then click 'Generate Report' to view HR analytics.");
                }
                if (referenceIdField != null && currentReferenceId == null) {
                    generateReferenceId();
                }
            }
        }
    }
    
    public void refreshEmployees() {
        refreshTable();
    }
    
    public void refreshPayroll() {
        updatePayrollPanel();
    }
    
    public void refreshAnalytics() {
        if (analyticsArea != null && analyticsArea.getText().isEmpty()) {
            analyticsArea.setText("Select report type and period, then click 'Generate Report' to view HR analytics.");
        }
        if (referenceIdField != null && currentReferenceId == null) {
            generateReferenceId();
        }
    }
    
    private void loadEmployeesFromDatabase() {
        employeeList = HRDatabase.loadAllEmployees();
        if (employeeList.isEmpty()) {
            int response = JOptionPane.showConfirmDialog(this,
                "No employees found in database.\nWould you like to add sample data?",
                "Initialize Database",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            if (response == JOptionPane.YES_OPTION) {
                addSampleDataToDatabase();
                employeeList = HRDatabase.loadAllEmployees();
            }
        }
    }
    
    private void addSampleDataToDatabase() {
        Employee[] sampleEmployees = {
            new Employee(1001, "John Doe", "Senior Software Engineer", 85000, "IT", 
                        "john.doe@axis.com", "555-0101", "123 Main St", LocalDate.of(2023, 1, 15)),
            new Employee(1002, "Jane Smith", "HR Director", 92000, "Human Resources",
                        "jane.smith@axis.com", "555-0102", "456 Oak Ave", LocalDate.of(2022, 3, 20)),
            new Employee(1003, "Michael Johnson", "Sales Manager", 78000, "Sales",
                        "michael.johnson@axis.com", "555-0103", "789 Pine Rd", LocalDate.of(2023, 6, 10)),
            new Employee(1004, "Sarah Williams", "Financial Analyst", 68000, "Finance",
                        "sarah.williams@axis.com", "555-0104", "321 Elm St", LocalDate.of(2023, 9, 5)),
            new Employee(1005, "David Brown", "Marketing Lead", 72000, "Marketing",
                        "david.brown@axis.com", "555-0105", "654 Maple Dr", LocalDate.of(2024, 1, 12))
        };
        
        for (Employee emp : sampleEmployees) {
            HRDatabase.addEmployee(emp);
        }
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);
        
        contentArea = new JPanel(cardLayout = new CardLayout());
        contentArea.setBackground(LIGHT_BG);
        
        contentArea.add(createDashboardPanel(), "dashboard");
        contentArea.add(createEmployeeManagementPanel(), "employees");
        contentArea.add(createPayrollPanel(), "payroll");
        contentArea.add(createAnalyticsPanel(), "analytics");
        
        add(contentArea, BorderLayout.CENTER);
        cardLayout.show(contentArea, "dashboard");
    }
    
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        // Header with filter panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JLabel titleLabel = new JLabel("HR Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(DARK_COLOR);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Add filter panel to header
        JPanel filterPanel = createChartFilterPanel();
        headerPanel.add(filterPanel, BorderLayout.EAST);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        
        // Stats cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        
        statValues = new JLabel[4];
        
        JPanel totalEmployeesCard = createColoredStatCard("Total Employees", "👥", PRIMARY_COLOR);
        JPanel totalEmployeesContent = (JPanel) totalEmployeesCard.getComponent(1);
        statValues[0] = (JLabel) totalEmployeesContent.getComponent(1);
        statsPanel.add(totalEmployeesCard);
        
        JPanel totalPayrollCard = createColoredStatCard("Total Payroll", "💰", SUCCESS_COLOR);
        JPanel totalPayrollContent = (JPanel) totalPayrollCard.getComponent(1);
        statValues[1] = (JLabel) totalPayrollContent.getComponent(1);
        statsPanel.add(totalPayrollCard);
        
        JPanel avgSalaryCard = createColoredStatCard("Avg Salary", "📊", WARNING_COLOR);
        JPanel avgSalaryContent = (JPanel) avgSalaryCard.getComponent(1);
        statValues[2] = (JLabel) avgSalaryContent.getComponent(1);
        statsPanel.add(avgSalaryCard);
        
        JPanel departmentsCard = createColoredStatCard("Departments", "🏢", PURPLE_COLOR);
        JPanel departmentsContent = (JPanel) departmentsCard.getComponent(1);
        statValues[3] = (JLabel) departmentsContent.getComponent(1);
        statsPanel.add(departmentsCard);
        
        // Charts Panel
        chartsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        chartsPanel.setOpaque(false);
        chartsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        chartsPanel.setPreferredSize(new Dimension(0, 300));
        
        refreshCharts();
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(statsPanel, BorderLayout.NORTH);
        centerPanel.add(chartsPanel, BorderLayout.CENTER);
        
        panel.add(centerPanel, BorderLayout.CENTER);
        
        // Footer
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(GRAY_COLOR);
        footerPanel.add(statusLabel);
        panel.add(footerPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createChartFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setOpaque(false);
        
        JLabel filterLabel = new JLabel("Chart Filters:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterLabel.setForeground(DARK_COLOR);
        panel.add(filterLabel);
        
        // Department filter
        String[] departments = {"All Departments", "IT", "Human Resources", "Sales", "Finance", "Marketing"};
        deptFilterCombo = new JComboBox<>(departments);
        deptFilterCombo.setPreferredSize(new Dimension(140, 30));
        deptFilterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        panel.add(deptFilterCombo);
        
        // Salary range filter
        String[] salaryRanges = {"All Salaries", "Under ₱50K", "₱50K-₱75K", "₱75K-₱100K", "Over ₱100K"};
        salaryRangeFilterCombo = new JComboBox<>(salaryRanges);
        salaryRangeFilterCombo.setPreferredSize(new Dimension(120, 30));
        salaryRangeFilterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        panel.add(salaryRangeFilterCombo);
        
        // Apply button
        applyFilterBtn = new JButton("Apply Filters");
        applyFilterBtn.setBackground(PRIMARY_COLOR);
        applyFilterBtn.setForeground(Color.WHITE);
        applyFilterBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        applyFilterBtn.setFocusPainted(false);
        applyFilterBtn.setBorderPainted(false);
        applyFilterBtn.setPreferredSize(new Dimension(100, 30));
        applyFilterBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        applyFilterBtn.addActionListener(e -> {
            currentDeptFilter = (String) deptFilterCombo.getSelectedItem();
            currentSalaryFilter = (String) salaryRangeFilterCombo.getSelectedItem();
            refreshCharts();
            updateStatsWithFilters();
        });
        panel.add(applyFilterBtn);
        
        // Reset button
        resetFilterBtn = new JButton("Reset");
        resetFilterBtn.setBackground(GRAY_COLOR);
        resetFilterBtn.setForeground(Color.WHITE);
        resetFilterBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        resetFilterBtn.setFocusPainted(false);
        resetFilterBtn.setBorderPainted(false);
        resetFilterBtn.setPreferredSize(new Dimension(80, 30));
        resetFilterBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resetFilterBtn.addActionListener(e -> {
            deptFilterCombo.setSelectedIndex(0);
            salaryRangeFilterCombo.setSelectedIndex(0);
            currentDeptFilter = "All Departments";
            currentSalaryFilter = "All Salaries";
            refreshCharts();
            updateStatsWithFilters();
        });
        panel.add(resetFilterBtn);
        
        return panel;
    }
    
    private void updateStatsWithFilters() {
        if (statValues != null) {
            ArrayList<Employee> filteredList = getFilteredEmployeeList();
            int count = filteredList.size();
            double totalSalary = filteredList.stream().mapToDouble(Employee::getSalary).sum();
            double avgSalary = count > 0 ? totalSalary / count : 0;
            int deptCount = (int) filteredList.stream().map(Employee::getDepartment).distinct().count();
            
            statValues[0].setText(String.valueOf(count));
            statValues[1].setText(String.format("₱%,.0f", totalSalary));
            statValues[2].setText(String.format("₱%,.0f", avgSalary));
            statValues[3].setText(String.valueOf(deptCount));
        }
    }
    
    private ArrayList<Employee> getFilteredEmployeeList() {
        ArrayList<Employee> filtered = new ArrayList<>(employeeList);
        
        if (!currentDeptFilter.equals("All Departments")) {
            filtered.removeIf(emp -> !emp.getDepartment().equals(currentDeptFilter));
        }
        
        if (!currentSalaryFilter.equals("All Salaries")) {
            filtered.removeIf(emp -> {
                double salary = emp.getSalary();
                switch (currentSalaryFilter) {
                    case "Under ₱50K": return salary >= 50000;
                    case "₱50K-₱75K": return salary < 50000 || salary > 75000;
                    case "₱75K-₱100K": return salary < 75000 || salary > 100000;
                    case "Over ₱100K": return salary <= 100000;
                    default: return false;
                }
            });
        }
        
        return filtered;
    }
    
    private JPanel createColoredStatCard(String title, String icon, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconLabel.setForeground(Color.WHITE);
        card.add(iconLabel, BorderLayout.WEST);
        
        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 0, 3));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titleLabel.setForeground(new Color(255, 255, 255, 200));
        contentPanel.add(titleLabel);
        
        JLabel valueLabel = new JLabel("0");
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(Color.WHITE);
        contentPanel.add(valueLabel);
        
        card.add(contentPanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void refreshCharts() {
        if (chartsPanel == null) return;
        
        chartsPanel.removeAll();
        chartsPanel.add(createDepartmentChart());
        chartsPanel.add(createSalaryDistributionChart());
        chartsPanel.revalidate();
        chartsPanel.repaint();
    }
    
    private JPanel createDepartmentChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        ArrayList<Employee> filteredList = getFilteredEmployeeList();
        
        java.util.Map<String, Integer> deptCount = new java.util.HashMap<>();
        for (Employee emp : filteredList) {
            String dept = emp.getDepartment();
            deptCount.put(dept, deptCount.getOrDefault(dept, 0) + 1);
        }
        
        for (java.util.Map.Entry<String, Integer> entry : deptCount.entrySet()) {
            dataset.addValue(entry.getValue(), "Employees", entry.getKey());
        }
        
        if (deptCount.isEmpty()) {
            dataset.addValue(0, "Employees", "No Data");
        }
        
        JFreeChart chart = ChartFactory.createBarChart(
            "Employees by Department", 
            "Department",
            "Number of Employees",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );
        
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(400, 250));
        chartPanel.setBackground(Color.WHITE);
        
        String filterInfo = getFilterInfo();
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)), 
            "Department Distribution" + filterInfo,
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Segoe UI", Font.BOLD, 12)
        ));
        panel.setBackground(Color.WHITE);
        panel.add(chartPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createSalaryDistributionChart() {
        DefaultPieDataset dataset = new DefaultPieDataset();
        
        ArrayList<Employee> filteredList = getFilteredEmployeeList();
        
        int under50k = 0, under75k = 0, under100k = 0, over100k = 0;
        
        for (Employee emp : filteredList) {
            double salary = emp.getSalary();
            if (salary < 50000) under50k++;
            else if (salary < 75000) under75k++;
            else if (salary < 100000) under100k++;
            else over100k++;
        }
        
        if (under50k > 0) dataset.setValue("Under ₱50K", under50k);
        if (under75k > 0) dataset.setValue("₱50K-₱75K", under75k);
        if (under100k > 0) dataset.setValue("₱75K-₱100K", under100k);
        if (over100k > 0) dataset.setValue("Over ₱100K", over100k);
        
        if (dataset.getItemCount() == 0) {
            dataset.setValue("No Data", 1);
        }
        
        JFreeChart chart = ChartFactory.createPieChart(
            "Salary Distribution",
            dataset,
            true,
            true,
            false
        );
        
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(400, 250));
        chartPanel.setBackground(Color.WHITE);
        
        String filterInfo = getFilterInfo();
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Salary Distribution" + filterInfo,
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Segoe UI", Font.BOLD, 12)
        ));
        panel.setBackground(Color.WHITE);
        panel.add(chartPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private String getFilterInfo() {
        String info = "";
        if (!currentDeptFilter.equals("All Departments")) {
            info += " Dept: " + currentDeptFilter;
        }
        if (!currentSalaryFilter.equals("All Salaries")) {
            if (!info.isEmpty()) info += " |";
            info += " Salary: " + currentSalaryFilter;
        }
        if (!info.isEmpty()) {
            info = " (" + info + ")";
        }
        return info;
    }
    
    private JPanel createEmployeeManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        JPanel searchPanel = createSearchPanel();
        panel.add(searchPanel, BorderLayout.NORTH);
        
        tableModel = new EmployeeTableModel(employeeList);
        employeeTable = new JTable(tableModel);
        employeeTable.setRowHeight(40);
        employeeTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        employeeTable.setShowGrid(true);
        employeeTable.setGridColor(new Color(229, 231, 235));
        employeeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateEmployeeActionButtonsState();
            }
        });
        
        JTableHeader header = employeeTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(LIGHT_BG);
        header.setForeground(DARK_COLOR);
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        
        JScrollPane scrollPane = new JScrollPane(employeeTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel actionPanel = createEmployeeActionPanel();
        panel.add(actionPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createEmployeeActionPanel() {
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        actionPanel.setBackground(Color.WHITE);
        actionPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235)),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        addEmployeeBtn = createStyledButton("➕ Add Employee", SUCCESS_COLOR);
        updateEmployeeBtn = createStyledButton("✏️ Update Employee", WARNING_COLOR);
        deleteEmployeeBtn = createStyledButton("🗑️ Delete Employee", new Color(231, 76, 60));
        
        updateEmployeeBtn.setEnabled(false);
        deleteEmployeeBtn.setEnabled(false);
        
        addEmployeeBtn.addActionListener(e -> showAddEmployeeDialog());
        updateEmployeeBtn.addActionListener(e -> showUpdateEmployeeDialog());
        deleteEmployeeBtn.addActionListener(e -> deleteSelectedEmployee());
        
        actionPanel.add(addEmployeeBtn);
        actionPanel.add(updateEmployeeBtn);
        actionPanel.add(deleteEmployeeBtn);
        
        return actionPanel;
    }
    
    private void updateEmployeeActionButtonsState() {
        boolean hasSelection = employeeTable.getSelectedRow() != -1;
        if (updateEmployeeBtn != null) {
            updateEmployeeBtn.setEnabled(hasSelection);
        }
        if (deleteEmployeeBtn != null) {
            deleteEmployeeBtn.setEnabled(hasSelection);
        }
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            public void setEnabled(boolean enabled) {
                super.setEnabled(enabled);
                setForeground(Color.WHITE);
                if (enabled) {
                    setBackground(bgColor);
                } else {
                    setBackground(bgColor.darker());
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
    
    private JButton createDialogButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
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
    
    private JPanel createEmployeeFormPanel(Employee emp) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        JTextField idField = new JTextField(15);
        idField.setPreferredSize(new Dimension(250, 32));
        
        JTextField nameField = new JTextField(15);
        nameField.setPreferredSize(new Dimension(250, 32));
        
        JTextField positionField = new JTextField(15);
        positionField.setPreferredSize(new Dimension(250, 32));
        
        JTextField salaryField = new JTextField(15);
        salaryField.setPreferredSize(new Dimension(250, 32));
        
        JComboBox<String> departmentCombo = new JComboBox<>(new String[]{"IT", "Human Resources", "Sales", "Finance", "Marketing", "Operations"});
        departmentCombo.setPreferredSize(new Dimension(250, 32));
        
        JTextField emailField = new JTextField(15);
        emailField.setPreferredSize(new Dimension(250, 32));
        
        JTextField phoneField = new JTextField(15);
        phoneField.setPreferredSize(new Dimension(250, 32));
        
        JTextArea addressArea = new JTextArea(3, 20);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setPreferredSize(new Dimension(250, 60));
        addressScroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        if (emp != null) {
            idField.setText(String.valueOf(emp.getEmployeeId()));
            idField.setEnabled(false);
            nameField.setText(emp.getName());
            positionField.setText(emp.getPosition());
            salaryField.setText(String.valueOf(emp.getSalary()));
            departmentCombo.setSelectedItem(emp.getDepartment());
            emailField.setText(emp.getEmail());
            phoneField.setText(emp.getPhone());
            addressArea.setText(emp.getAddress());
        }
        
        gbc.gridy = 0;
        panel.add(new JLabel("Employee ID:"), gbc);
        gbc.gridy = 1;
        panel.add(idField, gbc);
        gbc.gridy = 2;
        panel.add(new JLabel("Full Name:"), gbc);
        gbc.gridy = 3;
        panel.add(nameField, gbc);
        gbc.gridy = 4;
        panel.add(new JLabel("Position:"), gbc);
        gbc.gridy = 5;
        panel.add(positionField, gbc);
        gbc.gridy = 6;
        panel.add(new JLabel("Annual Salary (₱):"), gbc);
        gbc.gridy = 7;
        panel.add(salaryField, gbc);
        gbc.gridy = 8;
        panel.add(new JLabel("Department:"), gbc);
        gbc.gridy = 9;
        panel.add(departmentCombo, gbc);
        gbc.gridy = 10;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridy = 11;
        panel.add(emailField, gbc);
        gbc.gridy = 12;
        panel.add(new JLabel("Phone:"), gbc);
        gbc.gridy = 13;
        panel.add(phoneField, gbc);
        gbc.gridy = 14;
        panel.add(new JLabel("Address:"), gbc);
        gbc.gridy = 15;
        panel.add(addressScroll, gbc);
        
        panel.putClientProperty("idField", idField);
        panel.putClientProperty("nameField", nameField);
        panel.putClientProperty("positionField", positionField);
        panel.putClientProperty("salaryField", salaryField);
        panel.putClientProperty("departmentCombo", departmentCombo);
        panel.putClientProperty("emailField", emailField);
        panel.putClientProperty("phoneField", phoneField);
        panel.putClientProperty("addressArea", addressArea);
        
        return panel;
    }
    
    private void showAddEmployeeDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Employee", true);
        dialog.setSize(550, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = createEmployeeFormPanel(null);
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JButton saveBtn = createDialogButton("Save", SUCCESS_COLOR);
        JButton cancelBtn = createDialogButton("Cancel", GRAY_COLOR);
        
        saveBtn.addActionListener(e -> {
            if (saveEmployeeFromForm(formPanel, null)) {
                refreshAll();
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
    
    private void showUpdateEmployeeDialog() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an employee to update!");
            return;
        }
        
        Employee selectedEmp = employeeList.get(selectedRow);
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Update Employee", true);
        dialog.setSize(550, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = createEmployeeFormPanel(selectedEmp);
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JButton updateBtn = createDialogButton("Update", WARNING_COLOR);
        JButton cancelBtn = createDialogButton("Cancel", GRAY_COLOR);
        
        updateBtn.addActionListener(e -> {
            if (saveEmployeeFromForm(formPanel, selectedEmp)) {
                refreshAll();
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
    
    private boolean saveEmployeeFromForm(JPanel formPanel, Employee existingEmp) {
        JTextField idField = (JTextField) formPanel.getClientProperty("idField");
        JTextField nameField = (JTextField) formPanel.getClientProperty("nameField");
        JTextField positionField = (JTextField) formPanel.getClientProperty("positionField");
        JTextField salaryField = (JTextField) formPanel.getClientProperty("salaryField");
        JComboBox<String> departmentCombo = (JComboBox<String>) formPanel.getClientProperty("departmentCombo");
        JTextField emailField = (JTextField) formPanel.getClientProperty("emailField");
        JTextField phoneField = (JTextField) formPanel.getClientProperty("phoneField");
        JTextArea addressArea = (JTextArea) formPanel.getClientProperty("addressArea");
        
        try {
            if (nameField.getText().trim().isEmpty() || positionField.getText().trim().isEmpty() || 
                salaryField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(formPanel, "Please fill all required fields!");
                return false;
            }
            
            String name = nameField.getText();
            String position = positionField.getText();
            double salary = Double.parseDouble(salaryField.getText());
            String department = (String) departmentCombo.getSelectedItem();
            String email = emailField.getText();
            String phone = phoneField.getText();
            String address = addressArea.getText();
            
            if (existingEmp == null) {
                int id = Integer.parseInt(idField.getText());
                if (HRDatabase.getEmployeeById(id) != null) {
                    JOptionPane.showMessageDialog(formPanel, "Employee ID already exists!");
                    return false;
                }
                
                Employee newEmp = new Employee(id, name, position, salary, department,
                    email.isEmpty() ? name.toLowerCase().replace(" ", ".") + "@axis.com" : email,
                    phone.isEmpty() ? "N/A" : phone,
                    address.isEmpty() ? "N/A" : address,
                    LocalDate.now());
                
                if (HRDatabase.addEmployee(newEmp)) {
                    employeeList.add(newEmp);
                    JOptionPane.showMessageDialog(formPanel, "Employee added successfully!");
                    return true;
                }
            } else {
                existingEmp.setName(name);
                existingEmp.setPosition(position);
                existingEmp.setSalary(salary);
                existingEmp.setDepartment(department);
                existingEmp.setEmail(email.isEmpty() ? existingEmp.getEmail() : email);
                existingEmp.setPhone(phone.isEmpty() ? existingEmp.getPhone() : phone);
                existingEmp.setAddress(address.isEmpty() ? existingEmp.getAddress() : address);
                
                if (HRDatabase.updateEmployee(existingEmp)) {
                    JOptionPane.showMessageDialog(formPanel, "Employee updated successfully!");
                    return true;
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(formPanel, "Error: " + ex.getMessage());
        }
        return false;
    }
    
    private void deleteSelectedEmployee() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an employee to delete!");
            return;
        }
        
        Employee emp = employeeList.get(selectedRow);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete employee: " + emp.getName() + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            if (HRDatabase.deleteEmployee(emp.getEmployeeId())) {
                employeeList.remove(selectedRow);
                refreshTable();
                updateEmployeeActionButtonsState();
                JOptionPane.showMessageDialog(this, "Employee deleted successfully!");
            }
        }
    }
    
    private JPanel createPayrollPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        summaryPanel.setOpaque(false);
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JPanel totalPayrollCard = createColoredStatCard("💰 Total Payroll", "💰", SUCCESS_COLOR);
        JPanel avgSalaryCard = createColoredStatCard("📊 Average Salary", "📊", PRIMARY_COLOR);
        JPanel highestPaidCard = createColoredStatCard("⭐ Highest Paid", "⭐", WARNING_COLOR);
        JPanel lowestPaidCard = createColoredStatCard("📉 Lowest Paid", "📉", new Color(231, 76, 60));
        
        totalPayrollLabel = (JLabel) ((JPanel) totalPayrollCard.getComponent(1)).getComponent(1);
        avgSalaryLabel = (JLabel) ((JPanel) avgSalaryCard.getComponent(1)).getComponent(1);
        highestPaidLabel = (JLabel) ((JPanel) highestPaidCard.getComponent(1)).getComponent(1);
        lowestPaidLabel = (JLabel) ((JPanel) lowestPaidCard.getComponent(1)).getComponent(1);
        
        summaryPanel.add(totalPayrollCard);
        summaryPanel.add(avgSalaryCard);
        summaryPanel.add(highestPaidCard);
        summaryPanel.add(lowestPaidCard);
        
        panel.add(summaryPanel, BorderLayout.NORTH);
        
        payrollTableModel = new PayrollTableModel(employeeList);
        payrollTable = new JTable(payrollTableModel);
        payrollTable.setRowHeight(35);
        payrollTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JTableHeader header = payrollTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(LIGHT_BG);
        
        JScrollPane scrollPane = new JScrollPane(payrollTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void updatePayrollPanel() {
        if (payrollTableModel != null) {
            payrollTableModel.setEmployees(employeeList);
        }
        
        double totalPayroll = HRDatabase.getTotalPayroll();
        double avgSalary = HRDatabase.getAverageSalary();
        double highestSalary = HRDatabase.getHighestSalary();
        double lowestSalary = HRDatabase.getLowestSalary();
        
        totalPayrollLabel.setText(String.format("₱%,.2f", totalPayroll));
        avgSalaryLabel.setText(String.format("₱%,.2f", avgSalary));
        highestPaidLabel.setText(String.format("₱%,.2f", highestSalary));
        lowestPaidLabel.setText(String.format("₱%,.2f", lowestSalary));
    }
    
    private JPanel createAnalyticsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        JPanel generatePanel = createGenerateReportPanel();
        JPanel reviewPanel = createReportReviewPanel();
        
        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setBackground(LIGHT_BG);
        centerPanel.add(generatePanel, BorderLayout.NORTH);
        centerPanel.add(reviewPanel, BorderLayout.CENTER);
        
        panel.add(centerPanel, BorderLayout.CENTER);
        
        if (analyticsArea != null) {
            analyticsArea.setText("Select report type and period, then click 'Generate Report' to view HR analytics.");
        }
        
        return panel;
    }
    
    private JPanel createGenerateReportPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Generate Report",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridy = 0;
        
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel typeLabel = new JLabel("Analytics Type:");
        typeLabel.setPreferredSize(new Dimension(100, 25));
        topPanel.add(typeLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.3;
        String[] reportTypes = {
            "Employee Report", "Payroll Summary", "Department Analysis", 
            "Salary Distribution", "Employee Turnover", "Full HR Report"
        };
        analyticsTypeCombo = new JComboBox<>(reportTypes);
        analyticsTypeCombo.setPreferredSize(new Dimension(180, 32));
        analyticsTypeCombo.addActionListener(e -> updateReferenceId());
        topPanel.add(analyticsTypeCombo, gbc);
        
        gbc.gridx = 2;
        gbc.weightx = 0;
        JLabel periodLabel = new JLabel("Period:");
        periodLabel.setPreferredSize(new Dimension(60, 25));
        topPanel.add(periodLabel, gbc);
        
        gbc.gridx = 3;
        gbc.weightx = 0.2;
        String[] periods = {"All Time", "This Month", "Last Month", "This Quarter", "This Year", "Last 30 Days"};
        periodCombo = new JComboBox<>(periods);
        periodCombo.setPreferredSize(new Dimension(140, 32));
        periodCombo.addActionListener(e -> updateReferenceId());
        topPanel.add(periodCombo, gbc);
        
        gbc.gridx = 4;
        gbc.weightx = 0;
        JButton generateBtn = new JButton("Generate Report");
        generateBtn.setBackground(PRIMARY_COLOR);
        generateBtn.setForeground(Color.WHITE);
        generateBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        generateBtn.setFocusPainted(false);
        generateBtn.setBorderPainted(false);
        generateBtn.setPreferredSize(new Dimension(150, 35));
        generateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        generateBtn.addActionListener(e -> generateAnalyticsReport());
        topPanel.add(generateBtn, gbc);
        
        gbc.gridy = 1;
        
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel exportLabel = new JLabel("Export as:");
        exportLabel.setPreferredSize(new Dimension(100, 25));
        topPanel.add(exportLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.3;
        String[] formats = {"PDF", "Image", "CSV", "Text"};
        exportFormatCombo = new JComboBox<>(formats);
        exportFormatCombo.setPreferredSize(new Dimension(140, 32));
        topPanel.add(exportFormatCombo, gbc);
        
        gbc.gridx = 2;
        gbc.weightx = 0;
        JLabel refLabel = new JLabel("Reference ID:");
        refLabel.setPreferredSize(new Dimension(90, 25));
        topPanel.add(refLabel, gbc);
        
        gbc.gridx = 3;
        gbc.weightx = 0.2;
        referenceIdField = new JTextField();
        referenceIdField.setPreferredSize(new Dimension(160, 32));
        referenceIdField.setEditable(false);
        referenceIdField.setBackground(new Color(245, 245, 245));
        referenceIdField.setFont(new Font("Segoe UI", Font.BOLD, 12));
        referenceIdField.setForeground(new Color(52, 73, 94));
        referenceIdField.setHorizontalAlignment(JTextField.CENTER);
        topPanel.add(referenceIdField, gbc);
        
        gbc.gridx = 4;
        gbc.weightx = 0;
        exportAnalyticsBtn = new JButton("Export Report");
        exportAnalyticsBtn.setBackground(PURPLE_COLOR);
        exportAnalyticsBtn.setForeground(Color.WHITE);
        exportAnalyticsBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        exportAnalyticsBtn.setFocusPainted(false);
        exportAnalyticsBtn.setBorderPainted(false);
        exportAnalyticsBtn.setPreferredSize(new Dimension(150, 35));
        exportAnalyticsBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        exportAnalyticsBtn.addActionListener(e -> exportAnalytics());
        topPanel.add(exportAnalyticsBtn, gbc);
        
        panel.add(topPanel, BorderLayout.NORTH);
        
        return panel;
    }
    
    private JPanel createReportReviewPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Report Review",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        
        analyticsArea = new JTextArea();
        analyticsArea.setEditable(false);
        analyticsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        analyticsArea.setMargin(new Insets(10, 10, 10, 10));
        analyticsArea.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(analyticsArea);
        scrollPane.setPreferredSize(new Dimension(0, 400));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusPanel.setBackground(Color.WHITE);
        JLabel reviewStatusLabel = new JLabel("Ready");
        reviewStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        reviewStatusLabel.setForeground(GRAY_COLOR);
        statusPanel.add(reviewStatusLabel);
        panel.add(statusPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void generateReferenceId() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        currentReferenceId = "HR-" + datePart + "-" + randomPart;
        if (referenceIdField != null) {
            referenceIdField.setText(currentReferenceId);
        }
    }
    
    private void updateReferenceId() {
        String reportType = (String) analyticsTypeCombo.getSelectedItem();
        String period = (String) periodCombo.getSelectedItem();
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String typeCode = "";
        
        switch (reportType) {
            case "Employee Report":
                typeCode = "EMP";
                break;
            case "Payroll Summary":
                typeCode = "PAY";
                break;
            case "Department Analysis":
                typeCode = "DEPT";
                break;
            case "Salary Distribution":
                typeCode = "SAL";
                break;
            case "Employee Turnover":
                typeCode = "TURN";
                break;
            case "Full HR Report":
                typeCode = "HRF";
                break;
            default:
                typeCode = "HR";
        }
        
        String periodCode = "";
        switch (period) {
            case "This Month":
                periodCode = "TM";
                break;
            case "Last Month":
                periodCode = "LM";
                break;
            case "This Quarter":
                periodCode = "TQ";
                break;
            case "This Year":
                periodCode = "TY";
                break;
            case "Last 30 Days":
                periodCode = "L30";
                break;
            default:
                periodCode = "ALL";
        }
        
        String randomPart = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        currentReferenceId = typeCode + "-" + periodCode + "-" + datePart + "-" + randomPart;
        referenceIdField.setText(currentReferenceId);
    }
    
    private void generateAnalyticsReport() {
        if (analyticsArea == null) return;
        
        String reportType = (String) analyticsTypeCombo.getSelectedItem();
        String period = (String) periodCombo.getSelectedItem();
        
        updateReferenceId();
        
        if (statusLabel != null) {
            statusLabel.setText("Generating " + reportType + "...");
        }
        
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return buildHRReport(reportType, period);
            }
            
            @Override
            protected void done() {
                try {
                    currentAnalyticsContent = get();
                    analyticsArea.setText(currentAnalyticsContent);
                    analyticsArea.setCaretPosition(0);
                    if (statusLabel != null) {
                        statusLabel.setText("Report generated successfully - Reference ID: " + currentReferenceId);
                    }
                    JOptionPane.showMessageDialog(HRDashboard.this, 
                        "HR Report generated successfully!\nReference ID: " + currentReferenceId,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    if (statusLabel != null) {
                        statusLabel.setText("Error: " + e.getMessage());
                    }
                    JOptionPane.showMessageDialog(HRDashboard.this, 
                        "Error generating report: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private String buildHRReport(String reportType, String period) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("=".repeat(80)).append("\n");
        sb.append(String.format("%40s\n", "AXIS HRM SYSTEM"));
        sb.append(String.format("%42s\n", reportType));
        sb.append(String.format("%42s\n", "Period: " + period));
        sb.append(String.format("%42s\n", "Reference ID: " + currentReferenceId));
        sb.append("=".repeat(80)).append("\n\n");
        
        ArrayList<Employee> filteredList = getFilteredEmployeeList();
        
        switch (reportType) {
            case "Employee Report":
                generateEmployeeReport(sb, filteredList);
                break;
            case "Payroll Summary":
                generatePayrollReport(sb, filteredList);
                break;
            case "Department Analysis":
                generateDepartmentReport(sb, filteredList);
                break;
            case "Salary Distribution":
                generateSalaryDistributionReport(sb, filteredList);
                break;
            case "Employee Turnover":
                generateTurnoverReport(sb, filteredList);
                break;
            case "Full HR Report":
                generateFullHRReport(sb, filteredList);
                break;
        }
        
        String filterInfo = getFilterInfo();
        if (!filterInfo.isEmpty()) {
            sb.append("\n").append("FILTERS APPLIED: ").append(filterInfo).append("\n");
        }
        
        sb.append("\n").append("=".repeat(80)).append("\n");
        sb.append(String.format("Report Generated: %s\n", 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        sb.append(String.format("Reference ID: %s\n", currentReferenceId));
        sb.append("Generated by: Head Admin\n");
        sb.append("=".repeat(80));
        
        return sb.toString();
    }
    
    private void generateEmployeeReport(StringBuilder sb, ArrayList<Employee> filteredList) {
        sb.append("EMPLOYEE DIRECTORY\n\n");
        sb.append(String.format("%-5s %-25s %-20s %-15s %-12s %-10s\n", 
            "ID", "Name", "Position", "Department", "Salary", "Hire Date"));
        sb.append("-".repeat(87)).append("\n");
        
        for (Employee emp : filteredList) {
            sb.append(String.format("%-5d %-25s %-20s %-15s ₱%,-10.0f %s\n", 
                emp.getEmployeeId(),
                truncateString(emp.getName(), 23),
                truncateString(emp.getPosition(), 18),
                truncateString(emp.getDepartment(), 13),
                emp.getSalary(),
                emp.getFormattedHireDate()));
        }
        
        int count = filteredList.size();
        double totalSalary = filteredList.stream().mapToDouble(Employee::getSalary).sum();
        double avgSalary = count > 0 ? totalSalary / count : 0;
        int deptCount = (int) filteredList.stream().map(Employee::getDepartment).distinct().count();
        
        sb.append("\n").append("SUMMARY STATISTICS:\n");
        sb.append("-".repeat(40)).append("\n");
        sb.append(String.format("Total Employees: %d\n", count));
        sb.append(String.format("Total Departments: %d\n", deptCount));
        sb.append(String.format("Average Salary: ₱%,.2f\n", avgSalary));
        sb.append(String.format("Total Annual Payroll: ₱%,.2f\n", totalSalary));
    }
    
    private void generatePayrollReport(StringBuilder sb, ArrayList<Employee> filteredList) {
        sb.append("PAYROLL SUMMARY REPORT\n\n");
        sb.append(String.format("%-5s %-25s %-20s %-15s %-12s %-12s\n", 
            "ID", "Name", "Position", "Annual Salary", "Monthly Gross", "Monthly Net"));
        sb.append("-".repeat(89)).append("\n");
        
        double totalMonthlyGross = 0;
        double totalMonthlyNet = 0;
        
        for (Employee emp : filteredList) {
            double monthlyGross = emp.getGrossMonthlySalary();
            double monthlyNet = emp.getMonthlySalary();
            totalMonthlyGross += monthlyGross;
            totalMonthlyNet += monthlyNet;
            
            sb.append(String.format("%-5d %-25s %-20s ₱%,-10.0f ₱%,-10.0f ₱%,-10.0f\n", 
                emp.getEmployeeId(),
                truncateString(emp.getName(), 23),
                truncateString(emp.getPosition(), 18),
                emp.getSalary(),
                monthlyGross,
                monthlyNet));
        }
        
        sb.append("\n").append("PAYROLL TOTALS:\n");
        sb.append("-".repeat(40)).append("\n");
        sb.append(String.format("Total Monthly Gross Payroll: ₱%,.2f\n", totalMonthlyGross));
        sb.append(String.format("Total Monthly Net Payroll: ₱%,.2f\n", totalMonthlyNet));
        sb.append(String.format("Total Monthly Tax Withheld: ₱%,.2f\n", totalMonthlyGross - totalMonthlyNet));
    }
    
    private void generateDepartmentReport(StringBuilder sb, ArrayList<Employee> filteredList) {
        sb.append("DEPARTMENT ANALYSIS\n\n");
        sb.append(String.format("%-20s %-10s %-15s %-15s %-15s\n", 
            "Department", "Count", "Total Salary", "Average Salary", "Highest Paid"));
        sb.append("-".repeat(75)).append("\n");
        
        java.util.Map<String, java.util.List<Employee>> deptMap = new java.util.HashMap<>();
        for (Employee emp : filteredList) {
            deptMap.computeIfAbsent(emp.getDepartment(), k -> new ArrayList<>()).add(emp);
        }
        
        for (java.util.Map.Entry<String, java.util.List<Employee>> entry : deptMap.entrySet()) {
            String dept = entry.getKey();
            java.util.List<Employee> emps = entry.getValue();
            int count = emps.size();
            double total = emps.stream().mapToDouble(Employee::getSalary).sum();
            double avg = total / count;
            double max = emps.stream().mapToDouble(Employee::getSalary).max().orElse(0);
            
            sb.append(String.format("%-20s %-10d ₱%,-13.0f ₱%,-13.0f ₱%,-13.0f\n", 
                dept, count, total, avg, max));
        }
    }
    
    private void generateSalaryDistributionReport(StringBuilder sb, ArrayList<Employee> filteredList) {
        sb.append("SALARY DISTRIBUTION ANALYSIS\n\n");
        
        int under50k = 0, under75k = 0, under100k = 0, over100k = 0;
        double totalUnder50k = 0, totalUnder75k = 0, totalUnder100k = 0, totalOver100k = 0;
        
        for (Employee emp : filteredList) {
            double salary = emp.getSalary();
            if (salary < 50000) {
                under50k++;
                totalUnder50k += salary;
            } else if (salary < 75000) {
                under75k++;
                totalUnder75k += salary;
            } else if (salary < 100000) {
                under100k++;
                totalUnder100k += salary;
            } else {
                over100k++;
                totalOver100k += salary;
            }
        }
        
        sb.append(String.format("%-20s %-8s %-15s %-15s\n", "Salary Range", "Count", "Total Salary", "Percentage"));
        sb.append("-".repeat(58)).append("\n");
        
        int total = filteredList.size();
        sb.append(String.format("%-20s %-8d ₱%,-13.0f %5.1f%%\n", "Under ₱50K", under50k, totalUnder50k, 
            total > 0 ? (under50k * 100.0 / total) : 0));
        sb.append(String.format("%-20s %-8d ₱%,-13.0f %5.1f%%\n", "₱50K - ₱75K", under75k, totalUnder75k,
            total > 0 ? (under75k * 100.0 / total) : 0));
        sb.append(String.format("%-20s %-8d ₱%,-13.0f %5.1f%%\n", "₱75K - ₱100K", under100k, totalUnder100k,
            total > 0 ? (under100k * 100.0 / total) : 0));
        sb.append(String.format("%-20s %-8d ₱%,-13.0f %5.1f%%\n", "Over ₱100K", over100k, totalOver100k,
            total > 0 ? (over100k * 100.0 / total) : 0));
        
        sb.append("\n").append("SALARY STATISTICS:\n");
        sb.append("-".repeat(40)).append("\n");
        double minSalary = filteredList.stream().mapToDouble(Employee::getSalary).min().orElse(0);
        double maxSalary = filteredList.stream().mapToDouble(Employee::getSalary).max().orElse(0);
        double avgSalary = filteredList.stream().mapToDouble(Employee::getSalary).average().orElse(0);
        sb.append(String.format("Minimum Salary: ₱%,.2f\n", minSalary));
        sb.append(String.format("Maximum Salary: ₱%,.2f\n", maxSalary));
        sb.append(String.format("Average Salary: ₱%,.2f\n", avgSalary));
    }
    
    private void generateTurnoverReport(StringBuilder sb, ArrayList<Employee> filteredList) {
        sb.append("EMPLOYEE TURNOVER & TENURE REPORT\n\n");
        
        int lessThan1Year = 0, lessThan2Years = 0, lessThan5Years = 0, over5Years = 0;
        
        for (Employee emp : filteredList) {
            int years = emp.getYearsOfService();
            if (years < 1) lessThan1Year++;
            else if (years < 2) lessThan2Years++;
            else if (years < 5) lessThan5Years++;
            else over5Years++;
        }
        
        int total = filteredList.size();
        sb.append("TENURE BREAKDOWN:\n");
        sb.append("-".repeat(40)).append("\n");
        sb.append(String.format("Less than 1 year: %d employees (%.1f%%)\n", lessThan1Year, 
            total > 0 ? (lessThan1Year * 100.0 / total) : 0));
        sb.append(String.format("1-2 years: %d employees (%.1f%%)\n", lessThan2Years,
            total > 0 ? (lessThan2Years * 100.0 / total) : 0));
        sb.append(String.format("2-5 years: %d employees (%.1f%%)\n", lessThan5Years,
            total > 0 ? (lessThan5Years * 100.0 / total) : 0));
        sb.append(String.format("Over 5 years: %d employees (%.1f%%)\n", over5Years,
            total > 0 ? (over5Years * 100.0 / total) : 0));
    }
    
    private void generateFullHRReport(StringBuilder sb, ArrayList<Employee> filteredList) {
        sb.append("COMPREHENSIVE HR REPORT\n\n");
        
        sb.append("1. WORKFORCE OVERVIEW\n");
        sb.append("-".repeat(40)).append("\n");
        sb.append(String.format("Total Active Employees: %d\n", filteredList.size()));
        sb.append(String.format("Number of Departments: %d\n", (int) filteredList.stream().map(Employee::getDepartment).distinct().count()));
        
        sb.append("\n2. DEPARTMENT BREAKDOWN\n");
        sb.append("-".repeat(40)).append("\n");
        java.util.Map<String, Long> deptCount = filteredList.stream()
            .collect(java.util.stream.Collectors.groupingBy(Employee::getDepartment, java.util.stream.Collectors.counting()));
        java.util.Map<String, Double> deptAvgSalary = filteredList.stream()
            .collect(java.util.stream.Collectors.groupingBy(Employee::getDepartment, 
                java.util.stream.Collectors.averagingDouble(Employee::getSalary)));
        
        for (java.util.Map.Entry<String, Long> entry : deptCount.entrySet()) {
            sb.append(String.format("  %s: %d employees (Avg Salary: ₱%,.0f)\n", 
                entry.getKey(), entry.getValue(), deptAvgSalary.get(entry.getKey())));
        }
        
        sb.append("\n3. PAYROLL SUMMARY\n");
        sb.append("-".repeat(40)).append("\n");
        double totalAnnualPayroll = filteredList.stream().mapToDouble(Employee::getSalary).sum();
        sb.append(String.format("Total Annual Payroll: ₱%,.2f\n", totalAnnualPayroll));
        sb.append(String.format("Average Annual Salary: ₱%,.2f\n", 
            filteredList.size() > 0 ? totalAnnualPayroll / filteredList.size() : 0));
        sb.append(String.format("Monthly Payroll: ₱%,.2f\n", totalAnnualPayroll / 12));
        
        sb.append("\n4. TOP 5 HIGHEST PAID EMPLOYEES\n");
        sb.append("-".repeat(40)).append("\n");
        filteredList.stream()
            .sorted((e1, e2) -> Double.compare(e2.getSalary(), e1.getSalary()))
            .limit(5)
            .forEach(emp -> sb.append(String.format("  %s (%s): ₱%,.0f\n", 
                emp.getName(), emp.getDepartment(), emp.getSalary())));
    }
    
    private String truncateString(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }
    
    private void exportAnalytics() {
        if (currentAnalyticsContent == null || currentAnalyticsContent.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please generate a report first before exporting!", 
                "No Report", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String format = (String) exportFormatCombo.getSelectedItem();
        String reportType = (String) analyticsTypeCombo.getSelectedItem();
        String period = (String) periodCombo.getSelectedItem();
        String fileName = "HR_" + reportType.replace(" ", "_") + "_" + period.replace(" ", "_") + 
                          "_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + 
                          "_" + currentReferenceId;
        
        if (statusLabel != null) {
            statusLabel.setText("Exporting as " + format + "...");
        }
        
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                switch (format) {
                    case "PDF":
                        exportToPDF(fileName);
                        break;
                    case "CSV":
                        exportToCSV(fileName);
                        break;
                    case "Text":
                        exportToText(fileName);
                        break;
                    case "Image":
                        exportAsImage(fileName);
                        break;
                }
                return null;
            }
            
            @Override
            protected void done() {
                if (statusLabel != null) {
                    statusLabel.setText("Export completed");
                }
            }
        };
        worker.execute();
    }
    
    private void exportToPDF(String fileName) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save HR Report as PDF");
        
        String userHome = System.getProperty("user.home");
        File defaultDir = new File(userHome, "Desktop");
        if (!defaultDir.exists()) {
            defaultDir = new File(userHome, "Documents");
        }
        fileChooser.setCurrentDirectory(defaultDir);
        
        String defaultFileName = fileName + ".pdf";
        fileChooser.setSelectedFile(new File(defaultFileName));
        fileChooser.setFileFilter(new FileNameExtensionFilter("PDF Files (*.pdf)", "pdf"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".pdf")) {
                filePath += ".pdf";
            }
            
            final String finalFilePath = filePath;
            
            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    createPDFReport(finalFilePath, currentAnalyticsContent);
                    return null;
                }
                
                @Override
                protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(HRDashboard.this, 
                            "Report exported successfully as PDF to:\n" + finalFilePath, 
                            "Export Successful", 
                            JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(HRDashboard.this, 
                            "Error exporting to PDF: " + e.getMessage(), 
                            "Export Error", 
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }
    
    private void exportToCSV(String fileName) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save HR Report as CSV");
        
        String userHome = System.getProperty("user.home");
        File defaultDir = new File(userHome, "Desktop");
        if (!defaultDir.exists()) {
            defaultDir = new File(userHome, "Documents");
        }
        fileChooser.setCurrentDirectory(defaultDir);
        
        String defaultFileName = fileName + ".csv";
        fileChooser.setSelectedFile(new File(defaultFileName));
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".csv")) {
                filePath += ".csv";
            }
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
                writer.print(currentAnalyticsContent);
                JOptionPane.showMessageDialog(this, 
                    "Report exported successfully as CSV to:\n" + filePath, 
                    "Export Successful", 
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Error exporting to CSV: " + e.getMessage(), 
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void exportToText(String fileName) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save HR Report as Text");
        
        String userHome = System.getProperty("user.home");
        File defaultDir = new File(userHome, "Desktop");
        if (!defaultDir.exists()) {
            defaultDir = new File(userHome, "Documents");
        }
        fileChooser.setCurrentDirectory(defaultDir);
        
        String defaultFileName = fileName + ".txt";
        fileChooser.setSelectedFile(new File(defaultFileName));
        fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".txt")) {
                filePath += ".txt";
            }
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
                writer.print(currentAnalyticsContent);
                JOptionPane.showMessageDialog(this, 
                    "Report exported successfully as Text to:\n" + filePath, 
                    "Export Successful", 
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Error exporting to Text: " + e.getMessage(), 
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void exportAsImage(String fileName) {
        String[] formats = {"PNG", "JPG", "BMP"};
        String selectedFormat = (String) JOptionPane.showInputDialog(
            this,
            "Select image format:",
            "Export as Image",
            JOptionPane.QUESTION_MESSAGE,
            null,
            formats,
            formats[0]
        );
        
        if (selectedFormat == null) return;
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save HR Report as Image");
        
        String userHome = System.getProperty("user.home");
        File defaultDir = new File(userHome, "Desktop");
        if (!defaultDir.exists()) {
            defaultDir = new File(userHome, "Documents");
        }
        fileChooser.setCurrentDirectory(defaultDir);
        
        String defaultFileName = fileName + "." + selectedFormat.toLowerCase();
        fileChooser.setSelectedFile(new File(defaultFileName));
        fileChooser.setFileFilter(new FileNameExtensionFilter(selectedFormat + " Files (*." + selectedFormat.toLowerCase() + ")", selectedFormat.toLowerCase()));
        
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();
            
            if (!filePath.toLowerCase().endsWith("." + selectedFormat.toLowerCase())) {
                filePath += "." + selectedFormat.toLowerCase();
            }
            
            final String finalFilePath = filePath;
            final String format = selectedFormat;
            
            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    createImageReport(finalFilePath, format, currentAnalyticsContent);
                    return null;
                }
                
                @Override
                protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(HRDashboard.this, 
                            "Report exported successfully as " + format.toUpperCase() + " image to:\n" + finalFilePath, 
                            "Export Successful", 
                            JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(HRDashboard.this, 
                            "Error exporting to image: " + e.getMessage(), 
                            "Export Error", 
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }
    
    private void createPDFReport(String filePath, String content) throws Exception {
        try {
            com.itextpdf.text.Document document = new com.itextpdf.text.Document(com.itextpdf.text.PageSize.A4.rotate());
            com.itextpdf.text.pdf.PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();
            
            com.itextpdf.text.Font titleFont = com.itextpdf.text.FontFactory.getFont(com.itextpdf.text.FontFactory.HELVETICA_BOLD, 16);
            com.itextpdf.text.Paragraph title = new com.itextpdf.text.Paragraph("AXIS HRM System Report", titleFont);
            title.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            document.add(title);
            
            document.add(new com.itextpdf.text.Paragraph(" "));
            document.add(new com.itextpdf.text.Paragraph("Generated: " + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))));
            document.add(new com.itextpdf.text.Paragraph("Reference ID: " + currentReferenceId));
            document.add(new com.itextpdf.text.Paragraph(" "));
            
            com.itextpdf.text.Font contentFont = com.itextpdf.text.FontFactory.getFont(com.itextpdf.text.FontFactory.COURIER, 8);
            String[] lines = content.split("\n");
            
            for (String line : lines) {
                com.itextpdf.text.Paragraph para = new com.itextpdf.text.Paragraph(line, contentFont);
                para.setSpacingAfter(2);
                document.add(para);
            }
            
            document.close();
            
        } catch (Exception e) {
            throw new Exception("Error creating PDF: " + e.getMessage(), e);
        }
    }
    
    private void createImageReport(String filePath, String format, String content) throws Exception {
        try {
            JTextArea tempTextArea = new JTextArea(content);
            tempTextArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
            tempTextArea.setMargin(new Insets(15, 15, 15, 15));
            tempTextArea.setBackground(Color.WHITE);
            tempTextArea.setForeground(Color.BLACK);
            
            FontMetrics fm = tempTextArea.getFontMetrics(tempTextArea.getFont());
            String[] lines = content.split("\n");
            int maxWidth = 0;
            for (String line : lines) {
                int width = fm.stringWidth(line);
                if (width > maxWidth) maxWidth = width;
            }
            
            int lineHeight = fm.getHeight();
            int height = lines.length * lineHeight + 30;
            int width = maxWidth + 30;
            
            width = Math.max(width, 800);
            height = Math.max(height, 400);
            
            tempTextArea.setSize(width, height);
            
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = image.createGraphics();
            
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, width, height);
            
            tempTextArea.paint(g2d);
            
            g2d.setColor(new Color(100, 100, 100));
            g2d.drawRect(0, 0, width - 1, height - 1);
            
            g2d.dispose();
            
            File outputFile = new File(filePath);
            File parentDir = outputFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            String imageFormat;
            switch (format.toUpperCase()) {
                case "JPG":
                    imageFormat = "jpg";
                    break;
                case "PNG":
                    imageFormat = "png";
                    break;
                case "BMP":
                    imageFormat = "bmp";
                    break;
                default:
                    imageFormat = "png";
            }
            
            ImageIO.write(image, imageFormat, outputFile);
            
        } catch (Exception e) {
            throw new Exception("Error creating image: " + e.getMessage(), e);
        }
    }
    
    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchPanel.setOpaque(false);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchPanel.add(searchLabel);
        
        String[] searchTypes = {"By ID", "By Name"};
        searchTypeCombo = new JComboBox<>(searchTypes);
        searchPanel.add(searchTypeCombo);
        
        searchField = new JTextField(20);
        searchPanel.add(searchField);
        
        JButton searchButton = createStyledButton("Search", PRIMARY_COLOR);
        searchButton.addActionListener(e -> performSearch());
        searchPanel.add(searchButton);
        
        JButton resetButton = createStyledButton("Reset", GRAY_COLOR);
        resetButton.addActionListener(e -> resetSearch());
        searchPanel.add(resetButton);
        
        return searchPanel;
    }
    
    private void performSearch() {
        String searchText = searchField.getText().trim().toLowerCase();
        if (searchText.isEmpty()) {
            resetSearch();
            return;
        }
        
        ArrayList<Employee> filteredList = new ArrayList<>();
        boolean searchById = searchTypeCombo.getSelectedItem().equals("By ID");
        
        for (Employee emp : employeeList) {
            if (searchById) {
                if (String.valueOf(emp.getEmployeeId()).contains(searchText)) {
                    filteredList.add(emp);
                }
            } else {
                if (emp.getName().toLowerCase().contains(searchText)) {
                    filteredList.add(emp);
                }
            }
        }
        
        tableModel.setEmployees(filteredList);
        if (statusLabel != null) {
            statusLabel.setText("Found " + filteredList.size() + " employee(s)");
        }
    }
    
    private void resetSearch() {
        searchField.setText("");
        tableModel.setEmployees(employeeList);
        if (statusLabel != null) {
            statusLabel.setText("Showing all " + employeeList.size() + " employees");
        }
    }
    
    public void refreshAll() {
        employeeList = HRDatabase.loadAllEmployees();
        refreshTable();
        updateStats();
        updatePayrollPanel();
        refreshCharts();
        if (statusLabel != null) {
            statusLabel.setText("Last updated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
    }
    
    public void refreshTable() {
        if (tableModel != null) {
            tableModel.setEmployees(employeeList);
        }
        updateEmployeeActionButtonsState();
    }
    
    private void updateStats() {
        if (statValues != null) {
            statValues[0].setText(String.valueOf(HRDatabase.getEmployeeCount()));
            statValues[1].setText(String.format("₱%,.0f", HRDatabase.getTotalPayroll()));
            statValues[2].setText(String.format("₱%,.0f", HRDatabase.getAverageSalary()));
            statValues[3].setText(String.valueOf(HRDatabase.getDepartmentCount()));
        }
    }
}
