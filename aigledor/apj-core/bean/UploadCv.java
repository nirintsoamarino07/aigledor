package bean;

import java.sql.Connection;

/** @deprecated */
public class UploadCv extends UploadPj {
   public UploadCv() {
      this.setNomTable("CV_SCAN_UPLOAD");
   }

   public void construirePK(Connection c) throws Exception {
      this.preparePk("CVSCAN", "getsequploadscancv");
      this.setId(this.makePK(c));
   }
}
