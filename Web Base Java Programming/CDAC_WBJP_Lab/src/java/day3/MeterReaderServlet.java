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
 * DAY 03: RequestDispatcher & Inter-Servlet Communication
 * This Servlet receives the meter reading from meterReader.html,
 * validates the readings, calculates units consumed, stores the calculation
 * in the Request Scope (setAttribute), and FORWARDS to BillCalculationServlet.
 */
@WebServlet(name = "MeterReaderServlet", urlPatterns = {"/mgmt"})
public class MeterReaderServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String preStr = request.getParameter("pre");
        String curStr = request.getParameter("cur");

        // Input validation
        if (preStr == null || curStr == null || preStr.trim().isEmpty() || curStr.trim().isEmpty()) {
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<h3>Error: Please enter both Previous and Current readings!</h3>");
                out.println("<a href='meterReader.html'>&larr; Back to Meter Form</a>");
            }
            return;
        }

        try {
            int previous = Integer.parseInt(preStr.trim());
            int current = Integer.parseInt(curStr.trim());

            if (current < previous) {
                response.setContentType("text/html;charset=UTF-8");
                try (PrintWriter out = response.getWriter()) {
                    out.println("<h3>Error: Current reading cannot be less than Previous reading!</h3>");
                    out.println("<a href='meterReader.html'>&larr; Back to Meter Form</a>");
                }
                return;
            }

            int unitsConsumed = current - previous;

            // STEP 1: Store data into Request Scope so the next servlet can access it
            request.setAttribute("preReading", previous);
            request.setAttribute("curReading", current);
            request.setAttribute("unitsConsumed", unitsConsumed);

            // STEP 2: Use RequestDispatcher to forward the request to the billing calculator
            System.out.println("[DAY 03] MeterReaderServlet forwarding " + unitsConsumed + " units to /calculateBill");
            RequestDispatcher rd = request.getRequestDispatcher("calculateBill");
            rd.forward(request, response);

        } catch (NumberFormatException e) {
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<h3>Error: Readings must be valid numeric values!</h3>");
                out.println("<a href='meterReader.html'>&larr; Back to Meter Form</a>");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
