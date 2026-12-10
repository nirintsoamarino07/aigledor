package utilitaire;

import java.sql.Date;
import java.text.SimpleDateFormat;

public class UtilitaireDate {
   public static int differenceEntreDeuxDate(Date debut, Date fin) {
      long MILLISECONDS_PER_DAY = 86400000L;
      long delta = 0L;
      if (debut.before(fin)) {
         delta = fin.getTime() - debut.getTime();
      } else {
         delta = debut.getTime() - fin.getTime();
      }

      return (int)(delta / 86400000L);
   }

   public static Date stringToDate(String format, String daty) {
      Date retour = null;

      try {
         if (daty == null || daty == "") {
            return null;
         }

         SimpleDateFormat sdf = new SimpleDateFormat(format);
         java.util.Date convertedCurrentDate = sdf.parse(daty);
         retour = new Date(convertedCurrentDate.getTime());
         String date = sdf.format(convertedCurrentDate);
         System.out.println(date);
      } catch (Exception e) {
         e.printStackTrace();
         System.out.println("Error parsing date");
      }

      return retour;
   }
}
