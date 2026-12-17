# CYBERSHIELD – SECURITY INCIDENT TRACKING SYSTEM

**Academic PBL Project:** College Project-Based Learning in Cybersecurity & Software Engineering  
**Application Type:** Java Swing Desktop Application (Layered Model-View-Controller Architecture)

---

## 1. Project Overview

**CYBERSHIELD** is an enterprise-grade desktop Security Operations Center (SOC) incident tracking and response platform. Engineered entirely in **Java Swing** with **SQLite JDBC** and **Apache Maven**, it provides real-time threat telemetry, incident lifecycle triage, investigation dossiers, multi-role access control (RBAC), activity audit logging, and analytical report generation with CSV export.

---

## 2. Technology Requirements

- **Programming Language:** Java 17 LTS (Fully verified on Java 17–21 LTS)
- **GUI Framework:** Java Swing & AWT (Dark SOC Theme, custom Java 2D Graphics, `CardLayout`, `JTable`, `JProgressBar`)
- **Database:** SQLite 3 (`database/cybershield.db`)
- **Database Connectivity:** JDBC (`org.xerial:sqlite-jdbc:3.45.1.0`)
- **Logging Facade:** SLF4J (`slf4j-api` & `slf4j-simple`)
- **Password Security:** Salted PBKDF2 with HMAC-SHA256 (65,536 iterations, 256-bit key length, `SecureRandom` salt)
- **Build Tool:** Apache Maven 3.9+ (includes standalone Windows Maven wrapper `mvnw.cmd`)
- **No Web / Scripting Dependencies:** 100% pure Java desktop application.

---

## 3. Pre-Configured Demo Accounts & Roles

The SQLite database is initialized and seeded automatically upon first launch with realistic demo accounts:

| Username | Password | Role | Description & Dedicated Workspace |
| :--- | :--- | :--- | :--- |
| **`admin`** | `admin123` | **Administrator** | Opens the **SOC Executive Console**. Full system control: User management, threat delegation to analysts, organization-wide reports, and incident deletion. |
| **`analyst`** | `analyst123` | **Security Analyst** | Opens the **Analyst Workspace**. Focused on assigned threat triage, investigation notes, and status transitions for assigned tasks. |
| **`soc_lead`** | `analyst123` | **Security Analyst** | Senior SOC investigator handling critical tier threats (Phishing, Ransomware, Data Leaks). |
| **`threat_hunter`** | `analyst123` | **Security Analyst** | Advanced threat hunting operator assigned to persistent lateral movement and zero-day probes. |
| **`responder`** | `responder123` | **Security Analyst** | Incident triage and mitigation containment specialist. |

*Quick-fill buttons (`Admin`, `Analyst`, `Lead`, `Hunter`) are embedded directly on the Login Screen for seamless PBL presentation demonstrations.*

---

## 4. Realistic Cybersecurity Incidents in SQLite (30+ Records)

The database includes over 30 realistic, diverse threat records representing major categories, all 4 severities, and all 5 statuses:

### Incident Categories
1. **Phishing:** Spear-phishing campaigns, CEO fraud wire transfer lures, Microsoft 365 reverse-proxy landing pages.
2. **Malware:** Trojan downloaders, RedLine InfoStealers, XMRig cryptominers in container pods.
3. **Ransomware:** LockBit 3.0 droppers, BlackCat/ALPHV pre-encryption SAN attacks.
4. **Unauthorized Access:** SSH brute-force attacks, Tor exit node logins, VPN logins lacking MFA, CVE-2024-3094 privilege escalation probes.
5. **Data Breach:** Public S3 bucket misconfigurations, API Bearer token exposure, deprovisioned contractor access.
6. **Network Intrusion:** Cobalt Strike beaconing over port 443, Pass-the-Hash lateral movement across domain controllers.
7. **Denial of Service:** SYN flood volumetric attacks, NTP reflection DDoS, Slowloris worker pool exhaustion.
8. **Suspicious Activity:** Off-hours mass source code downloads, LSASS memory dumping via Mimikatz, obfuscated PowerShell tasks.
9. **Social Engineering:** IT support vishing calls, malicious QR code stickers (quishing).
10. **Vulnerability Exploitation:** Zero-day Log4j JNDI probes, automated SQL injection attempts on web portals.
11. **Other:** Stolen encrypted field laptops with remote MDM wipe containment.

