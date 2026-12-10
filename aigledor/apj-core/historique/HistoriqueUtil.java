package historique;

import bean.GenUtil;
import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class HistoriqueUtil extends GenUtil implements Serializable, Cloneable {
   public HistoriqueUtil() {
      super("Historique", "historique.MapHistorique");
      System.out.println("ca y ets");
   }

   public int testException() throws Exception {
      try {
         throw new Exception("HistoriqueUtil");
      } catch (Exception ex) {
         throw new Exception("Exception aty @ " + ex.getMessage());
      }
   }

   public MapHistorique[] rechercheById(String ref) {
      MapHistorique[] retour = (MapHistorique[])this.rechercher(4, ref);
      return retour;
   }

   public MapHistorique[] rechercheActeur(String user) {
      MapHistorique[] retour = (MapHistorique[])this.rechercher(6, user);
      return retour;
   }

   public MapHistorique[] rechercheHeureAction(String action, String ref) {
      try {
         int[] a = new int[]{4, 5};
         String[] val = new String[a.length];
         val[0] = new String(ref);
         val[1] = new String(action);
         MapHistorique[] retour = (MapHistorique[])this.rechercher(a, val);
         return retour;
      } catch (Exception var6) {
         return null;
      }
   }

   public MapHistorique[] rechercheByRefDate(String refUser, String daty) {
      try {
         int[] a = new int[]{2, 6};
         String[] val = new String[a.length];
         val[0] = daty;
         val[1] = refUser;
         MapHistorique[] retour = (MapHistorique[])this.rechercher(a, val);
         return retour;
      } catch (Exception var6) {
         return null;
      }
   }

   public MapHistorique[] rechercheHisto(String refUser, String objet, String action, String daty) {
      try {
         int[] a = new int[]{2, 4, 5, 6};
         String[] val = new String[a.length];
         val[0] = new String(daty);
         val[1] = new String(objet);
         val[2] = new String(action);
         val[3] = new String(refUser);
         MapHistorique[] retour = (MapHistorique[])this.rechercher(a, val);
         return retour;
      } catch (Exception var8) {
         return null;
      }
   }

   public MapHistorique[] recherche(int[] numChamp, Object[] valeur) {
      try {
         MapHistorique[] retour = (MapHistorique[])this.rechercher(numChamp, valeur);
         return retour;
      } catch (Exception var4) {
         return null;
      }
   }

   public Object[] resultatGen(ResultSet rs) {
      Object k;
      try {
         int i = 0;
         int k = 0;
         MapHistorique temp = null;

         Vector vect;
         for(vect = new Vector(); rs.next(); ++i) {
            temp = new MapHistorique(rs.getString(1), rs.getDate(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7));
            vect.add(i, temp);
         }

         MapHistorique[] retour;
         for(retour = new MapHistorique[i]; k < i; ++k) {
            retour[k] = (MapHistorique)vect.elementAt(k);
         }

         MapHistorique[] var7 = retour;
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
