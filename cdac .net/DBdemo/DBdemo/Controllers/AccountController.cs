using System;
using System.Data.SqlClient;
using System.Web.Mvc;
using DBdemo.DAL;
using DBdemo.Models;

namespace DBdemo.Controllers
{
    /// <summary>
    /// Handles user login and logout using SQL Server authentication.
    /// </summary>
    public class AccountController : Controller
    {
        private readonly UserRepository _userRepository = new UserRepository();

        // GET: Account/Login
        public ActionResult Login()
        {
            if (Session["LoginId"] != null && Session["Username"] != null)
            {
                return RedirectToAction("Index", "Dashboard");
            }

            return View(new LoginViewModel());
        }

        // POST: Account/Login
        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult Login(LoginViewModel model)
        {
            if (!ModelState.IsValid)
            {
                return View(model);
            }

            try
            {
                bool isValid = _userRepository.ValidateUser(model.LoginId, model.Username, model.Password);
                if (!isValid)
                {
                    ModelState.AddModelError("", "Invalid Login ID, Username, or Password. Please try again.");
                    return View(model);
                }

                Session["LoginId"] = model.LoginId.Trim();
                Session["Username"] = model.Username.Trim();

                return RedirectToAction("Index", "Dashboard");
            }
            catch (SqlException ex)
            {
                ModelState.AddModelError("", "Database error while validating credentials: " + ex.Message);
                return View(model);
            }
            catch (Exception ex)
            {
                ModelState.AddModelError("", "Unable to log in: " + ex.Message);
                return View(model);
            }
        }

        // GET/POST: Account/Logout
        public ActionResult Logout()
        {
            Session.Clear();
            Session.Abandon();
            TempData["LogoutMessage"] = "You have been logged out successfully.";
            return RedirectToAction("Login", "Account");
        }
    }
}
