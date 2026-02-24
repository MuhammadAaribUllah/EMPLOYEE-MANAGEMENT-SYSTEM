import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {
    private Connection con;

    public EmployeeDAO(Connection con) {
        this.con = con;
    }

    // ================= INSERT =================
    public void insertEmployee(Employee emp) throws SQLException {
        String sql = "INSERT INTO employees (name, job_title, salary) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, emp.getName());
            ps.setString(2, emp.getJobTitle());
            ps.setDouble(3, emp.getSalary());
            ps.executeUpdate();
        }
    }

    // ================= UPDATE =================
    public void updateEmployee(Employee emp) throws SQLException {
        String sql = "UPDATE employees SET name=?, job_title=?, salary=? WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, emp.getName());
            ps.setString(2, emp.getJobTitle());
            ps.setDouble(3, emp.getSalary());
            ps.setInt(4, emp.getId());
            ps.executeUpdate();
        }
    }

    // ================= DELETE =================
    public void deleteEmployee(int id) throws SQLException {
        String sql = "DELETE FROM employees WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ================= GET EMPLOYEES =================
    public List<Employee> getEmployees(int offset, int limit, String sortColumn, String sortOrder) throws SQLException {
        String sql = "SELECT * FROM employees ORDER BY " + sortColumn + " " + sortOrder + " LIMIT ? OFFSET ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            ResultSet rs = ps.executeQuery();

            List<Employee> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new Employee(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("job_title"),
                        rs.getDouble("salary")
                ));
            }
            return list;
        }
    }

    // ================= SEARCH =================
    public List<Employee> searchEmployees(String column, String value) throws SQLException {
    String sql;
    PreparedStatement ps;

    value = value.trim().toLowerCase(); // trim spaces and lowercase

    if (column.equals("salary")) {
        sql = "SELECT * FROM employees WHERE salary = ?";
        ps = con.prepareStatement(sql);
        ps.setDouble(1, Double.parseDouble(value));
    } else {
        // Case-insensitive and ignore extra spaces in DB by using LOWER and REPLACE
        sql = "SELECT * FROM employees WHERE LOWER(REPLACE(" + column + ", ' ', '')) LIKE ?";
        ps = con.prepareStatement(sql);
        ps.setString(1, "%" + value.replace(" ", "") + "%"); // remove spaces in search input
    }

    ResultSet rs = ps.executeQuery();
    List<Employee> list = new ArrayList<>();
    while (rs.next()) {
        list.add(new Employee(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("job_title"),
                rs.getDouble("salary")
        ));
    }
    return list;
}


    // ================= COUNT =================
    public int countEmployees() throws SQLException {
        String sql = "SELECT COUNT(*) FROM employees";
        try (PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
            return 0;
        }
    }
}
