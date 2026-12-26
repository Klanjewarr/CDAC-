using System.ComponentModel.DataAnnotations;
using EntityFramework.Data;
using EntityFramework.Models;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.Data.SqlClient;
using Microsoft.EntityFrameworkCore;

namespace StudentApi.Controllers;

[ApiController]
[Authorize(Policy = "DepartmentAdmin")]
[Route("api/student/departments")]
public class DepartmentsController(TestDBContext db) : ControllerBase
{
    public record NewDepartment([Required, StringLength(60)] string DepartmentName);

    [HttpPost]
    public async Task<IActionResult> Create(NewDepartment request)
    {
        var name = request.DepartmentName.Trim();
        if (await db.Departments.AnyAsync(d => d.DepartmentName == name))
            return Conflict("That department already exists.");

        var department = new Department { DepartmentName = name };
        db.Departments.Add(department);
        try { await db.SaveChangesAsync(); }
        catch (DbUpdateException ex) when (ex.InnerException is SqlException { Number: 2601 or 2627 })
        {
            return Conflict("That department already exists.");
        }
        return StatusCode(201, new { department.DepartmentId, department.DepartmentName });
    }

    [HttpDelete("{id:int}")]
    public async Task<IActionResult> Remove(int id, [FromQuery] int? moveTo)
    {
        await using var transaction = await db.Database.BeginTransactionAsync(
            System.Data.IsolationLevel.Serializable);
        var department = await db.Departments.FindAsync(id);
        if (department is null) return NotFound();

        var students = db.Students.Where(s => s.DepartmentId == id);
        if (await students.AnyAsync())
        {
            if (moveTo is null) return Conflict("Choose a destination for the enrolled students.");
            if (moveTo == id || !await db.Departments.AnyAsync(d => d.DepartmentId == moveTo))
                return BadRequest("Choose a different, existing department.");

            await students.ExecuteUpdateAsync(set => set.SetProperty(s => s.DepartmentId, moveTo.Value));
        }
        db.Departments.Remove(department);
        await db.SaveChangesAsync();
        await transaction.CommitAsync();
        return NoContent();
    }
}
