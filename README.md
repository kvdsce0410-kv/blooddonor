# Smart Blood Donor Finder

## 1. Project Overview

Smart Blood Donor Finder is a desktop blood-donation management application built with Java and Java Swing. It connects three kinds of users:

- **Donors:** maintain a donor profile, find available donors, view blood requests, and register for donation camps.
- **Blood Seekers:** find available donors, submit blood requests, track their own requests, and view camps and announcements.
- **Administrators:** manage users and blood requests, maintain blood stock, organize camps, publish notifications, and generate reports.

The application uses MySQL for persistent storage and JDBC for database access. The project includes a custom desktop UI, reusable components, role-based dashboards, secure password handling, live database reports, and CSV export.

## 2. Development and Runtime Procedure

### 2.1 Development workflow

1. Java source files were organized into packages by responsibility: models, DAO classes, services, configuration, UI screens, reusable UI components, and utilities.
2. The MySQL schema was designed in `sql/schema.sql` with separate tables for users, role details, blood requests, stock, camps, registrations, notifications, announcements, and donations.
3. `DBConnection` loads local MySQL settings and creates the configured database and tables automatically when the application first contacts the database.
4. Authentication and registration services coordinate DAO operations and database transactions.
5. Reusable Swing components were created for headers, sidebars, cards, tables, charts, buttons, inputs, status badges, and vector icons.
6. Separate donor, seeker, and administrator dashboards were implemented with a shared-card/navigation pattern.
7. The application was compiled with `javac`, resources were copied into `bin`, and the main class was launched with `java`.

### 2.2 Installation procedure

#### Prerequisites

- Windows 10 or later
- JDK 17 or later
- MySQL 8 or later
- PowerShell
- A running MySQL server

#### Database configuration

1. Start MySQL.
2. Copy `config/db.properties.example` to `config/db.properties`.
3. Open `config/db.properties` and enter the local MySQL credentials.

```properties
db.host=127.0.0.1
db.port=3306
db.name=blood_donor_finder
db.username=YOUR_MYSQL_USERNAME
db.password=YOUR_MYSQL_PASSWORD
admin.setup.key=SBDF-ADMIN-2026
```

Do not commit the real password or `config/db.properties` to source control.

The application creates `blood_donor_finder` and executes `sql/schema.sql` automatically if the database schema is not already initialized.

#### Build

Open PowerShell in the project root and run:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\build.ps1
```

The build:

1. Finds every Java source file under `src`.
2. Compiles it against `lib\mysql-connector-j-9.1.0.jar`.
3. Writes generated `.class` files to `bin`.
4. Copies image resources from `resources` into `bin`.

#### Run

Run both the build and application:

```powershell
.\run.ps1
```

Or run the application after a successful build:

```powershell
java -cp "bin;lib\*" com.blooddonor.Main
```

## 3. Application Workflow

### 3.1 Welcome and authentication

1. `Main` installs the application look-and-feel, initializes avatars in a background thread, and opens `WelcomeFrame`.
2. The user can open login or account registration.
3. Login asks for email, password, and account role.
4. `AuthService` loads the user, rejects inactive accounts, verifies the password, and confirms that the selected role matches the database role.
5. `SessionManager` stores the authenticated user for the duration of the application session.
6. The login screen opens the corresponding donor, seeker, or administrator dashboard.
7. Password reset verifies the registered email and mobile number, then replaces the stored password hash.

### 3.2 Donor flow

1. A new account is registered with personal information and donor-specific fields such as blood group and availability.
2. The donor dashboard provides the current profile, available blood donors, blood requests, announcements, camps, and settings.
3. Donors can edit their profile and donor availability.
4. Donor search supports blood-group and city filtering.
5. Donors can view upcoming camps and register for camps.
6. Donors can change password and notification/privacy preferences.

### 3.3 Blood seeker flow

1. A seeker registers with the required blood group, hospital, patient, units, and required date.
2. The seeker dashboard provides profile management, donor search, blood request creation, request history, announcements, camps, and settings.
3. A seeker can submit an emergency or normal blood request.
4. The seeker can view and cancel matching requests created under their account.
5. The dashboard shows counts for pending and completed requests.
6. Seekers can register for donation camps and update account preferences.

### 3.4 Administrator flow

1. An administrator registers or signs in using the administrator account role.
2. The dashboard provides management screens for donors and seekers.
3. Administrators can search, activate or deactivate, and delete users.
4. Blood stock can be adjusted for each blood group.
5. Administrators can create, edit, and delete donation camps.
6. Administrators can review notifications and send broadcast notifications.
7. The reports module generates live reports for donors, seekers, blood requests, stock, and camps.
8. Reports can be displayed as charts and exported as CSV files.

## 4. System Architecture

The project uses a layered desktop architecture:

```text
Java Swing UI
      |
  Services
      |
  DAO / JDBC
      |
