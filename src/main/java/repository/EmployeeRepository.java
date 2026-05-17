package repository;

import config.DbConnection;
import model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeRepository {


    //    private final EmployeeDb employeeDb;
//
//    public EmployeeRepository(EmployeeDb employeeDb) {
//        this.employeeDb = employeeDb;
//    }
//
//    public void save(Employee employee) {
//        employeeDb.data().add(employee);
//    }
//
//    public List<Employee> findAll() {
//        return employeeDb.data();
//    }
//
//    public boolean existsById(Long id) {
//        return employeeDb.data()
//                .stream()
//                .anyMatch(emp -> emp.getId().equals(id));
//    }

    public List<Employee> findAll() {
        List<Employee> emps = new ArrayList<>();
        String sql = "SELECT * FROM employees ORDER BY id";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement preparedStatement = conn.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                Employee singleRecord = new Employee();
                singleRecord.setId(resultSet.getLong("id"));
                singleRecord.setFirstName(resultSet.getString("first_name"));
                singleRecord.setLastName(resultSet.getString("last_name"));
                singleRecord.setSalary(resultSet.getDouble("salary"));
                singleRecord.setHireDate(resultSet.getDate("hire_date").toLocalDate());
                emps.add(singleRecord);
            }
            return emps;

        } catch (SQLException e) {
            System.out.println("Error find all: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public Employee findById(Long id) {
        String sql = "SELECT * FROM employees WHERE id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pts = conn.prepareStatement(sql)) {
            pts.setLong(1, id);

            try (ResultSet rs = pts.executeQuery()) {
                if (rs.next()) {
                    Employee employee = new Employee();
                    employee.setId(rs.getLong("id"));
                    employee.setFirstName(rs.getString("first_name"));
                    employee.setLastName(rs.getString("last_name"));
                    employee.setSalary(rs.getDouble("salary"));
                    employee.setHireDate(rs.getDate("hire_date").toLocalDate());
                    return employee;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error find by id: " + e.getMessage());
        }
        return null;
    }

    public Employee save(Employee employee) {
        String sql = """
                INSERT INTO employees (first_name, last_name, salary, hire_date)
                VALUES (?, ?, ?, ?) RETURNING *;
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pts = conn.prepareStatement(sql)) {
            pts.setString(1, employee.getFirstName());
            pts.setString(2, employee.getLastName());
            pts.setDouble(3, employee.getSalary());
            pts.setDate(4, Date.valueOf(employee.getHireDate()));

            try (ResultSet rs = pts.executeQuery()) {
                if (rs.next()) {
                    Employee savedEmployee = new Employee();
                    savedEmployee.setId(rs.getLong("id"));
                    savedEmployee.setFirstName(rs.getString("first_name"));
                    savedEmployee.setLastName(rs.getString("last_name"));
                    savedEmployee.setSalary(rs.getDouble("salary"));
                    savedEmployee.setHireDate(rs.getDate("hire_date").toLocalDate());
                    return savedEmployee;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error insert data: " + e.getMessage());
        }
        return null;
    }

    public Employee update(Long id, Employee employee) {
        StringBuilder sql = new StringBuilder("UPDATE employees SET ");
        List<Object> params = new ArrayList<>();

        if (employee.getFirstName() != null && !employee.getFirstName().isEmpty()) {
            sql.append("first_name = ?, ");
            params.add(employee.getFirstName());
        }
        if (employee.getLastName() != null && !employee.getLastName().isEmpty()) {
            sql.append("last_name = ?, ");
            params.add(employee.getLastName());
        }
        if (employee.getSalary() != null) {
            sql.append("salary = ?, ");
            params.add(employee.getSalary());
        }
        if (employee.getHireDate() != null) {
            sql.append("hire_date = ?, ");
            params.add(Date.valueOf(employee.getHireDate()));
        }

        if (params.isEmpty()) {
            return findById(id);
        }

        sql.delete(sql.length() - 2, sql.length());
        sql.append(" WHERE id = ? RETURNING *");

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pts = conn.prepareStatement(sql.toString())) {

            // Set parameters
            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof Date) {
                    pts.setDate(i + 1, (Date) param);
                } else if (param instanceof Double) {
                    pts.setDouble(i + 1, (Double) param);
                } else if (param instanceof String) {
                    pts.setString(i + 1, (String) param);
                }
            }
            // Set the ID parameter (always last)
            pts.setLong(params.size() + 1, id);

            try (ResultSet rs = pts.executeQuery()) {
                if (rs.next()) {
                    Employee updatedEmployee = new Employee();
                    updatedEmployee.setId(rs.getLong("id"));
                    updatedEmployee.setFirstName(rs.getString("first_name"));
                    updatedEmployee.setLastName(rs.getString("last_name"));
                    updatedEmployee.setSalary(rs.getDouble("salary"));
                    updatedEmployee.setHireDate(rs.getDate("hire_date").toLocalDate());
                    return updatedEmployee;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error updating data: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public boolean delete(Long id) {
        String sql = "DELETE FROM employees WHERE id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pts = conn.prepareStatement(sql)) {
            pts.setLong(1, id);
            int rowsAffected = pts.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting data: " + e.getMessage());
            return false;
        }
    }

    public boolean existsById(Long id) {
        String sql = "SELECT 1 FROM employees WHERE id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pts = conn.prepareStatement(sql)) {
            pts.setLong(1, id);
            try (ResultSet rs = pts.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Error checking existence: " + e.getMessage());
            return false;
        }
    }
}