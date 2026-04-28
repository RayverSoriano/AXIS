import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

public class HRPanel extends JPanel {
    private JTable employeeTable;
    private DefaultTableModel tableModel;
    
    public HRPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(20, 20, 20, 20));
        initComponents();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Human Resources");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        String[] columns = {"ID", "Name", "Position", "Department", "Email", "Phone"};
        tableModel = new DefaultTableModel(columns, 0);
        employeeTable = new JTable(tableModel);
        employeeTable.setFillsViewportHeight(true);
        employeeTable.setRowHeight(30);
        
        Object[][] sampleData = {
            {1, "John Smith", "Manager", "Finance", "john@axis.com", "123-456-7890"},
            {2, "Jane Doe", "Analyst", "Finance", "jane@axis.com", "123-456-7891"},
            {3, "Bob Wilson", "Director", "Sales", "bob@axis.com", "123-456-7892"},
            {4, "Alice Brown", "Coordinator", "HR", "alice@axis.com", "123-456-7893"},
            {5, "Charlie Lee", "Developer", "IT", "charlie@axis.com", "123-456-7894"}
        };
        
        for (Object[] row : sampleData) {
            tableModel.addRow(row);
        }
        
        JScrollPane scrollPane = new JScrollPane(employeeTable);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton addBtn = createButton("Add Employee", new Color(46, 204, 113));
        JButton editBtn = createButton("Edit", new Color(52, 152, 219));
        JButton deleteBtn = createButton("Delete", new Color(231, 76, 60));
        
        addBtn.addActionListener(e -> JOptionPane.showMessageDialog(this, "Add Employee feature coming soon!"));
        editBtn.addActionListener(e -> JOptionPane.showMessageDialog(this, "Edit Employee feature coming soon!"));
        deleteBtn.addActionListener(e -> JOptionPane.showMessageDialog(this, "Delete Employee feature coming soon!"));
        
        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);
        
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JButton createButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(130, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
}
