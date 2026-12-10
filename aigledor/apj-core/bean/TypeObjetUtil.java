package bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

/** @deprecated */
public class TypeObjetUtil extends GenUtil {
   public TypeObjet[] findTypeObjet(String nomTable, String id, String typ) throws Exception {
      try {
         TypeObjetUtil to = new TypeObjetUtil();
         to.setNomTable(nomTable);
         int[] a = new int[]{1, 2};
         String[] val = new String[a.length];
         val[0] = id;
         val[1] = typ;
         TypeObjet[] atypeobjet = (TypeObjet[])to.rechercher(a, val);
         return atypeobjet;
      } catch (Exception ex) {
         throw new Exception(ex.getMessage());
      }
   }

   public Object[] resultatLimit(int numBloc, ResultSet rs) {
      throw new UnsupportedOperationException("Method resultatLimit() not yet implemented.");
   }

   public Object[] resultatGen(ResultSet rs) {
      Object k;
      try {
         int i = 0;
         int k = 0;
         TypeObjet temp = null;

         Vector vect;
         for(vect = new Vector(); rs.next(); ++i) {
            temp = new TypeObjet(rs.getString(1), rs.getString(2), rs.getString(3));
            vect.add(i, temp);
         }

         TypeObjet[] retour;
         for(retour = new TypeObjet[i]; k < i; ++k) {
            retour[k] = (TypeObjet)vect.elementAt(k);
         }

         TypeObjet[] var8 = retour;
         return var8;
      } catch (Exception s) {
         System.out.println("Resultat ".concat(String.valueOf(String.valueOf(s.getMessage()))));
         k = null;
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL Type Objet ".concat(String.valueOf(String.valueOf(e.getMessage()))));
         }

      }

      return (Object[])k;
   }
}
