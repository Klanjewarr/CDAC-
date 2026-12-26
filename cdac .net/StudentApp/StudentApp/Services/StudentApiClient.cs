using StudentApp.Models;

namespace StudentApp.Services;

public class StudentApiClient(HttpClient http, IHttpContextAccessor accessor)
{
    public Task<System.Net.HttpStatusCode> AddDepartmentAsync(string name) =>
        SendAdminRequest(new HttpRequestMessage(HttpMethod.Post, "departments")
        {
            Content = JsonContent.Create(new { departmentName = name })
        });

    public Task<System.Net.HttpStatusCode> RemoveDepartmentAsync(int id, int? moveTo) =>
        SendAdminRequest(new HttpRequestMessage(HttpMethod.Delete,
            $"departments/{id}" + (moveTo.HasValue ? $"?moveTo={moveTo}" : "")));

    private async Task<System.Net.HttpStatusCode> SendAdminRequest(HttpRequestMessage request)
    {
        using (request)
        {
            // Forward only this request's signed session, never a pooled cookie container.
            var session = accessor.HttpContext!.Request.Cookies["StudentApp.Session"];
            request.Headers.Add("Cookie", $"StudentApp.Session={session}");
            request.Headers.Add("X-Campus-Request", "StudentApp");
            using var response = await http.SendAsync(request);
            return response.StatusCode;
        }
    }

    public async Task<Student[]> StudentsAsync() =>
        await http.GetFromJsonAsync<Student[]>("") ?? [];

    public async Task<Department[]> DepartmentsAsync() =>
        await http.GetFromJsonAsync<Department[]>("departments") ?? [];

    public async Task<bool> CreateAsync(StudentForm student)
    {
        using var response = await http.PostAsJsonAsync("", student);
        if (response.StatusCode == System.Net.HttpStatusCode.BadRequest) return false;
        response.EnsureSuccessStatusCode();
        return true;
    }
}
