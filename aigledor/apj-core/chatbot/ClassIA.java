package chatbot;

import java.sql.Connection;

public interface ClassIA {
   default String getNomTableIA() {
      return "";
   }

   default String getUrlSaisie() {
      return "";
   }

   default String getUrlListe() {
      return "";
   }

   default String getUrlAnalyse() {
      return "";
   }

   default ClassIA getClassSaisie() {
      return null;
   }

   default ClassIA getClassListe() {
      return null;
   }

   default ClassIA getClassAnalyse() {
      return null;
   }

   default String getSaisiePromptCompletion(Connection c) {
      return "";
   }

   static Class<? extends ClassIA> getCorrespondingClass(Class<? extends ClassIA>[] classes, String nomTable) throws Exception {
      for(Class<? extends ClassIA> classIA : classes) {
         ClassIA instance = (ClassIA)classIA.newInstance();
         if (instance.getNomTableIA().equals(nomTable)) {
            return instance.getClass();
         }
      }

      throw new Exception("Class linked to table " + nomTable + " not found");
   }

   static ClassIA getCorrespondingClass(Class<? extends ClassIA>[] classes, String nomTable, String type) throws Exception {
      for(Class<? extends ClassIA> classIA : classes) {
         ClassIA instance = (ClassIA)classIA.newInstance();
         if (instance.getNomTableIA().equals(nomTable)) {
            switch (type) {
               case "saisie":
                  return instance.getClassSaisie();
               case "liste":
               case "lister":
                  return instance.getClassListe();
               case "analyse":
                  return instance.getClassAnalyse();
            }
         }
      }

      throw new Exception("Class linked to table " + nomTable + " not found");
   }
}
