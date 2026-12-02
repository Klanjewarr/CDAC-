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

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet LoginServlet</title>");
            out.println("</head>");
            out.println("<body>");

            String username = request.getParameter("username");
            String password = request.getParameter("password");
            if (username == null || password == null) {

                response.sendRedirect("login.html");
                return;
            }

            HttpSession session = request.getSession();

            session.setAttribute("username", username);

            out.println("<h2>Login Successful!</h2>");
            out.println("<h3>Welcome " + username + "</h3>");

            out.println("<h2>Select Your Product</h2>");

            out.println("<form action='bill' method='post'>");

            out.println("Product: ");
            out.println("<select name='product'>");
            out.println("<option value='Apple'>Apple</option>");
            out.println("<option value='Milk'>Milk</option>");
            out.println("<option value='Rice'>Rice</option>");
            out.println("<option value='Sugar'>Sugar</option>");
            out.println("</select>");

            out.println("<br><br>");

            out.println("Quantity: ");
            out.println("<input type='number' name='quantity' min='1' required>");

            out.println("<br><br>");

            out.println("<input type='submit' value='Generate Bill'>");

            out.println("</form>");

            out.println("</body>");
            out.println("</html>");
        }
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
