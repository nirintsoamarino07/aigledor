package bean;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.List;
import java.util.Vector;
import utilitaire.UtilDB;

public class ListeColonneTable {
   static Hashtable listeColPTable = new Hashtable();
   static Hashtable listeFieldHeritage = new Hashtable();
   static Hashtable listeFieldHeritageClassMAPTable = new Hashtable();
   static Hashtable listeMethodHeritage = new Hashtable();
   static Hashtable classeEtPackage = new Hashtable();

   public static Hashtable getClasseEtPackage() {
      return classeEtPackage;
   }

   public static void setClasseEtPackage(Hashtable classeEtPackage) {
      ListeColonneTable.classeEtPackage = classeEtPackage;
   }

   public static Method[] getMethodListeHeritage(ClassMAPTable e) throws Exception {
      boolean testDedans = listeMethodHeritage.containsKey(e.getNomTable() + e.getNomTableSelect() + e.getClassName());
      if (testDedans) {
         return (Method[])listeMethodHeritage.get(e.getNomTable() + e.getNomTableSelect() + e.getClassName());
      } else {
         Method[] prim = e.getClass().getDeclaredMethods();
         if (e.getClass().getSuperclass().getName().endsWith("ClassMAPTable")) {
            return prim;
         } else {
            Vector listeF = new Vector();
            List temp = Arrays.asList(prim);
            listeF.addAll(temp);

            for(Class p = e.getClass().getSuperclass(); !p.getName().endsWith("ClassMAPTable"); p = p.getSuperclass()) {
               Method[] second = p.getDeclaredMethods();
               listeF.addAll(Arrays.asList(second));
            }

            if (e.getMode().compareToIgnoreCase("groupe") == 0) {
            }

            Method[] retour = new Method[listeF.size()];
            listeF.copyInto(retour);
            listeMethodHeritage.put(e.getNomTable() + e.getNomTableSelect() + e.getClassName(), retour);
            return retour;
         }
      }
   }

   public static Method[] getMethodListeHeritageWithClassMAPTable(ClassMAPTable e) throws Exception {
      Method[] prim = e.getClass().getDeclaredMethods();
      if (e.getClass().getSuperclass().getName().endsWith("ClassMAPTable")) {
         return prim;
      } else {
         Vector listeF = new Vector();
         List temp = Arrays.asList(prim);
         listeF.addAll(temp);

         Class p;
         for(p = e.getClass().getSuperclass(); !p.getName().endsWith("ClassMAPTable"); p = p.getSuperclass()) {
            Method[] second = p.getDeclaredMethods();
            listeF.addAll(Arrays.asList(second));
         }

         if (e.getMode().compareToIgnoreCase("groupe") == 0) {
         }

         Method[] second = p.getDeclaredMethods();
         listeF.addAll(Arrays.asList(second));
         second = new Method[listeF.size()];
         listeF.copyInto(second);
         return second;
      }
   }

   public static Field[] getFieldListeHeritage(ClassMAPTable e) throws Exception {
      boolean testDedans = listeFieldHeritage.containsKey(e.getNomTable() + e.getNomTableSelect() + e.getClassName());
      if (testDedans) {
         return (Field[])listeFieldHeritage.get(e.getNomTable() + e.getNomTableSelect() + e.getClassName());
      } else {
         Field[] prim = e.getClass().getDeclaredFields();
         if (e.getClass().getSuperclass().getName().endsWith("ClassMAPTable")) {
         }

         Vector listeF = new Vector();
         List temp = Arrays.asList(prim);
         listeF.addAll(temp);

         for(Class p = e.getClass().getSuperclass(); !p.getName().endsWith("ClassMAPTable"); p = p.getSuperclass()) {
            Field[] second = p.getDeclaredFields();
            listeF.addAll(Arrays.asList(second));
         }

         if (e.getMode().compareToIgnoreCase("groupe") == 0) {
         }

         Field[] retour = new Field[listeF.size()];
         listeF.copyInto(retour);
         if (e.getClass().getPackage() != null) {
            classeEtPackage.put(e.getClassName(), e.getClass().getPackage().getName());
         }

         listeFieldHeritage.put(e.getNomTable() + e.getNomTableSelect() + e.getClassName(), retour);
         return retour;
      }
   }

   public static Field[] getFieldListeHeritageWithClassMAPTAble(ClassMAPTable e) throws Exception {
      boolean testDedans = listeFieldHeritageClassMAPTable.containsKey(e.getNomTable() + e.getNomTableSelect() + e.getClassName());
      if (testDedans) {
         return (Field[])listeFieldHeritageClassMAPTable.get(e.getNomTable() + e.getNomTableSelect() + e.getClassName());
      } else {
         Field[] prim = e.getClass().getDeclaredFields();
         if (e.getClass().getSuperclass().getName().endsWith("ClassMAPTable")) {
         }

         Vector listeF = new Vector();
         List temp = Arrays.asList(prim);
         listeF.addAll(temp);

         Class p;
         for(p = e.getClass().getSuperclass(); !p.getName().endsWith("ClassMAPTable"); p = p.getSuperclass()) {
            Field[] second = p.getDeclaredFields();
            listeF.addAll(Arrays.asList(second));
         }

         if (e.getMode().compareToIgnoreCase("groupe") == 0) {
         }

         Field[] second = p.getDeclaredFields();
         listeF.addAll(Arrays.asList(second));
         second = new Field[listeF.size()];
         listeF.copyInto(second);
         listeFieldHeritageClassMAPTable.put(e.getNomTable() + e.getNomTableSelect() + e.getClassName(), second);
         return second;
      }
   }

