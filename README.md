# 🎓 Smart Attendance System using Face Recognition

A full-stack web application that marks student attendance automatically using face recognition via a webcam. Built with **Java Spring Boot**, **OpenCV**, **MySQL**, and plain **HTML/CSS/JavaScript**.

---

## 📁 Project Structure

```
smart-attendance-system/
├── pom.xml
├── sql/
│   └── schema.sql                          ← MySQL setup script
└── src/main/
    ├── java/com/attendance/
    │   ├── SmartAttendanceApplication.java  ← Main entry point
    │   ├── config/
    │   │   ├── DataInitializer.java         ← Creates default admin
    │   │   ├── OpenCVConfig.java            ← OpenCV initialization
    │   │   └── SecurityConfig.java          ← Spring Security + JWT
    │   ├── controller/
    │   │   ├── AttendanceController.java    ← Attendance REST APIs
    │   │   ├── AuthController.java          ← Login API
    │   │   ├── GlobalExceptionHandler.java  ← Error handling
    │   │   └── StudentController.java       ← Student REST APIs
    │   ├── dto/
    │   │   └── AttendanceDTOs.java          ← All request/response DTOs
    │   ├── entity/
    │   │   ├── Admin.java
    │   │   ├── Attendance.java
    │   │   └── Student.java
    │   ├── repository/
    │   │   ├── AdminRepository.java
    │   │   ├── AttendanceRepository.java
    │   │   └── StudentRepository.java
    │   ├── security/
    │   │   ├── CustomUserDetailsService.java
    │   │   ├── JwtAuthFilter.java
    │   │   └── JwtUtil.java
    │   └── service/
    │       ├── AttendanceService.java
    │       ├── AuthService.java
    │       ├── FaceRecognitionService.java  ← OpenCV face logic
    │       └── StudentService.java
    └── resources/
        ├── application.properties
        └── static/
            ├── index.html
            ├── login.html
            ├── dashboard.html
            ├── register-student.html
            ├── attendance.html
            ├── view-attendance.html
            ├── css/
            │   └── style.css
            └── js/
                └── app.js
```

---

## ✅ Prerequisites

| Requirement      | Version  | Download                                   |
|------------------|----------|--------------------------------------------|
| Java JDK         | 17+      | https://adoptium.net                       |
| Maven            | 3.8+     | https://maven.apache.org/download.cgi      |
| MySQL Server     | 8.0+     | https://dev.mysql.com/downloads/           |
| Web Browser      | Modern   | Chrome / Firefox / Edge (for webcam)       |

---

## 🚀 Step-by-Step Setup Guide

### Step 1 — Clone / Copy the Project

Place the project in any folder, e.g., `C:\Projects\smart-attendance-system\`

---

### Step 2 — Set Up the MySQL Database

Open **MySQL Workbench** or your MySQL CLI and run:

```sql
source /path/to/smart-attendance-system/sql/schema.sql
```

Or manually:

```sql
CREATE DATABASE smart_attendance;
USE smart_attendance;
-- Then paste and run the contents of sql/schema.sql
```

This creates:
- `admins` table with a default admin (`admin` / `admin123`)
- `students` table
- `attendance` table
- 5 sample students (without face data)

---

### Step 3 — Configure Database Connection

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smart_attendance?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD_HERE
```

Replace `YOUR_MYSQL_PASSWORD_HERE` with your actual MySQL root password.

---

### Step 4 — Download Haar Cascade XML (OpenCV Face Detector)

Download the file from OpenCV's GitHub:

```
https://raw.githubusercontent.com/opencv/opencv/master/data/haarcascades/haarcascade_frontalface_default.xml
```

Place it in the project root directory:
```
smart-attendance-system/haarcascade_frontalface_default.xml
```

> This file is required for face detection to work. Without it, face recognition will be disabled but the rest of the app will still run.

---

### Step 5 — Create the Uploads Directory

```bash
mkdir -p uploads/faces
```

Or on Windows:
```cmd
mkdir uploads\faces
```

---

### Step 6 — Build and Run the Project

```bash
cd smart-attendance-system
mvn clean install
mvn spring-boot:run
```

Or build a JAR and run:
```bash
mvn clean package -DskipTests
java -jar target/smart-attendance-system-1.0.0.jar
```

The server starts on: **http://localhost:8080**

---

## 🖥 Using the Application

### 1. Login
- Open: http://localhost:8080
- Username: `admin`
- Password: `admin123`

### 2. Register Students
- Go to **Register Student** page
- Fill in Name, Roll Number, Department
- Either use the **webcam** to capture a face photo or **upload** an image
- Click **Register Student**
- ✅ Student is saved with face data in the database

### 3. Mark Attendance (Face Recognition)
- Go to **Mark Attendance**
- Allow webcam access in the browser
- Position face within the guide circle
- Click **Scan & Mark Attendance**
- The system compares the webcam frame against stored student faces
- If recognized → attendance is auto-marked in MySQL
- Use **Manual Entry** tab for manual override

