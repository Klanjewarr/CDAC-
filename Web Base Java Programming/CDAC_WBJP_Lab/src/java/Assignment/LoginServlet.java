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
            out.println("</head>");
            out.println("<body>");
            out.println("<div>");

            out.println("<h2>Product Catalog</h2>");
            out.println("<p><a href='Login?action=logout'>Logout</a></p>");
            out.println("<p>Login successful! Welcome, <b>" + escapeHtml(loggedInUser) + "</b>. Select one or more products to add to your shopping list.</p>");

            out.println("<form action='bill' method='post'>");
            out.println("<table border='1' cellpadding='8'>");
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
            out.println("<br>");

            out.println("<input type='submit' value='Add Selected Items &amp; View Bill'>");
            out.println(" &nbsp; <a href='bill'>View Current Bill</a>");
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
            out.println("</head>");
            out.println("<body>");
            out.println("<div>");
            out.println("<h2>User Login</h2>");
            if (errorMessage != null) {
                out.println("<div><b>" + escapeHtml(errorMessage) + "</b></div><br>");
            }
            out.println("<form action='Login' method='post'>");
            out.println("Username: <input type='text' id='username' name='username' required><br><br>");
            out.println("Password: <input type='password' id='password' name='password' required><br><br>");
            out.println("<input type='submit' value='Login'>");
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
    }
}
