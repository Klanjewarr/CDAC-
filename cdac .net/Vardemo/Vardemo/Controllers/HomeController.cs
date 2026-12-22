//using System;
//using System.Collections.Generic;
//using System.Web.Mvc;

//namespace Vardemo.Controllers
//{
//    public class HomeController : Controller
//    {
//        // GET: Home
//        public ActionResult Index(string selectedCity)
//        {
//            TempData["dt"] = DateTime.Now.ToString();
//            TempData["name"] = "Varun";

//            List<string> cityname = new List<string>();
//            cityname.Add("Nagpur");
//            cityname.Add("Pune");
//            cityname.Add("Mumbai");
//            ViewData["cities"] = cityname;

//            // Store the selected city
//            ViewBag.SelectedCity = selectedCity;

//            List<string> gender = new List<string>();
//            gender.Add("Male");
//            gender.Add("Female");
//            ViewBag.gender = gender;

//            return View();
//        }
//    }
//}

using System;
using System.Collections.Generic;
using System.Web.Mvc;

namespace Vardemo.Controllers
{
    public class HomeController : Controller
    {
        // GET: Home
        [HttpGet]
        public ActionResult Index()
        {
            TempData["dt"] = DateTime.Now.ToString();
            ViewBag.Cities = new SelectList(new List<string> { "Nagpur", "Pune", "Mumbai" });
            return View();
        }

        // POST: Home
        [HttpPost]
        public ActionResult Index(string name, string city, string gender)
        {
            TempData["dt"] = DateTime.Now.ToString();
            ViewBag.Cities = new SelectList(new List<string> { "Nagpur", "Pune", "Mumbai" });

            ViewBag.Message = $"Submitted: {name}, {city}, {gender}";
            return View();
        }
    }
}
