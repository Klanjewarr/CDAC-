using EntityFramework.Data;
using Microsoft.AspNetCore.Authentication.Cookies;
using Microsoft.AspNetCore.DataProtection;
using Microsoft.EntityFrameworkCore;

var builder = WebApplication.CreateBuilder(args);

var connection = builder.Configuration.GetConnectionString("DefaultConnection");
if (connection is null && builder.Environment.IsDevelopment())
{
    // Use the MVC project's local settings without copying credentials.
    var settings = Path.GetFullPath("../../EntityFramework/EntityFramework/appsettings.json",
        builder.Environment.ContentRootPath);
    using var shared = new ConfigurationManager();
    shared.AddJsonFile(settings);
    connection = shared.GetConnectionString("DefaultConnection");
}
if (string.IsNullOrWhiteSpace(connection))
    throw new InvalidOperationException("Configure ConnectionStrings__DefaultConnection.");

builder.Services.AddDbContext<TestDBContext>(options => options.UseSqlServer(connection));

// Validate the portal's signed session using the same local data protection keys.
builder.Services.AddDataProtection().SetApplicationName("Campus.StudentPortal");
builder.Services.AddAuthentication(CookieAuthenticationDefaults.AuthenticationScheme)
    .AddCookie(options =>
    {
        options.Cookie.Name = "StudentApp.Session";
        options.SlidingExpiration = false;
    });
builder.Services.AddAuthorization(options =>
    options.AddPolicy("DepartmentAdmin", policy => policy.RequireRole("Admin")
        .RequireAssertion(ctx => ctx.Resource is HttpContext http &&
            http.Request.Headers["X-Campus-Request"] == "StudentApp")));

// Add services to the container.

builder.Services.AddControllers();
// Learn more about configuring OpenAPI at https://aka.ms/aspnet/openapi
builder.Services.AddOpenApi();

var app = builder.Build();

// Configure the HTTP request pipeline.
if (app.Environment.IsDevelopment())
{
    app.MapOpenApi();
}

app.UseAuthentication();
app.UseAuthorization();

app.MapControllers();

app.Run();
