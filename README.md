# 🎓 Student Attendance Monitoring & Analytics System

A modern, feature-rich **Java Swing** desktop application for managing student attendance in academic institutions. Built with a sleek dark-themed UI using **FlatLaf**, backed by **MySQL**, and featuring PDF/Excel report generation, analytics dashboards, and full CRUD management for departments, faculty, students, and subjects.

---

## 📸 Features Overview

### 🔐 Login System
- Secure role-based authentication (Admin / Faculty)
- "Remember Me" functionality
- Database connection wizard for first-time setup

### 📊 Dashboard
- Real-time attendance statistics cards
- Quick overview of total students, faculty, departments, and today's attendance

### 👨‍🎓 Student Management
- Register, update, search, and delete student records
- Filter by department, year, and section
- Email and phone validation

### 📋 Attendance Roster
- Mark attendance (Present / Absent) for students by class
- Filter by department, year, section, subject, and period
- Prevents duplicate attendance entries per date/period/subject

### 📈 Analytics & Insights
- Visual attendance trends and statistics
- Charts powered by **JFreeChart**

### 📄 Reports Generator
- Generate daily, weekly, monthly, and semester-wise attendance reports
- Export reports to **PDF** (via OpenPDF) and **Excel** (via Apache POI)
- Color-coded eligibility status (ELIGIBLE / SHORTAGE)

### 🏢 Department Settings
- Add, rename, and delete academic departments
- Search functionality for quick lookup

### 👨‍🏫 Faculty Directory
- Register and manage faculty profiles
- Assign departments and manage login credentials
- Synchronized with the login authentication table

### 📚 Subject Catalog
- Create and manage academic subjects/courses
- Assign to departments, years (1–4), and semesters (1–8)
- Dynamically assign teaching instructors from the faculty directory

### ⚙️ System Settings
- Change account password
- Toggle between Dark and Light themes (FlatLaf)
- Database backup (export `.sql` dump) and restore functionality

---

## 🛠️ Technology Stack

| Component        | Technology                          |
| :--------------- | :---------------------------------- |
| **Language**      | Java 21                            |
| **UI Framework**  | Java Swing + FlatLaf (Dark Theme)  |
| **Database**      | MySQL 8.x                          |
| **JDBC Driver**   | MySQL Connector/J 8.3.0            |
| **Build Tool**    | Apache Maven                       |
| **Charts**        | JFreeChart 1.5.4                   |
| **PDF Export**     | OpenPDF 1.3.39                     |
| **Excel Export**   | Apache POI 5.2.5                   |

---

## 📁 Project Structure

```
project/
├── pom.xml                                  # Maven build configuration
├── src/
│   └── main/
│       ├── java/
│       │   └── attendance/
│       │       ├── dao/                     # Data Access Objects (Database Layer)
│       │       │   ├── AnalyticsDAO.java
│       │       │   ├── AttendanceDAO.java
│       │       │   ├── DepartmentDAO.java
│       │       │   ├── FacultyDAO.java
│       │       │   ├── StudentDAO.java
│       │       │   └── SubjectDAO.java
│       │       ├── database/                # Database Connection & Initialization
│       │       │   ├── DBConnection.java
│       │       │   ├── DatabaseInitializer.java
│       │       │   └── QueryTest.java
│       │       ├── model/                   # POJO Data Models
│       │       │   ├── Analytics.java
│       │       │   ├── Attendance.java
│       │       │   ├── Department.java
│       │       │   ├── Faculty.java
│       │       │   ├── Student.java
│       │       │   └── Subject.java
│       │       ├── service/                 # Business Logic Services
│       │       │   ├── AttendanceService.java
│       │       │   └── ExportService.java
│       │       └── ui/                      # Swing UI Panels & Frames
│       │           ├── AnalyticsPanel.java
│       │           ├── AttendancePanel.java
│       │           ├── CardPanel.java
│       │           ├── DashboardPanel.java
│       │           ├── DbConfigDialog.java
│       │           ├── DepartmentPanel.java
│       │           ├── FacultyPanel.java
│       │           ├── GradientPanel.java
│       │           ├── LoginFrame.java
│       │           ├── MainFrame.java
│       │           ├── ReportsPanel.java
│       │           ├── RoundedButton.java
│       │           ├── SettingsPanel.java
│       │           ├── StudentPanel.java
│       │           └── SubjectPanel.java
│       └── resources/
│           └── database.properties          # Database connection config
└── .gitignore
```

---

## ⚡ Prerequisites

Before running the application, make sure you have the following installed:

1. **Java Development Kit (JDK) 21** or later
   - Download: [https://adoptium.net/](https://adoptium.net/)
   - Verify: `java -version`

2. **Apache Maven 3.8+**
   - Download: [https://maven.apache.org/download.cgi](https://maven.apache.org/download.cgi)
   - Verify: `mvn -version`

3. **MySQL Server 8.x**
   - Download: [https://dev.mysql.com/downloads/mysql/](https://dev.mysql.com/downloads/mysql/)
   - Ensure the MySQL service is running on `localhost:3306`

---

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/mahiselvakumar121315-dev/Student-Attendance-Monitoring-System.git
cd Student-Attendance-Monitoring-System
```

### 2. Configure Database Connection

Edit the file `src/main/resources/database.properties` with your MySQL credentials:

```properties
db.url=jdbc:mysql://localhost:3306/attendance_system
db.username=root
db.password=YOUR_MYSQL_PASSWORD
db.driver=com.mysql.cj.jdbc.Driver
```

> **Note:** The application will automatically create the `attendance_system` database and all required tables on the first run.

### 3. Compile the Project

```bash
mvn clean compile
```

### 4. Run the Application

```bash
mvn exec:java
```

The login window will appear. Use the following default credentials:

| Username   | Password      | Role    |
| :--------- | :------------ | :------ |
| `admin`    | `admin123`    | Admin   |
| `faculty`  | `password123` | Faculty |
| `anitha`   | `password123` | Faculty |

---

## 🗄️ Database Schema

The system automatically creates and manages the following tables:

| Table         | Description                                        |
| :------------ | :------------------------------------------------- |
| `departments` | Academic departments (CSE, IT, ECE, etc.)          |
| `faculty`     | Faculty member profiles                            |
| `students`    | Student enrollment records                         |
| `subjects`    | Course subjects with year/semester mapping         |
| `attendance`  | Daily attendance logs per student/period/subject   |
| `reports`     | Generated report metadata                          |
| `login`       | User authentication credentials with role mapping  |

---

## 📦 Build & Package

To create an executable JAR file:

```bash
mvn clean package
```

The packaged JAR will be available at `target/attendance-system-1.0.0.jar`.

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/new-feature`)
3. Commit your changes (`git commit -m 'Add new feature'`)
4. Push to the branch (`git push origin feature/new-feature`)
5. Open a Pull Request

---

## 📜 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

---

## 👤 Author

**Mahi Selvakumar**
- GitHub: [@mahiselvakumar121315-dev](https://github.com/mahiselvakumar121315-dev)
