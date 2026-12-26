using System.Security.Claims;
using Microsoft.AspNetCore.Authentication;
using Microsoft.AspNetCore.Authentication.Cookies;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace StudentApp.Controllers;

public class AccountController(IWebHostEnvironment environment) : Controller
{
    [HttpGet("/login")]
    public IActionResult Login() => User.Identity?.IsAuthenticated == true
        ? RedirectToAction("Index", "Home") : View();

    [HttpPost("/login")]
    public async Task<IActionResult> Login(string username, string password)
    {
        // Local classroom demo only. No database credentials are used for sign-in.
        if (!environment.IsDevelopment() || username != "admin" || password != "Campus@26")
        {
            ModelState.AddModelError("", "Incorrect username or password.");
            return View();
        }

        var identity = new ClaimsIdentity([new Claim(ClaimTypes.Name, username),
            new Claim(ClaimTypes.Role, "Admin")],
            CookieAuthenticationDefaults.AuthenticationScheme);
        await HttpContext.SignInAsync(new ClaimsPrincipal(identity));
        return RedirectToAction("Index", "Home");
    }

    [Authorize, HttpPost("/logout")]
    public async Task<IActionResult> Logout()
    {
        await HttpContext.SignOutAsync();
        return RedirectToAction(nameof(Login));
    }
}
