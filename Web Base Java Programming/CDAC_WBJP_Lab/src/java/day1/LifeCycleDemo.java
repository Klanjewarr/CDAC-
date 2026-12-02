package day1;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServlet;
import java.io.IOException;
import java.io.PrintWriter;

public class LifeCycleDemo extends HttpServlet {

    @Override
    public void init(ServletConfig sc) throws ServletException {
        super.init(sc);
        System.out.println("=================================================");
        System.out.println("[DAY 01] LifeCycleDemo -> init() executed ONCE");
        System.out.println("=================================================");
    }

    @Override
    public void service(ServletRequest req, ServletResponse res) throws ServletException, IOException {
        System.out.println("[DAY 01] LifeCycleDemo -> service() executed for incoming request on thread: " + Thread.currentThread().getName());
        
        res.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = res.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head><title>Day 1: Servlet Lifecycle Demo</title></head>");
            out.println("<body>");
            out.println("<h1>Hello from LifeCycleDemo Servlet!</h1>");
            out.println("<p>This Servlet extends <code>HttpServlet</code> and overrides <code>service()</code>.</p>");
            out.println("<p><b>Thread Handling Request:</b> " + Thread.currentThread().getName() + "</p>");
            out.println("<p>Check the NetBeans Output log to verify that <code>init()</code> ran once while <code>service()</code> runs on every refresh!</p>");
            out.println("<br/><a href='index.html'>&larr; Back to Lab Portal</a>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    @Override
    public void destroy() {
        System.out.println("=================================================");
        System.out.println("[DAY 01] LifeCycleDemo -> destroy() executed");
        System.out.println("=================================================");
        super.destroy();
    }
}
