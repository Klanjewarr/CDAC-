# EF Core 9 Student Management - Practical Sample

A beginner-friendly ASP.NET Core MVC 9 project demonstrating Entity Framework Core with SQL Server.

## Features covered

- Code First approach
- `DbContext` and `DbSet`
- Data Annotations: `Required`, `StringLength`, `Range`, `EmailAddress`, `Key`, `ForeignKey`, `Table`, `Column`
- Fluent API: table, key, column, index and relationship configuration
- One-to-many relationship: Department -> Students
- Database migrations
- CRUD: Create, Read, Update and Delete
- LINQ queries, `Include`, `AsNoTracking`
- MVC validation and anti-forgery token

## Requirements

- Visual Studio 2022 with ASP.NET and web development workload
- .NET 9 SDK
- SQL Server / SQL Server Express / LocalDB
- EF Core command-line or Package Manager Console tools

## 1. Open the project

Open `EFCore9_StudentManagement.csproj` in Visual Studio.

Restore NuGet packages.

## 2. Configure SQL Server

Edit `appsettings.json` and change `DefaultConnection` to your SQL Server instance.

Default example:

```text
Server=.;Database=EFCoreStudentDB;Trusted_Connection=True;TrustServerCertificate=True;MultipleActiveResultSets=true
```

For LocalDB, try:

```text
Server=(localdb)\\MSSQLLocalDB;Database=EFCoreStudentDB;Trusted_Connection=True;TrustServerCertificate=True
```

## 3. Create the database using migrations

Open Package Manager Console and ensure the Default project is this project.

```powershell
Add-Migration InitialCreate
Update-Database
```

Or use the .NET CLI from the project folder:

```bash
dotnet tool install --global dotnet-ef --version 9.0.0
dotnet ef migrations add InitialCreate
dotnet ef database update
```

The migration creates `Departments` and `Students` tables.

## 4. Run the application

Press F5 in Visual Studio or run:

```bash
dotnet run
```

Open the displayed local URL. The default page is the Students list.

## 5. Try the application

1. Open Departments and add `Computer Science`.
2. Add another department such as `Information Technology`.
3. Open Students and add a student, selecting a department.
4. Edit a student.
5. Search by student name or email.
6. Delete a student.

## 6. Practice a second migration

Add this property to `Student.cs`:

```csharp
[StringLength(15)]
public string? MobileNo { get; set; }
```

Then run:

```powershell
Add-Migration AddStudentMobileNo
Update-Database
```

Inspect the new migration file. It should contain an `AddColumn` operation. Refresh the Students table in SQL Server Object Explorer.

## Important teaching notes

- `Add-Migration` generates migration code; it does not update the database.
- `Update-Database` applies pending migrations to the configured database.
- The `__EFMigrationsHistory` table records applied migrations.
- Review generated migration code before applying it, especially for production databases.
- The sample uses a local development connection string. Do not store production secrets in source control.
- Package references use EF Core 9.0.0 as a consistent baseline. In a real project, use the latest compatible 9.0.x patch version for all EF Core packages.
