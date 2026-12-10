package chatbot;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class PromptLoader {
   private static final Map<String, String> cache = new HashMap();

   public static String load(String name) {
      if (cache.containsKey(name)) {
         return (String)cache.get(name);
      } else {
         try {
            String resourcePath = "/src/resources/prompts/" + name + ".txt";
            InputStream in = PromptLoader.class.getResourceAsStream(resourcePath);
            if (in == null) {
               throw new RuntimeException("Prompt file not found in classpath: " + resourcePath);
            } else {
               BufferedReader reader = new BufferedReader(new InputStreamReader(in));
               Throwable var5 = null;

               String content;
               try {
                  content = (String)reader.lines().collect(Collectors.joining("\n"));
               } catch (Throwable var15) {
                  var5 = var15;
                  throw var15;
               } finally {
                  if (reader != null) {
                     if (var5 != null) {
                        try {
                           reader.close();
                        } catch (Throwable var14) {
                           var5.addSuppressed(var14);
                        }
                     } else {
                        reader.close();
                     }
                  }

               }

               cache.put(name, content);
               return content;
            }
         } catch (IOException e) {
            throw new RuntimeException("Prompt file not found: " + name, e);
         }
      }
   }

   public static String format(String name, Map<String, String> params) {
      String template = load(name);
      if (params != null) {
         for(Map.Entry<String, String> entry : params.entrySet()) {
            template = template.replace("{" + (String)entry.getKey() + "}", (CharSequence)entry.getValue());
         }
      }

      return template;
   }
}
