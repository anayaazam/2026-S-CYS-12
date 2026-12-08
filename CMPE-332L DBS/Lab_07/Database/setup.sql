-- Lab 07 schema + sample data (MySQL / MariaDB).
-- Safe to re-run: tables are only created if missing and rows use INSERT IGNORE.

CREATE TABLE IF NOT EXISTS Products (
    ProductID       INT            NOT NULL AUTO_INCREMENT PRIMARY KEY,
    ProductName     VARCHAR(80)    NOT NULL,
    QuantityPerUnit VARCHAR(40)    NOT NULL,
    UnitPrice       DECIMAL(10, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS Employees (
    EmployeeID INT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    FirstName  VARCHAR(40) NOT NULL,
    LastName   VARCHAR(40) NOT NULL,
    Title      VARCHAR(60) NOT NULL,
    HireDate   DATE        NOT NULL
);

CREATE TABLE IF NOT EXISTS Orders (
    OrderID   INT         NOT NULL PRIMARY KEY,
    OrderDate DATETIME    NOT NULL,
    Region    VARCHAR(30) NOT NULL
);

INSERT IGNORE INTO Products (ProductID, ProductName, QuantityPerUnit, UnitPrice) VALUES
    (1,  'Green Tea',              '10 boxes x 20 bags',  18.00),
    (2,  'Arabica Coffee Beans',   '12 - 500 g bags',     46.50),
    (3,  'Basmati Rice',           '24 - 1 kg packs',     32.75),
    (4,  'Mango Chutney',          '12 - 340 g jars',     21.35),
    (5,  'Olive Oil',              '6 - 750 ml bottles',  38.00),
    (6,  'Dark Chocolate Bar',     '30 - 100 g bars',     12.49),
    (7,  'Sparkling Water',        '24 - 330 ml cans',     9.99),
    (8,  'Honey',                  '12 - 500 g jars',     27.80),
    (9,  'Pasta Penne',            '20 - 500 g packs',    15.25),
    (10, 'Spiced Almonds',         '16 - 200 g bags',     24.00),
    (11, 'Tomato Sauce',           '12 - 680 g jars',     14.60),
    (12, 'Maple Syrup',            '6 - 1 l bottles',     55.00);

INSERT IGNORE INTO Employees (EmployeeID, FirstName, LastName, Title, HireDate) VALUES
    (1, 'Sara',    'Khan',     'Sales Representative',     '2018-04-02'),
    (2, 'Daniel',  'Brooks',   'Vice President, Sales',    '2016-08-15'),
    (3, 'Ayesha',  'Malik',    'Sales Representative',     '2019-01-07'),
    (4, 'Omar',    'Siddiqui', 'Sales Manager',            '2017-11-20'),
    (5, 'Emily',   'Turner',   'Inside Sales Coordinator', '2021-03-01'),
    (6, 'Hamza',   'Raza',     'Sales Representative',     '2022-06-13'),
    (7, 'Laura',   'Chen',     'Sales Representative',     '2023-02-27'),
    (8, 'Bilal',   'Ahmed',    'Inside Sales Coordinator', '2024-09-09'),
    (9, 'Fatima',  'Noor',     'Sales Manager',            '2020-10-05');

INSERT IGNORE INTO Orders (OrderID, OrderDate, Region) VALUES
    (10248, '2025-01-04 09:15:00', 'North'),
    (10249, '2025-01-05 11:40:00', 'South'),
    (10250, '2025-01-08 14:05:00', 'East'),
    (10251, '2025-01-09 10:30:00', 'West'),
    (10252, '2025-01-12 16:20:00', 'North'),
    (10253, '2025-01-15 08:55:00', 'Central'),
    (10254, '2025-01-18 13:10:00', 'South'),
    (10255, '2025-01-21 15:45:00', 'East'),
    (10256, '2025-01-24 09:00:00', 'North'),
    (10257, '2025-01-27 12:25:00', 'West'),
    (10258, '2025-02-02 10:10:00', 'Central'),
    (10259, '2025-02-05 17:35:00', 'East'),
    (10260, '2025-02-09 11:05:00', 'South'),
    (10261, '2025-02-12 14:50:00', 'North'),
    (10262, '2025-02-16 09:40:00', 'West'),
    (10263, '2025-02-20 13:30:00', 'East'),
    (10264, '2025-02-24 16:00:00', 'Central'),
    (10265, '2025-03-01 10:45:00', 'North'),
    (10266, '2025-03-04 12:15:00', 'South'),
    (10267, '2025-03-08 15:20:00', 'East');
