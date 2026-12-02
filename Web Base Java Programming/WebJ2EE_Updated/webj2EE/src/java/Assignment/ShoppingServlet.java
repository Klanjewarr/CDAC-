
package Assignment;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "ShoppingServlet", urlPatterns = {"/bill"})
public class ShoppingServlet extends HttpServlet {

    private static final String[] PRODUCTS = {"Apple", "Milk", "Rice", "Sugar"};

    /**
     * Represents a single line item in the user's shopping list.
     */
    private static class CartItem {
        private final String product;
        private final int price;
        private int quantity;

        CartItem(String product, int price, int quantity) {
            this.product = product;
            this.price = price;
            this.quantity = quantity;
        }

        int getTotal() {
            return price * quantity;
        }
    }

    @SuppressWarnings("unchecked")
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect("Login");
            return;
        }
        String username = (String) session.getAttribute("username");

        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }

        String action = request.getParameter("action");
        StringBuilder message = new StringBuilder();

        if ("clear".equals(action)) {
            cart.clear();
            message.append("Shopping list cleared.");
        } else if ("remove".equals(action)) {
            String removeProduct = request.getParameter("product");
            if (removeProduct != null) {
                cart.removeIf(item -> item.product.equals(removeProduct));
                message.append(escapeHtml(removeProduct)).append(" removed from list.");
            }
        } else {
            // Support multi-select checkboxes ("products") as well as single-item ("product" + "quantity")
            String[] selectedProducts = request.getParameterValues("products");
            if (selectedProducts != null && selectedProducts.length > 0) {
                for (String product : selectedProducts) {
                    int qty = parsePositiveInt(request.getParameter("qty_" + product), 1);
                    addItemToCart(cart, product, qty, response, message);
                }
            } else {
                String singleProduct = request.getParameter("product");
                String singleQtyParam = request.getParameter("quantity");
                if (singleProduct != null && !singleProduct.trim().isEmpty()) {
                    int qty = parsePositiveInt(singleQtyParam, 1);
                    addItemToCart(cart, singleProduct.trim(), qty, response, message);
                }
            }
        }

        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Shopping Bill</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; background: #f4f6f9; margin: 0; padding: 30px; color: #222; }");
            out.println(".container { max-width: 820px; margin: 0 auto; background: #fff; padding: 24px 28px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.08); }");
            out.println("h2, h3 { margin-top: 0; color: #1e293b; }");
            out.println(".subtitle { color: #475569; margin-bottom: 18px; }");
            out.println(".notice { background: #eff6ff; border-left: 4px solid #2563eb; padding: 10px 14px; margin-bottom: 18px; color: #1e3a8a; }");
            out.println("table { width: 100%; border-collapse: collapse; margin-bottom: 20px; }");
            out.println("th, td { padding: 12px 14px; border: 1px solid #cbd5e1; }");
            out.println("th { background: #1e293b; color: #fff; text-align: left; }");
            out.println("td.num, th.num { text-align: right; }");
            out.println("tbody tr:nth-child(even) { background: #f8fafc; }");
            out.println("tfoot td { background: #f1f5f9; font-weight: bold; font-size: 16px; }");
            out.println(".grand-total { color: #0f766e; font-size: 18px; }");
            out.println(".add-box { background: #f8fafc; border: 1px solid #e2e8f0; padding: 16px; border-radius: 6px; margin-bottom: 20px; }");
            out.println(".add-box select, .add-box input[type='number'] { padding: 7px 10px; border: 1px solid #94a3b8; border-radius: 4px; margin-right: 10px; }");
            out.println(".btn { background: #2563eb; color: #fff; border: none; padding: 8px 14px; border-radius: 4px; cursor: pointer; text-decoration: none; font-size: 14px; display: inline-block; }");
            out.println(".btn:hover { background: #1d4ed8; }");
            out.println(".btn-danger { background: #dc2626; }");
            out.println(".btn-danger:hover { background: #b91c1c; }");
            out.println(".btn-secondary { background: #475569; }");
            out.println(".btn-secondary:hover { background: #334155; }");
            out.println(".actions { display: flex; gap: 10px; align-items: center; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");

            out.println("<h2>Shopping Bill</h2>");
            out.println("<p class='subtitle'>Welcome, <strong>" + escapeHtml(username) + "</strong></p>");

            if (message.length() > 0) {
                out.println("<div class='notice'>" + message.toString() + "</div>");
            }

            // Quick form to add another item directly to the list
            out.println("<div class='add-box'>");
            out.println("<form action='bill' method='post'>");
            out.println("<strong>Add Item to List:</strong> ");
            out.println("<select name='product'>");
            for (String p : PRODUCTS) {
                out.println("<option value='" + p + "'>" + p + "</option>");
            }
            out.println("</select>");
            out.println("Qty: <input type='number' name='quantity' value='1' min='1' required>");
            out.println("<button type='submit' class='btn'>Add Item</button>");
            out.println("</form>");
            out.println("</div>");

            if (cart.isEmpty()) {
                out.println("<p>Your shopping list is empty. Add items above or return to the product catalog.</p>");
            } else {
                int grandTotal = 0;
                int totalQuantity = 0;

                out.println("<table>");
                out.println("<thead>");
                out.println("<tr>");
                out.println("<th>#</th>");
                out.println("<th>Product</th>");
                out.println("<th class='num'>Price (Rs.)</th>");
                out.println("<th class='num'>Quantity</th>");
                out.println("<th class='num'>Total (Rs.)</th>");
                out.println("<th>Action</th>");
                out.println("</tr>");
                out.println("</thead>");
                out.println("<tbody>");

                int index = 1;
                for (CartItem item : cart) {
                    int itemTotal = item.getTotal();
                    grandTotal += itemTotal;
                    totalQuantity += item.quantity;

                    out.println("<tr>");
                    out.println("<td>" + index++ + "</td>");
                    out.println("<td>" + escapeHtml(item.product) + "</td>");
                    out.println("<td class='num'>" + item.price + "</td>");
                    out.println("<td class='num'>" + item.quantity + "</td>");
                    out.println("<td class='num'>" + itemTotal + "</td>");
                    out.println("<td><a class='btn btn-danger' href='bill?action=remove&amp;product=" + escapeHtml(item.product) + "'>Remove</a></td>");
                    out.println("</tr>");
                }

                out.println("</tbody>");
                out.println("<tfoot>");
                out.println("<tr>");
                out.println("<td colspan='3'>Total of All Items (" + cart.size() + " products)</td>");
                out.println("<td class='num'>" + totalQuantity + "</td>");
                out.println("<td class='num grand-total'>Rs. " + grandTotal + "</td>");
                out.println("<td></td>");
                out.println("</tr>");
                out.println("</tfoot>");
                out.println("</table>");

                out.println("<h3>Grand Total: Rs. " + grandTotal + "</h3>");
            }

            out.println("<div class='actions'>");
            out.println("<a href='Login' class='btn btn-secondary'>Back to Product Catalog</a>");
            if (!cart.isEmpty()) {
                out.println("<a href='bill?action=clear' class='btn btn-danger'>Clear List</a>");
            }
            out.println("<a href='Login?action=logout' class='btn btn-danger'>Logout</a>");
            out.println("</div>");

            out.println("</div>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    private void addItemToCart(List<CartItem> cart, String product, int qty,
            HttpServletResponse response, StringBuilder message) {
        String priceValue = getServletContext().getInitParameter(product);
        if (priceValue == null) {
            if (message.length() > 0) {
                message.append("<br>");
            }
            message.append("Price not found for ").append(escapeHtml(product)).append(".");
            return;
        }

        int price = Integer.parseInt(priceValue.trim());

        Cookie c1 = new Cookie("product", product);
        Cookie c2 = new Cookie("quantity", String.valueOf(qty));
        response.addCookie(c1);
        response.addCookie(c2);

        for (CartItem existing : cart) {
            if (existing.product.equals(product)) {
                existing.quantity += qty;
                return;
            }
        }
        cart.add(new CartItem(product, price, qty));
    }

    private int parsePositiveInt(String raw, int fallback) {
        if (raw == null || raw.trim().isEmpty()) {
            return fallback;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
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
