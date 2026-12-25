using System.ComponentModel.DataAnnotations;

namespace StudentApi.Model;

public class CreateStudentRequest
{
    [Required, StringLength(60, MinimumLength = 2)]
    public string Name { get; set; } = "";

    [Range(16, 60)]
    public int Age { get; set; }

    [Required, EmailAddress, StringLength(120)]
    public string Email { get; set; } = "";

    [Range(typeof(decimal), "0", "500000")]
    public decimal Fees { get; set; }

    [Range(1, int.MaxValue)]
    public int DepartmentId { get; set; }
}
