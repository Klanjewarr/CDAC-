package library;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "IssueReceiptServlet", urlPatterns = {"/issueReceipt"})
public class IssueReceiptServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        // Day 4: Retrieve session attributes
        HttpSession session = request.getSession(false);
        String memberName = (String) session.getAttribute("memberName");
        String memberId = (String) session.getAttribute("memberId");

        // Day 3: Retrieve request attributes passed by forward()
        String[] books = (String[]) request.getAttribute("selectedBooksList");
        Integer days = (Integer) request.getAttribute("durationDays");

        // Day 1: Read global context parameters from web.xml
        String libName = getServletContext().getInitParameter("LibraryName");
        String fineRate = getServletContext().getInitParameter("DailyFineRate");

        // Output Formatted Receipt
        out.println("<!DOCTYPE html><html><head><title>Library Issue Slip</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; background:#f1f5f9; padding:40px; }");
        out.println(".receipt { background:white; max-width:600px; margin:auto; padding:30px; border-radius:8px; border-top:5px solid #2563eb; box-shadow:0 4px 6px rgba(0,0,0,0.1); }");
        out.println("h2, h3 { margin-top:0; color:#1e293b; }");
        out.println("table { width:100%; border-collapse:collapse; margin-top:15px; }");
        out.println("th, td { padding:10px; border-bottom:1px solid #e2e8f0; text-align:left; }");
        out.println(".btn { display:inline-block; padding:8px 16px; background:#dc2626; color:white; text-decoration:none; border-radius:4px; font-weight:bold; }");
        out.println("</style></head><body>");

        out.println("<div class='receipt'>");
        out.println("<h2>🏛️ " + libName + "</h2>");
        out.println("<h3>Official Book Issue Slip</h3>");
        out.println("<p><b>Member Name:</b> " + memberName + " (ID: " + memberId + ")</p>");
        out.println("<p><b>Loan Period:</b> " + days + " Days</p>");
        out.println("<p style='color:#b45309;'><b>Late Fine Policy:</b> Rs. " + fineRate + " per day after due date.</p>");

        out.println("<h4>Issued Titles:</h4>");
        out.println("<table>");
        out.println("<tr style='background:#f8fafc;'><th>#</th><th>Book Title</th></tr>");
        int count = 1;
        for (String book : books) {
            out.println("<tr><td>" + count++ + "</td><td>" + book + "</td></tr>");
        }
        out.println("</table>");

        out.println("<br/><br/>");
        out.println("<a href='book_catalog.html' style='color:#2563eb;'>&larr; Issue More Books</a> &nbsp;|&nbsp; ");
        out.println("<a href='memberLogout' class='btn'>Logout</a>");
        out.println("</div>");

        out.println("</body></html>");
    }
}