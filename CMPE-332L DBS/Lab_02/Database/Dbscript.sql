CREATE DATABASE IF NOT EXISTS lab_02;
USE lab_02;

CREATE TABLE IF NOT EXISTS Student (
    RegistrationNumber VARCHAR(15) PRIMARY KEY,
    Name VARCHAR(100) NOT NULL,
    Department VARCHAR(50) NOT NULL,
    Session INT NOT NULL,
    Address VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS Course (
    Course_ID VARCHAR(10) PRIMARY KEY,
    Course_Name VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS Enrollments (
    StudentRegNo VARCHAR(15),
    Course_ID VARCHAR(10),
    FOREIGN KEY (StudentRegNo) REFERENCES Student(RegistrationNumber),
    FOREIGN KEY (Course_ID) REFERENCES Course(Course_ID)
);

CREATE TABLE IF NOT EXISTS Attendance (
    StudentRegNo VARCHAR(15),
    Course_ID VARCHAR(10),
    TimeStamp DATETIME NOT NULL,
    Status BOOLEAN NOT NULL,
    FOREIGN KEY (StudentRegNo) REFERENCES Student(RegistrationNumber),
    FOREIGN KEY (Course_ID) REFERENCES Course(Course_ID)
);


INSERT IGNORE INTO Student (RegistrationNumber, Name, Department, Session, Address) VALUES
    ('2024-CE-01', 'Ali Raza',      'Computer Engineering', 2024, 'Model Town, Lahore'),
    ('2024-CE-02', 'Ayesha Khan',   'Computer Engineering', 2024, 'Johar Town, Lahore'),
    ('2024-CE-03', 'Hamza Tariq',   'Computer Engineering', 2024, 'Gulberg, Lahore'),
    ('2024-CE-04', 'Fatima Noor',   'Computer Engineering', 2024, 'DHA, Lahore'),
    ('2024-EE-01', 'Usman Ahmed',   'Electrical Engineering', 2024, 'Shadman, Lahore');

INSERT IGNORE INTO Course (Course_ID, Course_Name) VALUES
    ('CMPE-341', 'Database Systems'),
    ('CMPE-321', 'Computer Networks'),
    ('MATH-201', 'Linear Algebra');


INSERT INTO Enrollments (StudentRegNo, Course_ID)
SELECT seed.StudentRegNo, seed.Course_ID
FROM (
    SELECT '2024-CE-01' AS StudentRegNo, 'CMPE-341' AS Course_ID
    UNION ALL SELECT '2024-CE-02', 'CMPE-341'
    UNION ALL SELECT '2024-CE-03', 'CMPE-341'
    UNION ALL SELECT '2024-CE-04', 'CMPE-341'
    UNION ALL SELECT '2024-CE-01', 'CMPE-321'
    UNION ALL SELECT '2024-CE-02', 'CMPE-321'
    UNION ALL SELECT '2024-EE-01', 'MATH-201'
) AS seed
WHERE NOT EXISTS (
    SELECT 1 FROM Enrollments e
    WHERE e.StudentRegNo = seed.StudentRegNo AND e.Course_ID = seed.Course_ID
);
