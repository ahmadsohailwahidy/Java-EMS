package com.ems.app.model;

import java.sql.Date;

public class Employee {

    private int employeeId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private Date hireDate;
    private Date birthDate;
    private char gender;
    private Status status;
    private int departmentId;

    public enum Status {
        ACTIVE, INACTIVE, ON_LEAVE
    }

    public Employee() {}

    public Employee(int employeeId, String firstName, String lastName, String email,
                    String phoneNumber, Date hireDate, Date birthDate, char gender, Status status, int departmentId) {
        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.hireDate = hireDate;
        this.birthDate = birthDate;
        this.gender = gender;
        this.status = status;
        this.departmentId = departmentId;
    }

    public Employee(String firstName, String lastName, String email,
                    String phoneNumber, Date hireDate, Date birthDate, char gender, Status status, int departmentId) {
        this(0, firstName, lastName, email, phoneNumber, hireDate, birthDate, gender, status, departmentId);
    }

    // Getters and Setters
    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Date getHireDate() {
        return hireDate;
    }

    public void setHireDate(Date hireDate) {
        this.hireDate = hireDate;
    }

    public Date getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(Date birthDate) {
        this.birthDate = birthDate;
    }

    public char getGender() {
        return gender;
    }

    public void setGender(char gender) {
        if(gender == 'M' || gender == 'F' || gender == 'O') {
            this.gender = gender;
        } else {
            throw new IllegalArgumentException("Invalid gender value");
        }
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }
@Override
public String toString() {
    return firstName + " " + lastName;
}

}
