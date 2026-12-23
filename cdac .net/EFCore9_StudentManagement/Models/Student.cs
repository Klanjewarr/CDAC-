using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace EFCore9_StudentManagement.Models;

[Table("Students")]
public class Student
{
    [Key]
    public int StudentId { get; set; }

    [Required(ErrorMessage = "Please enter student name.")]
    [StringLength(60, MinimumLength = 2)]
    public string Name { get; set; } = string.Empty;

    [Range(16, 60, ErrorMessage = "Age must be between 16 and 60.")]
    public int Age { get; set; }

    [Required]
    [EmailAddress]
    [StringLength(120)]
    public string Email { get; set; } = string.Empty;

    [Range(typeof(decimal), "0", "500000")]
    [Column(TypeName = "decimal(10,2)")]
    public decimal Fees { get; set; }

    [Required(ErrorMessage = "Please select a department.")]
    public int DepartmentId { get; set; }

    [ForeignKey(nameof(DepartmentId))]
    public Department? Department { get; set; }
}
