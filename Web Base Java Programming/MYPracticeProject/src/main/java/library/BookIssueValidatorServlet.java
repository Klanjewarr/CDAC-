package library;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "BookIssueValidatorServlet", urlPatterns = {"/processIssue"})
public class BookIssueValidatorServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Day 4 Concept: Session check
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("memberName") == null) {
            response.sendRedirect("library_login.html");
            return;
        }

        // Day 2 Concept: Multi-valued checkboxes using getParameterValues
        String[] selectedBooks = request.getParameterValues("books");
        String daysStr = request.getParameter("days");

        if (selectedBooks == null || selectedBooks.length == 0) {
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<h3 style='color:red;'>Please select at least one book to issue!</h3>");
                out.println("<a href='book_catalog.html'>&larr; Back to Catalog</a>");
            }
            return;
        }

        int durationDays = (daysStr != null) ? Integer.parseInt(daysStr) : 14;

        // Day 3 Concept: Pass data to next Servlet via Request Scope
        request.setAttribute("selectedBooksList", selectedBooks);
        request.setAttribute("durationDays", durationDays);

        // Day 3 Concept: Forward control using RequestDispatcher
        RequestDispatcher rd = request.getRequestDispatcher("issueReceipt");
        rd.forward(request, response);
    }
}