package affichage;

import bean.ClassMAPTable;
import javax.servlet.http.HttpServletRequest;
import user.UserEJB;

public class PageInsertPopup extends PageInsert {
   protected String champReturn;
   protected String champUrl;

   public String getChampReturn() {
      return this.champReturn;
   }

   public void setChampReturn(String champReturn) {
      this.champReturn = champReturn;
   }

   public String getChampUrl() {
      return this.champUrl;
   }

   public void setChampUrl(String champUrl) {
      this.champUrl = champUrl;
   }

   public PageInsertPopup(ClassMAPTable o, HttpServletRequest req, UserEJB u) throws Exception {
      super(o, req, u);
   }

   public void makeFormulaire() throws Exception {
      super.makeFormulaire();
      this.setChampReturn(this.getReq().getParameter("champReturn"));
      this.setChampUrl(this.getReq().getParameter("champUrl"));
   }

   public String getHtmlAddOnPopup() {
      String rep = "";
      rep = rep + "<input type=\"hidden\" name=\"champReturn\" value=\"" + this.champReturn + "\" />";
      rep = rep + "<input type=\"hidden\" name=\"champUrl\" value=\"" + this.champUrl + "\" />";
      rep = rep + "<input type=\"hidden\" name=\"rajoutLien\" value=\"champReturn-champUrl" + this.getRajoutLienAPartirChampUrl() + "\" />";
      return rep;
   }

   private String getRajoutLienAPartirChampUrl() {
      String[] champs = this.champUrl.split(";");
      return champs[0].compareToIgnoreCase(champs[1]) != 0 ? "-" + champs[1] : "";
   }
}
