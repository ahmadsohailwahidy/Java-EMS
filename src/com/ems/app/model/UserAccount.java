package com.ems.app.model;

import java.sql.Timestamp;

public class UserAccount {

    public enum Role {
        ADMIN,
        USER
    }

    private int userId;
    private String username;
    private String password;
    private Role role;
    private Integer employeeId;   // می‌تواند null باشد
    private boolean active;
    private Timestamp createdAt;

    public UserAccount() {
    }

    public UserAccount(int userId,
                       String username,
                       String password,
                       Role role,
                       Integer employeeId,
                       boolean active,
                       Timestamp createdAt) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.role = role;
        this.employeeId = employeeId;
        this.active = active;
        this.createdAt = createdAt;
    }

    // سازنده برای یوزر جدید (id و created_at را DB تنظیم می‌کند)
    public UserAccount(String username,
                       String password,
                       Role role,
                       Integer employeeId,
                       boolean active) {
        this(0, username, password, role, employeeId, active, null);
    }

    // سازنده راحت‌تر، active به صورت دیفالت true
    public UserAccount(String username,
                       String password,
                       Role role,
                       Integer employeeId) {
        this(0, username, password, role, employeeId, true, null);
    }

    // === Getters & Setters ===

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    // در دنیای واقعی این باید هش‌شده ذخیره شود، نه plain text
    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Integer getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Integer employeeId) {
        this.employeeId = employeeId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        // برای ComboBox و لاگ‌ها، پس پسورد را نمایش نمی‌دهیم
        return "UserAccount{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", role=" + role +
                ", employeeId=" + employeeId +
                ", active=" + active +
                ", createdAt=" + createdAt +
                '}';
    }
}
