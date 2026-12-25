using Microsoft.AspNetCore.Mvc;


using WebApi.Model;

namespace WebApi.Controllers;

[ApiController]
[Route("api/[controller]")]
public class UsersController : ControllerBase
{
    // Temporary in-memory list (acts like a database for now)
    private static readonly List<User> Users = new()
    {
        new User { Id = 1, Name = "Rahul", Email = "rahul@example.com", City = "Nagpur" }
    };

    // GET: api/users
    [HttpGet]
    public ActionResult<IEnumerable<User>> GetAllUsers()
    {
        return Ok(Users); // HTTP 200
    }

    // GET: api/users/1
    [HttpGet("{id}")]
    public ActionResult<User> GetUserById(int id)
    {
        var user = Users.FirstOrDefault(u => u.Id == id);
        if (user == null) return NotFound(); // HTTP 404
        return Ok(user); // HTTP 200
    }

    // POST: api/users
    [HttpPost]
    public ActionResult<User> CreateUser([FromBody] User newUser)
    {
        newUser.Id = Users.Count + 1;
        Users.Add(newUser);
        return CreatedAtAction(nameof(GetUserById), new { id = newUser.Id }, newUser); // HTTP 201
    }
}