### Severities & Visual Badges
- **Low:** Green (`#10B981`)
- **Medium:** Yellow (`#EAB308`)
- **High:** Orange (`#F97316`)
- **Critical:** Red (`#EF4444`)

### Statuses
- `Reported` -> `Under Investigation` -> `In Progress` -> `Resolved` -> `Closed`

---

## 5. Role-Based Access Control (RBAC) Architecture

CyberShield enforces role permissions in both the **Service Layer** and the **User Interface**, ensuring that security rules cannot be bypassed.

### A. Administrator Role (`admin`)
- **Dedicated Dashboard:** Organization-wide KPI metrics (Total, Active, Critical, Resolved), organization severity and status distribution charts, recent incidents table.
- **Sidebar Navigation:**
  1. Overview Dashboard
  2. Incident Directory
  3. Quick Add Threat
  4. Activity Audit Logs
  5. Reports & Analytics
  6. User Management
- **Key Capabilities:**
  - Full CRUD on all organization incidents.
  - **Incident Assignment:** Assign/reassign incidents to any Security Analyst via a dedicated modal delegation dialog.
  - **User Administration:** Add operators (hashed with PBKDF2), reassign roles, delete operators (with self-deletion protection).
  - **Comprehensive Audit Trail:** Inspect all login, logout, creation, modification, assignment, and deletion logs.
  - **CSV Report Export:** Export compliance records to CSV via file dialog.

### B. Security Analyst Role (`analyst`, `soc_lead`, `threat_hunter`, `responder`)
- **Dedicated Dashboard:** Personalized operator workspace displaying:
  - **MY ASSIGNED THREATS** (Live count of threats assigned to the logged-in analyst)
  - **MY OPEN TASKS** (Count of active assigned threats in Reported/Investigation/In Progress status)
  - **MY CRITICAL THREATS** (Count of critical threats requiring immediate triage)
  - **MY RESOLVED THREATS** (Count of resolved threats)
  - **Personal Progress Breakdown:** Visual mini-bars of assigned incidents by severity and status.
  - **Recently Assigned Threats Table:** Double-click to immediately open the incident dossier.
- **Sidebar Navigation:**
  1. Analyst Dashboard
  2. My Assigned Incidents (Interactive table with Edit, Resolve, and Investigate)
  3. All Incidents (Read-only organizational directory)
  4. Report New Incident (Modal form for reporting new threats)
  5. Investigation Dossier (Detailed investigation console)
  6. My Activity History (Personal audit history of actions taken by this analyst)
- **Strict Permission Restrictions:**
  - Analysts **cannot** access User Management.
  - Analysts **cannot** delete any incident.
  - Analysts **cannot** edit or resolve incidents assigned to other analysts (guarded by service layer checks that throw access denied messages).
  - Analysts **cannot** reassign incidents.

---

## 6. Final Project Directory Structure

