using System.Security.Claims;
using Microsoft.AspNetCore.Authentication;
using Microsoft.AspNetCore.Authentication.Cookies;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Identity;
using Microsoft.AspNetCore.Mvc;
using MiniAmazon.Data;
using MiniAmazon.Models;

namespace MiniAmazon.Controllers;

[AllowAnonymous]
public class AccountController : Controller
{
    private readonly ShoppingDbContext _context;
    private readonly PasswordHasher<User> _hasher = new();

    public AccountController(ShoppingDbContext context)
    {
        _context = context;
    }

    // GET: /signup
    [HttpGet("signup")]
    public IActionResult Signup()
    {
        return View();
    }

    // POST: /signup
    [HttpPost("signup")]
    [ValidateAntiForgeryToken]
    public async Task<IActionResult> Signup(string fullName, string email, string password)
    {
        if (string.IsNullOrWhiteSpace(fullName) || string.IsNullOrWhiteSpace(email) || string.IsNullOrWhiteSpace(password))
        {
            ViewBag.Error = "All fields are required.";
            return View();
        }

        if (_context.Users.Any(u => u.Email == email))
        {
            ViewBag.Error = "An account with this email already exists.";
            return View();
        }

        var user = new User
        {
            FullName = fullName.Trim(),
            Email = email.Trim().ToLower(),
            Role = "Customer" // Always default new signups to Customer
        };
        user.PasswordHash = _hasher.HashPassword(user, password);

        _context.Users.Add(user);
        await _context.SaveChangesAsync();

        // Automatically sign in after signup
        await SignInUserAsync(user);
        return RedirectToAction("Index", "Product");
    }

    // GET: /login
    [HttpGet("login")]
    public IActionResult Login()
    {
        if (User.Identity?.IsAuthenticated == true)
        {
            return User.IsInRole("Admin")
                ? RedirectToAction("Index", "AdminProduct")
                : RedirectToAction("Index", "Product");
        }

        return View();
    }

    // POST: /login
    [HttpPost("login")]
    [ValidateAntiForgeryToken]
    public async Task<IActionResult> Login(string email, string password)
    {
        var user = _context.Users.FirstOrDefault(u => u.Email == email.Trim().ToLower());
        if (user == null)
        {
            ViewBag.Error = "Invalid email or password.";
            return View();
        }

        var result = _hasher.VerifyHashedPassword(user, user.PasswordHash, password);
        if (result == PasswordVerificationResult.Failed)
        {
            ViewBag.Error = "Invalid email or password.";
            return View();
        }

        await SignInUserAsync(user);

        return user.Role == "Admin"
            ? RedirectToAction("Index", "AdminProduct")
            : RedirectToAction("Index", "Product");
    }

    // GET: /logout
    [HttpGet("logout")]
    public async Task<IActionResult> Logout()
    {
        await HttpContext.SignOutAsync(CookieAuthenticationDefaults.AuthenticationScheme);
        return RedirectToAction("Index", "Product");
    }

    // GET: /access-denied
    [HttpGet("access-denied")]
    public IActionResult AccessDenied()
    {
        return View();
    }

    private async Task SignInUserAsync(User user)
    {
        var claims = new List<Claim>
        {
            new(ClaimTypes.NameIdentifier, user.UserId.ToString()),
            new(ClaimTypes.Name, user.FullName),
            new(ClaimTypes.Email, user.Email),
            new(ClaimTypes.Role, user.Role)
        };

        var identity = new ClaimsIdentity(claims, CookieAuthenticationDefaults.AuthenticationScheme);
        var principal = new ClaimsPrincipal(identity);

        await HttpContext.SignInAsync(CookieAuthenticationDefaults.AuthenticationScheme, principal);
    }
}