package bean;

import java.lang.reflect.Array;
import java.sql.Connection;
import java.sql.Date;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.stream.Collectors;
import utilitaire.UtilExcel;
import utilitaire.Utilitaire;
import utilitaire.XlsImport;

public class AdminGen {
   public static LinkedHashMap<String, ClassMAPTable[]> toHashLinked(ClassMAPTable[] lo, String attrCle) throws Exception {
      LinkedHashMap<String, ClassMAPTable[]> result = new LinkedHashMap();

      for(ClassMAPTable obj : lo) {
         String key = CGenUtil.getValeurInsert(obj, attrCle);
         result.putIfAbsent(key, new ClassMAPTable[0]);
         ClassMAPTable[] currentArray = (ClassMAPTable[])result.get(key);
         ClassMAPTable[] newArray = new ClassMAPTable[currentArray.length + 1];
         System.arraycopy(currentArray, 0, newArray, 0, currentArray.length);
         newArray[currentArray.length] = obj;
         result.put(key, newArray);
      }

      return result;
   }

   public static Map<String, Double> getDataChart(ClassMAPTable[] data, String nomAttr, String nomColValeur) throws Exception {
      Map<String, Double> dataChart = new LinkedHashMap();
      LinkedHashMap<String, ClassMAPTable[]> hashe = toHashLinked(data, nomAttr);

      for(String key : hashe.keySet()) {
         ClassMAPTable[] groupe = (ClassMAPTable[])hashe.get(key);
         double somme = calculSommeDouble(groupe, nomColValeur);
         dataChart.put(key, somme);
      }

      return dataChart;
   }

   public static Map<String, Double> getDataChartAvecNombre(ClassMAPTable[] data, String nomAttr, String nomColValeur) throws Exception {
      Map<String, Double> dataChart = new LinkedHashMap();
      LinkedHashMap<String, ClassMAPTable[]> hashe = toHashLinked(data, nomAttr);

      for(String key : hashe.keySet()) {
         ClassMAPTable[] groupe = (ClassMAPTable[])hashe.get(key);
         double somme = (double)0.0F;
         if (nomColValeur != null && nomColValeur.compareTo("nombrepargroupe") == 0) {
            somme = (double)groupe.length;
         } else {
            somme = calculSommeDouble(groupe, nomColValeur);
         }

         dataChart.put(key, somme);
      }

      return dataChart;
   }

   public static Map<String, Double[]> getDataChartAvecNombre(ClassMAPTable[] data, String nomAttr, String[] nomColValeurListe) throws Exception {
      if (nomColValeurListe == null) {
         return null;
      } else {
         Map<String, Double[]> dataChart = new LinkedHashMap();
         LinkedHashMap<String, ClassMAPTable[]> hashe = toHashLinked(data, nomAttr);

         for(String key : hashe.keySet()) {
            ClassMAPTable[] groupe = (ClassMAPTable[])hashe.get(key);
            Double[] somme = new Double[nomColValeurListe.length];

            for(int i = 0; i < nomColValeurListe.length; ++i) {
               String nomColValeur = nomColValeurListe[i];
               if (nomColValeur != null && nomColValeur.compareTo("nombrepargroupe") == 0) {
                  somme[i] = (double)groupe.length;
               } else {
                  somme[i] = calculSommeDouble(groupe, nomColValeur);
               }
            }

            dataChart.put(key, somme);
         }

         return dataChart;
      }
   }

