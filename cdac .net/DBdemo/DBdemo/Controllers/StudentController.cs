using System;
using System.Collections.Generic;
using System.Data.SqlClient;
using System.Net;
using System.Web.Mvc;
using DBdemo.DAL;
using DBdemo.Filters;
using DBdemo.Models;

namespace DBdemo.Controllers
{
    /// <summary>
    /// Handles HTTP requests for Student CRUD operations.
    /// </summary>
    [AuthorizeUser]
    public class StudentController : Controller
    {
        private readonly StudentRepository _repository = new StudentRepository();

        // GET: Student
        public ActionResult Index()
        {
            try
            {
                var students = _repository.GetAll();
                return View(students);
            }
            catch (SqlException ex)
            {
                ViewBag.ErrorMessage = "Database connection failed: " + ex.Message;
                return View(new List<Student>());
            }
        }

        // GET: Student/Details/5
        public ActionResult Details(int? id)
        {
            if (id == null)
            {
                return new HttpStatusCodeResult(HttpStatusCode.BadRequest);
            }

            var student = _repository.GetById(id.Value);
            if (student == null)
            {
                return HttpNotFound();
            }

            return View(student);
        }

        // GET: Student/Create
        public ActionResult Create()
        {
            return View(new Student());
        }

        // POST: Student/Create
        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult Create(Student student)
        {
            if (!ModelState.IsValid)
            {
                return View(student);
            }

            try
            {
                _repository.Create(student);
                TempData["SuccessMessage"] = "Student added successfully.";
                return RedirectToAction("Index");
            }
            catch (Exception ex)
            {
                ModelState.AddModelError("", "Unable to add student: " + ex.Message);
                return View(student);
            }
        }

        // GET: Student/Edit/5
        public ActionResult Edit(int? id)
        {
            if (id == null)
            {
                return new HttpStatusCodeResult(HttpStatusCode.BadRequest);
            }

            var student = _repository.GetById(id.Value);
            if (student == null)
            {
                return HttpNotFound();
            }

            return View(student);
        }

        // POST: Student/Edit/5
        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult Edit(Student student)
        {
            if (!ModelState.IsValid)
            {
                return View(student);
            }

            try
            {
                bool updated = _repository.Update(student);
                if (!updated)
                {
                    return HttpNotFound();
                }

                TempData["SuccessMessage"] = "Student updated successfully.";
                return RedirectToAction("Index");
            }
            catch (Exception ex)
            {
                ModelState.AddModelError("", "Unable to update student: " + ex.Message);
                return View(student);
            }
        }

        // GET: Student/Delete/5
        public ActionResult Delete(int? id)
        {
            if (id == null)
            {
                return new HttpStatusCodeResult(HttpStatusCode.BadRequest);
            }

            var student = _repository.GetById(id.Value);
            if (student == null)
            {
                return HttpNotFound();
            }

            return View(student);
        }

        // POST: Student/Delete/5
        [HttpPost, ActionName("Delete")]
        [ValidateAntiForgeryToken]
        public ActionResult DeleteConfirmed(int id)
        {
            try
            {
                bool deleted = _repository.Delete(id);
                if (!deleted)
                {
                    return HttpNotFound();
                }

                TempData["SuccessMessage"] = "Student deleted successfully.";
                return RedirectToAction("Index");
            }
            catch (Exception ex)
            {
                TempData["ErrorMessage"] = "Unable to delete student: " + ex.Message;
                return RedirectToAction("Index");
            }
        }
    }
}
