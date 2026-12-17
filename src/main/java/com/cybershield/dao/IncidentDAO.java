package com.cybershield.dao;

import com.cybershield.database.DatabaseConnection;
import com.cybershield.models.Incident;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for Incident database operations using JDBC PreparedStatements.
 */
public class IncidentDAO {

    /**
     * Inserts a new security incident into the database.
     *
     * @param incident The incident to add
     * @return Generated incident_id if successful, or -1 on failure
     */
    public int addIncident(Incident incident) {
        String sql = "INSERT INTO Incidents " +
                "(title, description, category, severity, status, reported_by, assigned_to, " +
                "reported_date, updated_date, investigation_notes, resolution_notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, datetime('now', 'localtime'), datetime('now', 'localtime'), ?, ?)";

        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return -1;

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, incident.getTitle());
            pstmt.setString(2, incident.getDescription());
            pstmt.setString(3, incident.getCategory());
            pstmt.setString(4, incident.getSeverity());
            pstmt.setString(5, incident.getStatus());
            pstmt.setString(6, incident.getReportedBy());
            pstmt.setString(7, incident.getAssignedTo());
            pstmt.setString(8, incident.getInvestigationNotes());
            pstmt.setString(9, incident.getResolutionNotes());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        incident.setIncidentId(id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error inserting incident: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Updates an existing incident record and automatically refreshes updated_date.
     */
    public boolean updateIncident(Incident incident) {
        String sql = "UPDATE Incidents SET " +
                "title = ?, description = ?, category = ?, severity = ?, status = ?, " +
                "reported_by = ?, assigned_to = ?, updated_date = datetime('now', 'localtime'), " +
                "investigation_notes = ?, resolution_notes = ? " +
                "WHERE incident_id = ?";

        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, incident.getTitle());
            pstmt.setString(2, incident.getDescription());
            pstmt.setString(3, incident.getCategory());
            pstmt.setString(4, incident.getSeverity());
            pstmt.setString(5, incident.getStatus());
            pstmt.setString(6, incident.getReportedBy());
            pstmt.setString(7, incident.getAssignedTo());
            pstmt.setString(8, incident.getInvestigationNotes());
            pstmt.setString(9, incident.getResolutionNotes());
            pstmt.setInt(10, incident.getIncidentId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating incident: " + e.getMessage());
            return false;
        }
    }

