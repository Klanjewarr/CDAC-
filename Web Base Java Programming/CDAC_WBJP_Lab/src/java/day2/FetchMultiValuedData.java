package day2;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "FetchMultiValuedData", urlPatterns = {"/FetchMultiValuedData"})
public class FetchMultiValuedData extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head><title>Selected Games</title></head>");
            out.println("<body>");
            out.println("<h2>Your Selected Games:</h2>");
            
            // KEY METHOD: getParameterValues returns String[]
            String[] myGames = request.getParameterValues("fg");
            
            if (myGames != null && myGames.length > 0) {
                out.println("<ul>");
                for (String game : myGames) {
                    out.println("<li>" + game + "</li>");
                }
                out.println("</ul>");
                out.println("<p>Successfully read array with " + myGames.length + " item(s)!</p>");
            } else {
                out.println("<p>No games were selected! Please check at least one box.</p>");
            }
            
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
