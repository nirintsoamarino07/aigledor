package affichage;

import java.io.IOException;
import java.io.OutputStream;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(
   name = "ServletInline",
   urlPatterns = {"/pdfInline"}
)
public class ServletInline extends HttpServlet {
   protected void doPost(HttpServletRequest arg0, HttpServletResponse arg1) throws ServletException, IOException {
      OutputStream os = arg1.getOutputStream();

      try {
         String id = arg0.getParameter("id");
         String var5 = arg0.getParameter("classe");
      } catch (Exception e) {
         e.printStackTrace();
      } finally {
         os.close();
      }

   }

   protected void doGet(HttpServletRequest arg0, HttpServletResponse arg1) throws ServletException, IOException {
   }
}
