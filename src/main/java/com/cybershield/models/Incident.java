package com.cybershield.models;

/**
 * Model class representing a Security Incident in the CyberShield system.
 */
public class Incident {

    private int incidentId;
    private String title;
    private String description;
    private String category;          // Phishing Attack, Malware Infection, Ransomware, etc.
    private String severity;          // Low, Medium, High, Critical
    private String status;            // Reported, Under Investigation, In Progress, Resolved, Closed
    private String reportedBy;
    private String assignedTo;
    private String reportedDate;      // YYYY-MM-DD HH:MM:SS
    private String updatedDate;       // Last modified date YYYY-MM-DD HH:MM:SS
    private String investigationNotes; // Chronological investigation and triage findings
    private String resolutionNotes;   // Mitigation and post-incident containment actions

    public Incident() {
    }

    public Incident(int incidentId, String title, String description, String category, 
                    String severity, String status, String reportedBy, String assignedTo, 
                    String reportedDate, String updatedDate, String investigationNotes, String resolutionNotes) {
        this.incidentId = incidentId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.severity = severity;
        this.status = status;
        this.reportedBy = reportedBy;
        this.assignedTo = assignedTo;
        this.reportedDate = reportedDate;
        this.updatedDate = updatedDate;
        this.investigationNotes = investigationNotes;
        this.resolutionNotes = resolutionNotes;
    }

    public Incident(String title, String description, String category, 
                    String severity, String status, String reportedBy, String assignedTo, 
                    String reportedDate, String updatedDate, String investigationNotes, String resolutionNotes) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.severity = severity;
        this.status = status;
        this.reportedBy = reportedBy;
        this.assignedTo = assignedTo;
        this.reportedDate = reportedDate;
        this.updatedDate = updatedDate;
        this.investigationNotes = investigationNotes;
        this.resolutionNotes = resolutionNotes;
    }

    // Getters and Setters

    public int getIncidentId() {
        return incidentId;
    }

    public void setIncidentId(int incidentId) {
        this.incidentId = incidentId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(String reportedBy) {
        this.reportedBy = reportedBy;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public String getReportedDate() {
        return reportedDate;
    }

    public void setReportedDate(String reportedDate) {
        this.reportedDate = reportedDate;
    }

    public String getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(String updatedDate) {
        this.updatedDate = updatedDate;
    }

    public String getInvestigationNotes() {
        return investigationNotes;
    }

    public void setInvestigationNotes(String investigationNotes) {
        this.investigationNotes = investigationNotes;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    @Override
    public String toString() {
        return "#" + incidentId + " - " + title + " [" + severity + " | " + status + "]";
    }
}
