package com.ems.app.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.ems.app.config.DbConnection;
import com.ems.app.model.Attendance;

public class AttendanceDAO {


    //Insert
    public void insert(Attendance attendance) throws SQLException {
        String sql = "INSERT INTO attendance" +
                     "(employee_id, attendance_date, check_in_time, check_out_time, status)" +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                stmt.setInt(1, attendance.getEmployeeId());
                stmt.setDate(2, attendance.getAttendanceDate());
                stmt.setTime(3, attendance.getCheckInTime());
                stmt.setTime(4, attendance.getCheckOutTime());
                stmt.setString(5, attendance.getStatus());

                int affectedRows = stmt.executeUpdate();

                if(affectedRows == 0) {
                    throw new SQLException("Inserting attendance failed, no rows affected.");
                }

                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int generatedId = rs.getInt(1);
                        attendance.setAttendanceId(generatedId);
                    }
                }
                
             }
    }

    //Update

    public void update(Attendance attendance) throws SQLException {
        String sql = "UPDATE attendance SET " +
                     "employee_id = ?," +
                     "attendance_date = ?," +
                     "check_in_time = ?," +
                     "check_out_time = ?," +
                     "status = ? " +
                     "WHERE attendance_id = ?";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, attendance.getEmployeeId());
                stmt.setDate(2, attendance.getAttendanceDate());
                stmt.setTime(3, attendance.getCheckInTime());
                stmt.setTime(4, attendance.getCheckOutTime());
                stmt.setString(5, attendance.getStatus());
                stmt.setInt(6, attendance.getAttendanceId());

                stmt.executeUpdate();
             }             
    }

    //DELETE
    public void delete(int attendanceId) throws SQLException {
        String sql = "DELETE FROM attendance WHERE attendance_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, attendanceId);
                stmt.executeUpdate();
             }
    }

    //GET BY ID (Read)
    public Attendance findById(int attendanceId) throws SQLException {
        String sql = "SELECT * FROM attendance WHERE attendance_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, attendanceId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapRowToAttendance(rs);
                    } else {
                        return null;
                    }
                }
             }
    }

    // GET ALL (Read)
    public List<Attendance> findAll() throws SQLException {
        String sql = "SELECT * FROM attendance" +
                     " ORDER BY attendance_date DESC";

        List<Attendance> list = new ArrayList<>();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

                while(rs.next()) {
                    Attendance attendance = mapRowToAttendance(rs);
                    list.add(attendance);
                }
             } 
        return list;
    }

    //Conversion method
    private Attendance mapRowToAttendance(ResultSet rs) throws SQLException {
        Attendance attendance = new Attendance();

        attendance.setAttendanceId(rs.getInt("attendance_id"));
        attendance.setEmployeeId(rs.getInt("employee_id"));
        attendance.setAttendanceDate(rs.getDate("attendance_date"));
        attendance.setCheckInTime(rs.getTime("check_in_time"));
        attendance.setCheckOutTime(rs.getTime("check_out_time"));
        attendance.setStatus(rs.getString("status"));


        return attendance;
    }
}