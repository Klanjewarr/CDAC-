-- Run in Kanchan26_DB. Seed only tables created by this run.
SET NOCOUNT ON;
SET XACT_ABORT ON;
IF DB_NAME() <> N'Kanchan26_DB'
    THROW 50000, 'Select Kanchan26_DB before running this script.', 1;

BEGIN TRY
    BEGIN TRANSACTION;

    -- EntityFramework/Migrations/20261223052321_InitialCreate.cs
    IF OBJECT_ID(N'dbo.EF_Departments', N'U') IS NULL
    BEGIN
        CREATE TABLE dbo.EF_Departments (
            DepartmentId int IDENTITY(1,1) CONSTRAINT PK_EF_Departments PRIMARY KEY,
            DepartmentName nvarchar(60) NOT NULL
        );
        CREATE UNIQUE INDEX IX_EF_Departments_DepartmentName
            ON dbo.EF_Departments(DepartmentName);
        INSERT dbo.EF_Departments (DepartmentName) VALUES
            (N'Computer Science'), (N'Information Technology'), (N'Electronics'),
            (N'Mechanical Engineering'), (N'Civil Engineering');
    END;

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

        -- Use real department keys even if a previous table used different IDs.
        ;WITH departments AS (
            SELECT DepartmentId, ROW_NUMBER() OVER (ORDER BY DepartmentId) AS rn,
                   COUNT(*) OVER () AS total FROM dbo.EF_Departments
        )
        INSERT dbo.EF_Students (Name, Age, Email, Fees, DepartmentId)
        SELECT s.Name, s.Age, s.Email, s.Fees, d.DepartmentId
        FROM (VALUES
            (0,N'Asha Patil',22,N'asha.patil@example.com',25000),
            (1,N'Rohan Joshi',23,N'rohan.joshi@example.com',27000),
            (2,N'Sara Khan',21,N'sara.khan@example.com',24000),
            (3,N'Aditya Rao',24,N'aditya.rao@example.com',26000),
            (4,N'Neha Shah',22,N'neha.shah@example.com',23000),
            (5,N'Viraj Kulkarni',23,N'viraj.k@example.com',25500),
            (6,N'Priya Nair',21,N'priya.nair@example.com',27500),
            (7,N'Kabir Singh',22,N'kabir.singh@example.com',24500),
            (8,N'Isha Jain',24,N'isha.jain@example.com',26500),
            (9,N'Om Desai',23,N'om.desai@example.com',23500)
        ) s(n,Name,Age,Email,Fees)
        JOIN departments d ON d.rn = 1 + s.n % d.total;
        IF @@ROWCOUNT <> 10 THROW 50001, 'Department data is required.', 1;
    END;

    -- MiniAmazon/Models/Product.cs and wwwroot/images
    IF OBJECT_ID(N'dbo.Products', N'U') IS NULL
    BEGIN
        CREATE TABLE dbo.Products (
            ProductId int IDENTITY(1,1) CONSTRAINT PK_Products PRIMARY KEY,
            ProductName nvarchar(100) NOT NULL,
            Category nvarchar(50) NOT NULL,
            Description nvarchar(max) NOT NULL,
            Price decimal(10,2) NOT NULL,
            ImagePath nvarchar(255) NULL,
            Quantity int NOT NULL,
            IsActive bit NOT NULL DEFAULT (1)
        );
        INSERT dbo.Products (ProductName, Category, Description, Price, ImagePath, Quantity, IsActive) VALUES
            (N'Wireless Headphones',N'Electronics',N'Over-ear headphones with a built-in microphone.',1499,N'/images/headphones.jpg',18,1),
            (N'Java Programming',N'Books',N'Practice Java with examples and short exercises.',499,N'/images/book.jpg',32,1),
            (N'Running Shoes',N'Fashion',N'Lightweight trainers with breathable mesh uppers.',1999,N'/images/shoes.jpg',12,1),
            (N'Water Bottle',N'Home',N'Reusable one-litre bottle with a screw cap.',349,N'/images/bottel.jpg',40,1);
    END;

    COMMIT;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK;
    THROW;
END CATCH;

SELECT N'EF_Departments' AS TableName, COUNT(*) AS TotalRows FROM dbo.EF_Departments
UNION ALL SELECT N'EF_Students', COUNT(*) FROM dbo.EF_Students
UNION ALL SELECT N'Products', COUNT(*) FROM dbo.Products;
