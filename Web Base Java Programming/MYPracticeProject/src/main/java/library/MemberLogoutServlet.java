package library;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "MemberLogoutServlet", urlPatterns = {"/memberLogout"})
public class MemberLogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Day 4 Concept: Invalidate session to destroy credentials in RAM
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        // Day 3 Concept: Redirect back to login page
        response.sendRedirect("libary_login.html");
    }
}