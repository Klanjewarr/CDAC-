using System;
using System.Collections.Generic;
using System.Linq;
using System.Web;
using System.Web.Mvc;

namespace MVC_ControllerApp.Controllers
{
    public class HomeController : Controller
    {
        // GET: Home
        public ActionResult Index()
        {
            return View();
        }
        [HttpPost]
        public ActionResult Index(string pass)
        {
            if (pass=="ABC")
            {
                return RedirectToAction("success");
            }
            else
            {
                return RedirectToAction("fail");
            }
        }
        public ActionResult success(string pass)
        {
            return View();
        }
        public ActionResult fail(string pass)
        {
            return View();
        }
       
    }
}