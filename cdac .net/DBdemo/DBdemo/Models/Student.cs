using System.Collections.Generic;
using System.ComponentModel.DataAnnotations;
using System.Web.Mvc;

namespace DBdemo.Models
{
    /// <summary>
    /// Represents a student record stored in the dbo.Student table.
    /// </summary>
    public class Student
    {
        [Display(Name = "Student ID")]
        public int StudentId { get; set; }

        [Required(ErrorMessage = "Student Name is required.")]
        [StringLength(100, ErrorMessage = "Student Name cannot exceed 100 characters.")]
        [Display(Name = "Student Name")]
        public string StudentName { get; set; }

        [Required(ErrorMessage = "Email is required.")]
        [EmailAddress(ErrorMessage = "Please enter a valid email address.")]
        [StringLength(100, ErrorMessage = "Email cannot exceed 100 characters.")]
        [Display(Name = "Email")]
        public string Email { get; set; }

        [Required(ErrorMessage = "Mobile number is required.")]
        [RegularExpression(@"^\d{10,15}$", ErrorMessage = "Please enter a valid 10 to 15 digit mobile number.")]
        [StringLength(15, ErrorMessage = "Mobile number cannot exceed 15 characters.")]
        [Display(Name = "Mobile")]
        public string Mobile { get; set; }

        [Required(ErrorMessage = "Please select a course.")]
        [StringLength(50, ErrorMessage = "Course cannot exceed 50 characters.")]
        [Display(Name = "Course")]
        public string Course { get; set; }

        [Required(ErrorMessage = "Please select a gender.")]
        [StringLength(10, ErrorMessage = "Gender cannot exceed 10 characters.")]
        [Display(Name = "Gender")]
        public string Gender { get; set; }

        public static IEnumerable<SelectListItem> CourseOptions => new List<SelectListItem>
        {
            new SelectListItem { Text = "PG-DAC", Value = "PG-DAC" },
            new SelectListItem { Text = "PG-DBDA", Value = "PG-DBDA" },
            new SelectListItem { Text = "PG-DESD", Value = "PG-DESD" },
            new SelectListItem { Text = "PG-DITISS", Value = "PG-DITISS" },
            new SelectListItem { Text = "PG-DMC", Value = "PG-DMC" },
            new SelectListItem { Text = "MCA", Value = "MCA" },
            new SelectListItem { Text = "B.Tech", Value = "B.Tech" }
        };
    }
}
