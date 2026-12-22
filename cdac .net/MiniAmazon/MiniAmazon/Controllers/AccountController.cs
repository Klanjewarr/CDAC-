using Microsoft.AspNetCore.Mvc;

namespace MiniAmazon.Controllers;

public class AccountController : Controller
{
    // GET: /  or  /Account/Login
    //[HttpGet("")]
    [HttpGet("login")]
    public IActionResult Login()
    {
        // If already logged in, redirect by role
        var role = HttpContext.Session.GetString("Role");
        if (role == "Admin") return RedirectToAction("Index", "AdminProduct");
        if (role == "Customer") return RedirectToAction("Index", "Product");

        return View();
    }

    // POST: /login
    [HttpPost("login")]
    [ValidateAntiForgeryToken]
    public IActionResult Login(string username, string password)
    {
        // Demo credentials (later you can move these to a Users SQL table)
        if (username == "admin" && password == "admin123")
        {
            HttpContext.Session.SetString("Username", username);
            HttpContext.Session.SetString("Role", "Admin");
            return RedirectToAction("Index", "AdminProduct"); // -> /admin/products
        }

        if (username == "customer" && password == "cust123")
        {
            HttpContext.Session.SetString("Username", username);
            HttpContext.Session.SetString("Role", "Customer");
            return RedirectToAction("Index", "Product"); // -> /products
        }

        ViewBag.Error = "Invalid username or password.";
        return View();
    }

    // GET: /logout
    [HttpGet("logout")]
    public IActionResult Logout()
    {
        HttpContext.Session.Clear();
        return RedirectToAction(nameof(Login));
    }
}