package utilitaire;

import bean.CGenUtil;
import bean.Champ;
import bean.ClassEtat;
import bean.ClassMAPTable;
import bean.ListeColonneTable;
import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.Date;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import user.UserEJBBean;

public class XlsImport {
   private static Workbook workbook;
   private static Sheet sheet;

   public static void importerAvecId(String fileUrl, ClassMAPTable o) throws Exception {
      Connection conn = null;

      try {
         conn = (new UtilDB()).GetConn();
         workbook = WorkbookFactory.create(new File(fileUrl));
         sheet = workbook.getSheetAt(0);
         int indice = 1;

         for(Row row = sheet.getRow(indice); row != null; row = sheet.getRow(indice)) {
            int cellNumber = row.getPhysicalNumberOfCells();
            Champ[] listeChamps = ListeColonneTable.getFromListe(o, (Connection)null);
            if (cellNumber != listeChamps.length - 1) {
               throw new Exception("erreur");
            }

            for(int co = 0; co < cellNumber; ++co) {
               Cell c = row.getCell(co);
               if (listeChamps[co + 1].getTypeJava().equals("java.lang.String")) {
                  String valeur = "";

                  try {
                     valeur = c.getStringCellValue();
                  } catch (Exception var18) {
                     try {
                        valeur = String.valueOf((int)c.getNumericCellValue());
                     } catch (Exception var17) {
                        valeur = Utilitaire.format(c.getDateCellValue());
                     }
                  }

                  CGenUtil.setValChamp(o, listeChamps[co + 1].getNomClasse(), valeur);
               } else if (listeChamps[co + 1].getTypeJava().equals("int")) {
                  CGenUtil.setValChamp(o, listeChamps[co + 1].getNomClasse(), new Integer((int)c.getNumericCellValue()));
               } else if (listeChamps[co + 1].getTypeJava().equals("double")) {
                  CGenUtil.setValChamp(o, listeChamps[co + 1].getNomClasse(), new Double(c.getNumericCellValue()));
               } else if (listeChamps[co + 1].getTypeJava().equals("java.sql.Date")) {
                  CGenUtil.setValChamp(o, listeChamps[co + 1].getNomClasse(), new Date(c.getDateCellValue().getTime()));
               }
            }

            o.construirePK(conn);
            o.insertToTable();
            ++indice;
         }
      } catch (Exception ex) {
         ex.printStackTrace();
         throw new Exception("Erreur lors de l'import du fichier Excel");
      } finally {
         if (conn != null) {
            conn.close();
         }

      }

   }

   public static void importerTous(String fileUrl, ClassMAPTable o) throws Exception {
      try {
         workbook = WorkbookFactory.create(new File(fileUrl));
         sheet = workbook.getSheetAt(0);
         int indice = 1;

         for(Row row = sheet.getRow(indice); row != null; row = sheet.getRow(indice)) {
            int cellNumber = row.getPhysicalNumberOfCells();
            Champ[] listeChamps = ListeColonneTable.getFromListe(o, (Connection)null);
            if (cellNumber != listeChamps.length) {
               throw new Exception("erreur");
            }

            for(int co = 0; co < cellNumber; ++co) {
               Cell c = row.getCell(co);
               if (listeChamps[co].getTypeJava().equals("java.lang.String")) {
                  String valeur = "";

                  try {
                     valeur = c.getStringCellValue();
                  } catch (Exception var12) {
                     try {
                        valeur = String.valueOf((int)c.getNumericCellValue());
                     } catch (Exception var11) {
                        valeur = Utilitaire.format(c.getDateCellValue());
                     }
                  }

                  CGenUtil.setValChamp(o, listeChamps[co].getNomClasse(), valeur);
               } else if (listeChamps[co].getTypeJava().equals("int")) {
                  CGenUtil.setValChamp(o, listeChamps[co].getNomClasse(), new Integer((int)c.getNumericCellValue()));
               } else if (listeChamps[co].getTypeJava().equals("double")) {
                  CGenUtil.setValChamp(o, listeChamps[co].getNomClasse(), new Double(c.getNumericCellValue()));
               } else if (listeChamps[co].getTypeJava().equals("java.sql.Date")) {
                  CGenUtil.setValChamp(o, listeChamps[co].getNomClasse(), new Date(c.getDateCellValue().getTime()));
               }
            }

            o.insertToTable();
            ++indice;
         }

      } catch (Exception ex) {
         ex.printStackTrace();
         throw new Exception("Erreur lors de l'import du fichier Excel");
      }
   }

