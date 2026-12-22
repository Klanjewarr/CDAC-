using System.ComponentModel.DataAnnotations;

namespace mvcmodels.Models
{
    public class Product
    {
        public int Id { get; set; }

        [Required(ErrorMessage = "Product Name is required.")]
        [StringLength(50, MinimumLength = 2, ErrorMessage = "Product Name must be between 2 and 50 characters.")]
        [Display(Name = "Product Name")]
        public string ProductName { get; set; }

        [Required(ErrorMessage = "Product Quantity is required.")]
        [Range(1, 10000, ErrorMessage = "Quantity must be between 1 and 10,000.")]
        [Display(Name = "Product Qty")]
        public int ProductQty { get; set; }

        [Required(ErrorMessage = "Price is required.")]
        [Range(0.01, 1000000, ErrorMessage = "Price must be between 0.01 and 1,000,000.")]
        [Display(Name = "Price")]
        public decimal Price { get; set; }
    }
}
