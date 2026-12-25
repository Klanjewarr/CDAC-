SET XACT_ABORT ON;
BEGIN TRANSACTION;
IF OBJECT_ID(N'dbo.EF_Students', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.EF_Students (
        StudentId int IDENTITY(1,1) CONSTRAINT PK_EF_Students PRIMARY KEY,
        Name nvarchar(60) NOT NULL,
        Age int NOT NULL,
        Email nvarchar(120) NOT NULL,
        Fees decimal(10,2) NOT NULL,
        DepartmentId int NOT NULL,
        CONSTRAINT FK_EF_Students_EF_Departments_DepartmentId
            FOREIGN KEY (DepartmentId) REFERENCES dbo.EF_Departments(DepartmentId)
    );
    CREATE INDEX IX_EF_Students_DepartmentId ON dbo.EF_Students(DepartmentId);
END;
COMMIT;
