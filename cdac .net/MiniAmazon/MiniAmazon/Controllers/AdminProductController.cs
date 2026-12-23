using Microsoft.AspNetCore.Mvc;
using MiniAmazon.Data;
using MiniAmazon.Models;
using MiniAmazon.Filters;
using Microsoft.AspNetCore.Authorization;


namespace MiniAmazon.Controllers;

[Authorize(Roles = "Admin")]
[Route("admin/products")]
public class AdminProductController : Controller
{
    private readonly ShoppingDbContext _context;
    private readonly IWebHostEnvironment _env;

    public AdminProductController(ShoppingDbContext context, IWebHostEnvironment env)
    {
        _context = context;
        _env = env;
    }

    // GET: /admin/products
    [HttpGet("")]
    public IActionResult Index()
    {
        // Admin sees ALL products (both Active and Inactive)
        var products = _context.Products.ToList();
        return View(products);
    }

    // GET: /admin/products/add
    [HttpGet("add")]
    public IActionResult Add()
    {
        return View(new Product());
    }

    // POST: /admin/products/add
    [HttpPost("add")]
    [ValidateAntiForgeryToken]
    public async Task<IActionResult> Add(Product product, IFormFile? imageFile)
    {
        if (!ModelState.IsValid)
            return View(product);

        if (imageFile != null && imageFile.Length > 0)
        {
            product.ImagePath = await SaveImageAsync(imageFile);
        }

        _context.Products.Add(product);
        await _context.SaveChangesAsync();

        return RedirectToAction(nameof(Index));
    }

    // GET: /admin/products/edit/5
    [HttpGet("edit/{id:int}")]
    public IActionResult Edit(int id)
    {
        var product = _context.Products.Find(id);
        if (product == null)
            return NotFound();

        return View(product);
    }

    // POST: /admin/products/edit/5
    [HttpPost("edit/{id:int}")]
    [ValidateAntiForgeryToken]
    public async Task<IActionResult> Edit(int id, Product updated, IFormFile? imageFile)
    {
        if (id != updated.ProductId)
            return BadRequest();

        if (!ModelState.IsValid)
            return View(updated);

        var existing = _context.Products.Find(id);
        if (existing == null)
            return NotFound();

        existing.ProductName = updated.ProductName;
        existing.Category = updated.Category;
        existing.Description = updated.Description;
        existing.Price = updated.Price;
        existing.Quantity = updated.Quantity;
        existing.IsActive = updated.IsActive;

        // Replace image only if a new file was uploaded
        if (imageFile != null && imageFile.Length > 0)
        {
            existing.ImagePath = await SaveImageAsync(imageFile);
        }

        await _context.SaveChangesAsync();
        return RedirectToAction(nameof(Index));
    }

    // GET: /admin/products/delete/5
    [HttpGet("delete/{id:int}")]
    public IActionResult Delete(int id)
    {
        var product = _context.Products.Find(id);
        if (product == null)
            return NotFound();

        return View(product);
    }

    // POST: /admin/products/delete/5
    [HttpPost("delete/{id:int}"), ActionName("Delete")]
    [ValidateAntiForgeryToken]
    public async Task<IActionResult> DeleteConfirmed(int id)
    {
        var product = _context.Products.Find(id);
        if (product == null)
            return NotFound();

        _context.Products.Remove(product);
        await _context.SaveChangesAsync();

        return RedirectToAction(nameof(Index));
    }



    private async Task<string> SaveImageAsync(IFormFile file)
    {
        var uploadsFolder = Path.Combine(_env.WebRootPath, "images");
        Directory.CreateDirectory(uploadsFolder);

        var fileName = $"{Guid.NewGuid()}{Path.GetExtension(file.FileName)}";
        var fullPath = Path.Combine(uploadsFolder, fileName);

        using var stream = new FileStream(fullPath, FileMode.Create);
        await file.CopyToAsync(stream);

        return $"/images/{fileName}";
    }
}