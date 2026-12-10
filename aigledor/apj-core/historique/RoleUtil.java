package historique;

import bean.GenUtil;
import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class RoleUtil extends GenUtil implements Serializable, Cloneable {
   public RoleUtil() {
      super("roles");
   }

   public MapRoles rechercheById(int id) {
      MapRoles retour = ((MapRoles[])((MapRoles[])this.rechercher(1, String.valueOf(id))))[0];
      return retour;
   }

   public MapRoles rechercheByDesc(String desc) {
      MapRoles retour = ((MapRoles[])((MapRoles[])this.rechercher(2, desc)))[0];
      return retour;
   }

   public Object[] resultatGen(ResultSet rs) {
      Object k;
      try {
         int i = 0;
         int k = 0;
         MapRoles temp = null;

         Vector vect;
         for(vect = new Vector(); rs.next(); ++i) {
            temp = new MapRoles(rs.getString(1), rs.getString(2));
            vect.add(i, temp);
         }

         MapRoles[] retour;
         for(retour = new MapRoles[i]; k < i; ++k) {
            retour[k] = (MapRoles)vect.elementAt(k);
         }

         MapRoles[] var7 = retour;
         return var7;
      } catch (Exception s) {
         System.out.println("Resultat " + s.getMessage());
         k = null;
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL HistoriqueOrdUtil " + e.getMessage());
         }

      }

      return (Object[])k;
   }

   public Object[] resultatLimit(int numBloc, ResultSet rs) {
      return null;
   }
}
