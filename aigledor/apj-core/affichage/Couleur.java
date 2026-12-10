package affichage;

public class Couleur {
   private static final int couleurMax = 255;
   private static final int opaciteMax = 1;
   int r;
   int v;
   int b;
   double a = (double)1.0F;

   public Couleur(int r, int v, int b) throws Exception {
      this.setR(r);
      this.setV(v);
      this.setB(b);
   }

   public Couleur(int r, int v, int b, double a) throws Exception {
      this.setR(r);
      this.setV(v);
      this.setB(b);
      this.setA(a);
   }

   public Couleur[] genererCouleur(int pas, int taille) throws Exception {
      Couleur[] couleurs = new Couleur[taille];
      int[] rvb = new int[3];
      if (taille > 0) {
         couleurs[0] = this;
      }

      int max = 2;
      if (this.getR() > this.getV() && this.getR() > this.getB()) {
         max = 0;
      } else if (this.getV() > this.getB() && this.getV() > this.getB()) {
         max = 1;
      } else if (this.getB() > this.getV() && this.getB() > this.getR()) {
         max = 2;
      }

      rvb[0] = this.getR();
      rvb[1] = this.getV();
      rvb[2] = this.getB();

      for(int i = 1; i < taille; ++i) {
         int temp = pas;
         int indice = max;

         while((rvb[indice] += temp) > 255) {
            rvb[indice] = rvb[indice] - 255 - 1;
            temp = 1;
            if (indice == 0) {
               indice = 2;
            } else {
               --indice;
            }
         }

         couleurs[i] = new Couleur(rvb[0], rvb[1], rvb[2]);
      }

      return couleurs;
   }

   public Couleur() {
   }

   public int getR() {
      return this.r;
   }

   public void setR(int r) throws Exception {
      if (r >= 0 && r <= 255) {
         this.r = r;
      } else {
         throw new Exception("Erreur : r invalide");
      }
   }

   public int getV() {
      return this.v;
   }

   public void setV(int v) throws Exception {
      if (v >= 0 && v <= 255) {
         this.v = v;
      } else {
         throw new Exception("Erreur : v invalide");
      }
   }

   public int getB() {
      return this.b;
   }

   public void setB(int b) throws Exception {
      if (b >= 0 && b <= 255) {
         this.b = b;
      } else {
         throw new Exception("Erreur : b invalide");
      }
   }

   public double getA() {
      return this.a;
   }

   public void addR(int pas) {
      int temp = this.r + pas;
      if (temp > 255) {
         this.r = 255;
         temp -= 255;
         this.addV(temp);
      } else if (temp == 510) {
         this.r = 0;
      } else {
         this.r = temp;
      }

   }

   public void addV(int pas) {
      int temp = this.v + pas;
      if (temp > 255) {
         this.v = 255;
         temp -= 255;
         this.addB(temp);
      } else if (temp == 510) {
         this.v = 0;
      } else {
         this.v = temp;
      }

   }

   public void addB(int pas) {
      int temp = this.b + pas;
      if (temp > 255 && temp < 510) {
         this.b = 255;
         temp -= 255;
         this.addR(temp);
      } else if (temp == 510) {
         this.b = 0;
      } else {
         this.b = temp;
      }

   }

   public void setA(double a) throws Exception {
      if (!(a < (double)0.0F) && !(a > (double)1.0F)) {
         this.a = a;
      } else {
         throw new Exception("Erreur : a invalide");
      }
   }

   public String getCouleur() {
      return String.format("rgba(%s,%s,%s,%s)", this.r, this.v, this.b, this.a);
   }

   public void addRVB(int pas) throws Exception {
      int tr = this.r;
      int tv = this.v;
      int tb = this.b;
      tr += pas;
      if (tr > 255) {
         tr = 255;
         tv += pas;
         if (tv > 255) {
            tv = 255;
            tb += pas;
            if (tb > 255) {
               tb = 255;
            }
         }
      }

      this.setR(tr);
      this.setV(tv);
      this.setB(tb);
   }

   public void addAll(int pas) throws Exception {
      int temp = this.r;
      temp += pas;
      if (temp > 255) {
         temp = 255;
      }

      this.setR(temp);
      temp = this.v;
      temp += pas;
      if (temp > 255) {
         temp = 255;
      }

      this.setV(temp);
      temp = this.b;
      temp += pas;
      if (temp > 255) {
         temp = 255;
      }

      this.setB(temp);
   }

   public Couleur[] getCouleurs(int pas, int taille) throws Exception {
      Couleur[] couleurs = new Couleur[taille];
      couleurs[0] = this;
      boolean monter = true;
      int indice = 1;

      for(int i = 1; i < taille; ++i) {
         couleurs[i] = new Couleur(couleurs[i - 1].getR(), couleurs[i - 1].getV(), couleurs[i - 1].getB());
         couleurs[i].addR(pas);
         if (couleurs[i].equals(couleurs[i - 1])) {
            ++indice;
            if (indice % 3 == 0) {
               couleurs[i].setR(0);
            }

            if (indice % 3 == 1) {
               couleurs[i].setV(0);
            }

            if (indice % 3 == 2) {
               couleurs[i].setB(0);
            }
         }
      }

      return couleurs;
   }

   public boolean equals(Couleur couleur) {
      boolean verifier = false;
      if (this.r == couleur.r && this.v == couleur.v && this.b == couleur.b && this.a == couleur.a) {
         verifier = true;
      }

      return verifier;
   }
}
