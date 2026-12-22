using System.ComponentModel.DataAnnotations;
using Microsoft.AspNetCore.Mvc.Rendering;

namespace TestDBCRUD.Models
{
    public class Student
    {
        [Display(Name = "Student ID")]
        public int StudentId { get; set; }

        [Required(ErrorMessage = "Student Name is required.")]
        [StringLength(100)]
        [Display(Name = "Student Name")]
        public string StudentName { get; set; } = string.Empty;

        [Required(ErrorMessage = "Email is required.")]
        [EmailAddress(ErrorMessage = "Please enter a valid email address.")]
        [StringLength(100)]
        public string Email { get; set; } = string.Empty;

        [Required(ErrorMessage = "Mobile number is required.")]
        [RegularExpression(@"^\d{10,15}$", ErrorMessage = "Enter a valid 10 to 15 digit mobile number.")]
        [StringLength(15)]
        public string Mobile { get; set; } = string.Empty;

        [Required(ErrorMessage = "Please select a course.")]
        [StringLength(50)]
        public string Course { get; set; } = string.Empty;

        [Required(ErrorMessage = "Please select a gender.")]
        [StringLength(10)]
        public string Gender { get; set; } = string.Empty;

        public static IEnumerable<SelectListItem> CourseOptions => new List<SelectListItem>
        {
            new("PG-DAC", "PG-DAC"),
            new("PG-DBDA", "PG-DBDA"),
            new("PG-DESD", "PG-DESD"),
            new("PG-DITISS", "PG-DITISS"),
            new("PG-DMC", "PG-DMC"),
            new("MCA", "MCA"),
            new("B.Tech", "B.Tech")
        };
    }
}