package utilitaire;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UtilitaireExcelMa {
   public static String[] caractereSpeciaux = new String[]{"Â°", "^", "Â¨"};

   public static String[] getAllStringBetween(String s, String start, String end) {
      try {
         ArrayList<String> ret = new ArrayList();
         String[] ret1 = null;
         String text = s.trim();
         System.out.println("avant____" + text);
         text = text.replace("\n", "").trim();
         text = text.replace("\t", "").trim();
         Pattern p = Pattern.compile(Pattern.quote(start) + "(.*?)" + Pattern.quote(end));
         Matcher m = p.matcher(text);

         while(m.find()) {
            ret.add(m.group(1));
         }

         ret1 = new String[ret.size()];

         for(int i = 0; i < ret.size(); ++i) {
            System.out.println("ret.get(i) = " + (String)ret.get(i));
            ret1[i] = (String)ret.get(i);
         }

         return ret1;
      } catch (Exception exc) {
         exc.printStackTrace();
         return null;
      }
   }

   public static String convertirEnTete(String html, String aChercher) {
      html = html.substring(html.indexOf("<" + aChercher) + 1);
      String ret = html.substring(html.indexOf(">") + 1);
      ret = "<" + aChercher + ">" + ret.substring(0, ret.indexOf("</" + aChercher + ">")) + "</" + aChercher + ">";
      return ret;
   }

   public static ArrayList<String> getAllStringBetweenToArray(String s, String start, String end) {
      ArrayList<String> ret = new ArrayList();
      String[] ret1 = null;
      String text = s.replace("\t", "").replace("\n", "");
      Pattern p = Pattern.compile(Pattern.quote(start) + "(.*?)" + Pattern.quote(end));
      Matcher m = p.matcher(text);

      while(m.find()) {
         ret.add(m.group(1));
      }

      return ret;
   }

   public static ArrayList<ArrayList> convertHTMLTableIntoArrayList(String html) throws UnsupportedEncodingException {
      try {
         if (html != null && html.compareTo("") != 0) {
            html = convertirEnTete(html, "table");
            ArrayList<String> ret = new ArrayList();
            ArrayList<ArrayList> retFinal = new ArrayList();
            String headerStr = "";
            if (html.contains("thead")) {
               headerStr = convertirEnTete(html, "thead");
               if (!headerStr.contains("tr")) {
                  return retFinal;
               }

               headerStr = convertirEnTete(headerStr, "tr");
            } else {
               headerStr = "<tr>" + html.substring(html.indexOf("<tr"), html.indexOf("</tr>")) + "</tr>";
            }

            if (headerStr.length() > 0) {
               ret.add(headerStr);
            }

            if (html.contains("tbody") || html.indexOf("tr") != html.lastIndexOf("tr")) {
               if (html.contains("tbody")) {
                  if (html.contains("thead")) {
                     html = html.substring(html.indexOf("</thead>") + 8);
                  }

                  String tmpNouveau;
                  for(String tbody = convertirEnTete(html, "tbody"); tbody.indexOf("tr") != -1; tbody = tmpNouveau) {
                     String tmp = convertirEnTete(tbody, "tr");
                     ret.add(tmp);
                     tmpNouveau = tbody.substring(tbody.indexOf("</tr>") + 4);
                  }
               } else {
                  String tbody = convertirEnTete(html, "tbody");

                  for(String var13 = html.substring(html.indexOf("</tr>") + 3); var13.indexOf("tr") != -1; var13 = var13.substring(0, var13.indexOf("</tr>"))) {
                     ret.add(convertirEnTete(var13, "tr"));
                  }
               }
            }

            retFinal = convertTRToArray(ret);
            return retFinal;
         } else {
            return null;
         }
      } catch (Exception exc) {
         exc.printStackTrace();
         return null;
      }
   }

   public static ArrayList<ArrayList> convertTRToArray(ArrayList<String> tr) throws UnsupportedEncodingException {
      try {
         ArrayList<ArrayList> retFinal = new ArrayList();

         for(int i = 0; i < tr.size(); ++i) {
            String[] between = getAllStringBetween((String)tr.get(i), "<tr>", "</tr>");
            String tmp = convertirEnTete((String)tr.get(i), "tr");
            ArrayList<String> ret = new ArrayList();
            if (tmp.contains("<th")) {
               while(tmp.indexOf("th") != -1) {
                  String tmp2 = convertirEnTete(tmp, "th");

                  for(String caractere : caractereSpeciaux) {
                     if (caractere.length() > 1) {
                        tmp2 = Utilitaire.replaceChar(tmp2, String.valueOf(caractere.charAt(1)), " ");
                     }
                  }

                  String valeur = getAllStringBetween(tmp2, "<th>", "</th>")[0];
                  if (valeur.length() > 0) {
                     String[] temp = getAllStringBetween(valeur, ">", "</");
                     if (temp != null && temp.length > 0) {
                        valeur = temp[0];
                     }
                  }

                  ret.add(valeur.replace("&nbsp;", " "));
                  String tmpNouveau = tmp.substring(tmp.indexOf("</th>") + 5);
                  tmp = tmpNouveau;
               }
            } else {
               while(tmp.indexOf("<td") != -1) {
                  String tmp2 = convertirEnTete(tmp, "td");

                  for(String caractere : caractereSpeciaux) {
                     if (caractere.length() > 1) {
                        tmp2 = Utilitaire.replaceChar(tmp2, String.valueOf(caractere.charAt(1)), " ");
                     }
                  }

                  byte[] utf8 = tmp2.getBytes("UTF-8");
                  tmp2 = (new String(utf8)).replace("\n", "").replace("\t", "");
                  if (!tmp2.endsWith("</td>")) {
                     tmp2 = tmp2 + "</td>";
                  }

                  System.out.println("tmp2 " + tmp2);
                  String valeur = getAllStringBetween(tmp2, "<td>", "</td>")[0];
                  if (valeur.length() > 0) {
                     String[] temp = getAllStringBetween(valeur, ">", "</");
                     if (temp != null && temp.length > 0) {
                        valeur = temp[0];
                     }
                  }

                  ret.add(valeur.replace("&nbsp;", " "));
                  String tmpNouveau = tmp.substring(tmp.indexOf("</td>") + 5);
                  tmp = tmpNouveau;
               }
            }

            retFinal.add(ret);
         }

         return retFinal;
      } catch (Exception exc) {
         exc.printStackTrace();
         return null;
      }
   }
}
