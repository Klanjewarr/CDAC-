package Day5;

import jakarta.servlet.RequestDispatcher;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "LoginServ", urlPatterns = {"/login", "/LoginServ"})
public class LoginServ extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            HttpSession ses = request.getSession();
            
//            ses.setMaxInactiveInterval(30);
            
            String name = request.getParameter("nm");
            if (name == null || name.trim().isEmpty()) {
                name = request.getParameter("username");
            }
            
            if (name != null && !name.trim().isEmpty()) {
                ses.setAttribute("user", name);
                
                // Forward to calculator.jsp with the authenticated session
                RequestDispatcher rd = request.getRequestDispatcher("calculator.jsp");
                rd.forward(request, response);
            } else {
                // If accessed directly without parameter, display login form with header and footer includes
                RequestDispatcher rdHeader = request.getRequestDispatcher("header.html");
                rdHeader.include(request, response);
                
                out.println("<div>");
                out.println("<h2>Day 05: Login Portal</h2>");
                out.println("<p>Enter your name to initiate an <code>HttpSession</code> and forward to <code>calculator.jsp</code>.</p>");
                out.println("<form action='login' method='post'>");
                out.println("<label>Enter Name (nm):</label><br>");
                out.println("<input type='text' name='nm' placeholder='e.g. CDAC Student' required><br><br>");
                out.println("<input type='submit' value='Login'>");
                out.println("</form>");
                out.println("</div>");
                
                RequestDispatcher rdFooter = request.getRequestDispatcher("footer.jsp");
                rdFooter.include(request, response);
            }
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
        return "Day 05 Login Servlet";
    }
}
