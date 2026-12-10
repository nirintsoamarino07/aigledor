package bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class TypeObjetClasseUtil extends GenUtil {
   private static final long serialVersionUID = -3722295495031696148L;

   public TypeObjetClasse[] findTypeObjetClasse(String nomTable, String id, String val, String desc, String idParent) throws Exception {
      try {
         TypeObjetClasseUtil to = new TypeObjetClasseUtil();
         to.setNomTable(nomTable);
         int[] a = new int[]{1, 2, 3, 4};
         String[] valeurs = new String[a.length];
         valeurs[0] = id;
         valeurs[1] = val;
         valeurs[2] = desc;
         valeurs[3] = idParent;
         TypeObjetClasse[] retour = (TypeObjetClasse[])to.rechercher(a, valeurs, "ORDER BY VAL ASC");
         return retour;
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
         TypeObjetClasse temp = null;

         Vector vect;
         for(vect = new Vector(); rs.next(); ++i) {
            temp = new TypeObjetClasse(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4));
            vect.add(i, temp);
         }

         TypeObjetClasse[] retour;
         for(retour = new TypeObjetClasse[i]; k < i; ++k) {
            retour[k] = (TypeObjetClasse)vect.elementAt(k);
         }

         TypeObjetClasse[] var7 = retour;
         return var7;
      } catch (Exception s) {
         System.out.println("Resultat TypeObjetClasse" + s.getMessage());
         k = null;
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL Type TypeObjetClasse " + e.getMessage());
         }

      }

      return (Object[])k;
   }
}