    /**
     * Assigns/reassigns an incident to a specified analyst and refreshes updated_date.
     */
    public boolean assignIncident(int incidentId, String newAssignee) {
        String sql = "UPDATE Incidents SET assigned_to = ?, updated_date = datetime('now', 'localtime') WHERE incident_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newAssignee);
            pstmt.setInt(2, incidentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error assigning incident: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates the status of an incident and refreshes the updated_date.
     */
    public boolean updateIncidentStatus(int incidentId, String newStatus) {
        String sql = "UPDATE Incidents SET status = ?, updated_date = datetime('now', 'localtime') WHERE incident_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newStatus);
            pstmt.setInt(2, incidentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating status: " + e.getMessage());
            return false;
        }
    }

    /**
     * Appends a timestamped investigation note to the incident and updates the last modified date.
     */
    public boolean appendInvestigationNote(int incidentId, String note, String author) {
        Incident incident = getIncidentById(incidentId);
        if (incident == null) return false;

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String entry = "[" + timestamp + " - " + author + "]: " + note.trim();

        String existingNotes = incident.getInvestigationNotes();
        String updatedNotes;
        if (existingNotes == null || existingNotes.trim().isEmpty()) {
            updatedNotes = entry;
        } else {
            updatedNotes = existingNotes + "\n" + entry;
        }

        String sql = "UPDATE Incidents SET investigation_notes = ?, updated_date = datetime('now', 'localtime') WHERE incident_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, updatedNotes);
            pstmt.setInt(2, incidentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error appending investigation note: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes an incident by its ID.
     */
    public boolean deleteIncident(int incidentId) {
        String sql = "DELETE FROM Incidents WHERE incident_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, incidentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting incident: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves an incident by its ID.
     */
    public Incident getIncidentById(int incidentId) {
        String sql = "SELECT * FROM Incidents WHERE incident_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return null;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, incidentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToIncident(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving incident by ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves all incidents ordered by incident_id descending (newest first).
     */
    public List<Incident> getAllIncidents() {
        List<Incident> list = new ArrayList<>();
        String sql = "SELECT * FROM Incidents ORDER BY incident_id DESC";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return list;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowToIncident(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all incidents: " + e.getMessage());
        }
        return list;
    }

    /**
     * Retrieves all incidents assigned to a specific Security Analyst.
     */
    public List<Incident> getIncidentsByAssignee(String assignee) {
        List<Incident> list = new ArrayList<>();
        String sql = "SELECT * FROM Incidents WHERE LOWER(assigned_to) = LOWER(?) ORDER BY incident_id DESC";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return list;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, assignee);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToIncident(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching assigned incidents: " + e.getMessage());
        }
        return list;
    }

    /**
     * Retrieves the most recent N incidents assigned to an analyst.
     */
    public List<Incident> getRecentlyAssigned(String assignee, int limit) {
        List<Incident> list = new ArrayList<>();
        String sql = "SELECT * FROM Incidents WHERE LOWER(assigned_to) = LOWER(?) ORDER BY incident_id DESC LIMIT ?";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return list;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, assignee);
            pstmt.setInt(2, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToIncident(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching recently assigned incidents: " + e.getMessage());
        }
        return list;
    }

    /**
     * Retrieves KPI metrics specifically for an individual Security Analyst.
     */
    public Map<String, Integer> getAssignedMetrics(String assignee) {
        Map<String, Integer> map = new HashMap<>();
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return map;

        String totalSql = "SELECT COUNT(*) FROM Incidents WHERE LOWER(assigned_to) = LOWER(?)";
        String openSql = "SELECT COUNT(*) FROM Incidents WHERE LOWER(assigned_to) = LOWER(?) AND status IN ('Reported', 'Under Investigation', 'In Progress', 'Open')";
        String criticalSql = "SELECT COUNT(*) FROM Incidents WHERE LOWER(assigned_to) = LOWER(?) AND severity = 'Critical'";
        String resolvedSql = "SELECT COUNT(*) FROM Incidents WHERE LOWER(assigned_to) = LOWER(?) AND status IN ('Resolved', 'Closed')";

        map.put("my_total", getParamCount(conn, totalSql, assignee));
        map.put("my_open", getParamCount(conn, openSql, assignee));
        map.put("my_critical", getParamCount(conn, criticalSql, assignee));
        map.put("my_resolved", getParamCount(conn, resolvedSql, assignee));

        return map;
    }

    /**
     * Returns severity distribution for an analyst's assigned incidents.
     */
    public Map<String, Integer> getAssignedSeverityDistribution(String assignee) {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("Critical", 0);
        map.put("High", 0);
        map.put("Medium", 0);
        map.put("Low", 0);

        String sql = "SELECT severity, COUNT(*) FROM Incidents WHERE LOWER(assigned_to) = LOWER(?) GROUP BY severity";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return map;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, assignee);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String sev = rs.getString(1);
                    int count = rs.getInt(2);
                    if (sev != null) {
                        map.put(sev, count);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting assigned severity distribution: " + e.getMessage());
        }
        return map;
    }

    /**
     * Returns status distribution for an analyst's assigned incidents.
     */
    public Map<String, Integer> getAssignedStatusDistribution(String assignee) {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("Reported", 0);
        map.put("Under Investigation", 0);
        map.put("In Progress", 0);
        map.put("Resolved", 0);
        map.put("Closed", 0);

        String sql = "SELECT status, COUNT(*) FROM Incidents WHERE LOWER(assigned_to) = LOWER(?) GROUP BY status";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return map;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, assignee);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String st = rs.getString(1);
                    int count = rs.getInt(2);
                    if (st != null) {
                        map.put(st, count);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting assigned status distribution: " + e.getMessage());
        }
        return map;
    }

    /**
     * Retrieves the most recent N incidents.
     */
    public List<Incident> getRecentIncidents(int limit) {
        List<Incident> list = new ArrayList<>();
        String sql = "SELECT * FROM Incidents ORDER BY incident_id DESC LIMIT ?";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return list;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToIncident(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching recent incidents: " + e.getMessage());
        }
        return list;
    }

    /**
     * Searches and filters incidents by query string (ID or Title) and category, severity, status.
     */
    public List<Incident> searchAndFilter(String query, String category, String severity, String status) {
        List<Incident> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Incidents WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            String cleanQuery = query.trim();
            boolean isNumeric = cleanQuery.matches("\\d+");
            if (isNumeric) {
                sql.append(" AND (incident_id = ? OR title LIKE ?)");
                params.add(Integer.parseInt(cleanQuery));
                params.add("%" + cleanQuery + "%");
            } else {
                sql.append(" AND title LIKE ?");
                params.add("%" + cleanQuery + "%");
            }
        }

        if (category != null && !category.equalsIgnoreCase("All")) {
            sql.append(" AND category = ?");
            params.add(category);
        }

        if (severity != null && !severity.equalsIgnoreCase("All")) {
            sql.append(" AND severity = ?");
            params.add(severity);
        }

        if (status != null && !status.equalsIgnoreCase("All")) {
            sql.append(" AND status = ?");
            params.add(status);
        }

        sql.append(" ORDER BY incident_id DESC");

        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return list;

        try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Integer) {
                    pstmt.setInt(i + 1, (Integer) p);
                } else {
                    pstmt.setString(i + 1, (String) p);
                }
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToIncident(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error during searchAndFilter query: " + e.getMessage());
        }
        return list;
    }

    // --- Organization-wide KPI Statistics ---

    public int getTotalIncidentCount() {
        return getCount("SELECT COUNT(*) FROM Incidents");
    }

    public int getOpenIncidentCount() {
        return getCount("SELECT COUNT(*) FROM Incidents WHERE status IN ('Reported', 'Under Investigation', 'In Progress', 'Open')");
    }

    public int getResolvedIncidentCount() {
        return getCount("SELECT COUNT(*) FROM Incidents WHERE status IN ('Resolved', 'Closed')");
    }

    public int getCriticalIncidentCount() {
        return getCount("SELECT COUNT(*) FROM Incidents WHERE severity = 'Critical'");
    }

    public Map<String, Integer> getSeverityDistribution() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("Critical", 0);
        map.put("High", 0);
        map.put("Medium", 0);
        map.put("Low", 0);

        String sql = "SELECT severity, COUNT(*) FROM Incidents GROUP BY severity";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return map;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String sev = rs.getString(1);
                int count = rs.getInt(2);
                if (sev != null) {
                    map.put(sev, count);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting severity distribution: " + e.getMessage());
        }
        return map;
    }