MySQL Database
```

### 4.1 Source package structure

```text
src/com/blooddonor
├── Main.java
├── config/           JDBC connection and schema initialization
├── dao/              Database operations
├── model/            Data objects
├── service/          Authentication and session logic
├── ui/
│   ├── auth/         Welcome, login, and registration
│   ├── admin/        Administrator dashboards and modules
│   ├── donor/        Donor dashboards and modules
│   ├── seeker/       Seeker dashboards and modules
│   ├── shared/       Features shared by roles
│   ├── components/   Reusable Swing controls
│   └── theme/        Colors and application look-and-feel
└── util/             Validation, password, assets, and export utilities
```

### 4.2 Architectural patterns used

- **Layered architecture:** UI code, services, DAOs, models, and database configuration are separated.
- **Data Access Object (DAO):** SQL is isolated inside DAO classes.
- **Singleton-like session state:** `SessionManager` holds the current authenticated user.
- **Card-layout navigation:** dashboards switch between panels without closing the main window.
- **Reusable component design:** common panels, tables, buttons, headers, and status controls are shared.
- **Transactions:** user and role-detail registration use explicit commit and rollback operations.
- **Prepared statements:** database operations are parameterized to reduce SQL injection risk.

## 5. Database Design

The schema is defined in `sql/schema.sql`.

| Table | Purpose |
|---|---|
| `users` | Common account, profile, status, and notification settings |
| `donor_details` | Blood group, availability, and donation totals |
| `seeker_details` | Hospital and patient blood requirement |
| `admin_details` | Department and designation |
| `blood_requests` | Patient, hospital, units, urgency, and request status |
| `bloodstock` | Available units for each blood group |
| `donation_camps` | Camp schedule, location, status, and creator |
| `camp_registrations` | User registration for donation camps |
| `notifications` | User and system notifications |
| `announcements` | Administrative public announcements |
| `donations` | Recorded donation history |

The schema uses foreign keys, cascade deletion where appropriate, unique constraints, indexed searches, `utf8mb4`, and InnoDB tables.

## 6. Features

- Role-based login and registration
- Donor, blood seeker, and administrator dashboards
- Password hashing and verification
- Password reset through email and mobile verification
- Account activation and deactivation controls
- Donor search by blood group and city
- Paginated donor and seeker management
- Blood request creation, status, tracking, and cancellation
- Blood stock management
- Donation camp creation, editing, deletion, and registration
- System and user notifications
- Public announcements
- Live analytical reports
- Chart presentation for report data
- CSV report export
- Profile image/avatar support
- Notification and privacy preference management
- Input validation for email, mobile, PIN code, and dates

## 7. Technologies Used

| Area | Technology |
|---|---|
| Programming language | Java |
| Desktop UI | Java Swing, AWT |
| Database | MySQL |
| Database connectivity | JDBC |
| JDBC driver | MySQL Connector/J 9.1.0 |
| Build automation | PowerShell scripts |
| Compiler | `javac` |
| Runtime | Java Virtual Machine |
| Password security | Java Cryptography, PBKDF2-HMAC-SHA256 |
| Data export | Java file I/O, UTF-8 CSV |
| Development editor | Visual Studio Code |
| Configuration | Java `Properties` and `db.properties` |
| Data format | SQL, CSV |
| Graphics | Java 2D, Swing icons, and project image resources |

## 8. Skills and Engineering Practices Used

- Object-oriented Java programming
- Java package and class design
- Swing desktop UI development
- Responsive desktop layout and card navigation
- Custom component and theme implementation
- MySQL database schema design
- SQL table relationships, constraints, and indexes
- JDBC connection management
- CRUD operations
- Transaction management with commit and rollback
- DAO/service separation
- Authentication and role authorization
- PBKDF2 salted password hashing and constant-time hash verification
- Input validation and secure form handling
- Multi-role workflow design
- Pagination and filtered record search
- Reporting and chart data generation
- CSV export
- Resource and asset management
- PowerShell build scripting
- VS Code Java project configuration
- Debugging, compiling, and runtime verification
- Configuration-file management

## 9. Security and Validation

- Passwords are stored as a salt and PBKDF2-HMAC-SHA256 hash, not plain text.
- Password verification is performed using a length check and an XOR-based constant comparison loop.
- Password reset requires both registered email and mobile number.
- JDBC operations use prepared statements where parameters are supplied.
- Database credentials are kept in a local `config/db.properties` file.
- Role selection is checked against the registered account role during login.
- Email, mobile, PIN code, and date inputs are validated before registration.
- Registration and role-detail inserts use database transactions.
- Inactive accounts cannot log in.

## 10. Project Files

| Path | Purpose |
|---|---|
| `src/com/blooddonor/Main.java` | Application entry point |
| `src/com/blooddonor/config/DBConnection.java` | JDBC connection and schema initialization |
| `src/com/blooddonor/dao/` | Database operations |
| `src/com/blooddonor/model/` | User and feature data models |
| `src/com/blooddonor/service/` | Authentication and session services |
| `src/com/blooddonor/ui/` | Role dashboards and Swing screens |
| `src/com/blooddonor/util/` | Password, validation, export, and asset utilities |
| `sql/schema.sql` | Complete MySQL database schema |
| `config/db.properties.example` | Local database configuration template |
| `resources/` | Images and visual assets |
| `lib/mysql-connector-j-9.1.0.jar` | MySQL JDBC driver |
| `build.ps1` | Java source compilation script |
| `run.ps1` | Build-and-run script |
| `.vscode/settings.json` | VS Code Java source, resource, output, and library settings |

## 11. Troubleshooting

### MySQL credentials are not configured

Ensure `config/db.properties` exists and `db.username` and `db.password` contain real local values.

### Database connection fails

Verify that:

- MySQL is running.
- Host and port are correct.
- The username has permission to create and use the database.
- The MySQL Connector/J JAR is in `lib`.

### PowerShell blocks the scripts

Run the build from a PowerShell process with:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\build.ps1
```

### PowerShell script execution still fails

An existing shell can be opened with `-ExecutionPolicy Bypass`, or the build can be run directly using the VS Code Java tools.
