using System.Web;
using System.Web.Mvc;
using System.Web.Routing;

namespace DBdemo.Filters
{
    /// <summary>
    /// Ensures only logged-in users with an active session can access protected controllers/actions.
    /// </summary>
    public class AuthorizeUserAttribute : ActionFilterAttribute
    {
        public override void OnActionExecuting(ActionExecutingContext filterContext)
        {
            var session = filterContext.HttpContext.Session;
            if (session == null || session["LoginId"] == null || session["Username"] == null)
            {
                filterContext.Result = new RedirectToRouteResult(
                    new RouteValueDictionary(new
                    {
                        controller = "Account",
                        action = "Login"
                    })
                );
                return;
            }

            // Prevent browsers from serving cached protected pages after logout.
            var cache = filterContext.HttpContext.Response.Cache;
            cache.SetCacheability(HttpCacheability.NoCache);
            cache.SetNoStore();

            base.OnActionExecuting(filterContext);
        }
    }
}
