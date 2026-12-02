package day2;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Enumeration;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class FetchLargeDataFromClient extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head><title>Family Details</title></head>");
            out.println("<body>");
            out.println("<h2>Dynamic Parameter Enumeration</h2>");
            out.println("<p>Iterated dynamically via <code>request.getParameterNames()</code>:</p>");
            out.println("<table border='1' cellpadding='8'>");
            out.println("<tr><th>Parameter Name (Key)</th><th>Submitted Value</th></tr>");
            
            Enumeration<String> en = request.getParameterNames();
            while (en.hasMoreElements()) {
                String pName = en.nextElement();
                String pValue = request.getParameter(pName);
                out.println("<tr>");
                out.println("<td><code>" + pName + "</code></td>");
                out.println("<td>" + (pValue != null ? pValue : "") + "</td>");
                out.println("</tr>");
            }
            out.println("</table>");
            out.println("<br/><a href='day2_forms.html'>&larr; Back to Forms</a> | <a href='index.html'>Home</a>");
            out.println("</body></html>");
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
}
