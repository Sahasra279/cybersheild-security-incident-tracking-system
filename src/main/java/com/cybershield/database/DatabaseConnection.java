package com.cybershield.database;

import com.cybershield.utils.PasswordUtil;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages database connectivity with SQLite and handles automatic table creation,
 * schema migrations, and sample data seeding on startup.
 */
public class DatabaseConnection {

    private static final String DB_DIR = "database";
    private static final String DB_FILE = "cybershield.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_DIR + File.separator + DB_FILE;

    private static Connection connection = null;

    /**
     * Obtains an active connection to the SQLite database.
     * Reopens connection if closed or null.
     */
    public static synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                File dir = new File(DB_DIR);
                if (!dir.exists()) {
                    dir.mkdirs();
                }

                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(DB_URL);
            }
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
        }
        return connection;
    }

    /**
     * Initializes database schema, applies migrations, and seeds default records.
     */
    public static void initializeDatabase() {
        Connection conn = getConnection();
        if (conn == null) {
            System.err.println("Could not initialize database: Connection is null.");
            return;
        }

        try (Statement stmt = conn.createStatement()) {
            // 1. Create Users Table
            String createUsersTable = "CREATE TABLE IF NOT EXISTS Users (" +
                    "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT UNIQUE NOT NULL, " +
                    "password_hash TEXT NOT NULL, " +
                    "role TEXT NOT NULL" +
                    ");";
            stmt.execute(createUsersTable);

            // 2. Create Incidents Table
            String createIncidentsTable = "CREATE TABLE IF NOT EXISTS Incidents (" +
                    "incident_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "title TEXT NOT NULL, " +
                    "description TEXT, " +
                    "category TEXT, " +
                    "severity TEXT, " +
                    "status TEXT, " +
                    "reported_by TEXT, " +
                    "assigned_to TEXT, " +
                    "reported_date TEXT, " +
                    "updated_date TEXT, " +
                    "investigation_notes TEXT, " +
                    "resolution_notes TEXT" +
                    ");";
            stmt.execute(createIncidentsTable);

            // 3. Create Activity_Logs Table
            String createLogsTable = "CREATE TABLE IF NOT EXISTS Activity_Logs (" +
                    "log_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "user_id INTEGER, " +
                    "action TEXT NOT NULL, " +
                    "incident_id INTEGER, " +
                    "timestamp TEXT NOT NULL, " +
                    "FOREIGN KEY(user_id) REFERENCES Users(user_id), " +
                    "FOREIGN KEY(incident_id) REFERENCES Incidents(incident_id)" +
                    ");";
            stmt.execute(createLogsTable);

            // Migration: Add investigation_notes column if upgrading from an earlier version
            try {
                stmt.execute("ALTER TABLE Incidents ADD COLUMN investigation_notes TEXT;");
            } catch (SQLException ignored) {
                // Column already exists
            }

            // Migration: Standardize user roles to "Administrator" and "Security Analyst"
            stmt.executeUpdate("UPDATE Users SET role = 'Administrator' WHERE role = 'SOC Manager' OR role = 'Admin';");
            stmt.executeUpdate("UPDATE Users SET role = 'Security Analyst' WHERE role = 'SOC Analyst' OR role = 'Incident Responder';");

            // Seed default users if table is empty or missing standard demo accounts
            seedDefaultUsers(conn);

            // Seed initial sample incidents if table is empty
            seedInitialSampleIncidents(conn);

            // Seed extended sample incidents (approximately 23 additional records to reach ~30 total)
            seedExtendedSampleIncidents(conn);

            System.out.println("CyberShield SQLite Database initialized successfully at: " + DB_URL);

        } catch (SQLException e) {
            System.err.println("Error initializing database schema: " + e.getMessage());
        }
    }

    /**
     * Seeds initial and demo system users using secure PBKDF2 hashing.
     */
    private static void seedDefaultUsers(Connection conn) throws SQLException {
        // Ensure default admin exists
        insertUserIfNotExists(conn, "admin", "admin123", "Administrator");
        // Ensure standard demo analysts exist
        insertUserIfNotExists(conn, "analyst", "analyst123", "Security Analyst");
        insertUserIfNotExists(conn, "responder", "responder123", "Security Analyst");
        insertUserIfNotExists(conn, "soc_lead", "analyst123", "Security Analyst");
        insertUserIfNotExists(conn, "threat_hunter", "analyst123", "Security Analyst");
    }

    private static void insertUserIfNotExists(Connection conn, String username, String plainPassword, String role) throws SQLException {
        String checkSql = "SELECT 1 FROM Users WHERE username = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, username);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (!rs.next()) {
                    String insertSql = "INSERT INTO Users (username, password_hash, role) VALUES (?, ?, ?)";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.setString(1, username);
                        insertStmt.setString(2, PasswordUtil.hashPassword(plainPassword));
                        insertStmt.setString(3, role);
                        insertStmt.executeUpdate();
                        System.out.println("Seeded demo user: " + username + " (" + role + ")");
                    }
                }
            }
        }
    }

    /**
     * Seeds initial realistic cybersecurity incidents for presentation demonstration.
     */
    private static void seedInitialSampleIncidents(Connection conn) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM Incidents";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                // If table is completely blank, seed initial batch
                insertIncidentIfNotExists(conn,
                        "Ransomware Binary Detected on Finance File Server",
                        "EDR alert: File server FS-04 detected encrypted .locked extensions. Isolated host from network.",
                        "Ransomware", "Critical", "In Progress",
                        "EDR Automation", "analyst",
                        "[Triage]: Host quarantined via switch port shutdown. Memory capture uploaded to sandbox.",
                        "Pending root cause analysis from malware forensic team.");

                insertIncidentIfNotExists(conn,
                        "Targeted Spear Phishing Campaign Against HR Staff",
                        "Multiple employees received credential harvesting emails impersonating Corporate Payroll.",
                        "Phishing Attack", "High", "Under Investigation",
                        "analyst", "analyst",
                        "[Triage]: Sender domain blacklisted at mail gateway. Purging 42 inbox messages.",
                        "Mail gateway filters updated. 3 compromised user accounts force-reset.");

                insertIncidentIfNotExists(conn,
                        "SYN Flood DDoS Against Public Banking Gateway",
                        "Bandwidth spiked over 45 Gbps targeting TCP port 443 causing packet loss.",
                        "Denial of Service", "Critical", "Reported",
                        "WAF Automation", "admin",
                        "[Triage]: Upstream scrubbing center activated. Traffic normalizing.",
                        "Border BGP route blackholing enabled for attacking /24 prefix.");

                insertIncidentIfNotExists(conn,
                        "Repeated SSH Brute-Force on Production Jump-Host",
                        "Over 12,000 failed authentication attempts detected from IP 194.26.29.112.",
                        "Unauthorized Access", "High", "Resolved",
                        "SIEM Alert", "analyst",
                        "[Triage]: Attacking IP identified as known bulletproof host.",
                        "IP added to perimeter firewall drop rule. MFA enforced on all bastion hosts.");

                insertIncidentIfNotExists(conn,
                        "Anomalous DNS Tunneling Traffic Detected on Workstation",
                        "Workstation WS-119 querying high volume of high-entropy TXT subdomains.",
                        "Data Breach", "Medium", "Reported",
                        "DNS Firewall", "analyst",
                        "[Triage]: Packet capture obtained; examining base64 decoded payloads.",
                        "No sensitive customer records detected in exfiltrated data.");

                insertIncidentIfNotExists(conn,
                        "Trojan Downloader Blocked on Endpoint WS-044",
                        "User downloaded zip containing malicious script disguised as an invoice PDF.",
                        "Malware Infection", "Low", "Closed",
                        "Antivirus Agent", "responder",
                        "[Triage]: Binary static analysis confirmed Emotet dropper.",
                        "File quarantined and deleted. Endpoint scanned clean.");
            }
        }
    }

    /**
     * Seeds approximately 23 additional realistic cybersecurity incident records
     * across all 10 categories, 4 severities, and 5 statuses without deleting existing data.
     * Idempotent: Only inserts if an incident with the given title does not already exist.
     */
    private static void seedExtendedSampleIncidents(Connection conn) throws SQLException {
        // 1. Phishing
        insertIncidentIfNotExists(conn,
                "CEO Fraud Wire Transfer Request Sent to Accounting",
                "Executive impersonation email requesting immediate $84,000 vendor transfer from spoofed domain.",
                "Phishing Attack", "High", "Under Investigation",
                "User Report - Accounting", "analyst",
                "[Triage]: Email headers confirmed spoofed SPF/DKIM failure. Accounting notified not to execute transfer.",
                "Domain added to mail filter blocklist. Awareness alert sent to Finance department.");

        insertIncidentIfNotExists(conn,
                "Mass Credential Harvesting Targeting Microsoft 365 Logins",
                "Cloud reverse-proxy landing page mimicking corporate single sign-on sent to 350 staff members.",
                "Phishing Attack", "Critical", "In Progress",
                "SOC Tier 1 Alert", "soc_lead",
                "[Triage]: 8 users entered credentials. Active sessions terminated and conditional access enforced.",
                "All compromised accounts reset with mandatory hardware token re-enrollment.");

        // 2. Malware
        insertIncidentIfNotExists(conn,
                "InfoStealer RedLine Binary Detected in Developer Downloads",
                "Software engineer downloaded infected Python package containing compiled C# payload.",
                "Malware Infection", "High", "In Progress",
                "EDR Alert", "threat_hunter",
                "[Triage]: Endpoint WS-204 isolated. Extracted browser cache and stored session tokens.",
                "Developer API keys rotated immediately. Malicious package reported to PyPI registry.");

        insertIncidentIfNotExists(conn,
                "Cryptominer Payload Discovered in Kubernetes Container Pod",
                "XMRig Monero miner consuming 98% CPU inside unpatched customer-facing payment worker node.",
                "Malware Infection", "Medium", "Resolved",
                "Prometheus Alert", "responder",
                "[Triage]: Compromised container terminated. Node isolated and rebuild triggered.",
                "Root vulnerability in Spring framework patched in deployment helm chart.");

        // 3. Ransomware
        insertIncidentIfNotExists(conn,
                "BlackCat/ALPHV Ransomware Pre-Encryption Artifacts on Backup SAN",
                "VSSadmin shadow copy deletion attempts detected on enterprise storage area network.",
                "Ransomware", "Critical", "Under Investigation",
                "Storage Monitor", "soc_lead",
                "[Triage]: SAN air-gapped immediately. Immutable snapshots verified intact.",
                "Containment verified; active directory trust relationship severed for quarantine.");

        insertIncidentIfNotExists(conn,
                "LockBit 3.0 PowerShell Dropper Blocked by Endpoint Protection",
                "Encoded PowerShell command attempting to download and execute LockBit encryptor DLL.",
                "Ransomware", "High", "Closed",
                "EDR Behavioral Rule", "analyst",
                "[Triage]: Process tree killed at execution stage. Script originated from malicious Word macro.",
                "Attachment extension .docm blocked perimeter-wide. Host scanned clean.");

        // 4. Unauthorized Access
        insertIncidentIfNotExists(conn,
                "Privilege Escalation via CVE-2024-3094 in Linux Gateway",
                "Backdoored upstream liblzma package detected on DMZ edge reverse proxy appliance.",
                "Unauthorized Access", "Critical", "Resolved",
                "Vulnerability Scanner", "threat_hunter",
                "[Triage]: System audited for unauthorized SSH keys and backdoor connection attempts.",
                "Downgraded package to pristine release. Upgraded gateway operating system.");

        insertIncidentIfNotExists(conn,
                "Multiple Concurrent Logins Detected from Tor Exit Nodes",
                "Analyst account logging in simultaneously from internal IP and known Tor exit node IP.",
                "Unauthorized Access", "Medium", "In Progress",
                "SIEM Correlation", "responder",
                "[Triage]: Suspicious session terminated. Contacting employee for identity verification.",
                "Pending employee confirmation whether personal VPN was inadvertently enabled.");

        insertIncidentIfNotExists(conn,
                "VPN Access from Flagged Geolocation Without Active MFA",
                "Successful OpenVPN authentication from North Korean IP block without expected Duo push prompt.",
                "Unauthorized Access", "High", "Reported",
                "VPN Gateway", "analyst",
                "[Triage]: Account locked out at Active Directory level. Geo-blocking rule reviewed.",
                null);

        // 5. Data Breach
        insertIncidentIfNotExists(conn,
                "API Endpoint Leak of 14,000 Unhashed Customer Session Tokens",
                "Public API endpoint exposed debug output containing active Bearer tokens and account IDs.",
                "Data Breach", "Critical", "In Progress",
                "External Bug Bounty", "soc_lead",
                "[Triage]: Endpoint debug flag toggled off within 12 minutes of notification.",
                "All 14,000 active tokens revoked. Forensic audit underway to check if tokens were exploited.");

        insertIncidentIfNotExists(conn,
                "Sensitive S3 Cloud Bucket Configured with Public Read Access",
                "Archive storage bucket containing legacy customer contracts left open to all authenticated AWS users.",
                "Data Breach", "High", "Resolved",
                "Cloud Security Posture Monitor", "analyst",
                "[Triage]: Bucket policy immediately modified to block all public access.",
                "CloudTrail logs inspected; confirmed only security scanner accessed bucket.");

        insertIncidentIfNotExists(conn,
                "Former Contractor Account Accessing Proprietary CAD Drawings",
                "Deprovisioned vendor credentials used to access SharePoint engineering document repository.",
                "Data Breach", "Medium", "Closed",
                "DLP Automation", "analyst",
                "[Triage]: Account permanently purged from Identity Provider. Vendor contract manager notified.",
                "HR offboarding checklist revised to include automated third-party account revocation.");

        // 6. Network Intrusion
        insertIncidentIfNotExists(conn,
                "Lateral Movement via Pass-The-Hash Detected Across Domain",
                "Compromised service account utilized NTLM hash to authenticate to multiple domain controllers.",
                "Network Intrusion", "Critical", "Under Investigation",
                "Active Directory Monitor", "threat_hunter",
                "[Triage]: Kerberos ticket-granting service tickets reset (KRBTGT double reset executed).",
                "Tier 0 assets segregated with dedicated privileged administrative workstations.");

        insertIncidentIfNotExists(conn,
                "Cobalt Strike Beacon Traffic to Bulletproof VPS over Port 443",
                "Endpoint generating steady jittered HTTP POST requests matching Cobalt Strike Malleable C2 profile.",
                "Network Intrusion", "High", "In Progress",
                "Network Sensor #3", "responder",
                "[Triage]: Outbound destination IP 185.220.101.5 blocked on perimeter firewall.",
                "Endpoint memory dumped for C2 config extraction.");

        // 7. Denial of Service
        insertIncidentIfNotExists(conn,
                "NTP Amplification DDoS Generating 60M Packets/Sec on Edge",
                "Reflected UDP flood targeting DNS servers causing intermittent authoritative resolution failure.",
                "Denial of Service", "Critical", "Resolved",
                "Upstream ISP Alert", "responder",
                "[Triage]: Upstream ISP scrubbing center engaged with BGP Flowspec rate-limiting filters.",
                "Traffic stabilized within 20 minutes. Upstream threshold alerts lowered for faster automated mitigation.");

        insertIncidentIfNotExists(conn,
                "Slowloris HTTP Flood Exhausting Apache Web Worker Pool",
                "Incomplete HTTP GET requests held open by distributed botnet targeting online reservation portal.",
                "Denial of Service", "Medium", "Closed",
                "Load Balancer Health Check", "analyst",
                "[Triage]: Mod_reqtimeout and max client limits adjusted on frontend reverse proxies.",
                "Web service fully restored; connection timeout enforced at 10 seconds.");

        // 8. Suspicious Activity
        insertIncidentIfNotExists(conn,
                "Off-Hours Mass File Download from Internal Git Repositories",
                "Developer workstation pulling 45 source code repositories between 02:00 and 04:00 AM on Sunday.",
                "Suspicious Activity", "High", "Under Investigation",
                "Git Audit Log", "threat_hunter",
                "[Triage]: SSH keys disabled; employee reached out to verify if automated script was running.",
                "Investigation ongoing regarding data destinations.");

        insertIncidentIfNotExists(conn,
                "Mimikatz Memory Dump Signature Blocked on Executive Laptop",
                "LSASS process read attempt blocked by endpoint protection agent on CFO workstation.",
                "Suspicious Activity", "Medium", "Resolved",
                "Endpoint Protection", "analyst",
                "[Triage]: Forensic triage revealed user opened malicious macro in downloaded email attachment.",
                "Laptop reimaged and credentials rotated.");

        insertIncidentIfNotExists(conn,
                "Multiple PowerShell Commands with Base64 Encoded Payloads",
                "Scheduled task configured to execute obfuscated PowerShell downloader script every 30 minutes.",
                "Suspicious Activity", "Low", "Closed",
                "SIEM Sysmon Rule", "responder",
                "[Triage]: Scheduled task traced to benign vendor monitoring utility improperly configured.",
                "Vendor updated script with signed binary; false positive documented in SOC playbook.");

        // 9. Social Engineering
        insertIncidentIfNotExists(conn,
                "Voice Phishing (Vishing) Call Impersonating IT Support for MFA",
                "Helpdesk technician received call from threat actor claiming to be VP of Operations needing password bypass.",
                "Social Engineering", "Medium", "Reported",
                "Helpdesk Technician", "analyst",
                "[Triage]: Caller ID was spoofed. Technician correctly adhered to verification policy and refused request.",
                "Security warning broadcast to all Tier 1 service desk staff.");

        insertIncidentIfNotExists(conn,
                "Malicious QR Code (Quishing) Stickers Found in Cafeteria",
                "Adhesive QR code labels placed over legitimate corporate survey posters leading to phishing landing page.",
                "Social Engineering", "Low", "Closed",
                "Physical Security", "responder",
                "[Triage]: All unauthorized stickers removed by facilities security team.",
                "Perimeter security video audited to identify individual responsible.");

        // 10. Vulnerability Exploitation
        insertIncidentIfNotExists(conn,
                "Zero-Day Remote Code Execution Probe Against Log4j Port 8080",
                "Inbound HTTP request with JNDI lookup string ${jndi:ldap://...} targeted internal logging server.",
                "Vulnerability Exploitation", "Critical", "Under Investigation",
                "Snort IDS", "soc_lead",
                "[Triage]: Target application verified running Log4j 2.17.1 (immune to vulnerability).",
                "Attacking IP block permanently banned at edge firewall.");

        insertIncidentIfNotExists(conn,
                "SQL Injection Probe on Public Customer Portal Search Bar",
                "Automated sqlmap user agent detected attempting UNION SELECT and boolean-based blind injection.",
                "Vulnerability Exploitation", "Medium", "Resolved",
                "Web Application Firewall", "analyst",
                "[Triage]: WAF automatically blocked IP address after 5 consecutive malicious requests.",
                "Backend database queries verified using parameter binding; no data exposed.");

        // 11. Other
        insertIncidentIfNotExists(conn,
                "Stolen Corporate Laptop Reported by Traveling Field Consultant",
                "Encrypted company laptop stolen from rental car trunk during overseas industry conference.",
                "Other", "Low", "Closed",
                "User Report - Field Services", "responder",
                "[Triage]: Remote BitLocker wipe command dispatched via MDM. User cloud sessions revoked.",
                "Laptop wiped upon first internet check-in; confirmed zero corporate data compromised.");
    }

    private static void insertIncidentIfNotExists(Connection conn, String title, String description,
                                                  String category, String severity, String status,
                                                  String reportedBy, String assignedTo,
                                                  String investigationNotes, String resolutionNotes) throws SQLException {
        String checkSql = "SELECT 1 FROM Incidents WHERE title = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, title);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (!rs.next()) {
                    String insertSql = "INSERT INTO Incidents " +
                            "(title, description, category, severity, status, reported_by, assigned_to, reported_date, updated_date, investigation_notes, resolution_notes) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, datetime('now', 'localtime'), datetime('now', 'localtime'), ?, ?)";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.setString(1, title);
                        insertStmt.setString(2, description);
                        insertStmt.setString(3, category);
                        insertStmt.setString(4, severity);
                        insertStmt.setString(5, status);
                        insertStmt.setString(6, reportedBy);
                        insertStmt.setString(7, assignedTo);
                        insertStmt.setString(8, investigationNotes);
                        insertStmt.setString(9, resolutionNotes);
                        insertStmt.executeUpdate();
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("Testing CyberShield SQLite Database initialization...");
        initializeDatabase();
        System.out.println("Initialization test completed.");
    }
}
