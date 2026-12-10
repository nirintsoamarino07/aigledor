package historique;

import bean.ClassMAPTable;

public class Objet extends ClassMAPTable {
   public String objet;
   public String desce;

   public Objet(String objete, String desc) {
      if (objete.compareTo("") != 0 && objete != null) {
         this.setObjet(objete);
      } else {
         this.setObjet("-");
      }

      if (desc.compareTo("") != 0 && desc != null) {
         this.setDesc(desc);
      } else {
         this.setDesc("-");
      }

   }

   public String getAttributIDName() {
      return "objet";
   }

   public String getTuppleID() {
      return this.objet;
   }

   public void setObjet(String objet) {
      this.objet = objet;
   }

   public String getObjet() {
      return this.objet;
   }

   public void setDesc(String desc) {
      if (desc.compareTo("") != 0 && desc != null) {
         this.desce = desc;
      } else {
         this.desce = "-";
      }

   }

   public String getDesc() {
      return this.desce;
   }
}
