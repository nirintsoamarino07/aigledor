package historique;

import bean.GenUtil;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class AnnulationUtilisateurUtil extends GenUtil {
   public AnnulationUtilisateurUtil() {
      super("AnnulationUtilisateur");
   }

   public Object[] resultatLimit(int numBloc, ResultSet rs) {
      throw new UnsupportedOperationException("Method resultatLimit() not yet implemented.");
   }

   public Object[] resultatGen(ResultSet rs) {
      Object k;
      try {
         int i = 0;
         int k = 0;
         AnnulationUtilisateur temp = null;

         Vector vect;
         for(vect = new Vector(); rs.next(); ++i) {
            temp = new AnnulationUtilisateur(rs.getString(1), rs.getString(2), rs.getDate(3));
            vect.add(i, temp);
         }

         AnnulationUtilisateur[] retour;
         for(retour = new AnnulationUtilisateur[i]; k < i; ++k) {
            retour[k] = (AnnulationUtilisateur)vect.elementAt(k);
         }

         AnnulationUtilisateur[] var7 = retour;
         return var7;
      } catch (Exception s) {
         System.out.println("AnnulationUtilisateur " + s.getMessage());
         k = null;
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL AnnulationUtilisateur " + e.getMessage());
         }

      }

      return (Object[])k;
   }
}
