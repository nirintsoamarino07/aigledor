package utilitaire;

import java.math.BigDecimal;

public class ChiffreLettre {
   public static String convertIntToString(long intToString) {
      long valeur = intToString;
      String result = "";
      if (intToString < 0L) {
         result = "-";
         valeur = -1L * intToString;
      }

      if (valeur > 1000000000L) {
         long valeurSupMilliard = valeur / 1000000000L;
         result = String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(result)))).append(" ").append(convertIntToString(valeurSupMilliard)).append(" milliard")));
         valeur -= valeurSupMilliard * 1000000000L;
      }

      if (valeur < 1000000000L && valeur > 1000000L) {
         int valeurMillion = (int)valeur / 1000000;
         result = String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(result)))).append(" ").append(convertIntToString((long)valeurMillion)).append(" million(s)")));
         valeur -= (long)(valeurMillion * 1000000);
      }

      if (valeur < 1000000L && valeur > 1000L) {
         int valeurMille = (int)valeur / 1000;
         if (valeurMille > 1) {
            result = String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(result)))).append(" ").append(convertIntToString((long)valeurMille)).append(" mille")));
         } else {
            result = String.valueOf(String.valueOf(result)).concat(" mille");
         }

         valeur -= (long)(valeurMille * 1000);
      }

      if (valeur < 1000L && valeur > 100L) {
         int valeurCent = (int)valeur / 100;
         if (valeurCent > 1) {
            result = String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(result)))).append(" ").append(convertIntToString((long)valeurCent)).append(" cent")));
         } else {
            result = String.valueOf(String.valueOf(result)).concat(" cent");
         }

         valeur -= (long)(valeurCent * 100);
      }

      if (valeur == 100L) {
         result = String.valueOf(String.valueOf(result)).concat(" cent ");
         valeur -= 100L;
      }

      if (valeur == 1000L) {
         result = String.valueOf(String.valueOf(result)).concat(" mille ");
         valeur -= 1000L;
      }

      if (valeur == 1000000L) {
         result = String.valueOf(String.valueOf(result)).concat(" un million ");
         valeur -= 1000000L;
      }

      if (valeur == 1000000000L) {
         result = String.valueOf(String.valueOf(result)).concat(" un milliard ");
         valeur -= 1000000000L;
      }

      switch ((int)valeur) {
         case 0:
            if (result == "" || result == "-") {
               result = "zero";
            }
            break;
         case 1:
            result = String.valueOf(String.valueOf(result)).concat(" un");
            break;
         case 2:
            result = String.valueOf(String.valueOf(result)).concat(" deux");
            break;
         case 3:
            result = String.valueOf(String.valueOf(result)).concat(" trois");
            break;
         case 4:
            result = String.valueOf(String.valueOf(result)).concat(" quatre");
            break;
         case 5:
            result = String.valueOf(String.valueOf(result)).concat(" cinq");
            break;
         case 6:
            result = String.valueOf(String.valueOf(result)).concat(" six");
            break;
         case 7:
            result = String.valueOf(String.valueOf(result)).concat(" sept");
            break;
         case 8:
            result = String.valueOf(String.valueOf(result)).concat(" huit");
            break;
         case 9:
            result = String.valueOf(String.valueOf(result)).concat(" neuf");
            break;
         case 10:
            result = String.valueOf(String.valueOf(result)).concat(" dix");
            break;
         case 11:
            result = String.valueOf(String.valueOf(result)).concat(" onze");
            break;
         case 12:
            result = String.valueOf(String.valueOf(result)).concat(" douze");
            break;
         case 13:
            result = String.valueOf(String.valueOf(result)).concat(" treize");
            break;
         case 14:
            result = String.valueOf(String.valueOf(result)).concat(" quatorze");
            break;
         case 15:
            result = String.valueOf(String.valueOf(result)).concat(" quinze");
            break;
         case 16:
            result = String.valueOf(String.valueOf(result)).concat(" seize");
            break;
         case 17:
            result = String.valueOf(String.valueOf(result)).concat(" dix sept");
            break;
         case 18:
            result = String.valueOf(String.valueOf(result)).concat(" dix huit");
            break;
         case 19:
            result = String.valueOf(String.valueOf(result)).concat(" dix neuf");
            break;
         case 20:
            result = String.valueOf(String.valueOf(result)).concat(" vingt");
            break;
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 31:
         case 32:
         case 33:
         case 34:
         case 35:
         case 36:
         case 37:
         case 38:
         case 39:
         case 41:
         case 42:
         case 43:
         case 44:
         case 45:
         case 46:
         case 47:
         case 48:
         case 49:
         case 51:
         case 52:
         case 53:
         case 54:
         case 55:
         case 56:
         case 57:
         case 58:
         case 59:
         case 61:
         case 62:
         case 63:
         case 64:
         case 65:
         case 66:
         case 67:
         case 68:
         case 69:
         case 71:
         case 72:
         case 73:
         case 74:
         case 75:
         case 76:
         case 77:
         case 78:
         case 79:
         case 82:
         case 83:
         case 84:
         case 85:
         case 86:
         case 87:
         case 88:
         case 89:
         default:
            int valeurDizaine = (int)(valeur / 10L) * 10;
            int valeurUnite = (int)(valeur % 10L);
            if (valeur > 16L && valeur < 20L || valeur > 70L && valeur < 80L || valeur > 90L && valeur < 100L) {
               valeurDizaine -= 10;
               valeurUnite += 10;
            }

            if (valeurDizaine == 0) {
               result = String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(result)))).append(" ").append(convertIntToString((long)valeurUnite))));
            } else if (valeurUnite == 0) {
               result = String.valueOf(String.valueOf(result)).concat(" ");
            } else if (valeurUnite == 1) {
               result = String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(result)))).append(" ").append(convertIntToString((long)valeurDizaine)).append(" et ").append(convertIntToString((long)valeurUnite))));
            } else {
               result = String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(result)))).append(" ").append(convertIntToString((long)valeurDizaine)).append("-").append(convertIntToString((long)valeurUnite))));
            }
            break;
         case 30:
            result = String.valueOf(String.valueOf(result)).concat(" trente");
            break;
         case 40:
            result = String.valueOf(String.valueOf(result)).concat(" quarante");
            break;
         case 50:
            result = String.valueOf(String.valueOf(result)).concat(" cinquante");
            break;
         case 60:
            result = String.valueOf(String.valueOf(result)).concat(" soixante");
            break;
         case 70:
            result = String.valueOf(String.valueOf(result)).concat(" soixante dix");
            break;
         case 80:
            result = String.valueOf(String.valueOf(result)).concat(" quatre vingts");
            break;
         case 81:
            result = String.valueOf(String.valueOf(result)).concat(" quatre vingts un");
            break;
         case 90:
            result = String.valueOf(String.valueOf(result)).concat(" quatre vingts-dix");
            break;
         case 91:
            result = String.valueOf(String.valueOf(result)).concat(" quatre vingts onze");
      }

      return result.trim();
   }

   public static String convertRealToString(double intToString) {
      double valeurApresVirgule = intToString - (double)((long)intToString);
      long valeurAvantVirgule = (long)(intToString - valeurApresVirgule);
      String result = "";
      double arr = Utilitaire.arrondir(valeurApresVirgule, 2);
      BigDecimal cent = new BigDecimal("100");
      BigDecimal apr = cent.multiply(new BigDecimal(String.valueOf(arr)));
      long apres = apr.longValue();
      if (apres == 0L) {
         result = convertIntToString(valeurAvantVirgule);
      } else if (apres >= 10L) {
         result = String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(convertIntToString(valeurAvantVirgule))))).append(" , ").append(convertIntToString(apres))));
      } else {
         result = String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(convertIntToString(valeurAvantVirgule))))).append(", zero ").append(convertIntToString(apres))));
      }

      return result;
   }

   public static String[] convertRealToStringSepare(double intToString) {
      double valeurApresVirgule = intToString - (double)((long)intToString);
      long valeurAvantVirgule = (long)(intToString - valeurApresVirgule);
      String[] result = new String[2];
      double arr = Utilitaire.arrondir(valeurApresVirgule, 2);
      BigDecimal cent = new BigDecimal("100");
      BigDecimal apr = cent.multiply(new BigDecimal(String.valueOf(arr)));
      long apres = apr.longValue();
      if (apres == 0L) {
         result[0] = convertIntToString(valeurAvantVirgule);
         result[1] = "";
      } else if (apres >= 10L) {
         result[0] = convertIntToString(valeurAvantVirgule);
         result[1] = convertIntToString(apres);
      } else {
         result[0] = convertIntToString(valeurAvantVirgule);
         result[1] = "zero ".concat(String.valueOf(String.valueOf(convertIntToString(apres))));
      }

      return result;
   }

   public static String convertRealToStringDevise(double intToString, String devise) {
      double valeurApresVirgule = intToString - (double)((long)intToString);
      long valeurAvantVirgule = (long)(intToString - valeurApresVirgule);
      String result = "";
      double arr = Utilitaire.arrondir(valeurApresVirgule, 2);
      BigDecimal cent = new BigDecimal("100");
      BigDecimal apr = cent.multiply(new BigDecimal(String.valueOf(arr)));
      long apres = apr.longValue();
      if (apres == 0L) {
         result = convertIntToString(valeurAvantVirgule) + "  " + devise + "  ";
      } else if (apres >= 10L) {
         result = String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(convertIntToString(valeurAvantVirgule))))).append("  " + devise + "  ").append(convertIntToString(apres))));
      } else {
         result = String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(convertIntToString(valeurAvantVirgule))))).append("  " + devise + "  zero ").append(convertIntToString(apres))));
      }

      return result;
   }
}
