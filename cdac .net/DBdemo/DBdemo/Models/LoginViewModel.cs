using System.ComponentModel.DataAnnotations;

namespace DBdemo.Models
{
    /// <summary>
    /// View model for user authentication on the Login page.
    /// </summary>
    public class LoginViewModel
    {
        [Required(ErrorMessage = "Login ID is required.")]
        [Display(Name = "Login ID")]
        [StringLength(50, ErrorMessage = "Login ID cannot exceed 50 characters.")]
        public string LoginId { get; set; }

        [Required(ErrorMessage = "Username is required.")]
        [Display(Name = "Username")]
        [StringLength(50, ErrorMessage = "Username cannot exceed 50 characters.")]
        public string Username { get; set; }

        [Required(ErrorMessage = "Password is required.")]
        [DataType(DataType.Password)]
        [Display(Name = "Password")]
        [StringLength(100, ErrorMessage = "Password cannot exceed 100 characters.")]
        public string Password { get; set; }
    }
}
