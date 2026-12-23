using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MiniAmazon.Data;
using MiniAmazon.Filters;

namespace MiniAmazon.Controllers;

//[RoleAuthorize("Customer", "Admin")]
[Route("products")]
public class ProductController : Controller
{
    private readonly ShoppingDbContext _context;

    public ProductController(ShoppingDbContext context)
    {
        _context = context;
    }

    // URL: /products  (and "/" via default route)
    [AllowAnonymous]
    [Route("products")]
    public IActionResult Index(string? category, string? query)
    {
        // Only ACTIVE products for users (Assignment Section 3)
        var products = _context.Products
            .Where(p => p.IsActive);

        if (!string.IsNullOrWhiteSpace(category))
            products = products.Where(p => p.Category == category);

        if (!string.IsNullOrWhiteSpace(query))
            products = products.Where(p =>
                p.ProductName.Contains(query) || p.Description.Contains(query));

        ViewBag.Title = !string.IsNullOrWhiteSpace(category)
            ? $"{category} Products"
            : !string.IsNullOrWhiteSpace(query)
                ? $"Search results for \"{query}\""
                : "All Products";

        return View(products.ToList());
    }

    // URL: /products/details/5
    [HttpGet("details/{id:int}")]
    public IActionResult Details(int id)
    {
        var product = _context.Products
            .FirstOrDefault(p => p.ProductId == id && p.IsActive);

        if (product == null)
            return NotFound();

        return View(product);
    }
}