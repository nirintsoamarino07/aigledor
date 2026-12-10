package chatbot.templates;

import bean.ClassMAPTable;

public class Client extends ClassMAPTable {
   String id;
   String nom;
   int age;

   public Client() {
      super.setNomTable("client");
   }

   public String getTuppleID() {
      return this.id;
   }

   public String getAttributIDName() {
      return "id";
   }
}
