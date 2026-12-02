
package day4;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "ShopServ", urlPatterns = {"/ShopServ", "/shop"})
public class ShopServ extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet ShopServ</title>");            
            out.println("</head>");
            out.println("<body>");
            
            String pName = request.getParameter("pn");
            String pQuan = request.getParameter("pq");

            String but1 = request.getParameter("atc");
            String but2 = request.getParameter("bill");

            if (but1 != null && pName != null && !pName.trim().isEmpty()) {
                Cookie ck = new Cookie(pName.trim(), pQuan != null ? pQuan.trim() : "0");
                ck.setMaxAge(60 * 60 * 12);
                if (pName.trim().equals("shirt")) {
                    ck.setMaxAge(0);
                }
                response.addCookie(ck);
                response.sendRedirect("onlineShopping.html");
                return;
            }

            if (but2 != null) {
                out.println("<h1>you have purchased</h1>");
                Cookie[] ck = request.getCookies();
                boolean hasItems = false;
                if (ck != null) {
                    for (Cookie c : ck) {
                        String name = c.getName();
                        if ("JSESSIONID".equals(name) || "treeForm_tree-hi".equals(name)) {
                            continue;
                        }
                        out.println(name + ":" + c.getValue() + "</br>");
                        hasItems = true;
                    }
                }
                if (!hasItems) {
                    out.println("<p>Cart is empty.</p>");
                }
            }
            
            out.println("<h1>Servlet ShopServ at " + request.getContextPath() + "</h1>");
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
