package utilitaire;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class MultiLangue {
   public static Map<String, String> fileToHash(FileReader fileReader) {
      Map<String, String> result = new HashMap();

      try {
         BufferedReader br = new BufferedReader(fileReader);
         Throwable var3 = null;

         try {
            String ligne;
            try {
               while((ligne = br.readLine()) != null) {
                  String[] paires = ligne.split(";;");

                  for(String paire : paires) {
                     String[] kv = paire.split("::", 2);
                     if (kv.length == 2) {
                        result.put(kv[0].trim(), kv[1].trim());
                     }
                  }
               }
            } catch (Throwable var20) {
               var3 = var20;
               throw var20;
            }
         } finally {
            if (br != null) {
               if (var3 != null) {
                  try {
                     br.close();
                  } catch (Throwable var19) {
                     var3.addSuppressed(var19);
                  }
               } else {
                  br.close();
               }
            }

         }

         return result;
      } catch (FileNotFoundException e) {
         throw new RuntimeException(e);
      } catch (IOException e) {
         throw new RuntimeException(e);
      }
   }
}
