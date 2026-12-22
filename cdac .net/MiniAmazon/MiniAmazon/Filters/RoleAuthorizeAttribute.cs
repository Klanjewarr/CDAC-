using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.Filters;

namespace MiniAmazon.Filters;

public class RoleAuthorizeAttribute : ActionFilterAttribute
{
    private readonly string[] _allowedRoles;

    public RoleAuthorizeAttribute(params string[] allowedRoles)
    {
        _allowedRoles = allowedRoles;
    }

    public override void OnActionExecuting(ActionExecutingContext context)
    {
        var role = context.HttpContext.Session.GetString("Role");

        // Not logged in -> send to Login page
        if (string.IsNullOrEmpty(role))
        {
            context.Result = new RedirectToActionResult("Login", "Account", null);
            return;
        }

        // Logged in, but wrong role -> send to their home page
        if (!_allowedRoles.Contains(role))
        {
            context.Result = role == "Admin"
                ? new RedirectToActionResult("Index", "AdminProduct", null)
                : new RedirectToActionResult("Index", "Product", null);
        }

        base.OnActionExecuting(context);
    }
}