   public static Map<String, String[]> getDataChartAvecNombreToString(ClassMAPTable[] data, String nomAttr, String[] nomColValeurListe) throws Exception {
      Map<String, Double[]> mapDouble = getDataChartAvecNombre(data, nomAttr, nomColValeurListe);
      Map<String, String[]> mapString = (Map)mapDouble.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, (entry) -> (String[])Arrays.stream(entry.getValue()).map(String::valueOf).toArray((x$0) -> new String[x$0])));
      return mapString;
   }

   public static String[] getDistinct(ClassMAPTable[] liste, String attr) throws Exception {
      List<String> ls = new ArrayList();

      for(ClassMAPTable c : liste) {
         String valeur = (String)CGenUtil.getValeurFieldByMethod(c, attr);
         if (!ls.contains(valeur)) {
            ls.add(valeur);
         }
      }

      return (String[])ls.toArray(new String[ls.size()]);
   }

   /** @deprecated */
   public static ClassMAPTable[] copier(ClassMAPTable[] aCopier) throws Exception {
      ClassMAPTable[] retour = new ClassMAPTable[aCopier.length];

      for(int i = 0; i < aCopier.length; ++i) {
         retour[i].genererPKInterne();
      }

      return retour;
   }

   /** @deprecated */
   public static void copierToTable(ClassMAPTable[] aCopier) throws Exception {
      for(int i = 0; i < aCopier.length; ++i) {
         aCopier[i].genererPKInterne();
         aCopier[i].insertToTableWithHisto("6");
      }

   }

   public static void setRangExequo(ClassMAPTable[] liste, String attrVal, String attrRang) throws Exception {
      liste[0].setValChamp((String)attrRang, "1");
      int rangResultat = 1;
      int mitovy = 0;

      for(int i = 1; i < liste.length; ++i) {
         if (liste[i].getValInsert(attrVal).equals(liste[i - 1].getValInsert(attrVal))) {
            ++mitovy;
         } else {
            rangResultat = rangResultat + mitovy + 1;
            mitovy = 0;
         }

         liste[i].setValChamp((String)attrRang, String.valueOf(rangResultat));
      }

   }

   /** @deprecated */
   public static void insertGroupe(ClassMAPTable[] a) throws Exception {
      for(int i = 0; i < a.length; ++i) {
         a[i].insertToTableWithHisto("6");
      }

   }

   /** @deprecated */
   public static void updateGroupe(ClassMAPTable[] a) throws Exception {
      for(int i = 0; i < a.length; ++i) {
         a[i].insertToTableWithHisto("6");
      }

   }

   public static ClassMAPTable[] findInList(ClassMAPTable[] liste, String[] attributET, String[] valET) throws Exception {
      ClassMAPTable[] retour = null;
      if (liste.length == 0) {
         return null;
      } else {
         Vector temp = new Vector();

         for(int i = 0; i < liste.length; ++i) {
            Object[] valeurListe = new Object[attributET.length];
            int nbMitovy = 0;

            for(int iAtr = 0; iAtr < attributET.length; ++iAtr) {
               valeurListe[iAtr] = CGenUtil.getValeurFieldByMethod(liste[i], attributET[iAtr]);
               if (valeurListe[iAtr].toString().compareTo(valET[iAtr]) != 0) {
                  break;
               }

               ++nbMitovy;
            }

            if (nbMitovy == attributET.length) {
               temp.add(liste[i]);
            }
         }

         retour = (ClassMAPTable[])Array.newInstance(((ClassMAPTable)liste[0].getClass().newInstance()).getClass(), temp.size());
         temp.copyInto(retour);
         return retour;
      }
   }

   public static ClassMAPTable[] findAvecOrder(ClassMAPTable[] liste, String[] attributET, String[] valET) throws Exception {
      ClassMAPTable[] retour = null;
      if (liste != null && liste.length != 0) {
         Vector temp = new Vector();

         for(int i = 0; i < liste.length; ++i) {
            Object[] valeurListe = new Object[attributET.length];
            int nbMitovy = 0;

            for(int iAtr = 0; iAtr < attributET.length; ++iAtr) {
               valeurListe[iAtr] = CGenUtil.getValeurFieldByMethod(liste[i], attributET[iAtr]);
               if (valeurListe[iAtr] == null || valET[iAtr] == null || valeurListe[iAtr].toString().compareTo(valET[iAtr]) != 0) {
                  break;
               }

               ++nbMitovy;
            }

            if (nbMitovy == attributET.length) {
               temp.add(liste[i]);
            } else if (temp.size() > 0) {
               break;
            }
         }

         retour = (ClassMAPTable[])Array.newInstance(((ClassMAPTable)liste[0].getClass().newInstance()).getClass(), temp.size());
         temp.copyInto(retour);
         return retour;
      } else {
         return null;
      }
   }

   public static ClassMAPTable findUnique(ClassMAPTable[] liste, String[] attributET, String[] valET) throws Exception {
      for(int i = 0; i < liste.length; ++i) {
         Object[] valeurListe = new Object[attributET.length];
         int nbMitovy = 0;

         for(int iAtr = 0; iAtr < attributET.length; ++iAtr) {
            valeurListe[iAtr] = CGenUtil.getValeurFieldByMethod(liste[i], attributET[iAtr]);
            if (valeurListe[iAtr] != null) {
               if (valeurListe[iAtr].toString().compareTo(valET[iAtr]) != 0) {
                  break;
               }

               ++nbMitovy;
            }
         }

         if (nbMitovy == attributET.length) {
            return liste[i];
         }
      }

      return null;
   }

   public static ClassMAPTable findUnique(Vector liste, String[] attributET, String[] valET) throws Exception {
      for(int i = 0; i < liste.size(); ++i) {
         Object[] valeurListe = new Object[attributET.length];
         int nbMitovy = 0;

         for(int iAtr = 0; iAtr < attributET.length; ++iAtr) {
            valeurListe[iAtr] = CGenUtil.getValeurFieldByMethod((ClassMAPTable)liste.elementAt(i), attributET[iAtr]);
            if (valeurListe[iAtr] != null) {
               if (valeurListe[iAtr].toString().compareTo(valET[iAtr]) != 0) {
                  break;
               }

               ++nbMitovy;
            }
         }

         if (nbMitovy == attributET.length) {
            return (ClassMAPTable)liste.elementAt(i);
         }
      }

      return null;
   }

   public static HashMap<String, ClassMAPTable[]> toHash(ClassMAPTable[] lo, String attrCle) throws Exception {
      HashMap<String, ClassMAPTable[]> result = new HashMap();

      for(ClassMAPTable obj : lo) {
         String key = CGenUtil.getValeurInsert(obj, attrCle);
         result.putIfAbsent(key, new ClassMAPTable[0]);
         ClassMAPTable[] currentArray = (ClassMAPTable[])result.get(key);
         ClassMAPTable[] newArray = new ClassMAPTable[currentArray.length + 1];
         System.arraycopy(currentArray, 0, newArray, 0, currentArray.length);
         newArray[currentArray.length] = obj;
         result.put(key, newArray);
      }

      return result;
   }

   public static ClassMAPTable[] fromExcel(String pathUrl, ClassMAPTable o) throws Exception {
      return XlsImport.toObjectFlexible(pathUrl, o);
   }

   public static void toExcel(String pathUrl, ClassMAPTable[] o) throws Exception {
      UtilExcel.fromObjectToExcelFlexible(pathUrl, o);
   }

   public static double[] findAvecSommeOrder(ClassMAPTable[] liste, String[] attributET, String[] valET, String[] asommer) throws Exception {
      ClassMAPTable[] retour = null;
      if (liste != null && liste.length != 0) {
         Vector temp = new Vector();
         double[] valiny = new double[asommer.length];

         for(int i = 0; i < liste.length; ++i) {
            Object[] valeurListe = new Object[attributET.length];
            int nbMitovy = 0;

            for(int iAtr = 0; iAtr < attributET.length; ++iAtr) {
               valeurListe[iAtr] = CGenUtil.getValeurFieldByMethod(liste[i], attributET[iAtr]);
               if (valeurListe[iAtr] == null || valeurListe[iAtr].toString() == null || valeurListe[iAtr].toString().compareTo(valET[iAtr]) != 0) {
                  break;
               }

               ++nbMitovy;
            }

            if (nbMitovy == attributET.length) {
               for(int isom = 0; isom < asommer.length; ++isom) {
                  valiny[isom] += new Double(CGenUtil.getValeurFieldByMethod(liste[i], asommer[isom]).toString());
               }

               temp.add(liste[i]);
            } else if (temp.size() > 0) {
               break;
            }
         }

         return valiny;
      } else {
         return null;
      }
   }

   public static ClassMAPTable[] find(Vector liste, String[] attributET, String[] valET) throws Exception {
      if (liste != null && liste.size() != 0) {
         Vector temp = new Vector();

         for(int i = 0; i < liste.size(); ++i) {
            Object[] valeurListe = new Object[attributET.length];
            int nbMitovy = 0;

            for(int iAtr = 0; iAtr < attributET.length; ++iAtr) {
               valeurListe[iAtr] = CGenUtil.getValeurFieldByMethod((ClassMAPTable)liste.elementAt(i), attributET[iAtr]);
               if (valeurListe[iAtr] != null) {
                  if (valeurListe[iAtr].toString().compareToIgnoreCase(valET[iAtr]) != 0) {
                     break;
                  }

                  ++nbMitovy;
               }
            }

            if (nbMitovy == attributET.length) {
               temp.add(liste.elementAt(i));
            }
         }

         ClassMAPTable[] retour = (ClassMAPTable[])Array.newInstance(liste.elementAt(0).getClass().newInstance().getClass(), temp.size());
         temp.copyInto(retour);
         return retour;
      } else {
         return null;
      }
   }

   public static ClassMAPTable findById(ClassMAPTable[] liste, String id) throws Exception {
      if (liste != null && liste.length != 0) {
         String[] colEt = new String[]{liste[0].getAttributIDName()};
         String[] valEt = new String[]{id};
         ClassMAPTable[] retour = find(liste, colEt, valEt);
         return retour == null ? null : retour[0];
      } else {
         return null;
      }
   }

   public static ClassMAPTable[] find(ClassMAPTable[] liste, String[] attributET, String[] valET) throws Exception {
      if (liste != null && liste.length != 0) {
         Vector temp = new Vector();

         for(int i = 0; i < liste.length; ++i) {
            Object[] valeurListe = new Object[attributET.length];
            int nbMitovy = 0;

            for(int iAtr = 0; iAtr < attributET.length; ++iAtr) {
               valeurListe[iAtr] = CGenUtil.getValeurFieldByMethod(liste[i], attributET[iAtr]);
               if (valeurListe[iAtr] != null) {
                  if (valeurListe[iAtr] instanceof Number) {
                     double valgauche = ((Number)valeurListe[iAtr]).doubleValue();
                     double valDroite = Utilitaire.string_to_double(valET[iAtr]);
                     if (valgauche == valDroite) {
                        ++nbMitovy;
                     }
                  } else {
                     if (valeurListe[iAtr].toString().compareTo(valET[iAtr]) != 0) {
                        break;
                     }

                     ++nbMitovy;
                  }
               }
            }

            if (nbMitovy == attributET.length) {
               temp.add(liste[i]);
            }
         }

         if (temp.size() == 0) {
            return null;
         } else {
            ClassMAPTable[] retour = (ClassMAPTable[])Array.newInstance(((ClassMAPTable)liste[0].getClass().newInstance()).getClass(), temp.size());
            temp.copyInto(retour);
            return retour;
         }
      } else {
         return null;
      }
   }

   public static ClassMAPTable[] find(ClassMAPTable[] liste, String[] attributET, String[] valET, String[] colInt, String[] valInt) throws Exception {
      if (liste != null && liste.length != 0) {
         Vector temp = new Vector();

         for(int i = 0; i < liste.length; ++i) {
            int nbMitovy = 0;
            if (attributET != null) {
               Object[] valeurListe = new Object[attributET.length];

               for(int iAtr = 0; iAtr < attributET.length; ++iAtr) {
                  valeurListe[iAtr] = CGenUtil.getValeurFieldByMethod(liste[i], attributET[iAtr]);
                  if (valeurListe[iAtr] == null) {
                     if (valET[iAtr] == null) {
                        ++nbMitovy;
                     }
                  } else {
                     if (valeurListe[iAtr].toString().compareTo(valET[iAtr]) != 0) {
                        break;
                     }

                     ++nbMitovy;
                  }
               }
            }

            int nbMitovyInterv = 0;
            if (valInt != null) {
               Object[] valeurInterv = new Object[colInt.length];

               for(int j = 0; j < colInt.length; ++j) {
                  valeurInterv[j] = CGenUtil.getValeurFieldByMethod(liste[i], colInt[j]);
                  if (valeurInterv[j] != null) {
                     if (valeurInterv[j] instanceof Number) {
                        if (!(((Number)valeurInterv[j]).doubleValue() >= Utilitaire.stringToDouble(valInt[2 * j])) || !(((Number)valeurInterv[j]).doubleValue() <= Utilitaire.stringToDouble(valInt[2 * j + 1]))) {
                           break;
                        }

                        ++nbMitovyInterv;
                     }

                     if (valeurInterv[j] instanceof Date) {
                        if (Utilitaire.compareDaty((Date)valeurInterv[j], Utilitaire.stringDate(valInt[2 * j])) < 0 || Utilitaire.compareDaty((Date)valeurInterv[j], Utilitaire.stringDate(valInt[2 * j + 1])) > 0) {
                           break;
                        }

                        ++nbMitovyInterv;
                     }
                  }
               }
            }

            if ((attributET == null || nbMitovy == attributET.length) && (colInt == null || nbMitovyInterv == colInt.length)) {
               temp.add(liste[i]);
            }
         }

         ClassMAPTable[] retour = (ClassMAPTable[])Array.newInstance(((ClassMAPTable)liste[0].getClass().newInstance()).getClass(), temp.size());
         temp.copyInto(retour);
         return retour;
      } else {
         return null;
      }
   }

   public static ResultatGroupe[] findGroupe(ClassMAPTable[] e, int numColGroupe, int numColSomme) {
      ResultatGroupe[] rg = null;
      Vector rTemp = new Vector();
      if (e.length > 0) {
         Object o = e[0].getValeur(numColSomme);
         Double montD = (Double)o;
         double mont = montD;
         rTemp.add(new ResultatGroupe((String)e[0].getValeur(numColGroupe), mont, (double)1.0F));
      }

      for(int i = 1; i < e.length; ++i) {
         ResultatGroupe et = (ResultatGroupe)Utilitaire.extraire((Vector)rTemp, 0, (String)e[i].getValeur(numColGroupe));
         if (et == null) {
            Object o = e[i].getValeur(numColSomme);
            Double montD = (Double)o;
            double mont = montD;
            rTemp.add(new ResultatGroupe((String)e[i].getValeur(numColGroupe), mont, (double)1.0F));
         } else {
            Object o = e[i].getValeur(numColSomme);
            Double montD = (Double)o;
            double mont = montD;
            et.setSomme(et.getSomme() + mont);
            et.setNombre(et.getNombre() + (double)1.0F);
         }
      }

      rg = new ResultatGroupe[rTemp.size()];
      rTemp.copyInto(rg);
      return rg;
   }

   public static ClassEtat[] findObjet(ClassEtat[] liste, String[] attributET, String[] valET) throws Exception {
      ClassEtat[] retour = null;
      if (liste.length == 0) {
         return null;
      } else {
         Vector temp = new Vector();

         for(int i = 0; i < liste.length; ++i) {
            Object[] valeurListe = new Object[attributET.length];
            int nbMitovy = 0;

            for(int iAtr = 0; iAtr < attributET.length; ++iAtr) {
               valeurListe[iAtr] = CGenUtil.getValeurFieldByMethod(liste[i], (String)attributET[iAtr]);
               if (valeurListe[iAtr] != null && valeurListe[iAtr].toString().compareToIgnoreCase(valET[iAtr]) == 0) {
                  ++nbMitovy;
               }
            }

            if (nbMitovy == attributET.length) {
               temp.add(liste[i]);
            }
         }

         retour = (ClassEtat[])Array.newInstance(((ClassEtat)liste[0].getClass().newInstance()).getClass(), temp.size());
         temp.copyInto(retour);
         return retour;
      }
   }

   /** @deprecated */
   public static boolean testDedansIgnoreCase(ClassMAPTable[] e, int[] numColGroupe, int[] numColSomme) {
      return true;
   }

   public static boolean estDedans(ClassMAPTable[] e, String[] nomChamps, String[] val) throws Exception {
      if (nomChamps.length != val.length) {
         throw new Exception("Longeur de champs et valeurs doivent etre egal");
      } else {
         int equal = 0;

         for(int i = 0; i < e.length; ++i) {
            ClassMAPTable cm = e[i];

            for(int j = 0; j < nomChamps.length; ++j) {
               String nomChamp = nomChamps[j];
               String valChamp = val[j];
               String valy = (String)CGenUtil.getValeurFieldByMethod(cm, nomChamp);
               System.out.println("invoked :" + valy);
               System.out.println("vallll " + valChamp);
               if (valy.compareToIgnoreCase(valChamp) == 0) {
                  ++equal;
               }
            }
         }

         if (equal == nomChamps.length) {
            return true;
         } else {
            return false;
         }
      }
   }

   public static RgMultiple[] findGroupeMultiple(ClassMAPTable[] e, int[] numColGroupe, int[] numColSomme) {
      RgMultiple[] rg = null;
      Vector rTemp = new Vector();

      try {
         if (e.length > 0) {
            double[] montD = new double[numColSomme.length];

            for(int i = 0; i < numColSomme.length; ++i) {
               Object o = e[0].getValeur(numColSomme[i]);
               Double temp = (Double)o;
               montD[i] = temp;
            }

            String[] colListe = new String[numColGroupe.length];

            for(int i = 0; i < numColGroupe.length; ++i) {
               colListe[i] = (String)e[0].getValeur(numColGroupe[i]);
            }

            rTemp.add(new RgMultiple(colListe, montD, 1));
         }

         for(int i = 1; i < e.length; ++i) {
            String[] colVal = new String[numColGroupe.length];

            for(int k = 0; k < numColGroupe.length; ++k) {
               colVal[k] = (String)e[i].getValeur(numColGroupe[k]);
            }

            RgMultiple et = (RgMultiple)Utilitaire.extraireMultiple(rTemp, 0, numColGroupe, colVal);
            if (et == null) {
               double[] montD = new double[numColSomme.length];

               for(int ik = 0; ik < numColSomme.length; ++ik) {
                  Object o = e[i].getValeur(numColSomme[ik]);
                  Double temp = (Double)o;
                  montD[ik] = temp;
               }

               String[] colListe = new String[numColGroupe.length];

               for(int ij = 0; ij < numColGroupe.length; ++ij) {
                  colListe[ij] = (String)e[i].getValeur(numColGroupe[ij]);
               }

               rTemp.add(new RgMultiple(colListe, montD, 1));
            } else {
               double[] montD = new double[numColSomme.length];

               for(int ik = 0; ik < numColSomme.length; ++ik) {
                  Object o = e[i].getValeur(numColSomme[ik]);
                  Double temp = (Double)o;
                  montD[ik] = temp + et.getSommeGroupe()[ik];
               }

               et.setSommeGroupe(montD);
               et.setNombre(et.getNombre() + 1);
            }
         }

         rg = new RgMultiple[rTemp.size()];
         rTemp.copyInto(rg);
         return rg;
      } catch (Exception ex) {
         ex.printStackTrace();
         return null;
      }
   }

   public static double calculSommeDouble(ClassMAPTable[] c, int indice) {
      double somme = (double)0.0F;

      try {
         for(int i = 0; i < c.length; ++i) {
            Object o = c[i].getValeur(indice);
            somme += ((Number)o).doubleValue();
         }

         return somme;
      } catch (Exception ex) {
         ex.printStackTrace();
         double f1 = (double)0.0F;
         return f1;
      }
   }

   public static double calculSommeDouble(ClassMAPTable[] c, String nomCol) {
      double somme = (double)0.0F;

      try {
         for(int i = 0; i < c.length; ++i) {
            Object o = CGenUtil.getValeurFieldByMethod(c[i], nomCol);
            if (o instanceof Integer) {
               somme += ((Integer)o).doubleValue();
            } else {
               somme += Double.parseDouble(String.valueOf(o));
            }
         }

         return (double)Math.round(somme * (double)100.0F) / (double)100.0F;
      } catch (Exception ex) {
         ex.printStackTrace();
         return (double)0.0F;
      }
   }

   public static double calculSommeDouble(ClassMAPTable[] c, String nomCol, int indInf, int indFinal) {
      double somme = (double)0.0F;

      try {
         if (indFinal >= c.length) {
            indFinal = c.length - 1;
         }

         for(int i = indInf; i <= indFinal; ++i) {
            Object o = CGenUtil.getValeurFieldByMethod(c[i], nomCol);
            somme += ((Number)o).doubleValue();
         }

         return somme;
      } catch (Exception ex) {
         ex.printStackTrace();
         double f1 = (double)0.0F;
         return f1;
      }
   }

   public static double calculSommeDoubleSi(ClassMAPTable[] c, String nomCol, String nomColSi, Object valeurSi) throws Exception {
      double somme = (double)0.0F;

      try {
         for(int i = 0; i < c.length; ++i) {
            Object objSi = CGenUtil.getValeurFieldByMethod(c[i], nomColSi);
            if (objSi != null && objSi.equals(valeurSi)) {
               Object o = CGenUtil.getValeurFieldByMethod(c[i], nomCol);
               somme += ((Number)o).doubleValue();
            }
         }

         return somme;
      } catch (Exception ex) {
         ex.printStackTrace();
         double f1 = (double)0.0F;
         return f1;
      }
   }

   public static double[] calculSommeDouble(ClassMAPTable[] c, String[] indice) {
      double[] somme = new double[indice.length];

      try {
         for(int i = 0; i < c.length; ++i) {
            for(int j = 0; j < indice.length; ++j) {
               Object o = CGenUtil.getValeurFieldByMethod(c[i], indice[j]);
               somme[j] += ((Number)o).doubleValue();
            }
         }

         return somme;
      } catch (Exception ex) {
         ex.printStackTrace();
         return null;
      }
   }

   public static ClassMAPTable[] trier(ClassMAPTable[] liste, String[] nomCol, String[] colOrdre) throws Exception {
      if (liste.length == 0) {
         return null;
      } else if (nomCol.length != colOrdre.length) {
         throw new Exception("Taille de colonne de tri et de valeur differente");
      } else {
         for(int k = 0; k < liste.length - 1; ++k) {
            for(int i = 0; i < liste.length - 1; ++i) {
               for(int iCol = 0; iCol < nomCol.length; ++iCol) {
                  int reponse = liste[i].compareTo(liste[i + 1], nomCol[iCol]);
                  if (reponse != 0) {
                     if (reponse > 0 && (colOrdre[iCol] == null || colOrdre[iCol].compareToIgnoreCase("") == 0 || colOrdre[iCol].compareToIgnoreCase("ASC") == 0)) {
                        ClassMAPTable temp = liste[i];
                        liste[i] = liste[i + 1];
                        liste[i + 1] = temp;
                     }

                     if (reponse < 0 && colOrdre[iCol].compareToIgnoreCase("DESC") == 0) {
                        ClassMAPTable temp = liste[i];
                        liste[i] = liste[i + 1];
                        liste[i + 1] = temp;
                     }
                  }
               }
            }
         }

         return liste;
      }
   }

   public static String calculSommeDoubleFormatte(ClassMAPTable[] c, int indice) {
      return Utilitaire.formaterAr(calculSommeDouble(c, indice));
   }

   public Map<String, Double> getValeurParColonne(ClassMAPTable[] liste, String nomCol, String nomColval) throws Exception {
      Map<String, Double> retour = new LinkedHashMap();

      for(ClassMAPTable c : liste) {
         String cle = (String)CGenUtil.getValeurFieldByMethod(c, nomCol);
         Double val = (Double)CGenUtil.getValeurFieldByMethod(c, nomColval);
         retour.put(cle, val);
      }

      return retour;
   }

   public static float calculSomme(ClassMAPTable[] c, int indice) {
      float somme = 0.0F;

      try {
         for(int i = 0; i < c.length; ++i) {
            Double d = new Double((String)c[i].getValeur(indice));
            somme = (float)((double)somme + d);
         }

         return somme;
      } catch (Exception ex) {
         ex.printStackTrace();
         return 0.0F;
      }
   }

   public static Object[] findCast(List liste, String[] attributET, String[] valET) throws Exception {
      ClassMAPTable[] listeTab = new ClassMAPTable[liste.size()];
      liste.toArray(listeTab);
      return findCast(listeTab, attributET, valET);
   }

   public static Object[] findCast(ClassMAPTable[] liste, String[] attributET, String[] valET) throws Exception {
      Vector temp = new Vector();

      for(int i = 0; i < liste.length; ++i) {
         Object[] valeurListe = new Object[attributET.length];
         int nbMitovy = 0;

         for(int iAtr = 0; iAtr < attributET.length; ++iAtr) {
            valeurListe[iAtr] = CGenUtil.getValeurFieldByMethod(liste[i], attributET[iAtr]);
            if (valeurListe[iAtr].toString().compareTo(valET[iAtr]) != 0) {
               break;
            }

            ++nbMitovy;
         }

         if (nbMitovy == attributET.length) {
            temp.add(liste[i]);
         }
      }

      Object[] retour = Array.newInstance(((ClassMAPTable)liste[0].getClass().newInstance()).getClass(), temp.size());
      temp.copyInto(retour);
      return retour;
   }

   public static ClassMere fusionner(ClassMere cible, ClassMere[] hoFusion) throws Exception {
      try {
         List<ClassFille> filles = new ArrayList();
         filles.addAll(Arrays.asList(cible.getFille()));

         for(int i = 0; i < hoFusion.length; ++i) {
            for(int j = 0; j < hoFusion[i].getFille().length; ++j) {
               filles.add(hoFusion[i].getFille()[j]);
            }
         }

         cible.setFille((ClassFille[])filles.toArray(new ClassFille[0]));
      } catch (Exception e) {
         e.printStackTrace();
      }

      return cible;
   }

   public static ClassMere[] fusionnerMultiple(ClassMere[] object, String attr) throws Exception {
      try {
         object = (ClassMere[])trier(object, new String[]{attr}, new String[]{"ASC"});
         List<ClassMere> meres = new ArrayList();
         meres.add(object[0]);
         int indice = 0;

         for(int i = 1; i < object.length; ++i) {
            String last = object[i - 1].getClass().getDeclaredMethod("get" + Utilitaire.convertDebutMajuscule(attr)).invoke(object[i - 1]).toString();
            String temp = object[i].getClass().getDeclaredMethod("get" + Utilitaire.convertDebutMajuscule(attr)).invoke(object[i]).toString();
            if (temp.equalsIgnoreCase(last)) {
               ClassMere[] t = new ClassMere[]{object[i]};
               ClassMere var8 = fusionner((ClassMere)meres.get(indice), t);
            } else {
               meres.add(object[i]);
               ++indice;
            }
         }

         return (ClassMere[])meres.toArray(new ClassMere[0]);
      } catch (Exception e) {
         e.printStackTrace();
         throw new Exception("Erreur lors du fusion multiple : " + e.getMessage());
      }
   }

   public static ClassMere[] scinder(ClassMere[] object) throws Exception {
      try {
         List<ClassMere> meres = new ArrayList();

         for(int i = 0; i < object.length; ++i) {
            ClassFille[] tempfille = object[i].getFille();

            for(int j = 0; j < tempfille.length; ++j) {
               ClassMere me = (ClassMere)Class.forName(object[i].getClass().getName()).newInstance();
               ClassFille[] tf = new ClassFille[]{tempfille[j]};
               me.setFille(tf);
               meres.add(me);
            }
         }

         return (ClassMere[])meres.toArray(new ClassMere[0]);
      } catch (Exception e) {
         e.printStackTrace();
         throw new Exception("Erreur lors du scindage : " + e.getMessage());
      }
   }

   public static boolean testExiste(ClassMAPTable[] liste, String[] attributET, String[] valET) throws Exception {
      for(int i = 0; i < liste.length; ++i) {
         Object[] valeurListe = new Object[attributET.length];
         int nbMitovy = 0;

         for(int iAtr = 0; iAtr < attributET.length; ++iAtr) {
            valeurListe[iAtr] = CGenUtil.getValeurFieldByMethod(liste[i], attributET[iAtr]);
            if (valeurListe[iAtr] != null) {
               if (valeurListe[iAtr].toString().compareTo(valET[iAtr]) != 0) {
                  break;
               }

               ++nbMitovy;
            }
         }

         if (nbMitovy == attributET.length) {
            return true;
         }
      }

      return false;
   }

   public static ClassMAPTable getById(ClassMAPTable[] liste, String id) throws Exception {
      if (liste != null && liste.length != 0) {
         String[] col = new String[]{liste[0].getTuppleID()};
         String[] val = new String[]{id};
         ClassMAPTable[] retour = find(liste, col, val);
         return retour != null ? retour[0] : null;
      } else {
         return null;
      }
   }

   public static String[] grouperDistinctString(ClassMAPTable[] liste, String nomAttr) throws Exception {
      ArrayList<String> listeValiny = new ArrayList();

      for(ClassMAPTable iter : liste) {
         listeValiny.add((String)CGenUtil.getValeurFieldByMethod(iter, nomAttr));
      }

      listeValiny = (ArrayList)listeValiny.stream().distinct().collect(Collectors.toList());
      return (String[])listeValiny.toArray(new String[listeValiny.size()]);
   }

   public static int updateBatch(ClassMAPTable[] liste, Connection c) throws Exception {
      Statement cmd = null;

      int var14;
      try {
         cmd = c.createStatement();

         for(ClassMAPTable obj : liste) {
            String req = obj.getComandeUpdate(c);
            cmd.addBatch(req);
            String recSync = obj.genererHistoSync("UPDATE", req);
            if (recSync != null && recSync.compareToIgnoreCase("") != 0) {
               cmd.addBatch(recSync);
            }
         }

         var14 = cmd.executeBatch().length;
      } catch (Exception e) {
         throw e;
      } finally {
         if (cmd != null) {
            cmd.close();
         }

      }

      return var14;
   }

   public static int insertBatch(ClassMAPTable[] liste, Connection c) throws Exception {
      Statement cmd = null;

      int var14;
      try {
         cmd = c.createStatement();

         for(ClassMAPTable obj : liste) {
            obj.construirePK(c);
            String req = obj.getComandeInsert(c);
            cmd.addBatch(req);
            String recSync = obj.genererHistoSync("INSERT", req);
            if (recSync != null && recSync.compareToIgnoreCase("") != 0) {
               cmd.addBatch(recSync);
            }
         }

         var14 = cmd.executeBatch().length;
      } catch (Exception e) {
         throw e;
      } finally {
         if (cmd != null) {
            cmd.close();
         }

      }

      return var14;
   }
}
