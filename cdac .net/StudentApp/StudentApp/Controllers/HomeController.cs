using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using StudentApp.Models;
using StudentApp.Services;

namespace StudentApp.Controllers;

[Authorize, ResponseCache(NoStore = true, Location = ResponseCacheLocation.None)]
public class HomeController(StudentApiClient api) : Controller
{
    [HttpGet("/"), HttpGet("/dashboard")]
    public async Task<IActionResult> Index()
    {
        try
        {
            return View(new Dashboard(await api.StudentsAsync(), await api.DepartmentsAsync()));
        }
        catch (Exception ex) when (ApiFailure(ex)) { return Unavailable(); }
    }

    [HttpGet("/students/new")]
    public async Task<IActionResult> Create()
    {
        try { return View(new StudentForm { Departments = await api.DepartmentsAsync() }); }
        catch (Exception ex) when (ApiFailure(ex)) { return Unavailable(); }
    }

    [HttpPost("/students/new")]
    public async Task<IActionResult> Create(StudentForm form)
    {
        try
        {
            form.Departments = await api.DepartmentsAsync();
            if (!ModelState.IsValid) return View(form);
            if (!await api.CreateAsync(form))
            {
                ModelState.AddModelError("", "Check the student details and select an existing department.");
                return View(form);
            }
            TempData["Saved"] = $"{form.Name} was added.";
            return RedirectToAction(nameof(Index));
        }
        catch (Exception ex) when (ApiFailure(ex))
        {
            ModelState.AddModelError("", "Could not confirm the save. Check the dashboard before resubmitting.");
            return View(form);
        }
    }

    private static bool ApiFailure(Exception ex) =>
        ex is HttpRequestException or TaskCanceledException or System.Text.Json.JsonException;

    private IActionResult Unavailable()
    {
        Response.StatusCode = 503;
        return View("Unavailable");
    }

    [AllowAnonymous, Route("/Home/Error")]
    public IActionResult Error() => View(new ErrorViewModel { RequestId = HttpContext.TraceIdentifier });
}
