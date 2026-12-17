package com.cybershield.models;

/**
 * Model class representing a User in the CyberShield system.
 * Supports role-based access control with two primary roles:
 * - Administrator
 * - Security Analyst
 */
public class User {

    public static final String ROLE_ADMIN = "Administrator";
    public static final String ROLE_ANALYST = "Security Analyst";

    private int userId;
    private String username;
    private String passwordHash;
    private String role; // "Administrator" or "Security Analyst"

    public User() {
    }

    public User(int userId, String username, String passwordHash, String role) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public User(String username, String passwordHash, String role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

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

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    /**
     * Checks if the user has Administrator privileges.
     * Administrators can manage users and have full rights over all incidents.
     */
    public boolean isAdmin() {
        return ROLE_ADMIN.equalsIgnoreCase(role) 
                || "Admin".equalsIgnoreCase(role) 
                || "SOC Manager".equalsIgnoreCase(role);
    }

    /**
     * Checks if the user is a Security Analyst.
     */
    public boolean isSecurityAnalyst() {
        return ROLE_ANALYST.equalsIgnoreCase(role) 
                || "SOC Analyst".equalsIgnoreCase(role)
                || "Incident Responder".equalsIgnoreCase(role);
    }

    @Override
    public String toString() {
        return username + " (" + role + ")";
    }
}
