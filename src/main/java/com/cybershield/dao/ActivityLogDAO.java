package com.cybershield.dao;

import com.cybershield.database.DatabaseConnection;
import com.cybershield.models.ActivityLog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Activity & Audit Logs.
 */
public class ActivityLogDAO {

    /**
     * Records an audit log entry in the database.
     */
    public boolean logActivity(int userId, String action, int incidentId) {
        String sql = "INSERT INTO Activity_Logs (user_id, action, incident_id, timestamp) " +
                     "VALUES (?, ?, ?, datetime('now', 'localtime'))";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, action);
            if (incidentId > 0) {
                pstmt.setInt(3, incidentId);
            } else {
                pstmt.setNull(3, java.sql.Types.INTEGER);
            }
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error writing activity log: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all activity logs ordered by timestamp descending.
     */
    public List<ActivityLog> getAllLogs() {
        List<ActivityLog> logs = new ArrayList<>();
        String sql = "SELECT l.log_id, l.user_id, u.username, l.action, l.incident_id, l.timestamp " +
                     "FROM Activity_Logs l " +
                     "LEFT JOIN Users u ON l.user_id = u.user_id " +
                     "ORDER BY l.log_id DESC";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return logs;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ActivityLog log = new ActivityLog(
                        rs.getInt("log_id"),
                        rs.getInt("user_id"),
                        rs.getString("action"),
                        rs.getInt("incident_id"),
                        rs.getString("timestamp")
                );
                log.setUsername(rs.getString("username"));
                logs.add(log);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching activity logs: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Retrieves activity logs for a specific operator (for Analyst "My Activity" view).
     */
    public List<ActivityLog> getLogsForUser(String username) {
        List<ActivityLog> logs = new ArrayList<>();
        String sql = "SELECT l.log_id, l.user_id, u.username, l.action, l.incident_id, l.timestamp " +
                     "FROM Activity_Logs l " +
                     "LEFT JOIN Users u ON l.user_id = u.user_id " +
                     "WHERE u.username = ? OR l.action LIKE ? " +
                     "ORDER BY l.log_id DESC";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return logs;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, "%" + username + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ActivityLog log = new ActivityLog(
                            rs.getInt("log_id"),
                            rs.getInt("user_id"),
                            rs.getString("action"),
                            rs.getInt("incident_id"),
                            rs.getString("timestamp")
                    );
                    log.setUsername(rs.getString("username"));
                    logs.add(log);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching user activity logs: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Retrieves the most recent N activity logs.
     */
    public List<ActivityLog> getRecentLogs(int limit) {
        List<ActivityLog> logs = new ArrayList<>();
        String sql = "SELECT l.log_id, l.user_id, u.username, l.action, l.incident_id, l.timestamp " +
                     "FROM Activity_Logs l " +
                     "LEFT JOIN Users u ON l.user_id = u.user_id " +
                     "ORDER BY l.log_id DESC LIMIT ?";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return logs;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ActivityLog log = new ActivityLog(
                            rs.getInt("log_id"),
                            rs.getInt("user_id"),
                            rs.getString("action"),
                            rs.getInt("incident_id"),
                            rs.getString("timestamp")
                    );
                    log.setUsername(rs.getString("username"));
                    logs.add(log);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching recent activity logs: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Retrieves all audit trail logs specific to a given incident.
     */
    public List<ActivityLog> getLogsForIncident(int incidentId) {
        List<ActivityLog> logs = new ArrayList<>();
        String sql = "SELECT l.log_id, l.user_id, u.username, l.action, l.incident_id, l.timestamp " +
                     "FROM Activity_Logs l " +
                     "LEFT JOIN Users u ON l.user_id = u.user_id " +
                     "WHERE l.incident_id = ? " +
                     "ORDER BY l.log_id DESC";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return logs;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, incidentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ActivityLog log = new ActivityLog(
                            rs.getInt("log_id"),
                            rs.getInt("user_id"),
                            rs.getString("action"),
                            rs.getInt("incident_id"),
                            rs.getString("timestamp")
                    );
                    log.setUsername(rs.getString("username"));
                    logs.add(log);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching incident activity logs: " + e.getMessage());
        }
        return logs;
    }
}
