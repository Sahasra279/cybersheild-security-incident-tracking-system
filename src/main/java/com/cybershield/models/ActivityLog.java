package com.cybershield.models;

/**
 * Model class representing an Activity Audit Log entry.
 */
public class ActivityLog {
    private int logId;
    private int userId;
    private String username; // Optional joined field for display
    private String action;
    private int incidentId;
    private String timestamp;

    public ActivityLog() {
    }

    public ActivityLog(int logId, int userId, String action, int incidentId, String timestamp) {
        this.logId = logId;
        this.userId = userId;
        this.action = action;
        this.incidentId = incidentId;
        this.timestamp = timestamp;
    }

    public ActivityLog(int userId, String action, int incidentId, String timestamp) {
        this.userId = userId;
        this.action = action;
        this.incidentId = incidentId;
        this.timestamp = timestamp;
    }

    public int getLogId() {
        return logId;
    }

    public void setLogId(int logId) {
        this.logId = logId;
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

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public int getIncidentId() {
        return incidentId;
    }

    public void setIncidentId(int incidentId) {
        this.incidentId = incidentId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}

