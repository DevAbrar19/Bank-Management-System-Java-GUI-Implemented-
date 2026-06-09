package project;

public class Employee extends Person {
    protected String empId;
    protected double salary;

    public Employee(String name, String password, String empId, double salary) {
        super(name, password);
        this.empId = empId;
        this.salary = salary;
    }

    public String getEmpId() {
        return empId;
    }
    
    public double getSalary() {
        return salary;
    }

    public void setEmpId(String empId) {
        this.empId = empId;
    }

    @Override
    public String showInfo() {
        return String.format("[EMP] ID: %-10s | Name: %-15s | Salary: $%.2f", empId, this.getName(), salary);
    }
}