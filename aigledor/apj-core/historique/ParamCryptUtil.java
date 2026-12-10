package historique;

import bean.GenUtil;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class ParamCryptUtil extends GenUtil {
   public ParamCryptUtil() {
      super("ParamCrypt");
   }

   public ParamCryptUtil(Connection c) {
      super("ParamCrypt", c);
   }

   public Object[] resultatGen(ResultSet rs) {
      Object k;
      try {
         int i = 0;
         int k = 0;
         ParamCrypt temp = null;

         Vector vect;
         for(vect = new Vector(); rs.next(); ++i) {
            temp = new ParamCrypt(rs.getString(1), rs.getInt(2), rs.getInt(3), rs.getString(4));
            vect.add(i, temp);
         }

         ParamCrypt[] retour;
         for(retour = new ParamCrypt[i]; k < i; ++k) {
            retour[k] = (ParamCrypt)vect.elementAt(k);
         }

         ParamCrypt[] var7 = retour;
         return var7;
      } catch (Exception s) {
         System.out.println("Recherche ParamCrypt " + s.getMessage());
         k = null;
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL ParamCrypt " + e.getMessage());
         }

      }

      return (Object[])k;
   }

   public Object[] resultatLimit(int numBloc, ResultSet rs) {
      throw new UnsupportedOperationException("Method resultatLimit() not yet implemented.");
   }
}