   public static void importerAvecId(String fileUrl, ClassMAPTable o, String sheetAt) throws Exception {
      try {
         Connection conn = (new UtilDB()).GetConn();
         workbook = WorkbookFactory.create(new File(fileUrl));
         sheet = workbook.getSheet(sheetAt);
         int indice = 1;

         for(Row row = sheet.getRow(indice); row != null; row = sheet.getRow(indice)) {
            int cellNumber = row.getPhysicalNumberOfCells();
            Champ[] listeChamps = ListeColonneTable.getFromListe(o, (Connection)null);
            if (cellNumber != listeChamps.length - 1) {
               throw new Exception("erreur");
            }

            for(int co = 0; co < cellNumber; ++co) {
               Cell c = row.getCell(co);
               if (listeChamps[co + 1].getTypeJava().equals("java.lang.String")) {
                  String valeur = "";

                  try {
                     valeur = c.getStringCellValue();
                  } catch (Exception var14) {
                     try {
                        valeur = String.valueOf((int)c.getNumericCellValue());
                     } catch (Exception var13) {
                        valeur = Utilitaire.format(c.getDateCellValue());
                     }
                  }

                  CGenUtil.setValChamp(o, listeChamps[co + 1].getNomClasse(), valeur);
               } else if (listeChamps[co + 1].getTypeJava().equals("int")) {
                  CGenUtil.setValChamp(o, listeChamps[co + 1].getNomClasse(), new Integer((int)c.getNumericCellValue()));
               } else if (listeChamps[co + 1].getTypeJava().equals("double")) {
                  CGenUtil.setValChamp(o, listeChamps[co + 1].getNomClasse(), new Double(c.getNumericCellValue()));
               } else if (listeChamps[co + 1].getTypeJava().equals("java.sql.Date")) {
                  CGenUtil.setValChamp(o, listeChamps[co + 1].getNomClasse(), new Date(c.getDateCellValue().getTime()));
               }
            }

            o.construirePK(conn);
            o.insertToTable();
            ++indice;
         }

      } catch (Exception ex) {
         ex.printStackTrace();
         throw new Exception("Erreur lors de l'import du fichier Excel");
      }
   }

   public static void importerTous(String fileUrl, ClassMAPTable o, String sheetAt) throws Exception {
      try {
         workbook = WorkbookFactory.create(new File(fileUrl));
         sheet = workbook.getSheet(sheetAt);
         int indice = 1;

         for(Row row = sheet.getRow(indice); row != null; row = sheet.getRow(indice)) {
            int cellNumber = row.getPhysicalNumberOfCells();
            Champ[] listeChamps = ListeColonneTable.getFromListe(o, (Connection)null);
            if (cellNumber != listeChamps.length) {
               throw new Exception("erreur");
            }

            for(int co = 0; co < cellNumber; ++co) {
               Cell c = row.getCell(co);
               if (listeChamps[co].getTypeJava().equals("java.lang.String")) {
                  String valeur = "";

                  try {
                     valeur = c.getStringCellValue();
                  } catch (Exception var13) {
                     try {
                        valeur = String.valueOf((int)c.getNumericCellValue());
                     } catch (Exception var12) {
                        valeur = Utilitaire.format(c.getDateCellValue());
                     }
                  }

                  CGenUtil.setValChamp(o, listeChamps[co].getNomClasse(), valeur);
               } else if (listeChamps[co].getTypeJava().equals("int")) {
                  CGenUtil.setValChamp(o, listeChamps[co].getNomClasse(), new Integer((int)c.getNumericCellValue()));
               } else if (listeChamps[co].getTypeJava().equals("double")) {
                  CGenUtil.setValChamp(o, listeChamps[co].getNomClasse(), new Double(c.getNumericCellValue()));
               } else if (listeChamps[co].getTypeJava().equals("java.sql.Date")) {
                  CGenUtil.setValChamp(o, listeChamps[co].getNomClasse(), new Date(c.getDateCellValue().getTime()));
               }
            }

            o.insertToTable();
            ++indice;
         }

      } catch (Exception ex) {
         ex.printStackTrace();
         throw new Exception("Erreur lors de l'import du fichier Excel");
      }
   }

