package bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

/** @deprecated */
public class TypeObjetSupprimeUtil extends GenUtil {
   private static final long serialVersionUID = 4805940850425269963L;

   public Object[] resultatLimit(int numBloc, ResultSet rs) {
      throw new UnsupportedOperationException("Method resultatLimit() not yet implemented.");
   }

   public Object[] resultatGen(ResultSet rs) {
      Object k;
      try {
         int i = 0;
         int k = 0;
         TypeObjetSupprime temp = null;

         Vector vect;
         for(vect = new Vector(); rs.next(); ++i) {
            temp = new TypeObjetSupprime(rs.getString(1), rs.getString(2), rs.getString(3), rs.getDate(4), rs.getString(5), "");
            vect.add(i, temp);
         }

         TypeObjetSupprime[] retour;
         for(retour = new TypeObjetSupprime[i]; k < i; ++k) {
            retour[k] = (TypeObjetSupprime)vect.elementAt(k);
         }

         TypeObjetSupprime[] var7 = retour;
         return var7;
      } catch (Exception s) {
         System.out.println("Resultat TypeObjetSupprime:" + s.getMessage());
         k = null;
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL Type Objet Supprime" + e.getMessage());
         }

      }

      return (Object[])k;
   }
}