```
cybershield-security-incident-tracking-system/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── cybershield/
│   │   │           ├── Main.java                        # System bootstrap & L&F setup
│   │   │           │
│   │   │           ├── database/
│   │   │           │   └── DatabaseConnection.java      # SQLite connection & 30+ incident seeder
│   │   │           │
│   │   │           ├── models/
│   │   │           │   ├── User.java                    # User model with role checks (Admin / Analyst)
│   │   │           │   ├── Incident.java                # Incident model with threat metadata
│   │   │           │   └── ActivityLog.java             # Audit log model
│   │   │           │
│   │   │           ├── dao/
│   │   │           │   ├── UserDAO.java                 # User authentication & user CRUD
│   │   │           │   ├── IncidentDAO.java             # Incident CRUD, search, filter, distributions
│   │   │           │   └── ActivityLogDAO.java          # Security audit trail logging
│   │   │           │
│   │   │           ├── services/
│   │   │           │   └── IncidentService.java         # RBAC logic, audit hooks, CSV exporter
│   │   │           │
│   │   │           ├── ui/
│   │   │           │   ├── LoginFrame.java              # SOC Login screen with logo & quick-fill
│   │   │           │   ├── DashboardFrame.java          # Administrator SOC Executive Console
│   │   │           │   ├── AnalystDashboardFrame.java   # Dedicated Security Analyst Workspace
│   │   │           │   ├── IncidentFrame.java           # Incident Investigation Dossier
│   │   │           │   ├── IncidentForm.java            # Incident creation/editing modal dialog
│   │   │           │   ├── UserManagementPanel.java     # Administrator User Management module
│   │   │           │   └── ReportsPanel.java            # Defense Analytics & CSV export module
│   │   │           │
│   │   │           └── utils/
│   │   │               ├── PasswordUtil.java            # Salted PBKDF2 with HMAC-SHA256 hashing
│   │   │               └── Theme.java                   # Dark SOC palette, badges, custom controls
│   │   └── resources/
│   │
│   └── test/
│       └── java/
│           └── com/cybershield/test/
│               └── SystemTest.java                      # 10-point comprehensive integrity test suite
│
├── database/
│   └── cybershield.db                                   # Auto-managed SQLite 3 database file
│
├── lib/
│   ├── sqlite-jdbc.jar                                  # SQLite JDBC Driver 3.45.1.0
│   ├── slf4j-api.jar                                    # SLF4J API library
│   └── slf4j-simple.jar                                 # SLF4J Simple Logger implementation
│
├── target/
│   ├── classes/                                         # Compiled Java .class files
│   │   └── com/cybershield/                             # Exact package structure preserved
│   └── cybershield-1.0.0.jar                            # Maven packaged executable JAR
│
├── pom.xml                                              # Apache Maven project configuration
├── mvnw.cmd                                             # Standalone Maven wrapper for Windows
├── build.bat                                            # 1-Click clean build & package batch script
├── run.bat                                              # 1-Click launch batch script
└── README.md                                            # Comprehensive PBL project manual
```

---

## 7. How to Compile the Project

### Method A: Using 1-Click `build.bat` (Recommended)
Double-click `build.bat` or run:
```cmd
build.bat
```

### Method B: Using Maven Wrapper
```cmd
mvnw.cmd clean package
```

### Method C: Using Installed Maven
```cmd
mvn clean package
```

---

## 8. How to Run the Application

### Method A: Using 1-Click `run.bat` (Recommended)
Double-click `run.bat` or run:
```cmd
run.bat
```

### Method B: Using Java CLI
```cmd
java -cp "target\classes;lib\*" com.cybershield.Main
```

### Running the System Verification Test Suite (10 Checks)
```cmd
java -cp "target\classes;target\test-classes;lib\*" com.cybershield.test.SystemTest
```

---

## 9. How to Show Both `.java` and `.class` Files During Presentation

To show both source code and compiled bytecode during your PBL presentation:

1. **Source Files (`.java`):**
   - Run in command line or open File Explorer at:
     ```cmd
     explorer c:\Users\sahas\OneDrive\Desktop\cybershield-security-incident-tracking-system\src\main\java\com\cybershield
     ```
   - Highlight the organized architecture: `dao/`, `models/`, `ui/`, `services/`, `utils/`, `database/`.

2. **Compiled Class Files (`.class`):**
   - Run in command line or open File Explorer at:
     ```cmd
     explorer c:\Users\sahas\OneDrive\Desktop\cybershield-security-incident-tracking-system\target\classes\com\cybershield
     ```
   - Demonstrate that Maven compiled every single class into `target/classes` preserving the exact package structure.
