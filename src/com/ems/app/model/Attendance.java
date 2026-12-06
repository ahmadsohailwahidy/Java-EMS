package com.ems.app.model;

import java.sql.Date;
import java.sql.Time;

public class Attendance {

    private int attendanceId;
    private int employeeId;
    private Date attendanceDate;
    private Time checkInTime;
    private Time checkOutTime;
    private String status;

    public Attendance() {
    }

    public Attendance(int attendanceId, int employeeId, Date attendanceDate,
                      Time checkInTime, Time checkOutTime, String status) {
        this.attendanceId = attendanceId;
        this.employeeId = employeeId;
        this.attendanceDate = attendanceDate;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.status = status;
    }

    // سازنده برای وقتی که هنوز id نداریم (جدید است و در DB auto-increment می‌شود)
    public Attendance(int employeeId, Date attendanceDate,
                      Time checkInTime, Time checkOutTime, String status) {
        this(0, employeeId, attendanceDate, checkInTime, checkOutTime, status);
    }

    public int getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(int attendanceId) {
        this.attendanceId = attendanceId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public Date getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(Date attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public Time getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(Time checkInTime) {
        this.checkInTime = checkInTime;
    }

    public Time getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(Time checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
