package bean;

import java.io.Serializable;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Vector;
import utilitaire.Parametre;
import utilitaire.UtilDB;
import utilitaire.Utilitaire;

public abstract class GenUtil implements Serializable {
   String nomTable = null;
   String nomCle = null;
   int nbTuple = 0;
   Vector vect = null;
   String msgErreur = null;
   int nbChampaMapper = 0;
   Champ[] champ = null;
   private String nomClasse = "";

   public void utiliserChampBase() {
      Table t = new Table(this.getNomTable());
      this.champ = t.getChamp();
   }

   public void utiliserChampBase(Connection c) {
      Table t = new Table(this.getNomTable(), c);
      this.champ = t.getChamp();
   }

   public Object findByPk(ClassMAPTable c) {
      return null;
   }

   public Object[] findByPk(String[] pk, ClassMAPTable c) {
      return null;
   }

   public void modifNomTable(String n) {
      this.nomTable = n;
   }

   public void utiliserChampClasse() {
      this.getChampFromClass();
   }

   public GenUtil(String nomtable, String nomClasse) {
      this.setNomClasse(nomClasse);
      this.setNomTable(nomtable);
      this.utiliserChampBase();
   }

   public GenUtil(String nomtable, String nomClasse, Connection c) {
      this.setNomClasse(nomClasse);
      this.setNomTable(nomtable);
      this.utiliserChampBase(c);
   }

   public GenUtil(String nomtable, String nomClasse, int nbCM) {
      this.setNomClasse(nomClasse);
      this.setNomTable(nomtable);
      this.setNbChampaMapper(nbCM);
      this.utiliserChampBase();
   }

   public GenUtil(String table) {
      Table t = new Table(table);
      this.nomTable = t.getNomTable();
      this.champ = t.getChamp();
   }

   public GenUtil(String table, Connection c) {
      Table t = new Table(table, c);
      this.nomTable = t.getNomTable();
      this.champ = t.getChamp(c);
   }

   public void getChampFromClass() {
      try {
         Class f = Class.forName(this.getNomClasse());
         ClassMAPTable cmp = (ClassMAPTable)f.newInstance();
         this.champ = new Champ[cmp.getNombreChamp()];
         int nb = 0;
         if (this.getNbChampaMapper() == 0) {
            nb = cmp.getNombreChamp();
         } else {
            nb = this.getNbChampaMapper();
         }

         for(int j = 0; j < nb; ++j) {
            this.champ[j] = new Champ(cmp.getFieldList()[j]);
         }
      } catch (Exception ex) {
         ex.printStackTrace();
      }

   }

   public void setChamp(Champ[] cham) {
      this.champ = cham;
   }

   public Champ[] getChamp() {
      return this.champ;
   }

   public GenUtil() {
   }

   public void setNomTable(String obj) {
      Table t = new Table(obj);
      this.modifNomTable(t.getNomTable());
      if (this.champ == null) {
         if (this.getNomClasse().compareToIgnoreCase("") != 0 && this.getNomClasse() != null) {
            this.getChampFromClass();
         } else {
            this.champ = t.getChamp();
         }
      }

   }

   public void setNomTable(String obj, Connection c) {
      Table t = new Table(obj, c);
      this.nomTable = t.getNomTable();
      if (this.champ == null) {
         if (this.getNomClasse().compareToIgnoreCase("") != 0 && this.getNomClasse() != null) {
            this.getChampFromClass();
         } else {
            this.champ = t.getChamp();
         }
      }

   }

   public void setNomCle(String cle) {
      this.nomCle = cle;
   }

   public String getNomTable() {
      return this.nomTable;
   }

   public String getNomCle() {
      return this.nomCle;
   }

   public Object[] rechercher(String ref) {
      return this.rechercher(1, ref);
   }

   public Object[] rechercherAll() {
      return this.rechercher(1, "%");
   }

