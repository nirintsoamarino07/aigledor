package utilitaire;

import bean.AdminGen;
import bean.CGenUtil;
import bean.ClassMAPTable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import mg.cnaps.configuration.Configuration;
import net.sourceforge.jeval.EvaluationException;
import net.sourceforge.jeval.Evaluator;

public class UtilitaireFormule {
   public static double eval(String expression, HashMap<String, String> variables) throws EvaluationException {
      expression = expression.replace(",", ".");
      expression = expression.replace("[", "#{").replace("]", "}");
      return evalWithCurlyBrackets(expression, variables);
   }

   public static double evalWithCurlyBrackets(String expression, HashMap<String, String> variables) throws EvaluationException {
      Evaluator expr = new Evaluator();
      expr.setVariables(variables);
      String evaluate = expr.evaluate(expression);
      return Double.parseDouble(evaluate);
   }

   public static boolean isFormuleWithBrackets(String expression) {
      return expression.contains("[") && expression.contains("]");
   }

   public static String[] extractExpressionWithBrackets(String expression) throws Exception {
      Pattern p = Pattern.compile("\\[(.*?)\\]");
      Matcher m = p.matcher(expression);
      List<String> toRet = new ArrayList();

      int nb;
      for(nb = 0; m.find(); ++nb) {
         toRet.add(m.group(1));
      }

      if (nb == 0) {
         throw new EvaluationException("Formula invalid, use Brackets []");
      } else {
         String[] ret = new String[toRet.size()];
         ret = (String[])toRet.toArray(ret);
         return ret;
      }
   }

   public static List<String> getListeRubrique(String formule) throws Exception {
      List<String> retour = null;

      try {
         retour = new ArrayList();
         if (formule.contains("[") && formule.contains("]")) {
            String temp = "";
            boolean encours = false;

            for(int i = 0; i < formule.length(); ++i) {
               if (formule.charAt(i) == '[' || encours) {
                  if (formule.charAt(i + 1) == ']') {
                     retour.add(temp);
                     temp = new String("");
                     encours = false;
                  } else {
                     encours = true;
                     temp = temp + formule.charAt(i + 1);
                  }
               }
            }
         }

         return retour;
      } catch (Exception e) {
         e.printStackTrace();
         throw e;
      }
   }

   public static String[] getListeRubriqueTab(String formule) throws Exception {
      String[] retour = null;

      try {
         List<String> rep = getListeRubrique(formule);
         retour = new String[rep.size()];
         rep.toArray(retour);
         return retour;
      } catch (Exception e) {
         e.printStackTrace();
         throw e;
      }
   }

   public static String remplacerRubriqueParChiffre(ClassMAPTable aCalc, String formule, ClassMAPTable[] lConfig) throws Exception {
      if (formule != null && formule.compareToIgnoreCase("") != 0) {
         String retour = formule;
         String valeur = "";

         try {
            String[] listeRub = getListeRubriqueTab(formule);

            for(String rub : listeRub) {
               valeur = rub;
               String[] sousRub = rub.split("::");
               if (sousRub.length > 1) {
                  if (sousRub[0].compareToIgnoreCase("Conf") == 0 || sousRub[0].compareToIgnoreCase("Configuration") == 0) {
                     String[] splitPointPoint = sousRub[1].split("\\.\\.");
                     String[] attrFiltre = new String[]{"id"};
                     String[] attrValeur = new String[]{splitPointPoint[0]};
                     Configuration conf = (Configuration)AdminGen.findUnique(lConfig, attrFiltre, attrValeur);
                     if (conf == null) {
                        throw new Exception("Configuration inexistante");
                     }

                     valeur = CGenUtil.getValeurFieldByMethod(conf, (String)"valmin").toString();
                     if (splitPointPoint.length > 1 && splitPointPoint[1].compareToIgnoreCase("valmax") == 0) {
                        valeur = CGenUtil.getValeurFieldByMethod(conf, (String)"valmax").toString();
                     }
                  }
               } else {
                  Object oval = CGenUtil.getValeurFieldByMethod(aCalc, rub);
                  if (oval != null && oval instanceof Number) {
                     valeur = oval.toString();
                  } else if (oval != null) {
                     valeur = "'" + oval.toString() + "'";
                  }
               }

               retour = retour.replace("[" + rub + "]", valeur);
            }

            return retour;
         } catch (NoSuchMethodException var15) {
            return valeur;
         } catch (Exception e) {
            e.printStackTrace();
            return valeur;
         }
      } else {
         return "";
      }
   }
}
