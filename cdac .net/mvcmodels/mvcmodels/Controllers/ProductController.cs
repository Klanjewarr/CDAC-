using System.Collections.Generic;
using System.Linq;
using System.Net;
using System.Web.Mvc;
using mvcmodels.Models;

namespace mvcmodels.Controllers
{
    public class ProductController : Controller
    {
        // In-memory storage (replaces a database for this session)
        private static readonly List<Product> products = new List<Product>
        {
            new Product { Id = 1, ProductName = "Laptop", ProductQty = 10, Price = 55000.00m },
            new Product { Id = 2, ProductName = "Wireless Mouse", ProductQty = 50, Price = 799.00m },
            new Product { Id = 3, ProductName = "Mechanical Keyboard", ProductQty = 25, Price = 2499.00m }
        };

        private static int nextId = 4;

        // GET: Product
        public ActionResult Index()
        {
            return View(products);
        }

        // GET: Product/Details/5
        public ActionResult Details(int? id)
        {
            if (id == null)
            {
                return new HttpStatusCodeResult(HttpStatusCode.BadRequest);
            }

            Product product = products.FirstOrDefault(p => p.Id == id.Value);
            if (product == null)
            {
                return HttpNotFound();
            }

            return View(product);
        }

        // GET: Product/Create
        public ActionResult Create()
        {
            return View();
        }

        // POST: Product/Create
        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult Create(Product product)
        {
            if (ModelState.IsValid)
            {
                product.Id = nextId++;
                products.Add(product);
                return RedirectToAction("Index");
            }

            return View(product);
        }

        // GET: Product/Edit/5
        public ActionResult Edit(int? id)
        {
            if (id == null)
            {
                return new HttpStatusCodeResult(HttpStatusCode.BadRequest);
            }

            Product product = products.FirstOrDefault(p => p.Id == id.Value);
            if (product == null)
            {
                return HttpNotFound();
            }

            return View(product);
        }

        // POST: Product/Edit/5
        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult Edit(Product product)
        {
            if (ModelState.IsValid)
            {
                Product existing = products.FirstOrDefault(p => p.Id == product.Id);
                if (existing == null)
                {
                    return HttpNotFound();
                }

                existing.ProductName = product.ProductName;
                existing.ProductQty = product.ProductQty;
                existing.Price = product.Price;
                return RedirectToAction("Index");
            }

            return View(product);
        }

        // GET: Product/Delete/5
        public ActionResult Delete(int? id)
        {
            if (id == null)
            {
                return new HttpStatusCodeResult(HttpStatusCode.BadRequest);
            }

            Product product = products.FirstOrDefault(p => p.Id == id.Value);
            if (product == null)
            {
                return HttpNotFound();
            }

            return View(product);
        }

        // POST: Product/Delete/5
        [HttpPost, ActionName("Delete")]
        [ValidateAntiForgeryToken]
        public ActionResult DeleteConfirmed(int id)
        {
            Product product = products.FirstOrDefault(p => p.Id == id);
            if (product != null)
            {
                products.Remove(product);
            }

            return RedirectToAction("Index");
        }
    }
}