   public Object[] rechercher(String nomColonne, String type, Object valeur) {
      UtilDB util = null;
      PreparedStatement st = null;
      ResultSet rs = null;
      Connection c = null;

      Object temp;
      try {
         util = new UtilDB();
         c = util.GetConn();
         String param = "SELECT * FROM " + this.getNomTable() + " WHERE " + nomColonne + " like ?";
         st = c.prepareStatement(param, 1004, 1008);
         if (type.compareToIgnoreCase("Varchar2") == 0 || type.compareToIgnoreCase("char") == 0) {
            String temp = (String)valeur;
            if (temp.compareTo("") == 0) {
               valeur = "%";
            }

            st.setString(1, (String)valeur);
         }

         if (type.compareToIgnoreCase("Number") == 0 || type.compareToIgnoreCase("Counter") == 0) {
            st.setInt(1, Utilitaire.stringToInt((String)valeur));
         }

         if (type.compareToIgnoreCase("Date") == 0) {
            st.setDate(1, (Date)valeur);
         }

         rs = st.executeQuery();
         Object[] var22 = this.resultatGen(rs);
         return var22;
      } catch (SQLException s) {
         System.out.println("RechercheExecution11 par Reference " + s.getMessage());
         temp = null;
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }

            if (st != null) {
               st.close();
            }

            if (c != null) {
               c.close();
            }

            util.close_connection();
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL RechercheExecution " + e.getMessage());
         }

      }

      return (Object[])temp;
   }

   public Object[] rechercher(int numChamp, Object valeur, Connection c) throws Exception {
      UtilDB util = null;
      PreparedStatement st = null;
      ResultSet rs = null;
      String nomColonne = this.champ[numChamp - 1].getNomColonne();
      String type = this.champ[numChamp - 1].getTypeColonne();

      String temp;
      try {
         String param = "SELECT * FROM " + this.getNomTable() + " WHERE " + nomColonne + " like ?";
         st = c.prepareStatement(param, 1004, 1008);
         if (type.compareToIgnoreCase("Varchar2") == 0 || type.compareToIgnoreCase("char") == 0) {
            temp = (String)valeur;
            if (temp.compareTo("") == 0) {
               valeur = "%";
            }

            st.setString(1, (String)valeur);
         }

         if (type.compareToIgnoreCase("character varying") == 0 || type.compareToIgnoreCase("char") == 0) {
            temp = (String)valeur;
            if (temp.compareTo("") == 0) {
               valeur = "%";
            }

            st.setString(1, (String)valeur);
         }

         if (type.compareToIgnoreCase("Number") == 0 || type.compareToIgnoreCase("Counter") == 0) {
            if (Utilitaire.stringToInt((String)valeur) != 0) {
               st.setInt(1, Utilitaire.stringToInt((String)valeur));
            } else {
               st.setString(1, "%");
            }
         }

         if (type.compareToIgnoreCase("integer") == 0 || type.compareToIgnoreCase("Counter") == 0) {
            if (Utilitaire.stringToInt((String)valeur) != 0) {
               st.setInt(1, Utilitaire.stringToInt((String)valeur));
            } else {
               st.setString(1, "%");
            }
         }

         if (type.compareToIgnoreCase("double") == 0 || type.compareToIgnoreCase("Counter") == 0) {
            if (Utilitaire.stringToInt((String)valeur) != 0) {
               st.setInt(1, Utilitaire.stringToInt((String)valeur));
            } else {
               st.setString(1, "%");
            }
         }

         if (type.compareToIgnoreCase("Date") == 0) {
            Date date1 = Utilitaire.string_date("dd/MM/yyyy", (String)valeur);
            st.setDate(1, date1);
         }

         rs = st.executeQuery();
         temp = this.resultatGen(rs);
      } catch (SQLException s) {
         s.printStackTrace();
         System.out.println("RechercheExecution2222 par Reference " + s.getMessage());
         throw new Exception(s.getMessage());
      } finally {
         if (rs != null) {
            rs.close();
         }

         if (st != null) {
            st.close();
         }

      }

      return temp;
   }

   public Object[] rechercher(int numChamp, Object valeur) {
      UtilDB util = null;
      Connection c = null;

      Object e;
      try {
         c = (new UtilDB()).GetConn();
         Object[] var5 = this.rechercher(numChamp, valeur, c);
         return var5;
      } catch (Exception s) {
         s.printStackTrace();
         System.out.println("RechercheExecution2222 par Reference " + s.getMessage());
         e = null;
      } finally {
         try {
            if (c != null) {
               c.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL RechercheExecution " + e.getMessage());
         }

      }

      return (Object[])e;
   }

   public Object[] rechercher(int numChamp, Object valeur, Object valeurSup) {
      UtilDB util = null;
      PreparedStatement st = null;
      ResultSet rs = null;
      Connection c = null;
      String nomColonne = this.champ[numChamp - 1].getNomColonne();
      String type = this.champ[numChamp - 1].getTypeColonne();

      Object date1;
      try {
         util = new UtilDB();
         c = util.GetConn();
         String param = "SELECT * FROM " + this.getNomTable() + " WHERE " + nomColonne + " <= ? and " + nomColonne + " >=?";
         st = c.prepareStatement(param, 1004, 1008);
         if (type.compareToIgnoreCase("Number") == 0 || type.compareToIgnoreCase("Counter") == 0) {
            if (Utilitaire.stringToInt((String)valeur) != 0) {
               st.setInt(1, Utilitaire.stringToInt((String)valeur));
               st.setInt(2, Utilitaire.stringToInt((String)valeurSup));
            } else {
               st.setString(1, "%");
            }
         }

         if (type.compareToIgnoreCase("Date") == 0) {
            Date date1 = Utilitaire.string_date("dd/MM/yyyy", (String)valeur);
            Date date2 = Utilitaire.string_date("dd/MM/yyyy", (String)valeurSup);
            st.setDate(1, date1);
            st.setDate(2, date2);
         }

         rs = st.executeQuery();
         Object[] var24 = this.resultatGen(rs);
         return var24;
      } catch (SQLException s) {
         System.out.println("RechercheExecution333 par Reference " + s.getMessage());
         date1 = null;
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }

            if (st != null) {
               st.close();
            }

            if (c != null) {
               c.close();
            }

            util.close_connection();
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL RechercheExecution " + e.getMessage());
         }

      }

      return (Object[])date1;
   }

   public Object[] rechercher(int[] numChamp, Object[] valeur, String apresWhere, int numPage) {
      return this.rechercher(numChamp, valeur, apresWhere, (int[])null, (String[])null, numPage);
   }

   public Object[] rechercher(int[] numChamp, Object[] valeur, String apresWhere, Connection c, int[] numChampDaty, String[] daty, int numPage) {
      UtilDB util = null;
      PreparedStatement st = null;
      ResultSet rs = null;
      int indiceInf = 0;
      int indiceSup = 0;
      int nbParPage = Parametre.getNbParPage();

      Object val;
      try {
         int[] var10000 = new int[]{1};
         String[] var31 = new String[]{"1"};
         indiceInf = nbParPage * (numPage - 1) + 1;
         indiceSup = nbParPage * numPage;
         String param = "select * from (select " + this.getListeChampPage() + ",rowNum as r from (select * from " + this.getNomTable() + " where " + this.makeWhere(numChamp, valeur) + " " + this.makeWhereIntervalle(numChampDaty, daty) + " " + apresWhere + ")) where r between " + indiceInf + " and " + indiceSup;
         st = this.preparerStatement(param, numChamp, valeur, c);
         rs = st.executeQuery();
         Object[] var17 = this.resultatGen(rs);
         return var17;
      } catch (Exception s) {
         System.out.println("Erreur dans Recherche multicritere rechercher(int[] numChamp,Object[] valeur,String apresWhere,Connection c,int numChampDaty[],String daty[],int numPage " + s.getMessage());
         val = null;
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }

            if (st != null) {
               st.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL RechercheExecution " + e.getMessage());
         }

      }

      return (Object[])val;
   }

   public Object[] rechercher(int[] numChamp, Object[] valeur, String apresWhere, int[] numChampDaty, String[] daty, int numPage) {
      UtilDB util = null;
      Connection c = null;
      int indiceInf = 0;
      int indiceSup = 0;

      Object e;
      try {
         util = new UtilDB();
         c = util.GetConn();
         Object[] var11 = this.rechercher(numChamp, valeur, apresWhere, c, numChampDaty, daty, numPage);
         return var11;
      } catch (Exception s) {
         s.printStackTrace();
         e = null;
      } finally {
         try {
            if (c != null) {
               c.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL RechercheExecution " + e.getMessage());
         }

      }

      return (Object[])e;
   }

   public Object[] rechercher(int[] numChamp, Object[] valeur, int numPage) {
      return this.rechercher(numChamp, valeur, "", numPage);
   }

   public Object[] rechercher(int[] numChamp, Object[] valeur) throws Exception {
      try {
         return this.rechercher(numChamp, valeur, "");
      } catch (Exception ex) {
         throw new Exception(ex.getMessage());
      }
   }

   public Object[] rechercher(int[] numChamp, Object[] valeur, String apresWhere) throws Exception {
      UtilDB util = null;
      Connection c = null;

      Object[] var6;
      try {
         util = new UtilDB();
         c = util.GetConn();
         var6 = this.rechercher(numChamp, valeur, apresWhere, c);
      } catch (Exception s) {
         s.printStackTrace();
         throw s;
      } finally {
         try {
            if (c != null) {
               c.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL RechercheExecution " + e.getMessage());
         }

      }

      return var6;
   }

   public Object[] rechercherVect(int[] numChamp, Object[] valeur, String apresWhere) throws Exception {
      UtilDB util = null;
      Connection c = null;

      Object[] var6;
      try {
         util = new UtilDB();
         c = util.GetConn();
         var6 = this.rechercherVect(numChamp, valeur, apresWhere, c);
      } catch (Exception s) {
         System.out.println("Erreur dans Recherche multicritere 2" + s.getMessage());
         throw new Exception(s.getMessage());
      } finally {
         try {
            if (c != null) {
               c.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL RechercheExecution " + e.getMessage());
         }

      }

      return var6;
   }

   public Object[] rechercherVect(int[] numChamp, Object[] valeur, String apresWhere, Connection c) throws Exception {
      ResultSet rs = null;
      Vector v = null;

      try {
         rs = this.rechercherResult(numChamp, valeur, apresWhere, c);
         v = this.resultToVect(rs);
      } catch (Exception var11) {
         throw new Exception();
      } finally {
         if (rs != null) {
            rs.close();
         }

      }

      return this.resultatGen(v);
   }

   public Object[] rechercher(int[] numChamp, Object[] valeur, String apresWhere, Connection c) throws Exception {
      PreparedStatement st = null;
      ResultSet rs = null;

      Object[] var8;
      try {
         String param = "SELECT * FROM " + this.getNomTable() + " WHERE " + this.makeWhere(numChamp, valeur) + " " + apresWhere;
         System.out.println("param = " + param);
         st = this.preparerStatement(param, numChamp, valeur, c);
         rs = st.executeQuery();
         var8 = this.resultatGen(rs);
      } catch (SQLException s) {
         System.out.println("Erreur dans Recherche multicritere 1" + s.getMessage());
         throw new Exception(s.getMessage());
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }

            if (st != null) {
               st.close();
            }
         } catch (SQLException e) {
            e.printStackTrace();
            throw e;
         }

      }

      return var8;
   }

   public ResultSet rechercherResult(int[] numChamp, Object[] valeur, String apresWhere, Connection c) throws Exception {
      PreparedStatement st = null;
      ResultSet rs = null;

      ResultSet var20;
      try {
         String param = "SELECT * FROM " + this.getNomTable() + " WHERE " + this.makeWhere(numChamp) + " " + apresWhere;
         st = c.prepareStatement(param);

         for(int j = 0; j < valeur.length; ++j) {
            String type = this.champ[numChamp[j] - 1].getTypeColonne();
            if (type.compareToIgnoreCase("Varchar2") == 0 || type.compareToIgnoreCase("char") == 0) {
               String temp = (String)valeur[j];
               if (temp.compareTo("") == 0 || temp == null) {
                  valeur[j] = "%";
               }

               st.setString(j + 1, (String)valeur[j]);
            }

            if (type.compareToIgnoreCase("Number") == 0 || type.compareToIgnoreCase("Counter") == 0) {
               if (((String)valeur[j]).compareTo("%") != 0 && ((String)valeur[j]).compareTo("") != 0 && valeur[j] != null) {
                  st.setInt(j + 1, Utilitaire.stringToInt((String)valeur[j]));
               } else {
                  st.setString(j + 1, "%");
               }
            }

            if (type.compareToIgnoreCase("Date") == 0) {
               Date date1 = Utilitaire.string_date("dd/MM/yyyy", (String)valeur[j]);
               st.setDate(j + 1, date1);
            }
         }

         rs = st.executeQuery();
         var20 = rs;
      } catch (SQLException s) {
         System.out.println("Erreur dans Recherche multicritere 1" + s.getMessage());
         throw new Exception(s.getMessage());
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }

            if (st != null) {
               st.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL RechercheExecution " + e.getMessage());
         }

      }

      return var20;
   }

   public int calculNombreLigne(int[] numChamp, Object[] valeur, String apresWhere) throws Exception {
      Connection c = null;

      int var6;
      try {
         UtilDB util = new UtilDB();
         c = util.GetConn();
         c.setAutoCommit(true);
         var6 = this.calculNombreLigne(numChamp, valeur, apresWhere, c);
      } catch (Exception s) {
         throw new Exception(s.getMessage());
      } finally {
         try {
            if (c != null) {
               c.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL Calcul Nombre" + e.getMessage());
         }

      }

      return var6;
   }

   public int calculNombreLigne(int[] numChamp, Object[] valeur, String apresWhere, Connection c) throws Exception {
      PreparedStatement st = null;
      ResultSet rs = null;

      int var8;
      try {
         String param = "SELECT count(*) FROM " + this.getNomTable() + " WHERE " + this.makeWhere(numChamp) + " " + apresWhere;
         st = this.preparerStatement(param, numChamp, valeur, c);
         rs = st.executeQuery();
         rs.next();
         var8 = rs.getInt(1);
      } catch (SQLException s) {
         System.out.println("Erreur dans Recherche multicritere " + s.getMessage());
         throw new Exception(s.getMessage());
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }

            if (st != null) {
               st.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL RechercheExecution " + e.getMessage());
         }

      }

      return var8;
   }

   public String getListeChampPage() {
      String retour = null;
      retour = this.getChamp()[0].getNomColonne();

      for(int i = 1; i < this.getChamp().length; ++i) {
         retour = retour + "," + this.getChamp()[i].getNomColonne();
      }

      return retour;
   }

   public String makeWhere(int[] numChamp, Object[] val) {
      String retour = null;
      retour = "UPPER(" + this.champ[numChamp[0] - 1].getNomColonne() + ") like UPPER(?)";

      for(int i = 1; i < numChamp.length; ++i) {
         String mot = (String)val[i];
         if (val[i] != null && mot.compareTo("%") != 0 && mot.compareTo("") != 0) {
            retour = retour + " AND UPPER(" + this.champ[numChamp[i] - 1].getNomColonne() + ") like UPPER(?)";
         }
      }

      if (retour == null) {
         return "1<2";
      } else {
         return retour;
      }
   }

   public String makeWhereIntervalle(int[] numChamp, String[] val) {
      String retour = "";
      if (numChamp != null && val != null) {
         val = Utilitaire.remplacerNullParBlanc(val, "");

         for(int i = 0; i < numChamp.length; ++i) {
            if (val[2 * i].compareTo("") > 0 & val[2 * i + 1].compareTo("") == 0) {
               retour = retour + " AND " + this.champ[numChamp[i] - 1].getNomColonne() + " >= '" + val[2 * i] + "'";
            }

            if (val[2 * i].compareTo("") == 0 & val[2 * i + 1].compareTo("") > 0) {
               retour = retour + " AND " + this.champ[numChamp[i] - 1].getNomColonne() + " <= '" + val[2 * i + 1] + "'";
            }

            if (val[2 * i].compareTo("") > 0 & val[2 * i + 1].compareTo("") > 0) {
               retour = retour + " AND " + this.champ[numChamp[i] - 1].getNomColonne() + " >= '" + val[2 * i] + "' AND " + this.champ[numChamp[i] - 1].getNomColonne() + " <= '" + val[2 * i + 1] + "'";
            }
         }

         return retour;
      } else {
         return "";
      }
   }

   public String makeWhere(int[] numChamp) {
      String retour = null;
      retour = "UPPER(" + this.champ[numChamp[0] - 1].getNomColonne() + ") like UPPER(?)";

      for(int i = 1; i < numChamp.length; ++i) {
         retour = retour + " AND UPPER(" + this.champ[numChamp[i] - 1].getNomColonne() + ") like UPPER(?)";
      }

      return retour;
   }

   public Vector resultToVect(ResultSet rs) throws Exception {
      try {
         Vector obj = new Vector();
         Vector result = new Vector();
         ResultSetMetaData md = rs.getMetaData();
         int nbColonne = md.getColumnCount();

         while(rs.next()) {
            for(int i = 0; i < nbColonne; ++i) {
               obj.add(rs.getString(i));
            }

            result.add(obj);
         }

         return result;
      } catch (SQLException var7) {
         throw new Exception();
      }
   }

   public Object[] resultatGen(Vector v) {
      return null;
   }

   public abstract Object[] resultatLimit(int var1, ResultSet var2);

   public void setNomClasse(String nomClasse) {
      this.nomClasse = nomClasse;
   }

   public String getNomClasse() {
      return this.nomClasse;
   }

   public Object[] rechercher(int[] numChamp, Object[] valeur, int[] numChampDaty, String[] daty) throws Exception {
      try {
         return this.rechercher(numChamp, valeur, "", numChampDaty, daty);
      } catch (Exception ex) {
         ex.printStackTrace();
         throw new Exception(ex.getMessage());
      }
   }

   public String getColonneSomme(String[] listeCol) {
      if (listeCol != null && listeCol.length != 0) {
         String retour = "sum(" + listeCol[0] + ")";

         for(int i = 1; i < listeCol.length; ++i) {
            retour = retour + ",sum(" + listeCol[i] + ")";
         }

         return retour;
      } else {
         return "0";
      }
   }

   public double[] calculSommeNombre(int[] numChamp, Object[] valeur, String apresWhere, int[] numChampDaty, String[] daty, String[] nomColSomme) throws Exception {
      PreparedStatement st = null;
      ResultSet rs = null;
      Connection c = null;

      double[] var10;
      try {
         c = (new UtilDB()).GetConn();
         var10 = this.calculSommeNombre(numChamp, valeur, apresWhere, c, numChampDaty, daty, nomColSomme);
      } catch (SQLException s) {
         System.out.println("Erreur dans calculSommeNombre multicritere 1" + s.getMessage());
         throw new Exception(s.getMessage());
      } finally {
         try {
            if (c != null) {
               c.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL calculSommeNombre " + e.getMessage());
         }

      }

      return var10;
   }

   public double[] calculSommeNombre(int[] numChamp, Object[] valeur, String apresWhere, Connection c, int[] numChampDaty, String[] daty, String[] nomColSomme) throws Exception {
      PreparedStatement st = null;
      ResultSet rs = null;

      double[] var13;
      try {
         String param = "SELECT " + this.getColonneSomme(nomColSomme) + ",COUNT(*) FROM " + this.getNomTable() + " WHERE " + this.makeWhere(numChamp, valeur) + " " + this.makeWhereIntervalle(numChampDaty, daty) + " " + apresWhere;
         st = this.preparerStatement(param, numChamp, valeur, c);
         rs = st.executeQuery();
         double[] retour = null;
         if (nomColSomme == null) {
            retour = new double[2];
         } else {
            retour = new double[nomColSomme.length + 1];
         }

         rs.next();
         int i = 0;

         for(i = 0; i < retour.length - 1; ++i) {
            retour[i] = rs.getDouble(i + 1);
         }

         retour[i] = rs.getDouble(i + 1);
         var13 = retour;
      } catch (SQLException s) {
         s.printStackTrace();
         System.out.println("Erreur dans Recherche multicritere 1" + s.getMessage());
         throw new Exception(s.getMessage());
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }

            if (st != null) {
               st.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL RechercheExecution " + e.getMessage());
         }

      }

      return var13;
   }

   public PreparedStatement preparerStatement(String param, int[] numChamp, Object[] valeur, Connection c) throws Exception {
      PreparedStatement st = c.prepareStatement(param, 1004, 1008);
      int j = 0;

      for(int k = 0; j < valeur.length; ++j) {
         String type = this.champ[numChamp[j] - 1].getTypeColonne();
         if (type.compareToIgnoreCase("Varchar2") == 0 || type.compareToIgnoreCase("char") == 0 || type.compareToIgnoreCase("character varying") == 0 || type.compareToIgnoreCase("varchar") == 0 || type.compareToIgnoreCase("text") == 0) {
            if (valeur[j] != null && ((String)valeur[j]).compareTo("%") != 0 && ((String)valeur[j]).compareTo("") != 0) {
               st.setString(k + 1, (String)valeur[j]);
               ++k;
            } else if (j == 0) {
               st.setString(k + 1, "%");
               ++k;
            }
         }

         if (type.compareToIgnoreCase("Number") == 0 || type.compareToIgnoreCase("Counter") == 0 || type.compareToIgnoreCase("integer") == 0 || type.compareToIgnoreCase("smallint") == 0 || type.compareToIgnoreCase("bigint") == 0 || type.compareToIgnoreCase("bigint") == 0) {
            if (((String)valeur[j]).compareTo("%") != 0 && ((String)valeur[j]).compareTo("") != 0 && valeur[j] != null) {
               st.setInt(k + 1, Utilitaire.stringToInt((String)valeur[j]));
               ++k;
            } else if (j == 0) {
               st.setString(k + 1, "%");
               ++k;
            }
         }

         if (type.compareToIgnoreCase("Float") == 0 || type.compareToIgnoreCase("real") == 0 || type.compareToIgnoreCase("double precision") == 0 || type.compareToIgnoreCase("decimal") == 0 || type.compareToIgnoreCase("numeric") == 0) {
            if (((String)valeur[j]).compareTo("%") != 0 && ((String)valeur[j]).compareTo("") != 0 && valeur[j] != null) {
               st.setDouble(k + 1, Utilitaire.stringToDouble((String)valeur[j]));
               ++k;
            } else if (j == 0) {
               st.setString(k + 1, "%");
               ++k;
            }
         }

         if (type.compareToIgnoreCase("Date") == 0 || type.compareToIgnoreCase("date") == 0) {
            if (((String)valeur[j]).compareTo("%") != 0 && ((String)valeur[j]).compareTo("") != 0 && valeur[j] != null) {
               Date date1 = Utilitaire.string_date("dd/MM/yyyy", (String)valeur[j]);
               st.setDate(k + 1, date1);
               ++k;
            } else if (j == 0) {
               st.setString(k + 1, "%");
               ++k;
            }
         }
      }

      return st;
   }

   public Object[] rechercher(int[] numChamp, Object[] valeur, String apresWhere, Connection c, int[] numChampDaty, String[] daty) throws Exception {
      PreparedStatement st = null;
      ResultSet rs = null;

      Object[] var10;
      try {
         String param = "SELECT * FROM " + this.getNomTable() + " WHERE " + this.makeWhere(numChamp, valeur) + " " + this.makeWhereIntervalle(numChampDaty, daty) + " " + apresWhere;
         st = this.preparerStatement(param, numChamp, valeur, c);
         rs = st.executeQuery();
         var10 = this.resultatGen(rs);
      } catch (SQLException s) {
         System.out.println("Erreur dans Recherche multicritere 1" + s.getMessage());
         throw new Exception(s.getMessage());
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }

            if (st != null) {
               st.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL RechercheExecution " + e.getMessage());
         }

      }

      return var10;
   }

   public Object[] rechercher(int[] numChamp, Object[] valeur, String apresWhere, int[] numChampDaty, String[] daty) throws Exception {
      UtilDB util = null;
      Connection c = null;

      Object[] var8;
      try {
         util = new UtilDB();
         c = util.GetConn();
         var8 = this.rechercher(numChamp, valeur, apresWhere, c, numChampDaty, daty);
      } catch (Exception s) {
         System.out.println("Erreur dans Recherche multicritere 2" + s.getMessage());
         s.printStackTrace();
         throw new Exception(s.getMessage());
      } finally {
         try {
            if (c != null) {
               c.close();
            }
         } catch (SQLException e) {
            System.out.println("Erreur Fermeture SQL RechercheExecution " + e.getMessage());
         }

      }

      return var8;
   }

   public Object[] resultatGen(ResultSet rs) {
      new ArrayList();
      Vector v = new Vector();
      Class cls = null;

      try {
         cls = Class.forName(this.getNomClasse());
      } catch (ClassNotFoundException e) {
         e.printStackTrace();
      }

      Object[] aret = null;

      try {
         ClassMAPTable temp = (ClassMAPTable)cls.newInstance();
         Field[] fields = temp.getFieldList();

         while(rs.next()) {
            ClassMAPTable obj = (ClassMAPTable)cls.newInstance();
            obj.setNomTable(this.getNomTable());

            for(int i = 0; i < fields.length; ++i) {
               Field fld = fields[i];
               switch (obj.getTypeMAPField(fld)) {
                  case 0:
                     this.setValField(obj, fld, new Boolean(rs.getBoolean(fld.getName())));
                     break;
                  case 1:
                     this.setValField(obj, fld, new Byte(rs.getByte(fld.getName())));
                     break;
                  case 2:
                     this.setValField(obj, fld, new Short(rs.getShort(fld.getName())));
                     break;
                  case 3:
                     this.setValField(obj, fld, new Integer(rs.getInt(fld.getName())));
                     break;
                  case 4:
                     this.setValField(obj, fld, new Long(rs.getLong(fld.getName())));
                     break;
                  case 5:
                     this.setValField(obj, fld, new Float(rs.getFloat(fld.getName())));
                     break;
                  case 6:
                     this.setValField(obj, fld, new Double(rs.getDouble(fld.getName())));
                  case 7:
                  case 8:
                  case 9:
                  case 11:
                  case 12:
                  case 13:
                  case 14:
                  case 15:
                  case 16:
                  case 17:
                  case 18:
                  case 19:
                  case 20:
                  case 22:
                  case 23:
                  case 24:
                  case 25:
                  case 26:
                  case 27:
                  case 28:
                  case 29:
                  case 30:
                  case 31:
                  case 32:
                  default:
                     break;
                  case 10:
                     this.setValField(obj, fld, rs.getString(fld.getName()));
                     break;
                  case 21:
                     this.setValField(obj, fld, rs.getDate(fld.getName()));
                     break;
                  case 33:
                     this.setValField(obj, fld, new Integer(rs.getInt(fld.getName())));
               }
            }

            v.add(obj);
         }

         aret = Array.newInstance(cls.newInstance().getClass(), v.size());
         v.copyInto(aret);
         return aret;
      } catch (Exception ex) {
         ex.printStackTrace();
         return aret;
      } finally {
         ;
      }
   }

   public Object setValField(Object obj, Field f, Object value) {
      try {
         String nomMethode = "set" + Utilitaire.convertDebutMajuscule(f.getName());
         Class[] paramT = new Class[]{f.getType()};
         Object[] args = new Object[]{value};
         Object o = obj.getClass().getMethod(nomMethode, paramT).invoke(obj, args);
         return o;
      } catch (Exception ex) {
         ex.printStackTrace();
         return null;
      }
   }

   public int getNbChampaMapper() {
      return this.nbChampaMapper;
   }

   public void setNbChampaMapper(int nbChampaMapper) {
      this.nbChampaMapper = nbChampaMapper;
   }

   public ResultatEtSomme rechercherPage(int[] numChamp, Object[] valeur, String apresWhere, Connection c, int[] numChampDaty, String[] daty, int numPage, String[] nomColSom) throws Exception {
      Object[] ret = this.rechercher(numChamp, valeur, apresWhere, c, numChampDaty, daty, numPage);
      double[] sommeNombre = this.calculSommeNombre(numChamp, valeur, apresWhere, c, numChampDaty, daty, nomColSom);
      return new ResultatEtSomme(ret, sommeNombre);
   }

   public ResultatEtSomme rechercherPage(int[] numChamp, Object[] valeur, String apresWhere, int[] numChampDaty, String[] daty, int numPage, String[] nomColSom) throws Exception {
      Connection c = null;

      Object var10;
      try {
         c = (new UtilDB()).GetConn();
         ResultatEtSomme var9 = this.rechercherPage(numChamp, valeur, apresWhere, c, numChampDaty, daty, numPage, nomColSom);
         return var9;
      } catch (Exception var14) {
         var10 = null;
      } finally {
         if (c != null) {
            c.close();
         }

      }

      return (ResultatEtSomme)var10;
   }

   public Object[] rechercher(int[] numChamp, Object[] valeur, Connection c) throws Exception {
      try {
         return this.rechercher(numChamp, valeur, "", c);
      } catch (Exception ex) {
         throw new Exception(ex.getMessage());
      }
   }

   public Object[] rechercher(int[] numChamp, Object[] valeur, String apresWhere, int[] numChampDaty, String[] daty, Connection c) throws Exception {
      UtilDB util = null;

      try {
         new UtilDB();
         return this.rechercher(numChamp, valeur, apresWhere, c, numChampDaty, daty);
      } catch (Exception s) {
         s.printStackTrace();
         throw new Exception(s.getMessage());
      }
   }
}
