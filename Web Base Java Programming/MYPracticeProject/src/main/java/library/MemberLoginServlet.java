package library;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "MemberLoginServlet", urlPatterns = {"/memberLogin"})
public class MemberLoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Day 2 Concept: Fetch form inputs using getParameter
        String memberId = request.getParameter("memberId");
        String memberName = request.getParameter("memberName");

        if (memberId == null || memberName == null || memberId.trim().isEmpty()) {
            response.sendRedirect("library_login.html");
            return;
        }

        // Day 4 Concept: Start server-side session using HttpSession
        HttpSession session = request.getSession(true);
        session.setAttribute("memberId", memberId.trim());
        session.setAttribute("memberName", memberName.trim());

        // Day 4 Concept: Store Member ID in client-side Cookie
        Cookie idCookie = new Cookie("lastMemberId", memberId.trim());
        idCookie.setMaxAge(60 * 60 * 24); // 24 hours
        response.addCookie(idCookie);

        // Day 3 Concept: Redirect browser to book catalog (sendRedirect)
        response.sendRedirect("book_catalog.html");
    }
}