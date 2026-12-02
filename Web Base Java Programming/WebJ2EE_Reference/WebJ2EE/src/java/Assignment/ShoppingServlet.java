/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package Assignment;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 *
 * @author ASUS
 */
@WebServlet(name = "ShoppingServlet", urlPatterns = {"/bill"})
public class ShoppingServlet extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet ShoppingServlet</title>");
            out.println("</head>");
            out.println("<body>");

            HttpSession session = request.getSession(false);
            
            String username = (String) session.getAttribute("username");


            String product = request.getParameter("product");
            String quantity = request.getParameter("quantity");

            Cookie c1 = new Cookie("product", product);
            Cookie c2 = new Cookie("quantity", quantity);

            response.addCookie(c1);
            response.addCookie(c2);

            // Get price from web.xml
            String priceValue
                    = getServletContext().getInitParameter(product);

            if (priceValue == null) {
                out.println("Product price not found!");
                return;
            }

            int price = Integer.parseInt(priceValue);

            int qty = Integer.parseInt(quantity);
            int total = price * qty;

            // Display bill
            out.println("<html>");
            out.println("<head><title>Shopping Bill</title></head>");
            out.println("<body>");

            out.println("<h2>Shopping Bill</h2>");
            out.println("<h3>Welcome " + username + "</h3>");

            out.println("<table border='1' cellpadding='10'>");

            out.println("<tr>");
            out.println("<th>Product</th>");
            out.println("<th>Price</th>");
            out.println("<th>Quantity</th>");
            out.println("<th>Total</th>");
            out.println("</tr>");

            out.println("<tr>");
            out.println("<td>" + product + "</td>");
            out.println("<td>" + price + "</td>");
            out.println("<td>" + quantity + "</td>");
            out.println("<td>" + total + "</td>");
            out.println("</tr>");

            out.println("</table>");

            out.println("<h3>Grand Total: Rs. " + total + "</h3>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
