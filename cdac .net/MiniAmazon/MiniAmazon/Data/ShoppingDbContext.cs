using Microsoft.EntityFrameworkCore;
using MiniAmazon.Models;

namespace MiniAmazon.Data;

public class ShoppingDbContext : DbContext
{
    public ShoppingDbContext(DbContextOptions<ShoppingDbContext> options)
        : base(options)
    {
    }

    // Maps to the SQL Server table named "Products"
    public DbSet<Product> Products { get; set; }
    public DbSet<User> Users { get; set; }   // <-- add this line
}