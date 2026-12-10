package chatbot;

import java.lang.reflect.Field;

public class UtilChatbot {
   public static Field getDeclaredFieldIgnoreCase(Class<?> clazz, String fieldName) {
      while(clazz != null) {
         for(Field field : clazz.getDeclaredFields()) {
            if (field.getName().equalsIgnoreCase(fieldName)) {
               field.setAccessible(true);
               return field;
            }
         }

         clazz = clazz.getSuperclass();
      }

      return null;
   }

   public static int estimateTokens(String text) {
      return text == null ? 0 : (int)Math.ceil((double)text.length() / (double)4.0F);
   }

   public static String escapeQuotes(String input) {
      return input == null ? null : input.replace("\"", "\\\"");
   }
}
