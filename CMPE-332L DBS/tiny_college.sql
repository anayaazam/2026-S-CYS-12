-- Tiny College database (MySQL / MariaDB)
-- Built from the completed Tiny College ERD (Figure 4.36)

DROP DATABASE IF EXISTS tiny_college;
CREATE DATABASE tiny_college;
USE tiny_college;

-- ============================================================
-- TABLES
-- SCHOOL, DEPARTMENT and PROFESSOR reference each other, so their
-- circular foreign keys are added with ALTER TABLE after all tables exist.
-- ============================================================

CREATE TABLE SCHOOL (
    SCHOOL_CODE  VARCHAR(10)  PRIMARY KEY,
    SCHOOL_NAME  VARCHAR(60)  NOT NULL,
    PROF_NUM     INT          UNIQUE          -- dean (1:1 "is dean of")
);

CREATE TABLE DEPARTMENT (
    DEPT_CODE    VARCHAR(10)  PRIMARY KEY,
    DEPT_NAME    VARCHAR(60)  NOT NULL,
    SCHOOL_CODE  VARCHAR(10)  NOT NULL,
    PROF_NUM     INT          UNIQUE          -- chair (1:1 "chairs")
);

CREATE TABLE PROFESSOR (
    PROF_NUM        INT          PRIMARY KEY,
    DEPT_CODE       VARCHAR(10)  NOT NULL,
    PROF_SPECIALTY  VARCHAR(40),
    PROF_RANK       VARCHAR(30),
    PROF_LNAME      VARCHAR(30)  NOT NULL,
    PROF_FNAME      VARCHAR(30)  NOT NULL,
    PROF_INITIAL    CHAR(1),
    PROF_EMAIL      VARCHAR(60)
);

CREATE TABLE COURSE (
    CRS_CODE         VARCHAR(10)  PRIMARY KEY,
    DEPT_CODE        VARCHAR(10)  NOT NULL,
    CRS_TITLE        VARCHAR(60)  NOT NULL,
    CRS_DESCRIPTION  VARCHAR(200),
    CRS_CREDITS      INT          NOT NULL,
    FOREIGN KEY (DEPT_CODE) REFERENCES DEPARTMENT (DEPT_CODE)
);

CREATE TABLE BUILDING (
    BLDG_CODE      VARCHAR(10)  PRIMARY KEY,
    BLDG_NAME      VARCHAR(40)  NOT NULL,
    BLDG_LOCATION  VARCHAR(60)
);

CREATE TABLE ROOM (
    ROOM_CODE  VARCHAR(10)  PRIMARY KEY,
    ROOM_TYPE  VARCHAR(30),
    BLDG_CODE  VARCHAR(10)  NOT NULL,
    FOREIGN KEY (BLDG_CODE) REFERENCES BUILDING (BLDG_CODE)
);

CREATE TABLE CLASS (
    CLASS_CODE     INT          PRIMARY KEY,
    CLASS_SECTION  INT          NOT NULL,
    CLASS_TIME     VARCHAR(30),
    CRS_CODE       VARCHAR(10)  NOT NULL,
    PROF_NUM       INT          NOT NULL,
    ROOM_CODE      VARCHAR(10)  NOT NULL,
    FOREIGN KEY (CRS_CODE)  REFERENCES COURSE (CRS_CODE),
    FOREIGN KEY (PROF_NUM)  REFERENCES PROFESSOR (PROF_NUM),
    FOREIGN KEY (ROOM_CODE) REFERENCES ROOM (ROOM_CODE)
);

CREATE TABLE STUDENT (
    STU_NUM      INT          PRIMARY KEY,
    DEPT_CODE    VARCHAR(10)  NOT NULL,       -- major
    STU_LNAME    VARCHAR(30)  NOT NULL,
    STU_FNAME    VARCHAR(30)  NOT NULL,
    STU_INITIAL  CHAR(1),
    STU_EMAIL    VARCHAR(60),
    PROF_NUM     INT,                         -- advisor
    FOREIGN KEY (DEPT_CODE) REFERENCES DEPARTMENT (DEPT_CODE),
    FOREIGN KEY (PROF_NUM)  REFERENCES PROFESSOR (PROF_NUM)
);

-- Composite entity for the M:N "STUDENT enrolls in CLASS"
CREATE TABLE ENROLL (
    CLASS_CODE    INT   NOT NULL,
    STU_NUM       INT   NOT NULL,
    ENROLL_DATE   DATE  NOT NULL,
    ENROLL_GRADE  VARCHAR(2),
    PRIMARY KEY (CLASS_CODE, STU_NUM),
    FOREIGN KEY (CLASS_CODE) REFERENCES CLASS (CLASS_CODE),
    FOREIGN KEY (STU_NUM)    REFERENCES STUDENT (STU_NUM)
);

