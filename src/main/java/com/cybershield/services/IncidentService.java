package com.cybershield.services;

import com.cybershield.dao.ActivityLogDAO;
import com.cybershield.dao.IncidentDAO;
import com.cybershield.dao.UserDAO;
import com.cybershield.models.ActivityLog;
import com.cybershield.models.Incident;
import com.cybershield.models.User;
import com.cybershield.utils.PasswordUtil;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service layer encapsulating business logic, access control enforcement,
 * activity logging, and reporting features for CyberShield.
 */
public class IncidentService {

    private final IncidentDAO incidentDAO;
    private final ActivityLogDAO activityLogDAO;
    private final UserDAO userDAO;

    public IncidentService() {
        this.incidentDAO = new IncidentDAO();
        this.activityLogDAO = new ActivityLogDAO();
        this.userDAO = new UserDAO();
    }

    // --- Role-Based Permission Checks (Verified against actual database state) ---

    /**
     * Verifies if the user exists and has Administrator privileges in the database.
     */
    public boolean canManageUsers(User user) {
        if (user == null) return false;
        User dbUser = userDAO.getUserById(user.getUserId());
        return dbUser != null && dbUser.isAdmin();
    }

    /**
     * Checks if the user is authorized to delete incidents (Administrators only).
     */
    public boolean canDeleteIncident(User user) {
        if (user == null) return false;
        User dbUser = userDAO.getUserById(user.getUserId());
        return dbUser != null && dbUser.isAdmin();
    }

    /**
     * Checks if the user is authorized to assign or reassign incidents.
     */
    public boolean canAssignIncident(User user) {
        if (user == null) return false;
        User dbUser = userDAO.getUserById(user.getUserId());
        return dbUser != null && dbUser.isAdmin();
    }

    /**
     * Checks if the user is authorized to edit the specified incident.
     * Administrators can edit any incident.
     * Security Analysts can only edit incidents assigned to them (or reported by them if unassigned).
     * Analysts CANNOT modify incidents assigned to other analysts.
     */
    public boolean canEditIncident(User user, Incident incident) {
        if (user == null || incident == null) return false;
        User dbUser = userDAO.getUserById(user.getUserId());
        if (dbUser == null) return false;

        if (dbUser.isAdmin()) {
            return true;
        }

        String assigned = incident.getAssignedTo();
        String username = dbUser.getUsername();

        // Must be explicitly assigned to this analyst
        if (assigned != null && assigned.equalsIgnoreCase(username)) {
            return true;
        }

        // If unassigned and reported by this user, allow initial triage
        String reported = incident.getReportedBy();
        if ((assigned == null || assigned.trim().isEmpty() || "unassigned".equalsIgnoreCase(assigned))
                && reported != null && reported.equalsIgnoreCase(username)) {
            return true;
        }

        return false;
    }

    // --- Incident Management Logic ---

    /**
     * Reports a new security incident and records an activity audit log.
     */
    public boolean reportIncident(Incident incident, User currentUser) {
        if (incident == null || incident.getTitle() == null || incident.getTitle().trim().isEmpty() ||
            incident.getDescription() == null || incident.getDescription().trim().isEmpty()) {
            return false;
        }

        int incidentId = incidentDAO.addIncident(incident);
        if (incidentId > 0) {
            incident.setIncidentId(incidentId);
            int userId = (currentUser != null) ? currentUser.getUserId() : 1;
            activityLogDAO.logActivity(userId, "Incident created: #" + incidentId + " - " + incident.getTitle() + " (Severity: " + incident.getSeverity() + ")", incidentId);
            return true;
        }
        return false;
    }

    /**
     * Updates an incident's details and logs the update event.
     * Enforces that analysts can only update their own assigned incidents.
     */
    public boolean updateIncident(Incident incident, User currentUser) {
        if (incident == null || incident.getIncidentId() <= 0) {
            return false;
        }

        // Enforce role-based permission
        if (!canEditIncident(currentUser, incident)) {
            System.err.println("Permission denied: User " + (currentUser != null ? currentUser.getUsername() : "null") + 
                               " cannot edit incident #" + incident.getIncidentId() + " assigned to: " + incident.getAssignedTo());
            return false;
        }

        boolean success = incidentDAO.updateIncident(incident);
        if (success) {
            int userId = (currentUser != null) ? currentUser.getUserId() : 1;
            activityLogDAO.logActivity(userId, "Incident modified: #" + incident.getIncidentId() + " (Status: " + incident.getStatus() + ", Category: " + incident.getCategory() + ")", incident.getIncidentId());
        }
        return success;
    }

