using System.ComponentModel.DataAnnotations;

namespace EntityFramework.Models
{
    public class Department
    {
        public int DepartmentId { get; set; }

        [Required]
        [StringLength(60)]
        public string DepartmentName { get; set; } = string.Empty;

        public ICollection<Student> Students { get; set; } = new List<Student>();
    }
}
