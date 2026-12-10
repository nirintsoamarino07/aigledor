package utilitaire;

import bean.CGenUtil;
import bean.UnionIntraTable;
import java.sql.Connection;

public class UtilitaireMetier {
   public static String mapperMereToFille(String nomtableMappage, String nomFonctMap, String suffixeMap, String idMere, String idFille, String rem, String montant, String refU, Connection c) throws Exception {
      return mapperMereToFille(nomtableMappage, nomFonctMap, suffixeMap, idMere, idFille, rem, montant, refU, "0", c);
   }

   public static String mapperMereToFille(String nomtableMappage, String nomFonctMap, String suffixeMap, String idMere, String idFille, String rem, String montant, String refU, String etat, Connection c) throws Exception {
      try {
         int[] var10000 = new int[]{2, 3};
         String[] var17 = new String[]{idMere, idFille};
         UnionIntraTable uit = new UnionIntraTable();
         uit.setNomTable(nomtableMappage);
         uit.setId1(idMere);
         uit.setId2(idFille);
         UnionIntraTable[] uu = (UnionIntraTable[])CGenUtil.rechercher(uit, (String[])null, (String[])null, c, "");
         if (uu.length > 0) {
            throw new Exception("Objet dï¿½jï¿½ attribuï¿½");
         } else {
            UnionIntraTable u = null;
            u = new UnionIntraTable(nomtableMappage, nomFonctMap, suffixeMap, idMere, idFille, rem, Utilitaire.stringToDouble(montant), Utilitaire.stringToInt(etat));
            u.insertToTableWithHisto(refU, c);
            return u.getId();
         }
      } catch (Exception ex) {
         ex.printStackTrace();
         c.rollback();
         return null;
      }
   }

   public static String mapperMereToFille(String nomtableMappage, String nomFonctMap, String suffixeMap, String idMere, String idFille, String rem, String montant, String refU, String etat) throws Exception {
      Connection c = null;

      String var11;
      try {
         c = (new UtilDB()).GetConn();
         c.setAutoCommit(false);
         String g = mapperMereToFille(nomtableMappage, nomFonctMap, suffixeMap, idMere, idFille, rem, montant, refU, etat, c);
         c.commit();
         var11 = g;
         return var11;
      } catch (Exception var15) {
         c.rollback();
         var11 = null;
      } finally {
         if (c != null) {
            c.close();
         }

      }

      return var11;
   }

   public static String mapperMereToFille(String nomtableMappage, String nomFonctMap, String suffixeMap, String idMere, String idFille, String rem, String montant, String refU) throws Exception {
      return mapperMereToFille(nomtableMappage, nomFonctMap, suffixeMap, idMere, idFille, rem, montant, refU, "0");
   }

   public static void deleteMereToFille(String nomtable, String idMere, String idFille, String refU, Connection c) throws Exception {
      try {
         UnionIntraTable uti = new UnionIntraTable();
         uti.setNomTable(nomtable);
         uti.setId1(idMere);
         uti.setId2(idFille);
         UnionIntraTable[] ui = (UnionIntraTable[])CGenUtil.rechercher(uti, (String[])null, (String[])null, c, "");
         if (ui != null && ui.length > 0) {
            ui[0].setNomTable(nomtable);
            ui[0].deleteToTableWithHisto(refU, c);
         }

      } catch (Exception ex) {
         ex.printStackTrace();
         throw new Exception(ex.getMessage());
      }
   }

   public static String mapperMereToFilleMetier(String nomtableMappage, String nomFonctMap, String suffixeMap, String idMere, String idFille, String rem, String montant, String refU) throws Exception {
      return mapperMereToFilleMetier(nomtableMappage, nomFonctMap, suffixeMap, idMere, idFille, rem, montant, refU, "0");
   }

   public static String mapperMereToFilleMetier(String nomtableMappage, String nomFonctMap, String suffixeMap, String idMere, String idFille, String rem, String montant, String refU, String etat) throws Exception {
      Connection c = null;

      String var11;
      try {
         c = (new UtilDB()).GetConn();
         c.setAutoCommit(false);
         String g = mapperMereToFilleMetier(nomtableMappage, nomFonctMap, suffixeMap, idMere, idFille, rem, montant, refU, etat, c);
         c.commit();
         var11 = g;
         return var11;
      } catch (Exception var15) {
         c.rollback();
         var11 = null;
      } finally {
         if (c != null) {
            c.close();
         }

      }

      return var11;
   }

   public static String mapperMereToFilleMetier(String nomtableMappage, String nomFonctMap, String suffixeMap, String idMere, String idFille, String rem, String montant, String refU, Connection c) throws Exception {
      return mapperMereToFilleMetier(nomtableMappage, nomFonctMap, suffixeMap, idMere, idFille, rem, montant, refU, "0", c);
   }

   public static String mapperMereToFilleMetier(String nomtableMappage, String nomFonctMap, String suffixeMap, String idMere, String idFille, String rem, String montant, String refU, String etat, Connection c) throws Exception {
      try {
         int[] var10000 = new int[]{2, 3};
         String[] var17 = new String[]{idMere, idFille};
         UnionIntraTable uit = new UnionIntraTable();
         uit.setNomTable(nomtableMappage);
         uit.setId1(idMere);
         uit.setId2(idFille);
         UnionIntraTable[] uu = (UnionIntraTable[])CGenUtil.rechercher(uit, (String[])null, (String[])null, c, "");
         UnionIntraTable u = null;
         u = new UnionIntraTable(nomtableMappage, nomFonctMap, suffixeMap, idMere, idFille, rem, Utilitaire.stringToDouble(montant), Utilitaire.stringToInt(etat));
         if (uu.length > 0) {
            throw new Exception("Objet dï¿½jï¿½ attribuï¿½");
         } else {
            u.insertToTableWithHisto(refU, c);
            return u.getId();
         }
      } catch (Exception ex) {
         ex.printStackTrace();
         c.rollback();
         throw ex;
      }
   }
}
