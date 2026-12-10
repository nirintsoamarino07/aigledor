package affichage;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import utilitaire.Utilitaire;

public class ChampCalcul extends Champ {
   public ChampCalcul() {
   }

   public ChampCalcul(String nom) {
      super(nom);
   }

   public void makeHtml() throws Exception {
      String temp = "";
      if (!this.getVisible()) {
         temp = "<input data-type='nombre' name=" + this.getNom() + " type='hidden' class=" + this.getCss() + "  id=" + this.getNom() + " value='" + Utilitaire.doubleWithoutExponential(Utilitaire.stringToDouble(this.getValeur()), this.getFormulaire().getObjet().getNombreApresVirgule()) + "' onblur=\"calculer('" + this.getNom() + "')\" " + this.getAutre() + ">";
      } else {
         String nb = "";
         Pattern pattern = Pattern.compile(".*_(\\d+)$");
         Matcher matcher = pattern.matcher(this.getNom());
         if (matcher.matches()) {
            String number = matcher.group(1);
            nb = number;
         }

         String valeurFormatee = "";

         try {
            double valeurDouble = Utilitaire.stringToDouble(this.getValeur());
            if (valeurDouble != (double)0.0F) {
               boolean estEntier = valeurDouble % (double)1.0F == (double)0.0F;
               if (estEntier) {
                  long valeurLong = (long)valeurDouble;
                  valeurFormatee = Utilitaire.formaterAr(valeurLong);
               } else {
                  valeurFormatee = Utilitaire.formaterAr(valeurDouble);
               }
            } else {
               valeurFormatee = "0";
            }
         } catch (Exception var11) {
            valeurFormatee = Utilitaire.doubleWithoutExponential(Utilitaire.stringToDouble(this.getValeur()));
         }

         temp = "<input data-type='nombre' name=" + this.getNom() + " type=" + this.getType() + " class=" + this.getCss() + "  id=" + this.getNom() + " value='" + valeurFormatee + "' onblur=\"calculer('" + this.getNom() + "'); formaterAvecSeparateurMillier(this);\" oninput=\"formaterAvecSeparateurMillier(this); if(this.value !== '') { synchro(this,checkbox" + nb + ".id) }\"" + this.getAutre() + ">";
      }

      this.setHtml(temp);
   }
}
