package historique;

import bean.GenUtil;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class ObjetUtil extends GenUtil {
   public ObjetUtil() {
      super("objet");
   }

   public Object[] resultatLimit(int numBloc, ResultSet rs) {
      throw new UnsupportedOperationException("Method resultatLimit() not yet implemented.");
   }

   public Object[] resultatGen(ResultSet rs) {
      Object k;
      try {
         int i = 0;
         int k = 0;
         Objet temp = null;

         Vector vect;
         for(vect = new Vector(); rs.next(); ++i) {
            temp = new Objet(rs.getString(1), rs.getString(2));
            vect.add(i, temp);
         }

         Objet[] retour;
         for(retour = new Objet[i]; k < i; ++k) {
            retour[k] = (Objet)vect.elementAt(k);
         }

         Objet[] var7 = retour;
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
            System.out.println("Erreur Fermeture SQL Operation Util " + e.getMessage());
         }

      }

      return (Object[])k;
   }
}
