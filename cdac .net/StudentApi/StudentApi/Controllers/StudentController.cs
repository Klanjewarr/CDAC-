using EntityFramework.Data;
using EntityFramework.Models;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using StudentApi.Model;

namespace StudentApi.Controllers;

[ApiController]
[Route("api/student")]
public class StudentController : ControllerBase
{
    private readonly TestDBContext _context;

    public StudentController(TestDBContext context)
    {
        _context = context;
    }

    [HttpGet]
    public async Task<IActionResult> GetAll()
    {
        var students = await _context.Students.AsNoTracking()
            .OrderBy(s => s.StudentId).ToListAsync();
        return Ok(students);
    }

    [HttpGet("{id:int}")]
    public async Task<IActionResult> GetById(int id)
    {
        var student = await _context.Students.FindAsync(id);
        if (student is null) return NotFound();
        return Ok(student);
    }

    [HttpGet("departments")]
    public async Task<IActionResult> GetDepartments()
    {
        return Ok(await _context.Departments.OrderBy(d => d.DepartmentId)
            .Select(d => new { d.DepartmentId, d.DepartmentName, StudentCount = d.Students.Count }).ToListAsync());
    }

    [HttpPost]
    public async Task<IActionResult> Create(CreateStudentRequest request)
    {
        if (!await _context.Departments.AnyAsync(d => d.DepartmentId == request.DepartmentId))
            return BadRequest("Choose an existing department ID.");

        var student = new Student
        {
            Name = request.Name,
            Age = request.Age,
            Email = request.Email,
            Fees = request.Fees,
            DepartmentId = request.DepartmentId
        };

        _context.Students.Add(student);
        await _context.SaveChangesAsync();
        return CreatedAtAction(nameof(GetById), new { id = student.StudentId }, student);
    }
}
