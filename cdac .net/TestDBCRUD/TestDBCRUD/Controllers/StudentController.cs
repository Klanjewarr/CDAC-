using Microsoft.AspNetCore.Mvc;
using Microsoft.Data.SqlClient;
using TestDBCRUD.DAL;
using TestDBCRUD.Models;

namespace TestDBCRUD.Controllers
{
    public class StudentController : Controller
    {
        private readonly StudentRepository _repository;

        public StudentController(StudentRepository repository)
        {
            _repository = repository;
        }

        // GET: Student
        public IActionResult Index()
        {
            try
            {
                return View(_repository.GetAll());
            }
            catch (SqlException ex)
            {
                ViewBag.ErrorMessage = "Database connection failed: " + ex.Message;
                return View(new List<Student>());
            }
        }

        // GET: Student/Details/5
        public IActionResult Details(int? id)
        {
            if (id == null) return BadRequest();
            var student = _repository.GetById(id.Value);
            return student == null ? NotFound() : View(student);
        }

        // GET: Student/Create
        public IActionResult Create() => View(new Student());

        // POST: Student/Create
        [HttpPost]
        [ValidateAntiForgeryToken]
        public IActionResult Create(Student student)
        {
            if (!ModelState.IsValid) return View(student);

            try
            {
                _repository.Create(student);
                TempData["SuccessMessage"] = "Student added successfully.";
                return RedirectToAction(nameof(Index));
            }
            catch (Exception ex)
            {
                ModelState.AddModelError("", "Unable to add student: " + ex.Message);
                return View(student);
            }
        }

        // GET: Student/Edit/5
        public IActionResult Edit(int? id)
        {
            if (id == null) return BadRequest();
            var student = _repository.GetById(id.Value);
            return student == null ? NotFound() : View(student);
        }

        // POST: Student/Edit/5
        [HttpPost]
        [ValidateAntiForgeryToken]
        public IActionResult Edit(Student student)
        {
            if (!ModelState.IsValid) return View(student);

            try
            {
                if (!_repository.Update(student)) return NotFound();
                TempData["SuccessMessage"] = "Student updated successfully.";
                return RedirectToAction(nameof(Index));
            }
            catch (Exception ex)
            {
                ModelState.AddModelError("", "Unable to update student: " + ex.Message);
                return View(student);
            }
        }

        // GET: Student/Delete/5
        public IActionResult Delete(int? id)
        {
            if (id == null) return BadRequest();
            var student = _repository.GetById(id.Value);
            return student == null ? NotFound() : View(student);
        }

        // POST: Student/Delete/5
        [HttpPost, ActionName("Delete")]
        [ValidateAntiForgeryToken]
        public IActionResult DeleteConfirmed(int id)
        {
            try
            {
                if (!_repository.Delete(id)) return NotFound();
                TempData["SuccessMessage"] = "Student deleted successfully.";
            }
            catch (Exception ex)
            {
                TempData["ErrorMessage"] = "Unable to delete student: " + ex.Message;
            }
            return RedirectToAction(nameof(Index));
        }
    }
}