using System.Data.SqlClient;
using System.Web.Mvc;
using DBdemo.DAL;
using DBdemo.Filters;

namespace DBdemo.Controllers
{
    /// <summary>
    /// Displays the authenticated user's dashboard and navigation links.
    /// </summary>
    [AuthorizeUser]
    public class DashboardController : Controller
    {
        private readonly StudentRepository _studentRepository = new StudentRepository();

        // GET: Dashboard
        public ActionResult Index()
        {
            ViewBag.Username = Session["Username"]?.ToString();
            ViewBag.LoginId = Session["LoginId"]?.ToString();

            try
            {
                ViewBag.TotalStudents = _studentRepository.GetAll().Count;
            }
            catch (SqlException)
            {
                ViewBag.TotalStudents = null;
            }

            return View();
        }
    }
}