### 4. View Records
- Go to **Attendance Records**
- Filter by **Date**, **Date Range**, or **Student**
- Click **Export CSV** to download records
- Delete individual records with the 🗑 button

### 5. Dashboard
- See live stats: Total Students, Present Today, Absent Today, Attendance %
- View today's attendance table at a glance

---

## 🌐 REST API Reference

### Authentication
| Method | Endpoint         | Description       |
|--------|-----------------|-------------------|
| POST   | /api/auth/login | Admin login → JWT |
| GET    | /api/auth/health| Server health check|

### Students
| Method | Endpoint                        | Description              |
|--------|---------------------------------|--------------------------|
| POST   | /api/students/register          | Register new student     |
| POST   | /api/students/{id}/face         | Update face image        |
| GET    | /api/students                   | List all students        |
| GET    | /api/students/{id}              | Get student by ID        |
| GET    | /api/students/roll/{rollNumber} | Get by roll number       |
| DELETE | /api/students/{id}              | Deactivate student       |

### Attendance
| Method | Endpoint                        | Description              |
|--------|---------------------------------|--------------------------|
| POST   | /api/attendance/recognize       | Auto-mark via face scan  |
| POST   | /api/attendance/manual          | Manual attendance entry  |
| GET    | /api/attendance/date?date=...   | Records by date          |
| GET    | /api/attendance/range           | Records by date range    |
| GET    | /api/attendance/student/{id}    | Records by student       |
| GET    | /api/attendance/stats           | Dashboard statistics     |
| DELETE | /api/attendance/{id}            | Delete record            |

### Example API Calls (curl)

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**Get attendance for today (with token):**
```bash
curl http://localhost:8080/api/attendance/date?date=2024-01-15 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Get dashboard stats:**
```bash
curl http://localhost:8080/api/attendance/stats \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## ⚙️ How Face Recognition Works

1. **Registration**: A student's face photo is captured via webcam or uploaded. The image is saved to `uploads/faces/student_{id}/face_{timestamp}.jpg`.

2. **Recognition**: When the webcam scan button is pressed:
   - The browser captures a JPEG frame from the webcam
   - It's sent as a base64 string to the `/api/attendance/recognize` endpoint
   - The backend uses **OpenCV Haar Cascade** to detect the face region
   - The detected face is cropped, resized to 100×100px, and compared against every stored student face using **Template Matching** (`TM_SQDIFF_NORMED`)
   - The student with the lowest normalized difference score (below threshold) is recognized
   - Attendance is marked in MySQL if not already present for today

3. **Threshold**: The default recognition threshold is `0.6`. Lower = stricter. Adjust in `FaceRecognitionService.java`:
   ```java
   private static final double RECOGNITION_THRESHOLD = 0.6;
   ```

> **Note**: For production use, consider integrating a proper face embedding model (e.g., FaceNet, DeepFace, or dlib) for much higher accuracy. The OpenCV template matching approach works well for controlled environments with consistent lighting.

---

## 🔧 Common Issues & Fixes

| Issue | Fix |
|-------|-----|
| `Unable to load OpenCV` | The `openpnp/opencv` Maven artifact auto-loads native libs. Ensure you're using JDK 17. |
| `Camera not accessible` | Use Chrome/Firefox and allow camera permissions. Use HTTPS if deployed remotely. |
| `No face recognized` | Ensure student was registered with a clear, well-lit face photo. Check threshold value. |
| `Database connection error` | Verify MySQL is running and credentials in `application.properties` are correct. |
| `HaarCascade not found` | Download the XML file and place it in the project root (see Step 4). |
| Port 8080 in use | Change `server.port=8080` in `application.properties` to another port. |

---

## 🔒 Security Notes

- Passwords are hashed with **BCrypt** (strength 10)
- All API endpoints (except login) require a valid **JWT Bearer token**
- JWT expires after 24 hours (configurable in `application.properties`)
- File uploads are restricted to 10MB max

---

## 📊 Database Schema Summary

```
admins       → id, username, password, full_name, email, role, is_active
students     → id, name, roll_number, email, department, face_data_path, face_encoding, is_active, registered_at
attendance   → id, student_id (FK), date, status (PRESENT/ABSENT/LATE), marked_at, recognition_confidence
```

---

## 🛠 Tech Stack

| Layer      | Technology                      |
|------------|---------------------------------|
| Backend    | Java 17, Spring Boot 3.2        |
| Security   | Spring Security + JWT (JJWT)    |
| ORM        | Spring Data JPA + Hibernate     |
| Database   | MySQL 8                         |
| Face AI    | OpenCV 4.8 (Haar Cascade)       |
| Build      | Maven 3.8+                      |
| Frontend   | HTML5, CSS3, Vanilla JavaScript |
| Webcam API | MediaDevices / getUserMedia     |

---

## 📝 License

This project is for educational/academic purposes.
