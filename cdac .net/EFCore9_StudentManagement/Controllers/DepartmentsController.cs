using EFCore9_StudentManagement.Data;
using EFCore9_StudentManagement.Models;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace EFCore9_StudentManagement.Controllers;

public class DepartmentsController : Controller
{
    private readonly AppDbContext _context;

    public DepartmentsController(AppDbContext context) => _context = context;

    public async Task<IActionResult> Index()
    {
        return View(await _context.Departments
            .AsNoTracking()
            .OrderBy(d => d.DepartmentName)
            .ToListAsync());
    }

    [HttpGet]
    public IActionResult Create() => View();

    [HttpPost]
    [ValidateAntiForgeryToken]
    public async Task<IActionResult> Create(Department department)
    {
        if (!ModelState.IsValid) return View(department);

        _context.Departments.Add(department);
        await _context.SaveChangesAsync();
        return RedirectToAction(nameof(Index));
    }
}
