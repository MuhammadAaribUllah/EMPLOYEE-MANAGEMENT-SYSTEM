public class Employee {
    private int id;
    private String name;
    private String jobTitle;
    private double salary;
    // Constructor with ID (for fetching from DB)
    public Employee(int id, String name, String jobTitle, double salary) {
        if (name == null || name.trim().isEmpty()) {
        throw new IllegalArgumentException("Employee name cannot be empty");
    }
    if (salary <= 0) {
        throw new IllegalArgumentException("Salary must be greater than 0");
    }
        this.id = id;
        this.name = name;
        this.jobTitle = jobTitle;
        this.salary = salary;
    }

    // Constructor without ID (for inserting new employees)
    public Employee(String name, String jobTitle, double salary) {
        this.name = name;
        this.jobTitle = jobTitle;
        this.salary = salary;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getJobTitle() { return jobTitle; }
    public double getSalary() { return salary; }

    // Setters (except id because  its auto-generated)
    public void setName(String name) { this.name = name; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public void setSalary(double salary) { this.salary = salary; }

    @Override //over ride because the object already has another toString function that return a hash code 
    public String toString() {
        return "Employee [ID=" + id + ", Name=" + name + ", Job Title=" + jobTitle + ", Salary=" + salary + "]";
    }
    public String toCSV() {
    return id + "," + name + "," + jobTitle + "," + salary;
}
}
