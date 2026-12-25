using EntityFramework.Data;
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

app.UseAuthorization();

app.MapControllers();

app.Run();