-- Circular foreign keys
ALTER TABLE SCHOOL
    ADD CONSTRAINT fk_school_dean
    FOREIGN KEY (PROF_NUM) REFERENCES PROFESSOR (PROF_NUM);

ALTER TABLE DEPARTMENT
    ADD CONSTRAINT fk_dept_school
    FOREIGN KEY (SCHOOL_CODE) REFERENCES SCHOOL (SCHOOL_CODE);

ALTER TABLE DEPARTMENT
    ADD CONSTRAINT fk_dept_chair
    FOREIGN KEY (PROF_NUM) REFERENCES PROFESSOR (PROF_NUM);

ALTER TABLE PROFESSOR
    ADD CONSTRAINT fk_prof_dept
    FOREIGN KEY (DEPT_CODE) REFERENCES DEPARTMENT (DEPT_CODE);

-- ============================================================
-- SAMPLE DATA
-- Order matters: deans and chairs are set after professors exist.
-- ============================================================

INSERT INTO SCHOOL (SCHOOL_CODE, SCHOOL_NAME, PROF_NUM) VALUES
('BUS', 'School of Business Administration', NULL),
('ASC', 'School of Arts and Sciences', NULL);

INSERT INTO DEPARTMENT (DEPT_CODE, DEPT_NAME, SCHOOL_CODE, PROF_NUM) VALUES
('ACCT', 'Accounting', 'BUS', NULL),
('CIS',  'Computer Information Systems', 'BUS', NULL),
('MATH', 'Mathematics', 'ASC', NULL),
('ENG',  'English', 'ASC', NULL);

INSERT INTO PROFESSOR
(PROF_NUM, DEPT_CODE, PROF_SPECIALTY, PROF_RANK, PROF_LNAME, PROF_FNAME, PROF_INITIAL, PROF_EMAIL) VALUES
(100, 'ACCT', 'Auditing',        'Professor',           'Whitfield', 'Daniel', 'R',  'dwhitfield@tinycollege.edu'),
(101, 'ACCT', 'Tax Accounting',  'Associate Professor', 'Reyes',     'Maria',  'L',  'mreyes@tinycollege.edu'),
(102, 'CIS',  'Databases',       'Professor',           'Chen',      'Wei',    NULL, 'wchen@tinycollege.edu'),
(103, 'CIS',  'Networking',      'Assistant Professor', 'Okafor',    'Ngozi',  'A',  'nokafor@tinycollege.edu'),
(104, 'MATH', 'Statistics',      'Professor',           'Hartman',   'Elise',  'J',  'ehartman@tinycollege.edu'),
(105, 'MATH', 'Algebra',         'Associate Professor', 'Nair',      'Arjun',  'K',  'anair@tinycollege.edu'),
(106, 'ENG',  'Literature',      'Professor',           'Brooks',    'Tessa',  'M',  'tbrooks@tinycollege.edu');

-- Deans (1:1 with school)
UPDATE SCHOOL SET PROF_NUM = 100 WHERE SCHOOL_CODE = 'BUS';
UPDATE SCHOOL SET PROF_NUM = 104 WHERE SCHOOL_CODE = 'ASC';

-- Chairs (1:1 with department)
UPDATE DEPARTMENT SET PROF_NUM = 101 WHERE DEPT_CODE = 'ACCT';
UPDATE DEPARTMENT SET PROF_NUM = 102 WHERE DEPT_CODE = 'CIS';
UPDATE DEPARTMENT SET PROF_NUM = 105 WHERE DEPT_CODE = 'MATH';
UPDATE DEPARTMENT SET PROF_NUM = 106 WHERE DEPT_CODE = 'ENG';

INSERT INTO COURSE (CRS_CODE, DEPT_CODE, CRS_TITLE, CRS_DESCRIPTION, CRS_CREDITS) VALUES
('ACCT-211', 'ACCT', 'Accounting I',            'Introduction to financial accounting', 3),
('ACCT-212', 'ACCT', 'Accounting II',           'Managerial accounting basics', 3),
('CIS-220',  'CIS',  'Introduction to Databases', 'Relational model, ER design and SQL', 4),
('CIS-420',  'CIS',  'Computer Networks',       'Protocols, routing and network security', 4),
('MATH-111', 'MATH', 'Introductory Statistics', 'Descriptive statistics and probability', 3),
('MATH-243', 'MATH', 'Calculus I',              'Limits, derivatives and integrals', 4),
('ENG-114',  'ENG',  'English Composition',     'Academic writing and research', 3);

