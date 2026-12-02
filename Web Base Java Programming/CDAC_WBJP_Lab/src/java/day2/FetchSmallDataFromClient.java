package day2;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

public class FetchSmallDataFromClient extends HttpServlet {

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("text/html;charset=UTF-8");
        PrintWriter out = res.getWriter();
        
        String name = req.getParameter("nm");
        if (name == null || name.trim().isEmpty()) {
            name = "Guest User";
        }
        
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head><title>Small Data Result</title></head>");
        out.println("<body>");
        out.println("<h2>Greeting Response (doGet)</h2>");
        out.println("<p>Hello, <b>" + name + "</b>!</p>");
        out.println("<p>Data fetched using: <code>request.getParameter(\"nm\")</code></p>");
        out.println("<a href='day2_forms.html'>&larr; Back to Forms</a> | <a href='index.html'>Home</a>");
        out.println("</body></html>");
    }
}
