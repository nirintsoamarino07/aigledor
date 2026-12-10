package chatbot.utils;

import java.io.File;
import java.io.FileWriter;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import utilitaire.Utilitaire;

public class CodeExtractor {
   public static void extractAndDeploy(String ant, String buildFile, String projectDir, String aiResp, String javaPath, String jspPath) throws Exception {
      Map.Entry<String, String> javaFile = extractJava(aiResp);
      if (javaFile != null) {
         saveFile(javaPath, (String)javaFile.getKey(), (String)javaFile.getValue());
      }

      for(Map.Entry<String, String> jspFile : extractJsps(aiResp, "aiGenerated_" + Utilitaire.getCurrentHeure() + "_" + Utilitaire.dateDuJour())) {
         saveFile(jspPath, (String)jspFile.getKey(), (String)jspFile.getValue());
      }

      AntRunner antRunner = new AntRunner(ant);
      antRunner.runAnt(projectDir, (String)null, buildFile);
   }

   public static void saveFile(String basePath, String fileName, String content) throws Exception {
      File file = new File(basePath, fileName);
      file.getParentFile().mkdirs();
      FileWriter writer = new FileWriter(file);
      Throwable var5 = null;

      try {
         writer.write(content);
      } catch (Throwable var14) {
         var5 = var14;
         throw var14;
      } finally {
         if (writer != null) {
            if (var5 != null) {
               try {
                  writer.close();
               } catch (Throwable var13) {
                  var5.addSuppressed(var13);
               }
            } else {
               writer.close();
            }
         }

      }

      System.out.println("Saved: " + file.getAbsolutePath());
   }

   public static Map.Entry<String, String> extractJava(String aiResp) {
      String javaCode = null;
      Matcher javaBlock = Pattern.compile("java\\s+([\\s\\S]*?)(?=\\n(?:jsp|sql)\\b|\\Z)", 32).matcher(aiResp);
      if (javaBlock.find()) {
         javaCode = javaBlock.group(1).trim();
      }

      if (javaCode == null) {
         return null;
      } else {
         String className = "Unknown";
         Matcher m = Pattern.compile("public\\s+class\\s+(\\w+)").matcher(javaCode);
         if (m.find()) {
            className = m.group(1);
         }

         return new AbstractMap.SimpleEntry(className + ".java", javaCode);
      }
   }

   public static List<Map.Entry<String, String>> extractJsps(String aiResp, String fallbackBaseName) {
      List<Map.Entry<String, String>> jspFiles = new ArrayList();
      Matcher jspBlock = Pattern.compile("jsp\\s+([\\s\\S]*?)(?=\\n(?:java|sql)\\b|\\Z)", 32).matcher(aiResp);

      for(int counter = 1; jspBlock.find(); ++counter) {
         String jspCode = jspBlock.group(1).trim();
         Matcher docMatch = Pattern.compile("Document\\s*:\\s*(\\S+)").matcher(jspCode);
         String jspFileName;
         if (docMatch.find()) {
            jspFileName = docMatch.group(1);
         } else {
            jspFileName = fallbackBaseName.toLowerCase() + "-page" + counter + ".jsp";
         }

         jspFiles.add(new AbstractMap.SimpleEntry(jspFileName, jspCode));
      }

      return jspFiles;
   }
}
