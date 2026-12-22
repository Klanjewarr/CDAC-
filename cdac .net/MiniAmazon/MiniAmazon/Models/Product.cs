using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace MiniAmazon.Models;

public class Product
{
    [Key]
    public int ProductId { get; set; }

    [Required(ErrorMessage = "Product Name is required")]
    [StringLength(100)]
    [Display(Name = "Product Name")]
    public string ProductName { get; set; } = string.Empty;

    [Required(ErrorMessage = "Category is required")]
    [StringLength(50)]
    public string Category { get; set; } = string.Empty;

    [Required(ErrorMessage = "Description is required")]
    public string Description { get; set; } = string.Empty;

    [Required(ErrorMessage = "Price is required")]
    [Range(0.01, 1000000, ErrorMessage = "Price must be greater than 0")]
    [Column(TypeName = "decimal(10,2)")]
    public decimal Price { get; set; }

    [StringLength(255)]
    [Display(Name = "Product Image")]
    public string? ImagePath { get; set; }

    [Required(ErrorMessage = "Available Quantity is required")]
    [Range(0, 100000, ErrorMessage = "Quantity cannot be negative")]
    [Display(Name = "Available Quantity")]
    public int Quantity { get; set; }

    [Display(Name = "Active")]
    public bool IsActive { get; set; } = true;
}