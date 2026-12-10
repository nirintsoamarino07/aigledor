package affichage;

import bean.ClassMAPTable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import javax.servlet.http.HttpSession;

public class DonneesExport {
   public static final String PARAMETRE = "cleExport";
   private static final String ATTRIBUT_SESSION = "apj.donneesExport";
   private static final int NOMBRE_MAX_PAGES = 5;
   private final ClassMAPTable[] liste;
   private final boolean complet;

   private DonneesExport(ClassMAPTable[] liste, boolean complet) {
      this.liste = liste;
      this.complet = complet;
   }

   public ClassMAPTable[] getListe() {
      return this.liste;
   }

   public boolean isComplet() {
      return this.complet;
   }

   public static String stocker(HttpSession session, ClassMAPTable[] liste, boolean complet) {
      if (session != null && liste != null) {
         String cle = UUID.randomUUID().toString();
         synchronized(session) {
            getCache(session).put(cle, new DonneesExport(liste, complet));
            return cle;
         }
      } else {
         return null;
      }
   }

   public static DonneesExport recuperer(HttpSession session, String cle) {
      if (session != null && cle != null && !cle.trim().isEmpty()) {
         synchronized(session) {
            Object cache = session.getAttribute("apj.donneesExport");
            return cache instanceof Map ? (DonneesExport)((Map)cache).get(cle) : null;
         }
      } else {
         return null;
      }
   }

   private static Map<String, DonneesExport> getCache(HttpSession session) {
      Object cache = session.getAttribute("apj.donneesExport");
      if (cache instanceof Map) {
         return (Map)cache;
      } else {
         Map<String, DonneesExport> nouveau = new LinkedHashMap<String, DonneesExport>() {
            protected boolean removeEldestEntry(Map.Entry<String, DonneesExport> eldest) {
               return this.size() > 5;
            }
         };
         session.setAttribute("apj.donneesExport", nouveau);
         return nouveau;
      }
   }
}
