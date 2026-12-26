using System.ComponentModel.DataAnnotations;
using System.Globalization;

namespace StudentApp.Models;

public record Department(int DepartmentId, string DepartmentName, int StudentCount);
public record Student(int StudentId, string Name, string Email, int Age, decimal Fees, int DepartmentId);
public record Dashboard(Student[] Students, Department[] Departments)
{
    public string Money(decimal amount) => amount.ToString("C2", CultureInfo.GetCultureInfo("en-IN"));
}

public class StudentForm
{
    [Required, StringLength(60, MinimumLength = 2)]
    public string Name { get; set; } = "";
    [Required, EmailAddress, StringLength(120)]
    public string Email { get; set; } = "";
    [Required, Range(16, 60)]
    public int? Age { get; set; }
    [Required, Range(typeof(decimal), "0", "500000")]
    public decimal? Fees { get; set; }
    [Required, Display(Name = "Department")]
    public int? DepartmentId { get; set; }
    [System.Text.Json.Serialization.JsonIgnore]
    public Department[] Departments { get; set; } = [];
}