    public Map<String, Integer> getStatusDistribution() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("Reported", 0);
        map.put("Under Investigation", 0);
        map.put("In Progress", 0);
        map.put("Resolved", 0);
        map.put("Closed", 0);

        String sql = "SELECT status, COUNT(*) FROM Incidents GROUP BY status";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return map;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String st = rs.getString(1);
                int count = rs.getInt(2);
                if (st != null) {
                    map.put(st, count);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting status distribution: " + e.getMessage());
        }
        return map;
    }

    public Map<String, Integer> getCategoryDistribution() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT category, COUNT(*) as cnt FROM Incidents GROUP BY category ORDER BY cnt DESC";
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return map;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getString("category"), rs.getInt("cnt"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting category distribution: " + e.getMessage());
        }
        return map;
    }

    private int getCount(String sql) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return 0;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Count query failed [" + sql + "]: " + e.getMessage());
        }
        return 0;
    }

    private int getParamCount(Connection conn, String sql, String param) {
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, param);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Param count query failed [" + sql + "]: " + e.getMessage());
        }
        return 0;
    }

    private Incident mapRowToIncident(ResultSet rs) throws SQLException {
        String invNotes = "";
        try {
            invNotes = rs.getString("investigation_notes");
        } catch (SQLException ignored) {
        }

        return new Incident(
                rs.getInt("incident_id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("category"),
                rs.getString("severity"),
                rs.getString("status"),
                rs.getString("reported_by"),
                rs.getString("assigned_to"),
                rs.getString("reported_date"),
                rs.getString("updated_date"),
                invNotes,
                rs.getString("resolution_notes")
        );
    }
}
