
package Day02;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;



public class FetchSmallDataFromClient extends HttpServlet {

//   public void service(ServletRequest req, ServletResponse res) throws IOException{
//       PrintWriter out = res.getWriter();
//       res.setContentType("Text/html");
//       
//       out.println("Hello Servlet");
//       
//   }
    
    public void doGet(HttpServletRequest req , HttpServletResponse res) throws IOException{
        PrintWriter out = res.getWriter();
        res.setContentType("Text/html");
        
        String name = req.getParameter("nm");
        out.println("Hello "+name+" from doPost");
    }
    

}
