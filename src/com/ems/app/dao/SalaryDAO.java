package com.ems.app.dao;

import com.ems.app.config.DbConnection;
import com.ems.app.model.Salary;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class SalaryDAO {

    public void insert(Salary salary) throws SQLException {
        
        String sql = "INSERT INTO salary (employee_id, basic_salary, bonus, deductions, net_salary, effective_from, effective_to) "+
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                stmt.setInt(1, salary.getEmployeeId());
                stmt.setBigDecimal(2, salary.getBasicSalary());
                stmt.setBigDecimal(3, salary.getBonus());
                stmt.setBigDecimal(4, salary.getDeductions());
                stmt.setBigDecimal(5, salary.getNetSalary());
                stmt.setDate(6, salary.getEffectiveFrom());
                
                if (salary.getEffectiveTo() != null) {
                    stmt.setDate(7, salary.getEffectiveTo());
                } else {
                    stmt.setNull(7, Types.DATE);
                }

                int affectedRows = stmt.executeUpdate();

                if(affectedRows == 0) {
                    throw new SQLException("Creating salary failed, no rows affected!");
                }

                try (ResultSet rs = stmt.getGeneratedKeys()) {

                    if(rs.next()) {
                        int generatedId = rs.getInt(1);
                        salary.setSalaryId(generatedId);
                    }
                }
             }             
    }

    public void update(Salary salary) throws SQLException {

        String sql = "UPDATE salary SET employee_id = ?, basic_salary = ?, bonus = ?, deductions = ?, "+
                     "net_salary = ?, effective_from = ?, effective_to = ? " +
                     "WHERE salary_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, salary.getEmployeeId());
                stmt.setBigDecimal(2, salary.getBasicSalary());
                stmt.setBigDecimal(3, salary.getBonus());
                stmt.setBigDecimal(4, salary.getDeductions());
                stmt.setBigDecimal(5, salary.getNetSalary());
                stmt.setDate(6, salary.getEffectiveFrom());

                if (salary.getEffectiveTo() != null) {
                    stmt.setDate(7, salary.getEffectiveTo());
                } else {
                    stmt.setNull(7, Types.DATE);
                }

                stmt.setInt(8, salary.getSalaryId());

                stmt.executeUpdate();
             }

    }

    public void delete(int salaryId) throws SQLException {

        String sql = "DELETE FROM salary WHERE salary_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, salaryId);
                stmt.executeUpdate();
             }
    }

    public Salary findById(int salaryId) throws SQLException {
         
        String sql = "SELECT * FROM salary WHERE salary_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, salaryId);

                try (ResultSet rs = stmt.executeQuery()) {
                    
                    if (rs.next()) {
                        return mapRowToSalary(rs);
                    } else {
                        return null;
                    }
                }
             }
    }

    public List<Salary> findAll() throws SQLException {

        String sql = "SELECT * FROM salary ORDER BY effective_from DESC";

        List<Salary> list = new ArrayList<>();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

                while(rs.next()) {
                    Salary salary = mapRowToSalary(rs);
                    list.add(salary);
                }
             }
        return list;
    }

    public List<Salary> findByEmployeeId(int employeeId) throws SQLException {

        String sql = "SELECT salary_id, employee_id, basic_salary, bonus, deductions, net_salary, " +
                     "effective_from, effective_to " +
                     "FROM salary WHERE employee_id = ? ORDER BY effective_from DESC";

        List<Salary> list = new ArrayList<>();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, employeeId);

                try (ResultSet rs = stmt.executeQuery()) {

                    while(rs.next()) {
                        Salary salary = mapRowToSalary(rs);
                        list.add(salary);
                    }
                }
             }

        return list;
    }

    private Salary mapRowToSalary(ResultSet rs) throws SQLException {

        Salary salary = new Salary();

        salary.setSalaryId(rs.getInt("salary_id"));
        salary.setEmployeeId(rs.getInt("employee_id"));
        salary.setBasicSalary(rs.getBigDecimal("basic_salary"));
        salary.setBonus(rs.getBigDecimal("bonus"));
        salary.setDeductions(rs.getBigDecimal("deductions"));
        salary.setNetSalary(rs.getBigDecimal("net_salary"));
        salary.setEffectiveFrom(rs.getDate("effective_from"));
        salary.setEffectiveTo(rs.getDate("effective_to"));

        return salary;
    }
}