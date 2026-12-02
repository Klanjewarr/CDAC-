package Assignment;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "LoginServlet", urlPatterns = {"/Login"})
public class LoginServlet extends HttpServlet {

    private static final String[] PRODUCTS = {"Apple", "Milk", "Rice", "Sugar"};

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        String action = request.getParameter("action");
        if ("logout".equals(action)) {
            HttpSession existingSession = request.getSession(false);
            if (existingSession != null) {
                existingSession.invalidate();
            }
            renderLoginPage(response, null);
            return;
        }

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        HttpSession session = request.getSession(false);

        if (username != null && password != null) {
            if (username.trim().isEmpty() || password.trim().isEmpty()) {
                renderLoginPage(response, "Please enter both username and password.");
                return;
            }
            session = request.getSession(true);
            session.setAttribute("username", username.trim());
        } else if (session == null || session.getAttribute("username") == null) {
            renderLoginPage(response, null);
            return;
        }

        String loggedInUser = (String) session.getAttribute("username");

        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Select Products</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; background: #f4f6f9; margin: 0; padding: 30px; color: #222; }");
            out.println(".container { max-width: 720px; margin: 0 auto; background: #fff; padding: 24px 28px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.08); }");
            out.println(".header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }");
            out.println("h2 { margin: 0; color: #1e293b; }");
            out.println(".welcome { color: #475569; margin-bottom: 20px; }");
            out.println("table { width: 100%; border-collapse: collapse; margin-bottom: 20px; }");
            out.println("th, td { padding: 12px 14px; border: 1px solid #cbd5e1; text-align: left; }");
            out.println("th { background: #1e293b; color: #fff; font-weight: 600; }");
            out.println("tr:nth-child(even) td { background: #f8fafc; }");
            out.println("tr:hover td { background: #eef2ff; }");
            out.println("input[type='number'] { width: 70px; padding: 6px; border: 1px solid #94a3b8; border-radius: 4px; }");
            out.println(".btn { background: #2563eb; color: #fff; border: none; padding: 10px 18px; font-size: 15px; border-radius: 5px; cursor: pointer; text-decoration: none; display: inline-block; }");
            out.println(".btn:hover { background: #1d4ed8; }");
            out.println(".btn-secondary { background: #475569; margin-left: 8px; }");
            out.println(".btn-secondary:hover { background: #334155; }");
            out.println(".btn-logout { background: #dc2626; padding: 7px 12px; font-size: 13px; }");
            out.println(".btn-logout:hover { background: #b91c1c; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");

            out.println("<div class='header'>");
            out.println("<h2>Product Catalog</h2>");
            out.println("<a href='Login?action=logout' class='btn btn-logout'>Logout</a>");
            out.println("</div>");
            out.println("<p class='welcome'>Login successful! Welcome, <strong>" + escapeHtml(loggedInUser) + "</strong>. Select one or more products to add to your shopping list.</p>");

            out.println("<form action='bill' method='post'>");
            out.println("<table>");
            out.println("<thead>");
            out.println("<tr>");
            out.println("<th>Select</th>");
            out.println("<th>Product</th>");
            out.println("<th>Unit Price (Rs.)</th>");
            out.println("<th>Quantity</th>");
            out.println("</tr>");
            out.println("</thead>");
            out.println("<tbody>");

            for (String product : PRODUCTS) {
                String priceParam = getServletContext().getInitParameter(product);
                String priceDisplay = (priceParam != null) ? "Rs. " + escapeHtml(priceParam) : "Configured in web.xml";

                out.println("<tr>");
                out.println("<td><input type='checkbox' name='products' value='" + product + "'></td>");
                out.println("<td>" + product + "</td>");
                out.println("<td>" + priceDisplay + "</td>");
                out.println("<td><input type='number' name='qty_" + product + "' value='1' min='1'></td>");
                out.println("</tr>");
            }

            out.println("</tbody>");
            out.println("</table>");

            out.println("<button type='submit' class='btn'>Add Selected Items &amp; View Bill</button>");
            out.println("<a href='bill' class='btn btn-secondary'>View Current Bill</a>");
            out.println("</form>");

            out.println("</div>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    private void renderLoginPage(HttpServletResponse response, String errorMessage) throws IOException {
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Login</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; background: #f4f6f9; margin: 0; padding: 40px; color: #222; }");
            out.println(".login-box { max-width: 380px; margin: 40px auto; background: #fff; padding: 28px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.08); }");
            out.println("h2 { margin-top: 0; color: #1e293b; text-align: center; }");
            out.println(".error { background: #fee2e2; color: #b91c1c; padding: 8px 12px; border-radius: 4px; margin-bottom: 14px; font-size: 14px; }");
            out.println("label { display: block; margin-bottom: 6px; font-weight: 600; color: #334155; }");
            out.println("input[type='text'], input[type='password'] { width: 100%; box-sizing: border-box; padding: 9px 10px; margin-bottom: 16px; border: 1px solid #94a3b8; border-radius: 4px; }");
            out.println(".btn { width: 100%; background: #2563eb; color: #fff; border: none; padding: 10px; font-size: 15px; border-radius: 5px; cursor: pointer; }");
            out.println(".btn:hover { background: #1d4ed8; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='login-box'>");
            out.println("<h2>User Login</h2>");
            if (errorMessage != null) {
                out.println("<div class='error'>" + escapeHtml(errorMessage) + "</div>");
            }
            out.println("<form action='Login' method='post'>");
            out.println("<label for='username'>Username</label>");
            out.println("<input type='text' id='username' name='username' required>");
            out.println("<label for='password'>Password</label>");
            out.println("<input type='password' id='password' name='password' required>");
            out.println("<button type='submit' class='btn'>Login</button>");
            out.println("</form>");
            out.println("</div>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
