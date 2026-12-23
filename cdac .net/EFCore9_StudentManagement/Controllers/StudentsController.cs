using EFCore9_StudentManagement.Data;
using EFCore9_StudentManagement.Models;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.Rendering;
using Microsoft.EntityFrameworkCore;

namespace EFCore9_StudentManagement.Controllers;

public class StudentsController : Controller
{
    private readonly AppDbContext _context;

    public StudentsController(AppDbContext context)
    {
        _context = context;
    }

    public async Task<IActionResult> Index(string? search)
    {
        var query = _context.Students
            .Include(s => s.Department)
            .AsNoTracking()
            .AsQueryable();

        if (!string.IsNullOrWhiteSpace(search))
        {
            query = query.Where(s =>
                s.Name.Contains(search) || s.Email.Contains(search));
        }

        ViewBag.Search = search;
        return View(await query.OrderBy(s => s.Name).ToListAsync());
    }

    [HttpGet]
    public async Task<IActionResult> Create()
    {
        await LoadDepartments();
        return View(new Student());
    }

    [HttpPost]
    [ValidateAntiForgeryToken]
    public async Task<IActionResult> Create(Student student)
    {
        if (!ModelState.IsValid)
        {
            await LoadDepartments(student.DepartmentId);
            return View(student);
        }

        _context.Students.Add(student);
        await _context.SaveChangesAsync();
        TempData["Message"] = "Student created successfully.";
        return RedirectToAction(nameof(Index));
    }

    [HttpGet]
    public async Task<IActionResult> Edit(int id)
    {
        var student = await _context.Students.FindAsync(id);
        if (student == null) return NotFound();

        await LoadDepartments(student.DepartmentId);
        return View(student);
    }

    [HttpPost]
    [ValidateAntiForgeryToken]
    public async Task<IActionResult> Edit(int id, Student student)
    {
        if (id != student.StudentId) return BadRequest();

        if (!ModelState.IsValid)
        {
            await LoadDepartments(student.DepartmentId);
            return View(student);
        }

        _context.Students.Update(student);
        await _context.SaveChangesAsync();
        TempData["Message"] = "Student updated successfully.";
        return RedirectToAction(nameof(Index));
    }

    [HttpGet]
    public async Task<IActionResult> Delete(int id)
    {
        var student = await _context.Students
            .Include(s => s.Department)
            .FirstOrDefaultAsync(s => s.StudentId == id);

        if (student == null) return NotFound();
        return View(student);
    }

    [HttpPost, ActionName("Delete")]
    [ValidateAntiForgeryToken]
    public async Task<IActionResult> DeleteConfirmed(int id)
    {
        var student = await _context.Students.FindAsync(id);
        if (student == null) return NotFound();

        _context.Students.Remove(student);
        await _context.SaveChangesAsync();
        TempData["Message"] = "Student deleted successfully.";
        return RedirectToAction(nameof(Index));
    }

    private async Task LoadDepartments(int? selectedId = null)
    {
        var departments = await _context.Departments
            .OrderBy(d => d.DepartmentName)
            .ToListAsync();

        ViewBag.Departments = new SelectList(
            departments, "DepartmentId", "DepartmentName", selectedId);
    }
}
