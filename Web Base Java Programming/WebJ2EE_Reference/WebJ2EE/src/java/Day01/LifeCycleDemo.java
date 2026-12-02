package Day01;

import jakarta.servlet.GenericServlet;
import jakarta.servlet.Servlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServlet;
import java.io.IOException;
import java.io.PrintWriter;

//public class LifeCycleDemo implements Servlet{
//public class LifeCycleDemo extends GenericServlet{
public class LifeCycleDemo extends HttpServlet{


//    @Override
//    public void init(ServletConfig sc) throws ServletException {
//        System.out.println("Init Method Executed");
//    }
    @Override
    public void service(ServletRequest req, ServletResponse res) throws ServletException, IOException {
        PrintWriter out=res.getWriter();
        res.setContentType("Text/html");
        out.println("<body bgcolor='Cyan'>");
        out.println("<b><center>Hello Servlet...</center></b>");
        out.println("</body>");
    }
//     @Override
//    public void destroy() {   
//        System.out.println("Destroy Method Executed");
//    }
    
//    @Override
//    public ServletConfig getServletConfig() {
//        return null;
//    }
//    @Override
//    public String getServletInfo() {
//        return null;
//    }
}