    /**
     * Assigns/reassigns an incident to an analyst. Only Administrators can assign.
     */
    public boolean assignIncident(int incidentId, String newAssignee, User currentUser) {
        if (!canAssignIncident(currentUser)) {
            System.err.println("Permission denied: Only Administrators can assign incidents.");
            return false;
        }

        boolean success = incidentDAO.assignIncident(incidentId, newAssignee);
        if (success) {
            activityLogDAO.logActivity(currentUser.getUserId(), 
                    "Incident assigned: #" + incidentId + " assigned to operator '" + newAssignee + "'", incidentId);
        }
        return success;
    }

    /**
     * Appends an investigation note and logs the action.
     * Analysts can add notes to their assigned incidents; Admins can add notes to any incident.
     */
    public boolean addInvestigationNote(int incidentId, String note, User currentUser) {
        if (note == null || note.trim().isEmpty()) return false;
        Incident inc = incidentDAO.getIncidentById(incidentId);
        if (inc == null) return false;

        if (!canEditIncident(currentUser, inc)) {
            System.err.println("Permission denied: Cannot add investigation note to unassigned incident #" + incidentId);
            return false;
        }

        String author = (currentUser != null) ? currentUser.getUsername() : "Analyst";
        boolean success = incidentDAO.appendInvestigationNote(incidentId, note, author);
        if (success) {
            int userId = (currentUser != null) ? currentUser.getUserId() : 1;
            activityLogDAO.logActivity(userId, "Investigation note recorded on Incident #" + incidentId, incidentId);
        }
        return success;
    }

    /**
     * Updates the status of an incident and logs the status change.
     */
    public boolean updateIncidentStatus(int incidentId, String newStatus, User currentUser) {
        Incident inc = incidentDAO.getIncidentById(incidentId);
        if (inc == null) return false;

        if (!canEditIncident(currentUser, inc)) {
            System.err.println("Permission denied: Cannot update status of unassigned incident #" + incidentId);
            return false;
        }

        boolean success = incidentDAO.updateIncidentStatus(incidentId, newStatus);
        if (success) {
            int userId = (currentUser != null) ? currentUser.getUserId() : 1;
            activityLogDAO.logActivity(userId, "Status updated for Incident #" + incidentId + " to: " + newStatus, incidentId);
        }
        return success;
    }

    /**
     * Deletes an incident. Enforces that only Administrators can perform deletion.
     */
    public boolean deleteIncident(int incidentId, User currentUser) {
        if (!canDeleteIncident(currentUser)) {
            System.err.println("Permission denied: Only Administrators can delete incidents.");
            return false;
        }

        Incident incident = incidentDAO.getIncidentById(incidentId);
        boolean success = incidentDAO.deleteIncident(incidentId);
        if (success) {
            int userId = (currentUser != null) ? currentUser.getUserId() : 1;
            String title = (incident != null) ? incident.getTitle() : ("ID #" + incidentId);
            activityLogDAO.logActivity(userId, "Incident deleted: #" + incidentId + " - " + title, incidentId);
        }
        return success;
    }

    public Incident getIncidentById(int incidentId) {
        return incidentDAO.getIncidentById(incidentId);
    }

    public List<Incident> getAllIncidents() {
        return incidentDAO.getAllIncidents();
    }

    public List<Incident> getRecentIncidents(int limit) {
        return incidentDAO.getRecentIncidents(limit);
    }

    public List<Incident> searchAndFilter(String query, String category, String severity, String status) {
        return incidentDAO.searchAndFilter(query, category, severity, status);
    }

    // --- Analyst Assigned Work Queries ---

    public List<Incident> getIncidentsByAssignee(String assignee) {
        return incidentDAO.getIncidentsByAssignee(assignee);
    }

    public List<Incident> getRecentlyAssigned(String assignee, int limit) {
        return incidentDAO.getRecentlyAssigned(assignee, limit);
    }

    public Map<String, Integer> getAssignedMetrics(String assignee) {
        return incidentDAO.getAssignedMetrics(assignee);
    }

    public Map<String, Integer> getAssignedSeverityDistribution(String assignee) {
        return incidentDAO.getAssignedSeverityDistribution(assignee);
    }

    public Map<String, Integer> getAssignedStatusDistribution(String assignee) {
        return incidentDAO.getAssignedStatusDistribution(assignee);
    }

    // --- User Management Logic (Requirement 8) ---

