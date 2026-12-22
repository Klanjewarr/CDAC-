-- Run this script in SQL Server Management Studio (SSMS)
-- against your Kanchan26_DB database on 10.0.0.6,1433.

USE Kanchan26_DB;
GO

IF OBJECT_ID('dbo.Users', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.Users
    (
        LoginId  VARCHAR(50)  NOT NULL PRIMARY KEY,
        Username VARCHAR(50)  NOT NULL,
        Password VARCHAR(100) NOT NULL
    );

    INSERT INTO dbo.Users (LoginId, Username, Password)
    VALUES
        ('101', 'admin', 'admin123'),
        ('102', 'staff', 'staff123');
END
GO

IF OBJECT_ID('dbo.Student', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.Student
    (
        StudentId   INT IDENTITY(1,1) PRIMARY KEY,
        StudentName VARCHAR(100) NOT NULL,
        Email       VARCHAR(100) NOT NULL,
        Mobile      VARCHAR(15)  NOT NULL,
        Course      VARCHAR(50)  NOT NULL,
        Gender      VARCHAR(10)  NOT NULL
    );

    INSERT INTO dbo.Student (StudentName, Email, Mobile, Course, Gender)
    VALUES
        ('Aarav Sharma', 'aarav.sharma@example.com', '9876543210', 'PG-DAC', 'Male'),
        ('Priya Nair',   'priya.nair@example.com',   '9823456789', 'PG-DBDA', 'Female'),
        ('Rohan Verma',  'rohan.verma@example.com',  '9765432109', 'PG-DESD', 'Male');
END
GO
