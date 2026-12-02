package day3;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * DAY 03: Page Navigation Comparison Demo
 * Explains forward() vs include() vs sendRedirect() practically.
 */
@WebServlet(name = "NavigationDemoServlet", urlPatterns = {"/navDemo"})
public class NavigationDemoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String mode = request.getParameter("mode");
        
        if ("redirect".equalsIgnoreCase(mode)) {
            // Client-side redirect: Browser gets HTTP 302 and sends a brand new request to index.html
            System.out.println("[DAY 03] Redirecting client to index.html");
            response.sendRedirect("index.html");
            return;
        }
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        if ("include".equalsIgnoreCase(mode)) {
            // Server-side include: Combines content from multiple servlets/pages
            out.println("<div>");
            out.println("<h3>[Parent Servlet Output Before Include]</h3>");
            
            RequestDispatcher rd = request.getRequestDispatcher("smalldata?nm=IncludedChild");
            rd.include(request, response);
            
            out.println("<h3>[Parent Servlet Output After Include]</h3>");
            out.println("</div>");
            return;
        }

        // Default: Explanatory UI
        out.println("<!DOCTYPE html><html><head><title>Navigation Demo</title></head><body>");
        out.println("<h2>Day 3: Navigation Architecture Demo</h2>");
        out.println("<ul>");
        out.println("<li><a href='navDemo?mode=include'>Test RequestDispatcher.include()</a></li>");
        out.println("<li><a href='navDemo?mode=redirect'>Test response.sendRedirect()</a></li>");
        out.println("</ul>");
        out.println("<a href='index.html'>&larr; Home</a>");
        out.println("</body></html>");
    }
}
