package day3;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * DAY 03: BillCalculationServlet
 * Target of RequestDispatcher.forward().
 * Reads data passed via request.getAttribute() and rates configured in web.xml via ServletContext.
 */
@WebServlet(name = "BillCalculationServlet", urlPatterns = {"/calculateBill"})
public class BillCalculationServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");

        // STEP 1: Retrieve attributes set by MeterReaderServlet
        Integer pre = (Integer) request.getAttribute("preReading");
        Integer cur = (Integer) request.getAttribute("curReading");
        Integer units = (Integer) request.getAttribute("unitsConsumed");

        if (units == null) {
            // Direct unauthorized or improper access
            response.sendRedirect("meterReader.html");
            return;
        }

        // STEP 2: Lookup global tariff from ServletContext (<context-param> in web.xml)
        String rateParam = getServletContext().getInitParameter("RatePerUnit");
        double ratePerUnit = (rateParam != null) ? Double.parseDouble(rateParam) : 6.50;
        double fixedCharges = 50.0;
        double energyCharges = units * ratePerUnit;
        double totalBill = energyCharges + fixedCharges;

        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Electricity Bill Invoice</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h2>CDAC Electricity Board Bill</h2>");
            out.println("<p>Computed dynamically via <code>RequestDispatcher.forward()</code></p>");
            out.println("<table border='1' cellpadding='8'>");
            out.println("<tr><td>Previous Reading:</td><td><b>" + pre + "</b></td></tr>");
            out.println("<tr><td>Current Reading:</td><td><b>" + cur + "</b></td></tr>");
            out.println("<tr><td>Units Consumed:</td><td><b>" + units + " Units</b></td></tr>");
            out.println("<tr><td>Tariff Rate (from web.xml):</td><td>Rs. " + ratePerUnit + " / unit</td></tr>");
            out.println("<tr><td>Energy Charges:</td><td>Rs. " + String.format("%.2f", energyCharges) + "</td></tr>");
            out.println("<tr><td>Fixed Meter Rent:</td><td>Rs. " + String.format("%.2f", fixedCharges) + "</td></tr>");
            out.println("<tr><td><b>Grand Total Payable:</b></td><td><b>Rs. " + String.format("%.2f", totalBill) + "</b></td></tr>");
            out.println("</table>");
            out.println("<br/><a href='meterReader.html'>&larr; Calculate Another Bill</a>");
            out.println(" &nbsp; <a href='index.html'>Home</a>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
