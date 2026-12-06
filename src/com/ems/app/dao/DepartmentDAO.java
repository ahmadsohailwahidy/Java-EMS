package com.ems.app.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import com.ems.app.config.DbConnection;
import com.ems.app.model.Department;
import java.util.ArrayList;

public class DepartmentDAO {
    

    //INSERT
    public void insert(Department department) throws SQLException {
        String sql = "INSERT INTO department (name, location) VALUES (?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {


                stmt.setString(1, department.getName());
                stmt.setString(2, department.getLocation());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new SQLException("Inserting department failed, no rows affected.");
                }

                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int generatedId = rs.getInt(1);
                        department.setDepartmentId(generatedId);
                    }
                }
             }
    }


    //UPDATE
    public void update(Department department) throws SQLException {


        String sql = "UPDATE department SET name = ?, location = ? WHERE department_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {


                stmt.setString(1, department.getName());
                stmt.setString(2, department.getLocation());
                stmt.setInt(3, department.getDepartmentId());

                stmt.executeUpdate();
             }
    }

    public void delete(int departmentId) throws SQLException {
        
        String sql = "DELETE FROM department WHERE department_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, departmentId);

                stmt.executeUpdate();
             }
    }

    //GET BY ID (Read)
    public Department findById(int departmentId) throws SQLException {

        String sql = "SELECT * FROM department WHERE department_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, departmentId);

                try (ResultSet rs = stmt.executeQuery()) {
                    
                    if (rs.next()) {
                        return mapRowToDepartment(rs);
                    } else {
                        return null;
                    }
                }
             }
    }


    // GET ALL (Read)
    public List<Department> findAll() throws SQLException {
        String sql = "SELECT department_id, name, location, created_at " +
                     "FROM department ORDER BY name ASC";

        List<Department> list = new ArrayList<>();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Department department = mapRowToDepartment(rs);
                list.add(department);
            }
        }

        return list;
    }
    //FIND BY NAME
    public Department findByName(String name) throws SQLException {

        String sql = "SELECT * FROM department WHERE name = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, name);

                try (ResultSet rs = stmt.executeQuery()) {

                    if (rs.next()) {
                        return mapRowToDepartment(rs);
                    } else {
                        return null;
                    }
                }
             }
    }

    //Conversion method
    private Department mapRowToDepartment(ResultSet rs) throws SQLException {

        Department department = new Department();

        department.setDepartmentId(rs.getInt("department_id"));
        department.setName(rs.getString("name"));
        department.setLocation(rs.getString("location"));
        department.setCreatedAt(rs.getTimestamp("created_at"));

        return department;
    }

}