package com.example.pos.dto;

public class SignupRequestDto {
    private String username;
    private String password;
    private String role; // optional: "ADMIN" or "STAFF"

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }

    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
}