   private static boolean isRowEmpty(Row row) {
      if (row == null) {
         return true;
      } else {
         for(Cell cell : row) {
            if (cell != null) {
               String value = (new DataFormatter()).formatCellValue(cell).trim();
               if (!value.isEmpty()) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   public static ClassMAPTable[] toObjectFlexible(String fileUrl, ClassMAPTable o) throws Exception {
      ArrayList<ClassMAPTable> ob = new ArrayList();
      Field[] fields = o.getFieldList();
      Workbook workbook = WorkbookFactory.create(new File(fileUrl));
      Sheet sheet = workbook.getSheetAt(0);
      Row headerRow = sheet.getRow(0);
      Map<String, Integer> columnIndexByFieldName = new HashMap();

      for(int i = 0; i < headerRow.getPhysicalNumberOfCells(); ++i) {
         Cell cell = headerRow.getCell(i);
         if (cell != null) {
            String header = cell.getStringCellValue().trim();
            columnIndexByFieldName.put(header.toLowerCase(), i);
         }
      }

      new DataFormatter();
      NumberFormat nf = NumberFormat.getInstance(Locale.FRANCE);

      for(int rowIndex = 1; rowIndex < sheet.getLastRowNum(); ++rowIndex) {
         Row row = sheet.getRow(rowIndex);
         if (!isRowEmpty(row)) {
            ClassMAPTable obj = (ClassMAPTable)o.getClass().getDeclaredConstructor().newInstance();

            for(Field field : fields) {
               String fieldName = field.getName();
               Integer colIndex = (Integer)columnIndexByFieldName.get(fieldName.toLowerCase());
               if (colIndex != null) {
                  Cell cell = row.getCell(colIndex);
                  if (cell != null) {
                     try {
                        DataFormatter formatterr = new DataFormatter();
                        String stringValue = formatterr.formatCellValue(cell).trim();
                        Object finalValue = null;
                        if (field.getType().equals(String.class)) {
                           finalValue = stringValue;
                        } else if (!field.getType().equals(Integer.TYPE) && !field.getType().equals(Integer.class)) {
                           if (!field.getType().equals(Double.TYPE) && !field.getType().equals(Double.class)) {
                              if (field.getType().equals(Date.class)) {
                                 if (!stringValue.isEmpty()) {
                                    Date daty = Date.valueOf(stringValue);
                                    finalValue = daty;
                                 }
                              } else {
                                 finalValue = stringValue;
                              }
                           } else {
                              String cleaned = stringValue.replace(",", ".").replaceAll("[^0-9.-]", "").replace("-", "");
                              finalValue = cleaned.isEmpty() ? null : Double.parseDouble(cleaned);
                           }
                        } else {
                           String cleaned = stringValue.replace(",", ".").replaceAll("[^0-9.-]", "").replace("-", "");
                           finalValue = cleaned.isEmpty() ? null : Integer.parseInt(cleaned.split("\\.")[0]);
                        }

                        if (finalValue != null) {
                           CGenUtil.setValChamp(obj, field, finalValue);
                        }
                     } catch (Exception e) {
                        e.printStackTrace();
                        throw new Exception("Error processing field: " + fieldName + " - " + e.getMessage());
                     }
                  }
               }
            }

            ob.add(obj);
         }
      }

      return (ClassMAPTable[])ob.toArray(new ClassMAPTable[0]);
   }

   public static ClassMAPTable[] toObject(String fileUrl, ClassMAPTable o) throws Exception {
      ClassMAPTable[] rst = null;
      ArrayList<Object> ob = new ArrayList();
      Class c = Class.forName(o.getClassName());
      Field[] champs = c.getDeclaredFields();
      workbook = WorkbookFactory.create(new File(fileUrl));
      sheet = workbook.getSheetAt(0);
      int indice = 1;
      Row row = sheet.getRow(indice);
      rst = new ClassMAPTable[sheet.getPhysicalNumberOfRows() - 1];

      for(int ind = 0; row != null; row = sheet.getRow(indice)) {
         Object obj = c.newInstance();
         int cellNumber = row.getPhysicalNumberOfCells();
         Object value = null;
         if (cellNumber != champs.length) {
            throw new Exception("erreur import, colonnes non synchronisï¿½s");
         }

         for(int co = 0; co < champs.length; ++co) {
            Method method = obj.getClass().getMethod("set" + Utilitaire.convertDebutMajuscule(champs[co].getName()), champs[co].getType());
            if (champs[co].getType().getName().contains("String")) {
               try {
                  method.invoke(obj, row.getCell(co).getStringCellValue());
               } catch (Exception var19) {
                  try {
                     method.invoke(obj, String.valueOf(row.getCell(co).getNumericCellValue()));
                  } catch (Exception var18) {
                     try {
                        method.invoke(obj, String.valueOf((int)row.getCell(co).getNumericCellValue()));
                     } catch (Exception var17) {
                        method.invoke(obj, String.valueOf(row.getCell(co).getDateCellValue()));
                     }
                  }
               }
            } else if (champs[co].getType().getName().contains("int")) {
               method.invoke(obj, row.getCell(co).getNumericCellValue());
            } else if (champs[co].getType().getName().contains("double")) {
               method.invoke(obj, row.getCell(co).getNumericCellValue());
            } else if (champs[co].getType().getName().contains("Date")) {
               method.invoke(obj, new Date(row.getCell(co).getDateCellValue().getTime()));
            }
         }

         ob.add(obj);
         ++ind;
         ++indice;
      }

      rst = (ClassMAPTable[])ob.toArray();
      return rst;
   }

   public static Object[] toObject(InputStream is, ClassMAPTable o) throws Exception {
      ClassMAPTable[] rst = null;
      ArrayList<Object> ob = new ArrayList();
      Class c = Class.forName(o.getClassName());
      Field[] champs = c.getDeclaredFields();
      workbook = WorkbookFactory.create(is);
      sheet = workbook.getSheetAt(0);
      int indice = 0;
      Row row = sheet.getRow(indice);
      rst = new ClassMAPTable[sheet.getPhysicalNumberOfRows() - 1];

      for(int ind = 0; row != null; row = sheet.getRow(indice)) {
         Object obj = c.newInstance();
         int cellNumber = row.getPhysicalNumberOfCells();
         Object value = null;
         System.out.println("CELL : " + cellNumber + " et CHAMPS : " + champs.length);

         for(int co = 0; co < cellNumber; ++co) {
            Method method = obj.getClass().getMethod("set" + Utilitaire.convertDebutMajuscule(champs[co].getName()), champs[co].getType());
            System.out.println("value : " + row.getCell(co));
            if (champs[co].getType().getName().contains("String")) {
               try {
                  method.invoke(obj, row.getCell(co).getStringCellValue());
               } catch (Exception var20) {
                  try {
                     String stringToPut = String.valueOf(row.getCell(co).getNumericCellValue());
                     if (stringToPut.split(".").length > 1 && Double.valueOf(stringToPut.split(".")[1]) > (double)0.0F) {
                        method.invoke(obj, String.valueOf(row.getCell(co).getNumericCellValue()));
                     } else {
                        method.invoke(obj, String.valueOf((int)row.getCell(co).getNumericCellValue()));
                     }
                  } catch (Exception var19) {
                     try {
                        method.invoke(obj, String.valueOf((int)row.getCell(co).getNumericCellValue()));
                     } catch (Exception var18) {
                        method.invoke(obj, String.valueOf(row.getCell(co).getDateCellValue()));
                     }
                  }
               }
            } else if (champs[co].getType().getName().contains("int")) {
               method.invoke(obj, row.getCell(co).getNumericCellValue());
            } else if (champs[co].getType().getName().contains("double")) {
               try {
                  if (row.getCell(co).getStringCellValue() != null && !row.getCell(co).getStringCellValue().equals("") && row.getCell(co).getStringCellValue().contains(".")) {
                     String valeur = row.getCell(co).getStringCellValue();
                     if ("".equals(valeur)) {
                        valeur = "0.0";
                     }

                     System.out.println("valeur = " + valeur);
                     method.invoke(obj, Double.valueOf(valeur));
                  }
               } catch (Exception var17) {
                  method.invoke(obj, row.getCell(co).getNumericCellValue());
               }
            } else if (champs[co].getType().getName().contains("Date")) {
               method.invoke(obj, new Date(row.getCell(co).getDateCellValue().getTime()));
            }
         }

         ob.add(obj);
         ++ind;
         ++indice;
      }

      return ob.toArray();
   }

   /** @deprecated */
   public static Object[] toObject(InputStream is, ClassMAPTable o, int ligneDebut) throws Exception {
      ClassMAPTable[] rst = null;
      ArrayList<Object> ob = new ArrayList();
      Class c = Class.forName(o.getClassName());
      Field[] champs = c.getDeclaredFields();
      workbook = WorkbookFactory.create(is);
      sheet = workbook.getSheetAt(0);
      int indice = 0;
      Row row = sheet.getRow(indice);
      rst = new ClassMAPTable[sheet.getPhysicalNumberOfRows() - 1];

      for(int ind = 0; row != null; row = sheet.getRow(indice)) {
         Object obj = c.newInstance();
         int cellNumber = row.getPhysicalNumberOfCells();
         Object value = null;
         if (cellNumber != champs.length) {
            throw new Exception("erreur import, colonnes non synchronisï¿½s");
         }

         for(int co = 0; co < champs.length; ++co) {
            Method method = obj.getClass().getMethod("set" + Utilitaire.convertDebutMajuscule(champs[co].getName()), champs[co].getType());
            if (champs[co].getType().getName().contains("String")) {
               try {
                  method.invoke(obj, row.getCell(co).getStringCellValue());
               } catch (Exception var18) {
                  try {
                     method.invoke(obj, String.valueOf((int)row.getCell(co).getNumericCellValue()));
                  } catch (Exception var17) {
                     method.invoke(obj, String.valueOf(row.getCell(co).getDateCellValue()));
                  }
               }
            } else if (champs[co].getType().getName().contains("nteger")) {
               method.invoke(obj, row.getCell(co).getNumericCellValue());
            } else if (champs[co].getType().getName().contains("double")) {
               method.invoke(obj, row.getCell(co).getNumericCellValue());
            } else if (champs[co].getType().getName().contains("Date")) {
               method.invoke(obj, new Date(row.getCell(co).getDateCellValue().getTime()));
            }
         }

         ob.add(obj);
         ++ind;
         ++indice;
      }

      return ob.toArray();
   }

   public static ClassEtat[] importClassEtatUser(InputStream is, ClassEtat o) throws Exception {
      ClassEtat[] rst = null;
      UserEJBBean u = new UserEJBBean();
      String user = u.getUser().getTuppleID();
      int etat = 1;
      ArrayList<ClassEtat> ob = new ArrayList();
      Class c = Class.forName(o.getClassName());
      Field[] champs = c.getDeclaredFields();
      workbook = WorkbookFactory.create(is);
      sheet = workbook.getSheetAt(0);
      int indice = 0;
      Row row = sheet.getRow(indice);
      rst = new ClassEtat[sheet.getPhysicalNumberOfRows() - 1];

      for(int ind = 0; row != null; row = sheet.getRow(indice)) {
         Object obj = c.newInstance();
         int cellNumber = row.getPhysicalNumberOfCells();
         Object value = null;
         if (cellNumber != champs.length || cellNumber + 2 != champs.length) {
            throw new Exception("erreur import, colonnes non synchronisï¿½s");
         }

         for(int co = 0; co < champs.length; ++co) {
            if (champs[co].getName().compareToIgnoreCase("etat") != 0 && champs[co].getName().compareToIgnoreCase("iduser") != 0) {
               Method method = obj.getClass().getMethod("set" + Utilitaire.convertDebutMajuscule(champs[co].getName()), champs[co].getType());
               if (champs[co].getType().getName().contains("String")) {
                  try {
                     method.invoke(obj, row.getCell(co).getStringCellValue());
                  } catch (Exception var20) {
                     try {
                        method.invoke(obj, String.valueOf((int)row.getCell(co).getNumericCellValue()));
                     } catch (Exception var19) {
                        method.invoke(obj, String.valueOf(row.getCell(co).getDateCellValue()));
                     }
                  }
               } else if (champs[co].getType().getName().contains("Integer")) {
                  method.invoke(obj, row.getCell(co).getNumericCellValue());
               } else if (champs[co].getType().getName().contains("Double")) {
                  method.invoke(obj, row.getCell(co).getNumericCellValue());
               } else if (champs[co].getType().getName().contains("Date")) {
                  method.invoke(obj, new Date(row.getCell(co).getDateCellValue().getTime()));
               }
            }
         }

         ClassEtat cEtat = (ClassEtat)obj;
         cEtat.setEtat(etat);
         cEtat.setIduser(user);
         ob.add(cEtat);
         ++ind;
         ++indice;
      }

      return rst;
   }

   public static Object[] toObjectChamp(InputStream is, ClassMAPTable o) throws Exception {
      ClassMAPTable[] rst = null;
      ArrayList<Object> ob = new ArrayList();
      Class c = Class.forName(o.getClassName());
      workbook = WorkbookFactory.create(is);
      sheet = workbook.getSheetAt(0);
      int indice = 1;
      Row row = sheet.getRow(indice);
      rst = new ClassMAPTable[sheet.getPhysicalNumberOfRows() - 1];
      int ind = 0;
      Row tmp = sheet.getRow(0);
      int dim = tmp.getPhysicalNumberOfCells();
      String[] lsName = new String[dim];
      Field[] champs = new Field[dim];

      for(int i = 0; i < dim; ++i) {
         System.out.println("Champ ---->" + tmp.getCell(i).getStringCellValue());
         lsName[i] = tmp.getCell(i).getStringCellValue() + "";
         champs[i] = c.getDeclaredField(tmp.getCell(i).getStringCellValue());
      }

      while(row != null) {
         System.out.println("indice ------>" + indice);
         Object obj = c.newInstance();
         Object value = null;

         for(int co = 0; co < dim; ++co) {
            Method method = obj.getClass().getMethod("set" + Utilitaire.convertDebutMajuscule(champs[co].getName()), champs[co].getType());
            if (champs[co].getType().getName().contains("String")) {
               try {
                  method.invoke(obj, row.getCell(co).getStringCellValue());
               } catch (Exception var19) {
                  try {
                     method.invoke(obj, String.valueOf((int)row.getCell(co).getNumericCellValue()));
                  } catch (Exception var18) {
                     method.invoke(obj, String.valueOf(row.getCell(co).getDateCellValue()));
                  }
               }
            } else if (champs[co].getType().getName().contains("nteger")) {
               method.invoke(obj, row.getCell(co).getNumericCellValue());
            } else if (champs[co].getType().getName().contains("double")) {
               method.invoke(obj, row.getCell(co).getNumericCellValue());
            } else if (champs[co].getType().getName().contains("Date")) {
               method.invoke(obj, new Date(row.getCell(co).getDateCellValue().getTime()));
            }
         }

         ob.add(obj);
         ++ind;
         ++indice;
         row = sheet.getRow(indice);
      }

      return ob.toArray();
   }

   public static Object[] toObjectChampAnnonce(InputStream is, ClassMAPTable o) throws Exception {
      ClassMAPTable[] rst = null;
      ArrayList<Object> ob = new ArrayList();
      Class c = Class.forName(o.getClassName());
      workbook = WorkbookFactory.create(is);
      sheet = workbook.getSheetAt(0);
      int indice = 1;
      Row row = sheet.getRow(indice);
      rst = new ClassMAPTable[sheet.getPhysicalNumberOfRows() - 1];
      int ind = 0;
      Row tmp = sheet.getRow(0);
      int dim = tmp.getPhysicalNumberOfCells();
      String[] lsName = new String[dim];
      Field[] champs = new Field[dim];

      for(int i = 0; i < dim; ++i) {
         lsName[i] = tmp.getCell(i).getStringCellValue() + "";
         champs[i] = c.getDeclaredField(tmp.getCell(i).getStringCellValue());
      }

      while(row != null) {
         Object obj = c.newInstance();
         Object value = null;

         for(int co = 0; co < dim; ++co) {
            Method method = obj.getClass().getMethod("set" + Utilitaire.convertDebutMajuscule(champs[co].getName()), champs[co].getType());
            if (row.getCell(co) != null && row.getCell(co).getCellType() != 3) {
               if (champs[co].getType().getName().contains("String")) {
                  try {
                     if (!row.getCell(co).getStringCellValue().isEmpty()) {
                        method.invoke(obj, row.getCell(co).getStringCellValue());
                     } else {
                        System.out.println(" stringgg : " + champs[co].getName());
                     }
                  } catch (Exception var19) {
                     try {
                        method.invoke(obj, String.valueOf((int)row.getCell(co).getNumericCellValue()));
                     } catch (Exception var18) {
                        method.invoke(obj, String.valueOf(row.getCell(co).getDateCellValue()));
                     }
                  }
               } else if (champs[co].getType().getName().contains("nt")) {
                  int val = 0;
                  if (row.getCell(co).getCellType() == 0) {
                     val = (int)row.getCell(co).getNumericCellValue();
                  } else {
                     val = Utilitaire.stringToInt(row.getCell(co).getStringCellValue());
                  }

                  method.invoke(obj, val);
               } else if (champs[co].getType().getName().contains("ouble")) {
                  double val = (double)0.0F;
                  if (row.getCell(co).getCellType() == 0) {
                     val = row.getCell(co).getNumericCellValue();
                  } else {
                     val = Utilitaire.stringToDouble(row.getCell(co).getStringCellValue());
                  }

                  method.invoke(obj, val);
               } else if (champs[co].getType().getName().contains("ate")) {
                  method.invoke(obj, Utilitaire.stringDate(row.getCell(co).getStringCellValue()));
               }
            }
         }

         ob.add(obj);
         ++ind;
         ++indice;
         row = sheet.getRow(indice);
      }

      return ob.toArray();
   }

   public static Object[] toObject2(InputStream is, ClassMAPTable o) throws Exception {
      ClassMAPTable[] rst = null;
      ArrayList<Object> ob = new ArrayList();
      Class c = Class.forName(o.getClassName());
      Field[] champs = c.getDeclaredFields();
      workbook = WorkbookFactory.create(is);
      sheet = workbook.getSheetAt(0);
      int indice = 0;
      Row row = sheet.getRow(indice);
      rst = new ClassMAPTable[sheet.getPhysicalNumberOfRows() - 1];
      int ind = 1;
      ++indice;

      for(Row var26 = sheet.getRow(indice); var26 != null; var26 = sheet.getRow(indice)) {
         Object obj = c.newInstance();
         int cellNumber = var26.getPhysicalNumberOfCells();
         Object value = null;
         int nbRowInvalid = 0;

         for(int co = 0; co < cellNumber; ++co) {
            if (var26.getCell(co) == null || var26.getCell(co).getCellType() == 3 || var26.getCell(co).toString().trim().compareTo("") == 0) {
               ++nbRowInvalid;
            }
         }

         if (nbRowInvalid >= cellNumber) {
            break;
         }

         for(int co = 0; co < champs.length; ++co) {
            System.out.println("------------------" + co);
            Method method = obj.getClass().getMethod("set" + Utilitaire.convertDebutMajuscule(champs[co].getName()), champs[co].getType());
            if (champs[co].getType().getName().contains("String")) {
               try {
                  method.invoke(obj, var26.getCell(co, Row.CREATE_NULL_AS_BLANK).getStringCellValue());
               } catch (Exception var23) {
                  try {
                     String stringToPut = String.valueOf(var26.getCell(co).getNumericCellValue());
                     if (stringToPut.split(".").length > 1 && Double.valueOf(stringToPut.split(".")[1]) > (double)0.0F) {
                        method.invoke(obj, String.valueOf(var26.getCell(co).getNumericCellValue()));
                     } else {
                        method.invoke(obj, String.valueOf((int)var26.getCell(co).getNumericCellValue()));
                     }
                  } catch (Exception var22) {
                     try {
                        method.invoke(obj, String.valueOf((int)var26.getCell(co).getNumericCellValue()));
                     } catch (Exception var21) {
                        method.invoke(obj, String.valueOf(var26.getCell(co).getDateCellValue()));
                     }
                  }
               }
            } else if (champs[co].getType().getName().contains("int")) {
               String valeur = var26.getCell(co).toString();
               method.invoke(obj, (int)Double.parseDouble(valeur));
            } else if (champs[co].getType().getName().contains("double")) {
               try {
                  if (var26.getCell(co).getStringCellValue() != null && !var26.getCell(co).getStringCellValue().equals("") && var26.getCell(co).getStringCellValue().contains(".")) {
                     String valeur = var26.getCell(co).getStringCellValue();
                     if ("".equals(valeur)) {
                        valeur = "0.0";
                     }

                     System.out.println("valeur = " + valeur);
                     method.invoke(obj, Double.valueOf(valeur));
                  }
               } catch (Exception var20) {
                  method.invoke(obj, var26.getCell(co).getNumericCellValue());
               }
            } else if (champs[co].getType().getName().contains("Date")) {
               SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
               if (var26.getCell(co).getCellType() == 0) {
                  format = new SimpleDateFormat("MM/dd/yy");
               }

               DataFormatter formatter = new DataFormatter();
               String dateString = formatter.formatCellValue(var26.getCell(co));
               java.util.Date parsed = format.parse(dateString);
               Date sql = new Date(parsed.getTime());
               method.invoke(obj, sql);
            }
         }

         ob.add(obj);
         ++ind;
         ++indice;
      }

      return ob.toArray();
   }

   public static Object[] genToObject(InputStream is, ClassMAPTable o) throws Exception {
      ArrayList<Object> ob = new ArrayList();
      Class c = Class.forName(o.getClassName());
      Field[] champs = c.getDeclaredFields();
      workbook = WorkbookFactory.create(is);
      sheet = workbook.getSheetAt(0);
      int indice = 1;
      Row row = sheet.getRow(indice);
      int ind = 0;

      while(row != null) {
         Object obj = c.newInstance();
         int cellNumber = row.getPhysicalNumberOfCells();
         Object value = null;
         if (cellNumber != champs.length) {
            if (ind == 0) {
               throw new Exception("erreur import, colonnes non synchronises");
            }

            ++ind;
            ++indice;
            row = sheet.getRow(indice);
         } else {
            for(int co = 0; co < champs.length; ++co) {
               Method method = obj.getClass().getMethod("set" + Utilitaire.convertDebutMajuscule(champs[co].getName()), champs[co].getType());
               if (champs[co].getType().getSimpleName().contains("String")) {
                  method.invoke(obj, row.getCell(co).getStringCellValue());
               } else if (champs[co].getType().getSimpleName().compareToIgnoreCase("int") == 0) {
                  method.invoke(obj, (int)row.getCell(co).getNumericCellValue());
               } else if (champs[co].getType().getSimpleName().contains("double")) {
                  method.invoke(obj, row.getCell(co).getNumericCellValue());
               } else if (champs[co].getType().getSimpleName().contains("Date")) {
                  method.invoke(obj, new Date(row.getCell(co).getDateCellValue().getTime()));
               }
            }

            ob.add(obj);
            ++ind;
            ++indice;
            row = sheet.getRow(indice);
         }
      }

      System.out.println("indice = " + indice);
      return ob.toArray();
   }
}
