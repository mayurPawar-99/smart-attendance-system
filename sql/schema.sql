-- =============================================
--  Smart Attendance System - MySQL Schema
--  Run this file ONCE to initialize the database
-- =============================================

-- 1. Create and select the database
CREATE DATABASE IF NOT EXISTS smart_attendance
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smart_attendance;

-- =============================================
--  TABLE: admins
-- =============================================
CREATE TABLE IF NOT EXISTS admins (
    id         BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    full_name  VARCHAR(100),
    email      VARCHAR(100),
    role       VARCHAR(50)  NOT NULL DEFAULT 'ROLE_ADMIN',
    is_active  TINYINT(1)   NOT NULL DEFAULT 1,
    INDEX idx_admin_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
--  TABLE: students
-- =============================================
CREATE TABLE IF NOT EXISTS students (
    id              BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100)  NOT NULL,
    roll_number     VARCHAR(50)   NOT NULL UNIQUE,
    email           VARCHAR(100),
    department      VARCHAR(100),
    face_data_path  VARCHAR(500),
    face_encoding   TEXT,
    is_active       TINYINT(1)    NOT NULL DEFAULT 1,
    registered_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_student_roll   (roll_number),
    INDEX idx_student_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
--  TABLE: attendance
-- =============================================
CREATE TABLE IF NOT EXISTS attendance (
    id                     BIGINT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    student_id             BIGINT         NOT NULL,
    date                   DATE           NOT NULL,
    status                 ENUM('PRESENT','ABSENT','LATE') NOT NULL DEFAULT 'PRESENT',
    marked_at              DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    recognition_confidence DOUBLE,
    UNIQUE KEY uq_student_date (student_id, date),
    INDEX idx_att_date       (date),
    INDEX idx_att_student    (student_id),
    CONSTRAINT fk_attendance_student
        FOREIGN KEY (student_id) REFERENCES students (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
--  SEED DATA: Default admin account
--  Username: admin | Password: admin123
--  (BCrypt hash of 'admin123')
-- =============================================
INSERT IGNORE INTO admins (username, password, full_name, email, role)
VALUES (
    'admin',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBpwTpyABgtwe2',
    'System Administrator',
    'admin@attendance.com',
    'ROLE_ADMIN'
);

-- =============================================
--  SAMPLE STUDENTS (optional, for testing)
-- =============================================
INSERT IGNORE INTO students (name, roll_number, email, department)
VALUES
    ('Rahul Sharma',    'CS2024001', 'rahul@example.com',   'Computer Science'),
    ('Priya Patel',     'CS2024002', 'priya@example.com',   'Computer Science'),
    ('Arjun Singh',     'IT2024001', 'arjun@example.com',   'Information Technology'),
    ('Neha Gupta',      'IT2024002', 'neha@example.com',    'Information Technology'),
    ('Vikram Kumar',    'EC2024001', 'vikram@example.com',  'Electronics');

-- =============================================
--  USEFUL QUERIES
-- =============================================

-- Get today's attendance with student details:
-- SELECT s.name, s.roll_number, s.department, a.status, a.marked_at
-- FROM attendance a
-- JOIN students s ON s.id = a.student_id
-- WHERE a.date = CURDATE()
-- ORDER BY s.name;

-- Count present students today:
-- SELECT COUNT(*) AS present_today
-- FROM attendance
-- WHERE date = CURDATE() AND status = 'PRESENT';

-- Get attendance percentage for a student:
-- SELECT s.name,
--        COUNT(a.id) AS total_days,
--        SUM(a.status = 'PRESENT') AS present_days,
--        ROUND(SUM(a.status = 'PRESENT') * 100.0 / COUNT(a.id), 1) AS percentage
-- FROM students s
-- LEFT JOIN attendance a ON a.student_id = s.id
-- WHERE s.id = 1
-- GROUP BY s.id;

-- Get attendance summary by date range:
-- SELECT a.date,
--        COUNT(*) AS total,
--        SUM(a.status = 'PRESENT') AS present,
--        SUM(a.status = 'ABSENT')  AS absent
-- FROM attendance a
-- WHERE a.date BETWEEN '2024-01-01' AND '2024-12-31'
-- GROUP BY a.date
-- ORDER BY a.date DESC;