INSERT INTO BUILDING (BLDG_CODE, BLDG_NAME, BLDG_LOCATION) VALUES
('BH', 'Business Hall',   'North Campus'),
('SC', 'Science Center',  'East Campus');

INSERT INTO ROOM (ROOM_CODE, ROOM_TYPE, BLDG_CODE) VALUES
('BH-104', 'Classroom',    'BH'),
('BH-220', 'Computer Lab', 'BH'),
('SC-301', 'Classroom',    'SC'),
('SC-115', 'Lecture Hall', 'SC');

INSERT INTO CLASS (CLASS_CODE, CLASS_SECTION, CLASS_TIME, CRS_CODE, PROF_NUM, ROOM_CODE) VALUES
(10010, 1, 'MWF 08:00-08:50', 'ACCT-211', 101, 'BH-104'),
(10011, 2, 'MWF 09:00-09:50', 'ACCT-211', 101, 'BH-104'),
(10012, 1, 'TTh 10:30-11:45', 'ACCT-212', 100, 'BH-104'),
(10013, 1, 'MWF 10:00-10:50', 'CIS-220',  102, 'BH-220'),
(10014, 2, 'TTh 13:00-14:15', 'CIS-220',  102, 'BH-220'),
(10015, 1, 'TTh 09:00-10:15', 'CIS-420',  103, 'BH-220'),
(10016, 1, 'MWF 11:00-11:50', 'MATH-111', 104, 'SC-301'),
(10017, 1, 'TTh 14:30-15:45', 'MATH-243', 105, 'SC-301'),
(10018, 1, 'MWF 13:00-13:50', 'ENG-114',  106, 'SC-115');

INSERT INTO STUDENT (STU_NUM, DEPT_CODE, STU_LNAME, STU_FNAME, STU_INITIAL, STU_EMAIL, PROF_NUM) VALUES
(1001, 'ACCT', 'Kim',    'Soo-Jin', 'H',  'skim@student.tinycollege.edu',    101),
(1002, 'CIS',  'Singh',  'Priya',   NULL, 'psingh@student.tinycollege.edu',  102),
(1003, 'CIS',  'Garcia', 'Mateo',   'J',  'mgarcia@student.tinycollege.edu', 103),
(1004, 'ACCT', 'Nguyen', 'Linh',    'T',  'lnguyen@student.tinycollege.edu', 100),
(1005, 'MATH', 'Okoye',  'Chidi',   NULL, 'cokoye@student.tinycollege.edu',  105),
(1006, 'MATH', 'Patel',  'Anika',   'S',  'apatel@student.tinycollege.edu',  104),
(1007, 'ENG',  'Lopez',  'Sofia',   'R',  'slopez@student.tinycollege.edu',  106),
(1008, 'CIS',  'Rossi',  'Luca',    'D',  'lrossi@student.tinycollege.edu',  102);

INSERT INTO ENROLL (CLASS_CODE, STU_NUM, ENROLL_DATE, ENROLL_GRADE) VALUES
(10010, 1001, '2026-08-24', 'A'),
(10012, 1001, '2026-08-24', 'B+'),
(10018, 1001, '2026-08-25', 'A-'),
(10011, 1004, '2026-08-24', 'B'),
(10012, 1004, '2026-08-24', 'B'),
(10013, 1002, '2026-08-25', 'A'),
(10015, 1002, '2026-08-25', NULL),
(10014, 1003, '2026-08-26', 'C+'),
(10015, 1003, '2026-08-26', NULL),
(10013, 1008, '2026-08-26', 'B+'),
(10016, 1005, '2026-08-27', 'A'),
(10017, 1005, '2026-08-27', NULL),
(10016, 1006, '2026-08-27', 'B'),
(10018, 1007, '2026-08-28', 'A');

-- ============================================================
-- QUICK CHECKS (optional)
-- ============================================================

-- Students with their major and advisor
-- SELECT s.STU_NUM, s.STU_LNAME, d.DEPT_NAME, p.PROF_LNAME AS ADVISOR
-- FROM STUDENT s
-- JOIN DEPARTMENT d ON s.DEPT_CODE = d.DEPT_CODE
-- JOIN PROFESSOR p ON s.PROF_NUM = p.PROF_NUM;

-- Class schedule
-- SELECT cl.CLASS_CODE, c.CRS_TITLE, cl.CLASS_SECTION, cl.CLASS_TIME,
--        p.PROF_LNAME, cl.ROOM_CODE
-- FROM CLASS cl
-- JOIN COURSE c ON cl.CRS_CODE = c.CRS_CODE
-- JOIN PROFESSOR p ON cl.PROF_NUM = p.PROF_NUM;
