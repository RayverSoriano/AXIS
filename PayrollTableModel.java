import java.util.ArrayList;

import javax.swing.table.AbstractTableModel;

public class PayrollTableModel extends AbstractTableModel {
    private ArrayList<Employee> employees;
    private String[] columns = {"ID", "Name", "Position", "Annual Salary", "Monthly Gross", "Monthly Tax (10%)", "Monthly Net"};
    
    public PayrollTableModel(ArrayList<Employee> employees) {
        this.employees = employees;
    }
    
    @Override
    public int getRowCount() {
        return employees != null ? employees.size() : 0;
    }
    
    @Override
    public int getColumnCount() {
        return columns.length;
    }
    
    @Override
    public String getColumnName(int column) {
        return columns[column];
    }
    
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (employees == null || rowIndex >= employees.size()) return "";
        Employee emp = employees.get(rowIndex);
        switch (columnIndex) {
            case 0: return emp.getEmployeeId();
            case 1: return emp.getName();
            case 2: return emp.getPosition();
            case 3: return String.format("₱%,.2f", emp.getSalary());
            case 4: return String.format("₱%,.2f", emp.getGrossMonthlySalary());
            case 5: return String.format("₱%,.2f", emp.getTaxAmount());
            case 6: return String.format("₱%,.2f", emp.getMonthlySalary());
            default: return "";
        }
    }
    
    public void setEmployees(ArrayList<Employee> employees) {
        this.employees = employees;
        fireTableDataChanged();
    }
}
