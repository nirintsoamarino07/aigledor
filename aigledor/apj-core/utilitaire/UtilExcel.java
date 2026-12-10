package utilitaire;

import bean.CGenUtil;
import bean.ClassMAPTable;
import configuration.CynthiaConf;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import reporting.ReportingCdn;
import reporting.ReportingCdn.Fonctionnalite;

public class UtilExcel {
   static XSSFRow row;
   static Properties prop = CynthiaConf.load();
   static String chemin;

   public static boolean checkExist(String fileName) {
      File f = new File(chemin + fileName);
      return f.exists();
   }

   public int countRowExcel(String file) throws FileNotFoundException, IOException {
      FileInputStream fis = new FileInputStream(new File(chemin + file));
      XSSFWorkbook workbook = new XSSFWorkbook(fis);
      XSSFSheet spreadsheet = workbook.getSheetAt(0);
      Iterator<Row> rowIterator = spreadsheet.iterator();

      int a;
      for(a = 0; rowIterator.hasNext(); ++a) {
         row = (XSSFRow)rowIterator.next();
      }

      fis.close();
      return a;
   }

   public static void createExcel(String nomfichier, String nomfeuille, String[] entete, ReportingCdn.Fonctionnalite fonctionnalite, List donnee) throws Exception {
      try {
         XSSFWorkbook workbook = new XSSFWorkbook();
         workbook.createSheet(nomfeuille);
         FileOutputStream out = new FileOutputStream(new File(ReportingCdn.cheminReport(fonctionnalite) + nomfichier));
         XSSFSheet spreadsheet = workbook.getSheetAt(0);
         int rowid = 0;
         row = spreadsheet.createRow(rowid++);
         int cellid = 0;

         for(int a = 0; a < entete.length; ++a) {
            Cell cell = row.createCell(cellid++);
            cell.setCellValue(entete[a]);
         }

         for(int i = 0; i < donnee.size(); ++i) {
            Field[] fields = donnee.get(i).getClass().getDeclaredFields();
            cellid = 0;
            row = spreadsheet.createRow(rowid++);

            for(int e = 0; e < fields.length; ++e) {
               Object o = CGenUtil.getValeurFieldByMethod((ClassMAPTable)donnee.get(i), fields[e]);
               Cell cell = row.createCell(cellid++);
               if (fields[e].getType().getName().equalsIgnoreCase("java.lang.String")) {
                  cell.setCellValue((String)o);
               }

               if (fields[e].getType().getName().equalsIgnoreCase("java.sql.Date") && o != null) {
                  cell.setCellValue((Date)o);
               }

               if (fields[e].getType().getName().equalsIgnoreCase("int")) {
                  cell.setCellValue((double)(Integer)o);
               }

               if (fields[e].getType().getName().equalsIgnoreCase("double")) {
                  cell.setCellValue((Double)o);
               }
            }
         }

         workbook.write(out);
      } catch (FileNotFoundException e) {
         e.printStackTrace();
         throw e;
      }
   }

   public static void createexcel(String nomfichier, String nomfeuille, String[] entete, List donnee) throws Exception {
      createExcel(nomfichier, nomfeuille, entete, Fonctionnalite.DN, donnee);
   }

   public static void fromObjectToExcelFlexible(String outputPath, ClassMAPTable[] data) throws Exception {
      if (data != null && data.length != 0) {
         Field[] fields = data[0].getFieldList();
         Workbook workbook = new XSSFWorkbook();
         Sheet sheet = workbook.createSheet("Export");
         Row headerRow = sheet.createRow(0);
         int col = 0;

         for(Field field : fields) {
            Cell cell = headerRow.createCell(col++);
            cell.setCellValue(field.getName());
         }

         SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

         for(int i = 0; i < data.length; ++i) {
            Object obj = data[i];
            Row row = sheet.createRow(i + 1);
            col = 0;

            for(Field field : fields) {
               field.setAccessible(true);
               Object value = field.get(obj);
               Cell cell = row.createCell(col++);
               if (value == null) {
                  cell.setCellValue("");
               } else if (value instanceof String) {
                  cell.setCellValue((String)value);
               } else if (value instanceof Number) {
                  cell.setCellValue(((Number)value).doubleValue());
               } else if (value instanceof java.sql.Date) {
                  String formatted = sdf.format((java.sql.Date)value);
                  cell.setCellValue(formatted);
               } else {
                  cell.setCellValue(value.toString());
               }
            }
         }

         for(int i = 0; i < fields.length; ++i) {
            sheet.autoSizeColumn(i);
         }

         FileOutputStream out = new FileOutputStream(outputPath);
         Throwable var33 = null;

         try {
            workbook.write(out);
         } catch (Throwable var25) {
            var33 = var25;
            throw var25;
         } finally {
            if (out != null) {
               if (var33 != null) {
                  try {
                     out.close();
                  } catch (Throwable var24) {
                     var33.addSuppressed(var24);
                  }
               } else {
                  out.close();
               }
            }

         }

      }
   }

   public boolean deleteDirectory(File path) {
      boolean resultat = true;
      if (path.exists()) {
         File[] files = path.listFiles();

         for(int i = 0; i < files.length; ++i) {
            if (files[i].isDirectory()) {
               resultat &= this.deleteDirectory(files[i]);
            } else {
               resultat &= files[i].delete();
            }
         }
      }

      return resultat;
   }

   public void addrowonexcel(String fichier, XSSFRow rowtoadd) throws Exception {
      try {
         File file = new File(chemin + fichier);
         FileInputStream fIP = new FileInputStream(file);
         XSSFWorkbook workbook = new XSSFWorkbook(fIP);
         XSSFSheet spreadsheet = workbook.getSheetAt(0);
         Iterator<Row> rowIterator = spreadsheet.iterator();

         int id;
         for(id = 0; rowIterator.hasNext(); ++id) {
            row = (XSSFRow)rowIterator.next();
         }

         row = spreadsheet.createRow(id);
         Iterator<Cell> cellIterator = rowtoadd.cellIterator();
         int cellid = 0;

         while(cellIterator.hasNext()) {
            Cell cell = (Cell)cellIterator.next();
            Cell cell2 = row.createCell(cellid++);
            switch (cell.getCellType()) {
               case 0:
                  cell2.setCellValue(cell.getNumericCellValue());
                  break;
               case 1:
                  cell2.setCellValue(cell.getStringCellValue());
            }
         }

         FileOutputStream out = new FileOutputStream(new File(chemin + fichier));
         workbook.write(out);
      } catch (FileNotFoundException e) {
         e.printStackTrace();
         throw e;
      }
   }

   static {
      chemin = prop.getProperty("cdnPDF") + prop.getProperty("cdnDN") + "/";
   }
}
