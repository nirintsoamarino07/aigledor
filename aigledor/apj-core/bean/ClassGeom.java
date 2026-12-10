package bean;

import org.postgis.PGgeometry;

public abstract class ClassGeom extends ClassEtat {
   private PGgeometry geom;

   public PGgeometry getGeom() {
      return this.geom;
   }

   public void setGeom(PGgeometry geom) {
      this.geom = geom;
   }
}
