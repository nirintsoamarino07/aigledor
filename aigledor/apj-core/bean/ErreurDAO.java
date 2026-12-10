package bean;

import files.Log;
import java.sql.Connection;

public class ErreurDAO extends Exception {
   public ErreurDAO(String msgErreur) {
      super(msgErreur);
   }

   /** @deprecated */
   public ErreurDAO(Connection c, String msgErreur) {
      super(msgErreur);

      try {
         c.rollback();
      } catch (Exception e) {
         Log.log("Erreur annulation dans ErrerDAO.java ".concat(String.valueOf(String.valueOf(e.getMessage()))));
      }

   }
}
