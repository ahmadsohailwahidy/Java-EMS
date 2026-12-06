package com.ems.app.dao;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

import com.ems.app.config.DbConnection;
import com.ems.app.model.Employee;

import java.sql.*;

public class EmployeeDAO {

    public void insert(Employee employee) throws SQLException {

        String sql = "INSERT INTO employee (first_name, last_name, email, phone, hire_date, date_of_birth, gender, status, department_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                stmt.setString(1, employee.getFirstName());
                stmt.setString(2, employee.getLastName());
                stmt.setString(3, employee.getEmail());
                stmt.setString(4, employee.getPhoneNumber());
                stmt.setDate(5, employee.getHireDate());
                stmt.setDate(6, employee.getBirthDate());
                stmt.setString(7, String.valueOf(employee.getGender()));
                stmt.setString(8, employee.getStatus().name());
                stmt.setInt(9, employee.getDepartmentId());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new SQLException("Inserting employee failed, no rows affected.");
                }

                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int generatedId = rs.getInt(1);
                        employee.setEmployeeId(generatedId);
                    }
                }
             }
    }

    //UPDATE 
    public void update(Employee employee) throws SQLException {

        String sql = "UPDATE employee SET first_name = ?, last_name = ?, email = ?, phone = ?, hire_date = ?, date_of_birth = ?, gender = ?, status = ?, department_id = ? WHERE employee_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, employee.getFirstName());
                stmt.setString(2, employee.getLastName());
                stmt.setString(3, employee.getEmail());
                stmt.setString(4, employee.getPhoneNumber());
                stmt.setDate(5, employee.getHireDate());
                stmt.setDate(6, employee.getBirthDate());
                stmt.setString(7, String.valueOf(employee.getGender()));
                stmt.setString(8, employee.getStatus().name());
                stmt.setInt(9, employee.getDepartmentId());
                stmt.setInt(10, employee.getEmployeeId());

                stmt.executeUpdate();
             }
    }

    public void delete(int employeeId) throws SQLException {

        String sql = "DELETE FROM employee WHERE employee_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, employeeId);

                stmt.executeUpdate();
             }
    }

    //GET BY ID (Read)
    public Employee findById(int employeeId) throws SQLException {

        String sql = "SELECT * FROM employee WHERE employee_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, employeeId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapRowToEmployee(rs);
                    } else {
                        return null;
                    }
                }
             }
    }

    //GET ALL
    public List<Employee> findAll() throws SQLException {

        String sql = "SELECT * FROM employee ORDER BY first_name ASC";
        
        List<Employee> list = new ArrayList<>();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    Employee employee = mapRowToEmployee(rs);
                    list.add(employee);
                }
             }

             return list;
    }

    private Employee mapRowToEmployee(ResultSet rs) throws SQLException {

        Employee employee = new Employee();

        employee.setEmployeeId(rs.getInt("employee_id"));
        employee.setFirstName(rs.getString("first_name"));
        employee.setLastName(rs.getString("last_name"));
        employee.setEmail(rs.getString("email"));
        employee.setPhoneNumber(rs.getString("phone"));
        employee.setHireDate(rs.getDate("hire_date"));
        employee.setBirthDate(rs.getDate("date_of_birth"));
        employee.setGender(rs.getString("gender").charAt(0));
        employee.setStatus(Employee.Status.valueOf(rs.getString("status")));
        employee.setDepartmentId(rs.getInt("department_id"));

        return employee;
    }
}