package com.ems.app.model;

import java.sql.Timestamp;

public class Department {

    private int departmentId;
    private String name;
    private String location;
    private Timestamp createdAt;

    public Department() {
    }


    public Department(int departmentId, String name, String location, Timestamp createdAt) {
        this.departmentId = departmentId;
        this.name = name;
        this.location = location;
        this.createdAt = createdAt;
    }

    
    public Department(String name, String location) {
        this(0, name, location, null);
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return /* "Department{" +*/
                // "departmentId=" + departmentId +
                /* ", name='" + */name /* + '\'' +*/ 
                // ", location='" + location + '\'' +
                // ", createdAt=" + createdAt +
                ;
    }
}
