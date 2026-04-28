import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Employee {
    private int employeeId;
    private String name;
    private String position;
    private double salary;
    private String department;
    private LocalDate hireDate;
    private String email;
    private String phone;
    private String address;

    public Employee(int employeeId, String name, String position, double salary, String department) {
        this.employeeId = employeeId;
        this.name = name;
        this.position = position;
        this.salary = salary;
        this.department = department;
        this.hireDate = LocalDate.now();
        this.email = name.toLowerCase().replace(" ", ".") + "@axis.com";
        this.phone = "N/A";
        this.address = "N/A";
    }
    
    public Employee(int employeeId, String name, String position, double salary, String department, 
                    String email, String phone, String address, LocalDate hireDate) {
        this.employeeId = employeeId;
        this.name = name;
        this.position = position;
        this.salary = salary;
        this.department = department;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.hireDate = hireDate;
    }

    // Getters
    public int getEmployeeId() { return employeeId; }
    public String getName() { return name; }
    public String getPosition() { return position; }
    public double getSalary() { return salary; }
    public String getDepartment() { return department; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public LocalDate getHireDate() { return hireDate; }

    // Setters
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }
    public void setName(String name) { this.name = name; }
    public void setPosition(String position) { this.position = position; }
    public void setSalary(double salary) { this.salary = salary; }
    public void setDepartment(String department) { this.department = department; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }

    // Calculate monthly salary with 10% tax deduction
    public double getMonthlySalary() {
        double monthly = salary / 12;
        return monthly - (monthly * 0.10);
    }
    
    public double getTaxAmount() {
        double monthly = salary / 12;
        return monthly * 0.10;
    }
    
    public double getGrossMonthlySalary() {
        return salary / 12;
    }
    
    public int getYearsOfService() {
        return java.time.Period.between(hireDate, LocalDate.now()).getYears();
    }
    
    public String getFormattedHireDate() {
        return hireDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
    }

    @Override
    public String toString() {
        return "ID: " + employeeId + ", Name: " + name + ", Position: " + position +
               ", Salary: ₱" + salary + ", Dept: " + department;
    }
}
