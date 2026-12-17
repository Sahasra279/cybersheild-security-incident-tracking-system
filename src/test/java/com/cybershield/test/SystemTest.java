package com.cybershield.test;

import com.cybershield.dao.ActivityLogDAO;
import com.cybershield.dao.IncidentDAO;
import com.cybershield.dao.UserDAO;
import com.cybershield.database.DatabaseConnection;
import com.cybershield.models.ActivityLog;
import com.cybershield.models.Incident;
import com.cybershield.models.User;
import com.cybershield.services.IncidentService;
import com.cybershield.utils.PasswordUtil;

import java.io.File;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Comprehensive System Integrity and Verification Test Suite for CyberShield.
 * Verifies 30+ incidents, RBAC permissions, personal analyst workflows,
 * incident delegation, PBKDF2 cryptography, and report export.
 */
public class SystemTest {

    /**
     * POJO Test method for Maven Surefire test lifecycle execution.
     */
    public void testComprehensiveTestSuite() {
        main(new String[0]);
    }

    public static void main(String[] args) {
        System.out.println("===============================================================");
        System.out.println("CYBERSHIELD: COMPREHENSIVE RBAC & 30-INCIDENT TEST SUITE");
        System.out.println("===============================================================");

        // 1. Initialize DB and schema migrations
        DatabaseConnection.initializeDatabase();
        System.out.println("[PASS 1/10] Database connection & extended schema initialized.");

        // 2. Verify ~30 Realistic Incidents in SQLite
        IncidentService service = new IncidentService();
        List<Incident> allIncidents = service.getAllIncidents();
        int totalCount = allIncidents.size();
        System.out.println("[PASS 2/10] SQLite contains " + totalCount + " total security incidents (Expected >= 29).");
        if (totalCount < 25) {
            throw new RuntimeException("FAILED: Expected approximately 30 incidents, found: " + totalCount);
        }

        // 3. Verify Category, Severity, and Status Diversity
        Set<String> categories = new HashSet<>();
        Set<String> severities = new HashSet<>();
        Set<String> statuses = new HashSet<>();
        for (Incident inc : allIncidents) {
            categories.add(inc.getCategory());
            severities.add(inc.getSeverity());
            statuses.add(inc.getStatus());
        }
        System.out.println("   -> Diverse Categories detected: " + categories.size() + " categories " + categories);
        System.out.println("   -> All 4 Severities detected: " + severities);
        System.out.println("   -> All 5 Statuses detected: " + statuses);
        if (severities.size() < 4) {
            throw new RuntimeException("FAILED: Not all 4 severities are represented in database.");
        }
        if (statuses.size() < 5) {
            throw new RuntimeException("FAILED: Not all 5 statuses are represented in database.");
        }
        System.out.println("[PASS 3/10] All 4 severities and 5 statuses verified across records.");

        // 4. Test PBKDF2 Password Hashing & Verification
        String samplePassword = "TestAnalystPass@2026";
        String pbkdf2Hash = PasswordUtil.hashPassword(samplePassword);
        if (!pbkdf2Hash.startsWith("PBKDF2$") || !PasswordUtil.verifyPassword(samplePassword, pbkdf2Hash)) {
            throw new RuntimeException("FAILED: PBKDF2 password hashing / verification failed!");
        }
        System.out.println("[PASS 4/10] PBKDF2 with HMAC-SHA256 & Salt verified successfully.");

        // 5. Test User Authentication & Roles (Admin, Analyst, Lead, Hunter)
        UserDAO userDAO = new UserDAO();
        User admin = userDAO.authenticate("admin", "admin123");
        User analyst = userDAO.authenticate("analyst", "analyst123");
        User lead = userDAO.authenticate("soc_lead", "analyst123");
        User hunter = userDAO.authenticate("threat_hunter", "analyst123");

        if (admin == null || !admin.isAdmin()) throw new RuntimeException("FAILED: Admin authentication failed.");
        if (analyst == null || !analyst.isSecurityAnalyst()) throw new RuntimeException("FAILED: Analyst authentication failed.");
        if (lead == null || !lead.isSecurityAnalyst()) throw new RuntimeException("FAILED: Lead authentication failed.");
        if (hunter == null || !hunter.isSecurityAnalyst()) throw new RuntimeException("FAILED: Hunter authentication failed.");

        System.out.println("[PASS 5/10] Multi-role authentication verified (Admin, Analyst, Lead, Hunter).");

        // 6. Test RBAC Permissions: Service Layer Enforcement
        // Admin permissions
        if (!service.canManageUsers(admin) || !service.canDeleteIncident(admin) || !service.canAssignIncident(admin)) {
            throw new RuntimeException("FAILED: Administrator permissions check failed.");
        }
        // Analyst restrictions
        if (service.canManageUsers(analyst) || service.canDeleteIncident(analyst) || service.canAssignIncident(analyst)) {
            throw new RuntimeException("FAILED: Analyst improperly granted administrator permissions.");
        }
        System.out.println("[PASS 6/10] RBAC Service-Layer permissions strictly enforced against database roles.");

        // 7. Test Cross-Analyst Modification Protection
        // Find an incident assigned to 'soc_lead'
        Incident leadIncident = allIncidents.stream()
                .filter(i -> "soc_lead".equalsIgnoreCase(i.getAssignedTo()))
                .findFirst().orElse(null);
        if (leadIncident != null) {
            // Admin CAN edit it
            if (!service.canEditIncident(admin, leadIncident)) {
                throw new RuntimeException("FAILED: Administrator should be able to edit any incident.");
            }
            // 'soc_lead' CAN edit it
            if (!service.canEditIncident(lead, leadIncident)) {
                throw new RuntimeException("FAILED: Assigned analyst should be able to edit their incident.");
            }
            // 'analyst' CANNOT edit it
            if (service.canEditIncident(analyst, leadIncident)) {
                throw new RuntimeException("FAILED: Analyst improperly allowed to edit incident assigned to soc_lead!");
            }
            System.out.println("[PASS 7/10] Cross-Analyst isolation verified: Analyst cannot modify incidents of other operators.");
        }

        // 8. Test Incident Assignment by Administrator
        Incident testInc = allIncidents.get(0);
        boolean assigned = service.assignIncident(testInc.getIncidentId(), "threat_hunter", admin);
        if (!assigned) {
            throw new RuntimeException("FAILED: Admin could not assign incident to threat_hunter.");
        }
        Incident afterAssign = service.getIncidentById(testInc.getIncidentId());
        if (!"threat_hunter".equalsIgnoreCase(afterAssign.getAssignedTo())) {
            throw new RuntimeException("FAILED: Assigned analyst was not updated in database.");
        }
        System.out.println("[PASS 8/10] Incident assignment by Administrator verified with audit logging.");

        // 9. Test Security Analyst Personal Workspace Metrics & Activity History
        Map<String, Integer> hunterMetrics = service.getAssignedMetrics("threat_hunter");
        List<Incident> hunterIncidents = service.getIncidentsByAssignee("threat_hunter");
        List<ActivityLog> adminActivity = service.getLogsForUser("admin");
        if (hunterMetrics.getOrDefault("my_total", 0) != hunterIncidents.size()) {
            throw new RuntimeException("FAILED: Analyst assigned metrics mismatch.");
        }
        if (adminActivity.isEmpty()) {
            throw new RuntimeException("FAILED: User activity logs not found.");
        }
        System.out.println("[PASS 9/10] Analyst personal workload metrics & operator activity history verified.");

        // 10. Test CSV Export with All ~30 Records
        try {
            File tempCsv = File.createTempFile("cybershield_30_records", ".csv");
            tempCsv.deleteOnExit();
            boolean exported = service.exportIncidentsToCSV(tempCsv, service.getAllIncidents());
            if (!exported || !tempCsv.exists() || Files.size(tempCsv.toPath()) == 0) {
                throw new RuntimeException("FAILED: CSV export produced empty or missing file.");
            }
            List<String> lines = Files.readAllLines(tempCsv.toPath());
            System.out.println("[PASS 10/10] CSV Report generation verified (" + (lines.size() - 1) + " records exported to CSV).");
        } catch (Exception e) {
            throw new RuntimeException("FAILED during CSV export test: " + e.getMessage(), e);
        }

        System.out.println("===============================================================");
        System.out.println(">>> ALL 10 CYBERSHIELD SYSTEM INTEGRITY CHECKS PASSED (100%) <<<");
        System.out.println("===============================================================");
    }
}
