# ASP.NET Core MVC Cookie Authentication Demo

## Requirements
- .NET 8 SDK
- Visual Studio 2022 (or VS Code)

## Run
1. Extract the ZIP.
2. Open `CookieAuthenticationDemo.csproj` in Visual Studio.
3. Restore packages (there are no extra NuGet packages).
4. Run the project using HTTPS.

Alternatively, from this folder:

```bash
dotnet restore
dotnet run
```

Open the HTTPS URL shown in the terminal.

## Demo credentials
- Username: `admin`
- Password: `Admin@123`

## What to test
1. Open `/Home/Index` without login. You should be redirected to `/Account/Login`.
2. Login with the demo credentials.
3. Open `/Home/Index`; the dashboard displays the authenticated user's name and role.
4. Open `/Home/AdminOnly`; only the Admin role is allowed.
5. Open `/Home/Public` in a private/incognito window; it is accessible without login.
6. Click Logout; the authentication cookie is signed out.

## Key concepts
- `AddCookie()` configures cookie authentication.
- `SignInAsync()` issues the authentication cookie.
- `UseAuthentication()` reads and validates the cookie on incoming requests.
- `UseAuthorization()` enforces `[Authorize]` and role policies.
- `SignOutAsync()` signs the user out.
- `[AllowAnonymous]` permits access without authentication.

## Important security note
The hard-coded credentials are only for classroom demonstration. For a real application, validate users against a database and verify a securely hashed password (for example, with `PasswordHasher<TUser>` or ASP.NET Core Identity). Keep HTTPS enabled, use secure cookie settings, and protect state-changing POST actions with anti-forgery validation.