   public static void ajouterAlaListe(ClassMAPTable e, Connection c) throws Exception {
      boolean estOuvert = false;

      try {
         String nomTable = e.getNomTableSelect();
         boolean testDedans = listeColPTable.containsKey(e.getNomTable() + e.getNomTableSelect() + e.getClassName());
         if (!testDedans) {
            if (c == null) {
               c = (new UtilDB()).GetConn();
               estOuvert = true;
            }

            Vector r = getChampFromTable(nomTable, c);
            Field[] fieldlist = getFieldListeHeritageWithClassMAPTAble(e);
            Champ[] retour = new Champ[r.size()];
            Vector intersect = new Vector();

            for(int i = 0; i < r.size(); ++i) {
               retour[i] = (Champ)r.get(i);

               for(int k = 0; k < fieldlist.length; ++k) {
                  if (retour[i].getNomColonne().compareToIgnoreCase(fieldlist[k].getName()) == 0 && retour[i].getNomColonne().compareToIgnoreCase("NOMBREPARGROUPE") != 0) {
                     intersect.add(new Champ(fieldlist[k], retour[i].getPrecision()));
                     break;
                  }
               }
            }

            Champ[] valiny = new Champ[intersect.size()];
            intersect.copyInto(valiny);
            if (valiny.length > 0) {
               listeColPTable.put(e.getNomTable() + e.getNomTableSelect() + e.getClassName(), valiny);
            }
         }
      } catch (Exception ex) {
         if (c != null) {
            c.rollback();
         }

         throw ex;
      } finally {
         if (estOuvert && c != null) {
            c.close();
         }

      }

   }

   public static Field[] getChampBase(ClassMAPTable e, Connection c) throws Exception {
      String nomTable = e.getNomTable();
      boolean testDedans = listeColPTable.containsKey(e.getNomTable() + e.getNomTableSelect() + e.getClassName());
      Champ[] retour = null;
      if (!testDedans) {
         Vector r = getChampFromTable(nomTable, c);
         retour = new Champ[r.size()];
         r.copyInto(retour);
      } else {
         retour = (Champ[])listeColPTable.get(e.getNomTable() + e.getNomTableSelect() + e.getClassName());
      }

      Field[] fieldlist = getFieldListeHeritage(e);
      Vector intersect = new Vector();

      for(int i = 0; i < retour.length; ++i) {
         for(int k = 0; k < fieldlist.length; ++k) {
            if (retour[i].getNomColonne().compareToIgnoreCase(fieldlist[k].getName()) == 0) {
               intersect.add(fieldlist[k]);
               break;
            }
         }
      }

      Field[] valiny = new Field[intersect.size()];
      intersect.copyInto(valiny);
      return valiny;
   }

   public static Champ[] getFromListe(ClassMAPTable e, Connection c) throws Exception {
      ajouterAlaListe(e, c);
      return (Champ[])listeColPTable.get(e.getNomTable() + e.getNomTableSelect() + e.getClassName());
   }

   public static Champ getChamp(ClassMAPTable e, String col, Connection cnx) throws Exception {
      try {
         Champ[] liste = null;
         if (!listeColPTable.containsKey(e.getNomTable() + e.getNomTableSelect() + e.getClassName())) {
            liste = getFromListe(e, cnx);
         } else {
            liste = (Champ[])listeColPTable.get(e.getNomTable() + e.getNomTableSelect() + e.getClassName());
         }

         if (liste == null) {
            return null;
         } else {
            for(int i = 0; i < liste.length; ++i) {
               if (liste[i].getNomColonne().compareToIgnoreCase(col) == 0) {
                  return liste[i];
               }
            }

            return null;
         }
      } catch (Exception ex) {
         ex.printStackTrace();
         return null;
      }
   }

   public static Champ getChamp(ClassMAPTable e, String col) throws Exception {
      Connection cnx = null;

      try {
         Champ[] liste = null;
         if (!listeColPTable.containsKey(e.getNomTable() + e.getNomTableSelect() + e.getClassName())) {
            cnx = (new UtilDB()).GetConn();
            liste = getFromListe(e, cnx);
         } else {
            liste = (Champ[])listeColPTable.get(e.getNomTable() + e.getNomTableSelect() + e.getClassName());
         }

         for(int i = 0; i < liste.length; ++i) {
            if (liste[i].getNomColonne().compareToIgnoreCase(col) == 0) {
               Champ var5 = liste[i];
               return var5;
            }
         }

         Object var13 = null;
         return (Champ)var13;
      } catch (Exception ex) {
         ex.printStackTrace();
         Object i = null;
         return (Champ)i;
      } finally {
         if (cnx != null) {
            cnx.close();
         }

      }
   }

   public static Vector getChampFromTable(String nomT, Connection c) throws Exception {
      Statement st = null;
      ResultSet dr = null;

      Vector var8;
      try {
         String comande = "SELECT * FROM INFORMATION_SCHEMA.COLUMNS where upper(table_Name) = upper('" + nomT + "') order by ordinal_position asc";
         st = c.createStatement();
         dr = st.executeQuery(comande);
         Vector retour = new Vector();

         for(int i = 0; dr.next(); ++i) {
            Champ temp = new Champ(dr.getString("column_name"), dr.getString("data_type"), dr.getInt("character_maximum_length"), dr.getInt("numeric_precision"));
            retour.add(temp);
         }

         new Champ("nombrepargroupe", "NUMBER", 10, 0);
         var8 = retour;
      } catch (Exception ex) {
         throw ex;
      } finally {
         if (st != null) {
            st.close();
         }

         if (dr != null) {
            dr.close();
         }

      }

      return var8;
   }
}
