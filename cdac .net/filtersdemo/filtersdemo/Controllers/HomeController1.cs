using Microsoft.AspNetCore.Mvc;

namespace filtersdemo.Controllers
{
    public class HomeController1 : Controller
    {
        public IActionResult Index()
        {
            return View();
        }
    }
}
