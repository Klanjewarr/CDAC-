<%-- 
    Document   : calculator
    Created on : 27-Nov-2026, 6:34:52 pm
    Author     : kanch
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Calculator - JSP Include Demo</title>
    </head>
    <body>
        <%@include file="header.html" %>
        
        <div>
            <%
                String user = (String) session.getAttribute("user");
                if (user != null && !user.trim().isEmpty()) {
            %>
                <div>
                    Welcome, <b><%= user %></b>! (Session ID: <%= session.getId() %>)
                    <br><a href="LogoutServ">Logout</a>
                </div>
            <%
                }
            %>

            <h2>JSP Calculator</h2>
            <p>Demonstrating JSP Directives (&lt;%@include%&gt;), Expressions (&lt;%= %&gt;), and Scriptlets (&lt;% %&gt;).</p>
            
            <form method="post" action="calculator.jsp">
                <div>
                    <label>First Number:</label>
                    <input type="number" step="any" name="num1" value="<%= request.getParameter("num1") != null ? request.getParameter("num1") : "" %>" required>
                </div>
                <div>
                    <label>Second Number:</label>
                    <input type="number" step="any" name="num2" value="<%= request.getParameter("num2") != null ? request.getParameter("num2") : "" %>" required>
                </div>
                <div>
                    <label>Operation:</label>
                    <select name="op">
                        <option value="add" <%= "add".equals(request.getParameter("op")) ? "selected" : "" %>>Addition (+)</option>
                        <option value="sub" <%= "sub".equals(request.getParameter("op")) ? "selected" : "" %>>Subtraction (-)</option>
                        <option value="mul" <%= "mul".equals(request.getParameter("op")) ? "selected" : "" %>>Multiplication (*)</option>
                        <option value="div" <%= "div".equals(request.getParameter("op")) ? "selected" : "" %>>Division (/)</option>
                    </select>
                </div>
                <input type="submit" value="Calculate">
            </form>

            <%
                String n1Str = request.getParameter("num1");
                String n2Str = request.getParameter("num2");
                String op = request.getParameter("op");
                
                if (n1Str != null && n2Str != null && op != null) {
                    try {
                        double n1 = Double.parseDouble(n1Str);
                        double n2 = Double.parseDouble(n2Str);
                        double res = 0;
                        boolean valid = true;
                        String opSymbol = "+";

                        if ("add".equals(op)) {
                            res = n1 + n2;
                            opSymbol = "+";
                        } else if ("sub".equals(op)) {
                            res = n1 - n2;
                            opSymbol = "-";
                        } else if ("mul".equals(op)) {
                            res = n1 * n2;
                            opSymbol = "*";
                        } else if ("div".equals(op)) {
                            opSymbol = "/";
                            if (n2 == 0) {
                                valid = false;
                                out.println("<div>Error: Division by zero is not allowed!</div>");
                            } else {
                                res = n1 / n2;
                            }
                        }

                        if (valid) {
            %>
                            <div>
                                Result: <b><%= n1 %></b> <%= opSymbol %> <b><%= n2 %></b> = <b><%= res %></b>
                            </div>
            <%
                        }
                    } catch (NumberFormatException e) {
                        out.println("<div>Error: Invalid numeric input!</div>");
                    }
                }
            %>

            <div>
                <br>
                <a href="index.html">&larr; Back to CDAC Lab Portal</a>
            </div>
        </div>

        <%@include file="footer.jsp" %>
    </body>
</html>