    public boolean createUser(String username, String plainPassword, String role, User currentUser) {
        if (!canManageUsers(currentUser)) {
            return false;
        }
        if (username == null || username.trim().isEmpty() || plainPassword == null || plainPassword.trim().isEmpty()) {
            return false;
        }
        if (userDAO.userExists(username)) {
            return false;
        }

        String passwordHash = PasswordUtil.hashPassword(plainPassword.trim());
        User newUser = new User(username.trim(), passwordHash, role);
        boolean created = userDAO.createUser(newUser);
        if (created) {
            activityLogDAO.logActivity(currentUser.getUserId(), "User created: " + newUser.getUsername() + " (Role: " + role + ")", 0);
        }
        return created;
    }

    public boolean deleteUser(int userIdToDelete, User currentUser) {
        if (!canManageUsers(currentUser)) {
            return false;
        }
        if (currentUser.getUserId() == userIdToDelete) {
            return false;
        }

        User targetUser = userDAO.getUserById(userIdToDelete);
        boolean deleted = userDAO.deleteUser(userIdToDelete);
        if (deleted && targetUser != null) {
            activityLogDAO.logActivity(currentUser.getUserId(), "User deleted: " + targetUser.getUsername(), 0);
        }
        return deleted;
    }

    public boolean updateUserRole(int targetUserId, String newRole, User currentUser) {
        if (!canManageUsers(currentUser)) {
            return false;
        }
        boolean updated = userDAO.updateUserRole(targetUserId, newRole);
        if (updated) {
            activityLogDAO.logActivity(currentUser.getUserId(), "Role changed: User ID #" + targetUserId + " to " + newRole, 0);
        }
        return updated;
    }

    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    // --- Activity Audit Logging (Requirement 4 & 9) ---

    public void logUserLogin(User user) {
        if (user != null) {
            activityLogDAO.logActivity(user.getUserId(), "Login: User authenticated - " + user.getUsername() + " (" + user.getRole() + ")", 0);
        }
    }

    public void logUserLogout(User user) {
        if (user != null) {
            activityLogDAO.logActivity(user.getUserId(), "Logout: User session ended - " + user.getUsername(), 0);
        }
    }

    public List<ActivityLog> getAllLogs() {
        return activityLogDAO.getAllLogs();
    }

    public List<ActivityLog> getRecentLogs(int limit) {
        return activityLogDAO.getRecentLogs(limit);
    }

    public List<ActivityLog> getLogsForIncident(int incidentId) {
        return activityLogDAO.getLogsForIncident(incidentId);
    }

    public List<ActivityLog> getLogsForUser(String username) {
        return activityLogDAO.getLogsForUser(username);
    }

    // --- Statistics and Reports Logic ---

    public Map<String, Integer> getDashboardMetrics() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", incidentDAO.getTotalIncidentCount());
        stats.put("open", incidentDAO.getOpenIncidentCount());
        stats.put("resolved", incidentDAO.getResolvedIncidentCount());
        stats.put("critical", incidentDAO.getCriticalIncidentCount());
        return stats;
    }

    public Map<String, Integer> getSeverityDistribution() {
        return incidentDAO.getSeverityDistribution();
    }

    public Map<String, Integer> getStatusDistribution() {
        return incidentDAO.getStatusDistribution();
    }

    public Map<String, Integer> getCategoryDistribution() {
        return incidentDAO.getCategoryDistribution();
    }

    // --- CSV Report Export (Requirement 10) ---

    public boolean exportIncidentsToCSV(File targetFile, List<Incident> incidents) {
        if (targetFile == null || incidents == null) {
            return false;
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8))) {

            writer.write("Incident ID,Title,Category,Severity,Status,Reported By,Assigned To,Date Reported,Last Modified,Description,Investigation Notes,Resolution Notes");
            writer.newLine();

            for (Incident inc : incidents) {
                StringBuilder row = new StringBuilder();
                row.append(inc.getIncidentId()).append(",");
                row.append(escapeCsv(inc.getTitle())).append(",");
                row.append(escapeCsv(inc.getCategory())).append(",");
                row.append(escapeCsv(inc.getSeverity())).append(",");
                row.append(escapeCsv(inc.getStatus())).append(",");
                row.append(escapeCsv(inc.getReportedBy())).append(",");
                row.append(escapeCsv(inc.getAssignedTo())).append(",");
                row.append(escapeCsv(inc.getReportedDate())).append(",");
                row.append(escapeCsv(inc.getUpdatedDate())).append(",");
                row.append(escapeCsv(inc.getDescription())).append(",");
                row.append(escapeCsv(inc.getInvestigationNotes())).append(",");
                row.append(escapeCsv(inc.getResolutionNotes()));

                writer.write(row.toString());
                writer.newLine();
            }

            return true;
        } catch (Exception e) {
            System.err.println("Error exporting incidents to CSV: " + e.getMessage());
            return false;
        }
    }

    private String escapeCsv(String value) {
        if (value == null) return "\"\"";
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
