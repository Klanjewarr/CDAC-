using System.Net;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using StudentApp.Services;

namespace StudentApp.Controllers;

[Authorize(Roles = "Admin")]
[ResponseCache(NoStore = true, Location = ResponseCacheLocation.None)]
[Route("departments")]
public class DepartmentsController(StudentApiClient api) : Controller
{
    [HttpGet("")]
    public async Task<IActionResult> Index()
    {
        try { return View(await api.DepartmentsAsync()); }
        catch (Exception ex) when (ex is HttpRequestException or TaskCanceledException or System.Text.Json.JsonException)
        {
            Response.StatusCode = 503;
            return View("~/Views/Home/Unavailable.cshtml");
        }
    }

    [HttpPost("create")]
    public Task<IActionResult> Create(string? name)
    {
        if (string.IsNullOrWhiteSpace(name) || name.Trim().Length > 60)
            return Task.FromResult(Feedback("Enter a department name of 1 to 60 characters."));
        return Change(() => api.AddDepartmentAsync(name.Trim()), true);
    }

    [HttpPost("{id:int}/remove")]
    public Task<IActionResult> Remove(int id, int? moveTo, bool confirmed)
    {
        if (!ModelState.IsValid || !confirmed)
            return Task.FromResult(Feedback("Confirm removal before continuing."));
        return Change(() => api.RemoveDepartmentAsync(id, moveTo), false);
    }

    private async Task<IActionResult> Change(Func<Task<HttpStatusCode>> send, bool creating)
    {
        try
        {
            return await send() switch
            {
                HttpStatusCode.Created => Feedback("Department created.", true),
                HttpStatusCode.NoContent => Feedback("Department removed.", true),
                HttpStatusCode.Conflict when creating => Feedback("That department already exists."),
                HttpStatusCode.BadRequest when creating => Feedback("Check the department name."),
                HttpStatusCode.Conflict or HttpStatusCode.BadRequest => Feedback("Select another department for the students."),
                HttpStatusCode.NotFound => Feedback("That department no longer exists."),
                HttpStatusCode.Forbidden or HttpStatusCode.Unauthorized => Feedback("Sign in again as admin."),
                _ => Feedback("Could not confirm the change. Check the list before retrying.")
            };
        }
        catch (Exception ex) when (ex is HttpRequestException or TaskCanceledException)
        {
            return Feedback("Could not confirm the change. Check the list before retrying.");
        }
    }

    private IActionResult Feedback(string message, bool success = false)
    {
        TempData[success ? "Saved" : "Error"] = message;
        return RedirectToAction(nameof(Index));
    }
}
