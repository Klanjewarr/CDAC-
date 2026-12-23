using EFCore9_StudentManagement.Models;
using Microsoft.EntityFrameworkCore;

namespace EFCore9_StudentManagement.Data;

public class AppDbContext : DbContext
{
    public AppDbContext(DbContextOptions<AppDbContext> options)
        : base(options)
    {
    }

    public DbSet<Student> Students => Set<Student>();
    public DbSet<Department> Departments => Set<Department>();

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        base.OnModelCreating(modelBuilder);

        modelBuilder.Entity<Department>(entity =>
        {
            entity.ToTable("Departments");
            entity.HasKey(d => d.DepartmentId);
            entity.Property(d => d.DepartmentName)
                  .HasMaxLength(60)
                  .IsRequired();
            entity.HasIndex(d => d.DepartmentName).IsUnique();
        });

        modelBuilder.Entity<Student>(entity =>
        {
            entity.ToTable("Students");
            entity.HasKey(s => s.StudentId);

            entity.Property(s => s.Name)
                  .HasMaxLength(60)
                  .IsRequired();

            entity.Property(s => s.Email)
                  .HasMaxLength(120)
                  .IsRequired();

            entity.Property(s => s.Fees)
                  .HasColumnType("decimal(10,2)");

            entity.HasOne(s => s.Department)
                  .WithMany(d => d.Students)
                  .HasForeignKey(s => s.DepartmentId)
                  .OnDelete(DeleteBehavior.Restrict);
        });
    }
}
