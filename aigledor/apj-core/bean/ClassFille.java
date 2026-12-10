package bean;

import constante.ConstanteEtat;
import java.sql.Connection;
import java.sql.Statement;
import utilitaire.UtilDB;

public abstract class ClassFille extends ClassEtat {
   private String liaisonMere;
   private ClassMere mere;
   static String nomClasseMere;

   public Object validerObjectBatch(String u, Statement st) throws Exception {
      return null;
   }

   public Object validerObject(String u, Connection c) throws Exception {
      return null;
   }

   public String getNomClasseMere() {
      return nomClasseMere;
   }

   public void setNomClasseMere(String nomClasseMer) throws Exception {
      nomClasseMere = nomClasseMer;
   }

   public boolean getEstIndexable() {
      return false;
   }

   public String getLiaisonMere() {
      return this.liaisonMere;
   }

   public void setLiaisonMere(String liaisonMere) {
      this.liaisonMere = liaisonMere;
   }

   public ClassMere getMere() {
      return this.mere;
   }

   public ClassMere findMere(String nomTable, Connection c) throws Exception {
      boolean estOuvert = false;

      ClassMere var6;
      try {
         if (c == null) {
            c = (new UtilDB()).GetConn();
            estOuvert = true;
         }

         ClassMere crt = (ClassMere)Class.forName(this.getNomClasseMere()).newInstance();
         if (nomTable != null && nomTable.compareToIgnoreCase("") != 0) {
            crt.setNomTable(nomTable);
         }

         crt.setValChamp(this.getAttributIDName(), this.getValInsert(this.getLiaisonMere()));
         ClassMere[] valiny = (ClassMere[])CGenUtil.rechercher(crt, (String[])null, (String[])null, c, "");
         if (valiny.length <= 0) {
            var6 = null;
            return var6;
         }

         this.setMere(valiny[0]);
         var6 = valiny[0];
      } catch (Exception e) {
         throw e;
      } finally {
         if (estOuvert && c != null) {
            c.close();
         }

      }

      return var6;
   }

   public void controlerDelete(Connection c) throws Exception {
      this.controlerUpdate(c);
   }

   public void controlerUpdate(Connection c) throws Exception {
      ClassMere m = this.findMere((String)null, c);
      if (m.getEtat() >= ConstanteEtat.getEtatValider()) {
         throw new Exception("Objet mere deja valide");
      }
   }

   public void setMere(ClassMere mere) {
      this.mere = mere;
   }
}
