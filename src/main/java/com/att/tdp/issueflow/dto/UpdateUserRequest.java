package com.att.tdp.issueflow.dto;

import com.att.tdp.issueflow.model.UserRole;

public class UpdateUserRequest {

    private String fullName;
    private UserRole role;

    // Getters and Setters
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
}
