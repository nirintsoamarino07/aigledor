package affichage;

import constante.ConstanteDashboard;
import java.sql.Connection;
import user.UserEJB;
import utilitaire.UtilDB;

public class DashboardApjOpt extends Page {
   private DashboardGraph[] graphs;
   private String apres;
   private Page[] dataPages;

   public DashboardApjOpt(DashboardGraph[] graphs, UserEJB u) {
      this.setUtilisateur(u);
      this.setGraphs(graphs);
   }

   public void creerObjetPage() throws Exception {
      this.creerObjetPage(true);
   }

   public void creerObjetPage(boolean autoGraph) throws Exception {
      Connection con = null;

      try {
         con = (new UtilDB()).GetConn();

         for(DashboardGraph graph : this.getGraphs()) {
            if (graph != null) {
               if (graph.getPageRecherche() != null) {
                  graph.getPageRecherche().setIsGraphe(true);
               }

               if (graph.getPageRechercheGroupe() != null) {
                  graph.getPageRechercheGroupe().setIsGraphe(true);
               }

               if (autoGraph && graph.getEtat() < ConstanteDashboard.ETAT_PAGE_CREE) {
                  graph.creerObjetPage(con);
               }

               graph.setLien(this.getLien());
               graph.creerObjetGraph();
               graph.setLienPage(graph.getLienPage() + graph.getFormu().getListeCritereString());
               graph.makeHtml();
            }
         }

         DashboardGraphType[] ordre = new DashboardGraphType[]{DashboardGraphType.CARD, DashboardGraphType.PIE, DashboardGraphType.DOUGHNUT, DashboardGraphType.BAR, DashboardGraphType.LINE, DashboardGraphType.UNDEFINED};
         StringBuilder html = new StringBuilder();

         for(DashboardGraphType type : ordre) {
            StringBuilder rowContent = new StringBuilder();

            for(DashboardGraph graph : this.getGraphs()) {
               if (graph != null && graph.getType() == type) {
                  rowContent.append(graph.getHtml());
               }
            }

            if (rowContent.length() > 0) {
               html.append("<div class=\"row dashboard-row dashboard-row-").append(type.getVal()).append("\">").append(rowContent).append("</div>");
            }
         }

         this.setHtml(html.toString());
      } catch (Exception e) {
         throw e;
      } finally {
         if (con != null) {
            con.close();
         }

      }

   }

   public String getHtmlFormu() throws Exception {
      String html = this.getFormu().getHtmlEnsemble();
      return this.cacherMotsCles(html);
   }

   private String cacherMotsCles(String html) {
      return html.replaceFirst("(<div[^>]*class=\"mots-cless\"[^>]*)", "$1 style=\"display:none\"");
   }

   public DashboardGraph[] getGraphs() {
      return this.graphs;
   }

   public void setGraphs(DashboardGraph[] graphs) {
      Formulaire formu = null;

      for(DashboardGraph graph : graphs) {
         if (graph != null) {
            if (formu == null && graph.isAvecDate()) {
               formu = graph.getFormu();
            } else if (formu != null && graph.isAvecDate()) {
               graph.setFormu(formu);
            }

            graph.setUtilisateur(this.getUtilisateur());
         }
      }

      this.setFormu(formu);
      this.graphs = graphs;
   }

   public String getApres() {
      return this.apres;
   }

   public void setApres(String apres) {
      this.apres = apres;
   }

   public void setDataPages(Page[] dataPages) {
      this.dataPages = dataPages;
   }

   public Page[] getDataPages() {
      return this.dataPages;
   }
}
