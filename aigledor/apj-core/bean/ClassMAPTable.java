package bean;

import com.google.gson.Gson;
import historique.HistoInsert;
import historique.Historique_valeur;
import historique.MapHistorique;
import historique.MapUtilisateur;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.Serializable;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Base64;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import notification.Notification;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import user.UserEJB;
import user.UserEJBBean;
import utilitaire.ConstanteEtat;
import utilitaire.Log;
import utilitaire.UtilDB;
import utilitaire.Utilitaire;
import utilitaire.UtilitaireFormule;

public abstract class ClassMAPTable implements Serializable {
   public static final String histoSync = "REQUETE_A_ENVOYER";
   String nomChampDatyDuplique = "daty";
   String nomChampTotalPrev = null;
   String sensPrev = "credit";
   boolean estIndexable = false;
   String attrMere;
   String classMere;
   UserEJBBean userEJBBean;
   UserEJB userEJB;
   public static final boolean isMirroring = false;
   Date dateHistoriqueValeur;
   String idHistoriqueValeur;
   int nombreApresVirgule = 5;
   String requete;
   String actionValidation;
   String motsClesss = "";
   Map<String, String[]> paramsMultiple;
   Set<String> attributsRecherchePrecis;
   String messageNotif;
   String notifAWhere;
   String fichierUploadInsert;
   String fichierUploadInsertData;
   String fichierUploadInsertName;
   String nomTableHistoriqueValeur;
   static final int TYPE_CLASS_MAP_BOOLEAN = 0;
   static final int TYPE_CLASS_MAP_BYTE = 1;
   static final int TYPE_CLASS_MAP_SHORT = 2;
   static final int TYPE_CLASS_MAP_INT = 3;
   static final int TYPE_CLASS_MAP_LONG = 4;
   static final int TYPE_CLASS_MAP_FLOAT = 5;
   static final int TYPE_CLASS_MAP_DOUBLE = 6;
   static final int TYPE_CLASS_MAP_STRING = 10;
   static final int TYPE_CLASS_MAP_WBYTE = 11;
   static final int TYPE_CLASS_MAP_WSHORT = 12;
   static final int TYPE_CLASS_MAP_WINT = 13;
   static final int TYPE_CLASS_MAP_WLONG = 14;
   static final int TYPE_CLASS_MAP_WFLOAT = 15;
   static final int TYPE_CLASS_MAP_WDOUBLE = 16;
   static final int TYPE_CLASS_MAP_DATE = 21;
   static final int TYPE_CLASS_MAP_TIME = 22;
   static final int TYPE_CLASS_MAP_BLOB = 31;
   static final int TYPE_CLASS_MAP_CLOB = 32;
   static final int TYPE_CLASS_MAP_INTEGER = 33;
   String nomTable;
   Vector champ;
   int nombreChamp;
   Class cls;
   String INDICE_PK = "EX";
   String nomProcedureSequence = "GetSeqExecutions";
   int longuerClePrimaire = 6;
   String nomTableSelect;
   private String mode = "modif";
   private String columnlibelle = null;
   private boolean groupee = false;
   private int nombrepargroupe;
   String nomSequenceDirecte;
   boolean estHistorise = false;
   String memo = "";

   public boolean getIsMirroring() {
      return false;
   }

   public String getFichierUploadInsertData() {
      return this.fichierUploadInsertData;
   }

   public void setFichierUploadInsertData(String fichierUploadInsertData) {
      this.fichierUploadInsertData = fichierUploadInsertData;
   }

   public String getFichierUploadInsertName() {
      return this.fichierUploadInsertName;
   }

   public void setFichierUploadInsertName(String fichierUploadInsertName) {
      this.fichierUploadInsertName = fichierUploadInsertName;
   }

   public String getFichierUploadInsert() {
      return this.fichierUploadInsert;
   }

   public void setFichierUploadInsert(String fichierUploadInsert) {
      this.fichierUploadInsert = fichierUploadInsert;
   }

   public UserEJB getUserEJB() {
      return this.userEJB;
   }

   public void setUserEJB(UserEJB userEJB) {
      this.userEJB = userEJB;
   }

   public String getMessageNotif() {
      return this.messageNotif;
   }

   public void setMessageNotif(String messageNotif) {
      this.messageNotif = messageNotif;
   }

   public String getNotifAWhere() {
      return this.notifAWhere;
   }

   public void setNotifAWhere(String notifAWhere) {
      this.notifAWhere = notifAWhere;
   }

   public Map<String, String[]> getParamsMultiple() {
      return this.paramsMultiple;
   }

   public void setParamsMultiple(Map<String, String[]> paramsMultiple) {
      this.paramsMultiple = paramsMultiple;
   }

   public void addAttributRecherchePrecis(String nomAttribut) {
      String nomNormalise = this.normaliserNomAttributRecherchePrecis(nomAttribut);
      if (nomNormalise != null) {
         if (this.attributsRecherchePrecis == null) {
            this.attributsRecherchePrecis = new HashSet();
         }

         this.attributsRecherchePrecis.add(nomNormalise);
      }
   }

   public boolean isRecherchePrecis(String nomAttribut) {
      if (this.attributsRecherchePrecis == null) {
         return false;
      } else {
         String nomNormalise = this.normaliserNomAttributRecherchePrecis(nomAttribut);
         return nomNormalise != null && this.attributsRecherchePrecis.contains(nomNormalise);
      }
   }

   public Set<String> getAttributsRecherchePrecis() {
      return this.attributsRecherchePrecis;
   }

   private String normaliserNomAttributRecherchePrecis(String nomAttribut) {
      if (nomAttribut == null) {
         return null;
      } else {
         String nomNormalise = nomAttribut.trim().toLowerCase(Locale.ROOT);
         return nomNormalise.isEmpty() ? null : nomNormalise;
      }
   }

   public String getMotsClesss() {
      return this.motsClesss;
   }

   public void setMotsClesss(String motsClesss) {
      this.motsClesss = motsClesss;
   }

   public String getActionValidation() {
      return this.actionValidation;
   }

   public void setActionValidation(String action) {
      this.actionValidation = action;
   }

   public String getRequete() {
      return this.requete;
   }

   public void setRequete(String requete) {
      this.requete = requete;
   }

   public int getNombreApresVirgule() {
      return this.nombreApresVirgule;
   }

   public void setNombreApresVirgule(int nombreApresVirgule) {
      this.nombreApresVirgule = nombreApresVirgule;
   }

   public boolean isEstIndexable() {
      return this.estIndexable;
   }

   public boolean isGroupee() {
      return this.groupee;
   }

   public boolean isEstHistorise() {
      return this.estHistorise;
   }

   public String getIdHistoriqueValeur() {
      return this.idHistoriqueValeur;
   }

   public void setHistoSync(String histoSync) {
   }

   public String getHistoSync() {
      return "REQUETE_A_ENVOYER";
   }

   public void setIdHistoriqueValeur(String idHistoriqueValeur) {
      this.idHistoriqueValeur = idHistoriqueValeur;
   }

   public UserEJBBean getUserEJBBean() {
      return this.userEJBBean;
   }

   public void setUserEJBBean(UserEJBBean userEJBBean) {
      this.userEJBBean = userEJBBean;
   }

   public String getNomChampTotalPrev() {
      return this.nomChampTotalPrev;
   }

   public boolean getEstIndexable() {
      return this.estIndexable;
   }

   public void setEstIndexable(boolean estIndexable) {
      this.estIndexable = estIndexable;
   }

   public Date getDateHistoriqueValeur() {
      return this.dateHistoriqueValeur;
   }

   public void setDateHistoriqueValeur(Date dateHistoriqueValeur) {
      this.dateHistoriqueValeur = dateHistoriqueValeur;
   }

   public void setNomChampTotalPrev(String nomChampTotalPrev) {
      this.nomChampTotalPrev = nomChampTotalPrev;
   }

   public String getSensPrev() {
      return this.sensPrev;
   }

   public void setSensPrev(String sensPrev) {
      this.sensPrev = sensPrev;
   }

   public String getNomChampDatyDuplique() {
      return this.nomChampDatyDuplique;
   }

   public void setNomChampDatyDuplique(String nomChampDatyDuplique) {
      this.nomChampDatyDuplique = nomChampDatyDuplique;
   }

   public boolean isSynchro() {
      return false;
   }

   public void appendCsv(CSVPrinter printer, String[] entete) throws Exception {
      printer.printRecord(CGenUtil.getValFromEntete(this, entete));
   }

   public void appendCsv(String filename, String[] entete) throws Exception {
      FileWriter fileWriter = new FileWriter(filename, true);
      Throwable var4 = null;

      try {
         CSVPrinter csvPrinter = new CSVPrinter(fileWriter, CSVFormat.DEFAULT);
         Throwable var6 = null;

         try {
            this.appendCsv(csvPrinter, entete);
         } catch (Throwable var29) {
            var6 = var29;
            throw var29;
         } finally {
            if (csvPrinter != null) {
               if (var6 != null) {
                  try {
                     csvPrinter.close();
                  } catch (Throwable var28) {
                     var6.addSuppressed(var28);
                  }
               } else {
                  csvPrinter.close();
               }
            }

         }
      } catch (Throwable var31) {
         var4 = var31;
         throw var31;
      } finally {
         if (fileWriter != null) {
            if (var4 != null) {
               try {
                  fileWriter.close();
               } catch (Throwable var27) {
                  var4.addSuppressed(var27);
               }
            } else {
               fileWriter.close();
            }
         }

      }

   }

   public void saveCsv(CSVPrinter printer, String[] entetesAffiche, String[] entete) throws Exception {
      printer.printRecord(entetesAffiche);
      printer.printRecord(CGenUtil.getValFromEntete(this, entete));
   }

   public void saveCsv(String filename, String[] entetesAffiche, String[] entete) throws Exception {
      FileWriter fileWriter = new FileWriter(filename, false);
      Throwable var5 = null;

      try {
         CSVPrinter csvPrinter = new CSVPrinter(fileWriter, CSVFormat.DEFAULT);
         Throwable var7 = null;

         try {
            this.saveCsv(csvPrinter, entetesAffiche, entete);
         } catch (Throwable var30) {
            var7 = var30;
            throw var30;
         } finally {
            if (csvPrinter != null) {
               if (var7 != null) {
                  try {
                     csvPrinter.close();
                  } catch (Throwable var29) {
                     var7.addSuppressed(var29);
                  }
               } else {
                  csvPrinter.close();
               }
            }

         }
      } catch (Throwable var32) {
         var5 = var32;
         throw var32;
      } finally {
         if (fileWriter != null) {
            if (var5 != null) {
               try {
                  fileWriter.close();
               } catch (Throwable var28) {
                  var5.addSuppressed(var28);
               }
            } else {
               fileWriter.close();
            }
         }

      }

   }

   public static void appendCsv(ClassMAPTable[] objects, String filename, String[] entete) throws Exception {
      FileWriter fileWriter = new FileWriter(filename, true);
      Throwable var4 = null;

      try {
         CSVPrinter csvPrinter = new CSVPrinter(fileWriter, CSVFormat.DEFAULT);
         Throwable var6 = null;

         try {
            for(int i = 0; i < objects.length; ++i) {
               objects[i].appendCsv(csvPrinter, entete);
            }
         } catch (Throwable var29) {
            var6 = var29;
            throw var29;
         } finally {
            if (csvPrinter != null) {
               if (var6 != null) {
                  try {
                     csvPrinter.close();
                  } catch (Throwable var28) {
                     var6.addSuppressed(var28);
                  }
               } else {
                  csvPrinter.close();
               }
            }

         }
      } catch (Throwable var31) {
         var4 = var31;
         throw var31;
      } finally {
         if (fileWriter != null) {
            if (var4 != null) {
               try {
                  fileWriter.close();
               } catch (Throwable var27) {
                  var4.addSuppressed(var27);
               }
            } else {
               fileWriter.close();
            }
         }

      }

   }

   public static void saveCsv(ClassMAPTable[] objects, String filename, String[] entetesAffiche, String[] entete) throws Exception {
      FileWriter fileWriter = new FileWriter(filename, false);
      Throwable var5 = null;

      try {
         CSVPrinter csvPrinter = new CSVPrinter(fileWriter, CSVFormat.DEFAULT);
         Throwable var7 = null;

         try {
            for(int i = 0; i < objects.length; ++i) {
               if (i == 0) {
                  objects[i].saveCsv(csvPrinter, entetesAffiche, entete);
               } else {
                  objects[i].appendCsv(csvPrinter, entete);
               }
            }
         } catch (Throwable var30) {
            var7 = var30;
            throw var30;
         } finally {
            if (csvPrinter != null) {
               if (var7 != null) {
                  try {
                     csvPrinter.close();
                  } catch (Throwable var29) {
                     var7.addSuppressed(var29);
                  }
               } else {
                  csvPrinter.close();
               }
            }

         }
      } catch (Throwable var32) {
         var5 = var32;
         throw var32;
      } finally {
         if (fileWriter != null) {
            if (var5 != null) {
               try {
                  fileWriter.close();
               } catch (Throwable var28) {
                  var5.addSuppressed(var28);
               }
            } else {
               fileWriter.close();
            }
         }

      }

   }

   public ClassMAPTable dupliquerSansBase() throws Exception {
      boolean estOuvert = false;

      try {
         ClassMAPTable retour = (ClassMAPTable)Class.forName(this.getClassName()).newInstance();
         Field[] listeC = this.getFieldList();

         for(Field f : listeC) {
            if (CGenUtil.getValeurFieldByMethod(this, f) != null) {
               CGenUtil.setValChamp(retour, f, CGenUtil.getValeurFieldByMethod(this, f));
            }
         }

         return retour;
      } catch (Exception e) {
         throw e;
      }
   }

   public ClassMAPTable dupliquer(String user, Connection c) throws Exception {
      boolean estOuvert = false;

      ClassMAPTable var15;
      try {
         if (c == null) {
            estOuvert = true;
            c = (new UtilDB()).GetConn();
         }

         ClassMAPTable retour = (ClassMAPTable)Class.forName(this.getClassName()).newInstance();
         Field[] listeC = this.getFieldList();

         for(Field f : listeC) {
            CGenUtil.setValChamp(retour, f, CGenUtil.getValeurFieldByMethod(this, f));
         }

         retour.construirePK(c);
         var15 = retour;
      } catch (Exception e) {
         throw e;
      } finally {
         if (c != null && estOuvert) {
            c.close();
         }

      }

      return var15;
   }

   public ClassMAPTable dupliquer(int freqMois, int qte, String user, Connection c) throws Exception {
      return null;
   }

   public String genererHistoSync(String acte, String req) throws Exception {
      if (!this.isSynchro()) {
         return "";
      } else if (this.getNomTable().compareTo("REQUETE_A_ENVOYER") != 0 && this.getNomTable().compareToIgnoreCase("HISTORIQUE") != 0) {
         String query = "INSERT INTO REQUETE_A_ENVOYER (ID,ACTION,TABLECONCERNE,REQUETE,DATY,HEURE,SERVEUR) VALUES";
         req = req.replace("'", "''");
         query = query + "('RQ'||getSeqRequeteAEnvoyer(),'" + acte + "','" + this.getNomTable() + "','" + req + "','" + Utilitaire.dateDuJour() + "','" + Utilitaire.heureCourante() + "',null)";
         return query;
      } else {
         return "";
      }
   }

   public ClassMAPTable createObjectBatch(String u, Statement st) throws Exception {
      this.controlerBatch(st);
      if (this.getTuppleID() == null || this.getTuppleID().compareToIgnoreCase("") == 0 || this.getTuppleID().compareToIgnoreCase("0") == 0) {
         this.construirePK(st.getConnection());
      }

      this.insertToTableWithHistoBatch(u, st);
      return this;
   }

   public void controlerBatch(Statement st) throws Exception {
      this.controler(st.getConnection());
   }

   public void controlerUpdateBatch(Statement st) throws Exception {
      this.controler(st.getConnection());
   }

   public void controlerClotureBatch(Statement st) throws Exception {
      this.controler(st.getConnection());
   }

   public void insertToTableWithHistoBatch(String refUser, Statement st) throws Exception {
      if (refUser != null && refUser.contains("/")) {
         String[] g = Utilitaire.split(refUser, "/");
         refUser = g[0];
      }

      MapHistorique histo = new MapHistorique(this.getNomTable(), "Insertion par " + refUser, refUser, this.getTuppleID());
      histo.setIdHistorique(histo.makePK(st.getConnection()));
      this.insertToTableBatch(st);
      histo.construirePK(st.getConnection());
      histo.insertToTableBatch(st);
      if (this.getEstIndexable()) {
         HistoInsert histoInsert = new HistoInsert(this.getClassName(), "Insertion par " + refUser, refUser, this.getTuppleID(), st.getConnection());
         histoInsert.setRemarque(this.findRemarque(st.getConnection()));
         histoInsert.setRemarque(histoInsert.getRemarque() + " " + this.rajoutRemarque(st.getConnection()));
         histoInsert.insertToTableBatch(st);
      }

   }

   public void insertToTableBatch(Statement st) throws Exception {
      String s = this.getComandeInsert(st.getConnection());
      st.addBatch(s);
      if (this.isSynchro()) {
         String recSync = this.genererHistoSync("INSERT", s);
         if (recSync != null && recSync.compareToIgnoreCase("") != 0) {
            st.addBatch(recSync);
         }
      }

   }

   public void updateToTableWithHistoBatch(String refUser, Statement st) throws Exception {
      if (refUser != null && refUser.contains("/")) {
         String[] g = Utilitaire.split(refUser, "/");
         refUser = g[0];
      }

      MapHistorique histo = new MapHistorique(this.getNomTable(), "update par " + refUser, refUser, this.getTuppleID());
      this.updateToTableBatch(st);
      histo.construirePK(st.getConnection());
      histo.insertToTableBatch(st);
   }

   public void deleteToTableWithHistoBatch(String refUser, Statement st) throws Exception {
      if (refUser != null && refUser.contains("/")) {
         String[] g = Utilitaire.split(refUser, "/");
         refUser = g[0];
      }

      MapHistorique histo = new MapHistorique(this.getNomTable(), "delete par " + refUser, refUser, this.getTuppleID());
      this.deleteToTableBatch(st);
      histo.insertToTableBatch(st);
   }

   public void updateToTableBatch(Statement st) throws Exception {
      String s = this.getComandeUpdate(st.getConnection());
      st.addBatch(s);
      if (this.isSynchro()) {
         String recSync = this.genererHistoSync("UPDATE", s);
         if (recSync != null && recSync.compareToIgnoreCase("") != 0) {
            st.addBatch(recSync);
         }
      }

   }

   public String getCommandeDelete() throws Exception {
      String sqlQry = "DELETE FROM " + this.getNomTable() + " WHERE " + this.getAttributIDName() + " = '" + this.getTuppleID() + "'";
      return sqlQry;
   }

   public void deleteToTableBatch(Statement stmt) throws Exception {
      String s = this.getCommandeDelete();
      stmt.addBatch(s);
      if (this.isSynchro()) {
         String recSync = this.genererHistoSync("INSERT", s);
         stmt.addBatch(recSync);
      }

   }

   public ClassMAPTable createObject(String u, Connection c) throws Exception {
      this.controler(c);
      if (this.getMessageNotif() != null && !this.getMessageNotif().isEmpty()) {
         this.creerNotification(u, c);
      }

      if (this.getTuppleID() == null || this.getTuppleID().compareToIgnoreCase("") == 0 || this.getTuppleID().compareToIgnoreCase("0") == 0) {
         this.construirePK(c);
      }

      this.fichierUploadInsert(u, c);
      this.insertToTableWithHisto(u, c);
      return this;
   }

   public ClassMAPTable createObject(MapUtilisateur u, Connection c) throws Exception {
      return this.createObject(u.getTuppleID(), c);
   }

   public int updateObject(String u, Connection c) throws Exception {
      return this.updateToTableWithHisto(u, c);
   }

   public ClassMAPTable getById(String id, String nTable, Connection c) throws Exception {
      boolean estOuvert = false;

      ClassMAPTable var6;
      try {
         if (nTable != null) {
            this.setNomTable(nTable);
         }

         if (c == null) {
            c = (new UtilDB()).GetConn();
            estOuvert = true;
         }

         this.setTuppleId(id);
         ClassMAPTable[] valiny = (ClassMAPTable[])CGenUtil.rechercher(this, (String[])null, (String[])null, c, "");
         if (valiny.length <= 0) {
            var6 = null;
            return var6;
         }

         var6 = valiny[0];
      } catch (Exception e) {
         e.printStackTrace();
         if (c != null && estOuvert) {
            c.rollback();
         }

         throw e;
      } finally {
         if (c != null && estOuvert) {
            c.close();
         }

      }

      return var6;
   }

   public ClassMAPTable() {
      this.setNombreChamp();
   }

   public String makePK(Connection c) throws Exception {
      int maxSeq = Utilitaire.getMaxSeq(this.nomProcedureSequence, c);
      String nombre = Utilitaire.completerInt(this.longuerClePrimaire, maxSeq);
      return this.isSynchro() ? this.INDICE_PK + nombre + Utilitaire.heureCouranteHMSSansSeparateur() : this.INDICE_PK + nombre;
   }

   public void construirePK(Connection c) throws Exception {
      this.setTuppleId(this.makePK(c));
   }

   public void controler(Connection c) throws Exception {
   }

   public void controlerCloture(Connection c) throws Exception {
   }

   public void controlerUpdate(Connection c) throws Exception {
   }

   public void setTuppleId(String val) throws Exception {
      this.setValChamp((String)this.getAttributIDName(), val);
   }

   public String makePK() {
      int maxSeq = Utilitaire.getMaxSeq(this.nomProcedureSequence);
      String nombre = Utilitaire.completerInt(this.longuerClePrimaire, maxSeq);
      return this.isSynchro() ? this.INDICE_PK + nombre + Utilitaire.heureCouranteHMSSansSeparateur() : this.INDICE_PK + nombre;
   }

   public String makePK(String indicePK, String fonct) throws Exception {
      this.preparePk(indicePK, fonct);
      return this.makePK();
   }

   public String makePKCFin(String daty) {
      int maxSeq = getMaxColonneFactFin(daty) + 1;
      String nombre = Utilitaire.completerInt(this.longuerClePrimaire, maxSeq);
      return this.INDICE_PK + nombre;
   }

   public String makePKCFinEntite(String daty, String entite) {
      int maxSeq = getMaxColonneFactFinEntite(daty, entite) + 1;
      String nombre = Utilitaire.completerInt(this.longuerClePrimaire, maxSeq);
      return this.INDICE_PK + nombre;
   }

   public void setIndicePk(String indice) {
      this.INDICE_PK = indice;
   }

   public void setNomProcedureSequence(String seq) {
      this.nomProcedureSequence = seq;
   }

   public void setLonguerClePrimaire(int longueur) {
      if (longueur > 0) {
         this.longuerClePrimaire = longueur;
      }

   }

   public String getNomTable() {
      if (this.nomTable == null) {
         return this.nomTableSelect == null ? this.getClassName() : this.nomTableSelect.trim();
      } else {
         return this.nomTable.trim();
      }
   }

   public void setNomTable(String table) {
      if (table != null && table.compareTo("") != 0) {
         this.nomTable = table;
      }

   }

   public abstract String getTuppleID();

   public abstract String getAttributIDName();

   public String getClassName() {
      return this.getClass().getName();
   }

   public String getValColLibelle() {
      return this.columnlibelle;
   }

   public void setValColLibelle(String columnlib) {
      this.columnlibelle = columnlib;
   }

   public Field[] getFieldList() throws Exception {
      return ListeColonneTable.getFieldListeHeritage(this);
   }

   public void setNombreChamp() {
      Class cls = this.getClass();
      Field[] fieldlist = cls.getDeclaredFields();
      this.nombreChamp = fieldlist.length;
   }

   public void setNombreChamp(int nouveau) {
      this.nombreChamp = nouveau;
   }

   public void setFieldList() {
      try {
         this.cls = this.getClass();
         Field[] fieldlist = this.cls.getDeclaredFields();

         for(int i = 0; i < fieldlist.length; ++i) {
            this.champ.add(i, fieldlist[i]);
         }

         this.nombreChamp = fieldlist.length;
      } catch (Exception var3) {
      }

   }

   public void setFieldList(Field a) {
      try {
         this.champ.add(this.nombreChamp, a);
         ++this.nombreChamp;
      } catch (Exception var3) {
      }

   }

   protected int getTypeMAPField(Field fld) {
      String nomClasse = fld.getType().getName();
      if (nomClasse.equals("boolean")) {
         return 0;
      } else if (nomClasse.equals("byte")) {
         return 1;
      } else if (nomClasse.equals("short")) {
         return 2;
      } else if (nomClasse.equals("int")) {
         return 3;
      } else if (nomClasse.equals("long")) {
         return 4;
      } else if (nomClasse.equals("float")) {
         return 5;
      } else if (nomClasse.equals("Real")) {
         return 5;
      } else if (nomClasse.equals("double")) {
         return 6;
      } else if (nomClasse.equals("java.lang.String")) {
         return 10;
      } else if (nomClasse.equals("java.sql.Date")) {
         return 21;
      } else if (nomClasse.equals("java.sql.Time")) {
         return 22;
      } else if (nomClasse.equals("java.sql.Blob")) {
         return 31;
      } else if (nomClasse.equals("java.sql.Clob")) {
         return 32;
      } else if (nomClasse.equals("java.lang.Number")) {
         return 34;
      } else if (nomClasse.equals("java.sql.Timestamp")) {
         return 35;
      } else {
         return !nomClasse.equals("java.lang.Integer") ? -1 : 33;
      }
   }

   public int deleteToTableWithHisto(String refUser, Connection con) throws Exception {
      try {
         String temps = refUser;
         if (refUser != null && refUser.contains("/")) {
            String[] g = Utilitaire.split(refUser, "/");
            refUser = g[0];
         }

         this.controlerDelete(con);
         MapHistorique histo = new MapHistorique(this.getNomTable(), "Suppression par " + temps, refUser, this.getTuppleID());
         histo.setObjet(this.getClassName());
         ClassMAPTable obj = (ClassMAPTable)Class.forName(this.getClassName()).newInstance();
         obj.setNomTable(this.getNomTable());
         if (obj != null) {
         }

         int r = this.deleteToTable(con);
         if (r >= 1) {
            histo.insertToTable(con);
            return r;
         } else {
            return 0;
         }
      } catch (Exception ex) {
         if (con != null) {
            con.rollback();
         }

         throw new Exception(ex.getMessage());
      }
   }

   public int deleteToTableWithHisto(String refUser) throws Exception {
      Connection con = null;

      byte var3;
      try {
         con = (new UtilDB()).GetConn();
         con.setAutoCommit(false);
         this.deleteToTableWithHisto(refUser, con);
         con.commit();
         var3 = 1;
      } catch (SQLException e) {
         throw e;
      } catch (Exception ex) {
         if (con != null) {
            con.rollback();
         }

         ex.printStackTrace();
         throw new Exception(ex.getMessage());
      } finally {
         if (con != null) {
            con.close();
         }

      }

      return var3;
   }

   public int deleteToTable(Connection cDb) throws Exception {
      PreparedStatement insertHistoSync = null;
      String tableName = this.getNomTable();
      PreparedStatement stmt = null;
      Field fld = null;
      String sqlQry = "DELETE FROM " + tableName;
      int retoure = 0;

      try {
         sqlQry = sqlQry + " WHERE " + this.getAttributIDName() + " = '" + this.getTuppleID() + "'";
         stmt = cDb.prepareStatement(sqlQry);
         retoure = stmt.executeUpdate();
         if (this.isSynchro() & retoure == 1 && tableName.compareTo("REQUETE_A_ENVOYER") != 0 && tableName.compareToIgnoreCase("HISTORIQUE") != 0) {
            String query = "INSERT INTO REQUETE_A_ENVOYER (ID,ACTION,TABLECONCERNE,REQUETE,DATY,HEURE,SERVEUR) VALUES ('RQ'||getSeqRequeteAEnvoyer()),?,?,?,?,?,null)";
            insertHistoSync = cDb.prepareStatement(query);
            insertHistoSync.setString(1, "DELETE");
            insertHistoSync.setString(2, tableName);
            insertHistoSync.setString(3, sqlQry);
            insertHistoSync.setDate(4, Utilitaire.dateDuJourSql());
            insertHistoSync.setString(5, Utilitaire.heureCourante());
            insertHistoSync.executeUpdate();
         }

         cDb.commit();
      } catch (SQLException sqlex) {
         throw new Exception(sqlex.getMessage());
      } catch (Exception var21) {
         Exception e = var21;
         var21.printStackTrace();

         try {
            if (cDb != null) {
               cDb.rollback();
            }

            throw new Exception("ERREUR deleteToTable " + e.getMessage());
         } catch (Exception ee) {
            throw new Exception("ERREUR SQL AVEC CONN " + ee.getMessage());
         }
      } finally {
         try {
            if (stmt != null) {
               stmt.close();
            }

            if (insertHistoSync != null) {
               insertHistoSync.close();
            }
         } catch (Exception var18) {
            Log.setLog(this.getClassName() + " - probleme de fermeture d'1 Statement ");
         }

         return retoure;
      }
   }

   public int deleteToTable(String where, Connection cDb) throws Exception {
      String tableName = this.getNomTable();
      PreparedStatement stmt = null;
      Field fld = null;
      String sqlQry = "DELETE FROM " + tableName;
      int retoure = 0;

      try {
         sqlQry = sqlQry + " WHERE " + where;
         stmt = cDb.prepareStatement(sqlQry);
         int var24 = stmt.executeUpdate();
      } catch (SQLException sqlex) {
         throw new Exception(sqlex.getMessage());
      } catch (Exception var21) {
         Exception e = var21;
         var21.printStackTrace();

         try {
            if (cDb != null) {
               cDb.rollback();
            }

            throw new Exception("ERREUR deleteToTable " + e.getMessage());
         } catch (Exception ee) {
            throw new Exception("ERREUR SQL AVEC CONN " + ee.getMessage());
         }
      } finally {
         try {
            if (stmt != null) {
               stmt.close();
            }
         } catch (Exception var18) {
            Log.setLog(this.getClassName() + " - probleme de fermeture d'1 Statement ");
         }

         return retoure;
      }
   }

   public int deleteToTableGroupe(Connection cDb) throws Exception {
      String tableName = this.getNomTable();
      Statement stmt = null;
      Field fld = null;
      String sqlQry = "DELETE FROM " + tableName;
      int retoure = 0;

      try {
         sqlQry = sqlQry + " WHERE " + CGenUtil.makeWhere(this);
         stmt = cDb.createStatement();
         stmt.executeUpdate(sqlQry);
         cDb.commit();
      } catch (Exception var18) {
         Exception e = var18;
         var18.printStackTrace();

         try {
            if (cDb != null) {
               cDb.rollback();
            }

            throw new Exception("ERREUR deleteToTable " + e.getMessage());
         } catch (Exception ee) {
            throw new Exception("ERREUR SQL AVEC CONN " + ee.getMessage());
         }
      } finally {
         try {
            if (stmt != null) {
               stmt.close();
            }
         } catch (Exception var16) {
            Log.setLog(this.getClassName() + " - probleme de fermeture d'1 Statement ");
         }

         return retoure;
      }
   }

   public int deleteToTable() {
      UtilDB util = new UtilDB();
      Connection c = null;

      int e1;
      try {
         try {
            c = util.GetConn();
            c.setAutoCommit(false);
            int i = this.deleteToTable(c);
            e1 = i;
            return e1;
         } catch (Exception var16) {
            if (c != null) {
               try {
                  c.rollback();
               } catch (SQLException e1) {
                  e1.printStackTrace();
               }
            }
         }

         int j = 0;
         e1 = j;
      } finally {
         try {
            if (c != null) {
               c.close();
            }
         } catch (Exception var14) {
         }

      }

      return e1;
   }

   public int deleteToTable(ClassMAPTable histo) throws ErreurDAO {
      UtilDB util = new UtilDB();
      Connection c = null;

      int var6;
      try {
         c = util.GetConn();
         c.setAutoCommit(false);
         histo.insertToTable(c);
         this.deleteToTable(c);
         c.commit();
         int j = 1;
         var6 = j;
      } catch (Exception var17) {
         Exception e = var17;

         try {
            if (c != null) {
               c.rollback();
            }

            throw new ErreurDAO(String.valueOf(String.valueOf((new StringBuffer("ERREUR deleteToTable ")).append(e.getMessage()).append(" ").append(e.getMessage()))));
         } catch (Exception ee) {
            throw new ErreurDAO(String.valueOf(String.valueOf((new StringBuffer("ERREUR SQL ")).append(var17.getMessage()).append(" ").append(ee.getMessage()))));
         }
      } finally {
         try {
            if (c != null) {
               c.close();
            }
         } catch (Exception var15) {
         }

      }

      return var6;
   }

   public String getComandeUpdate(Connection cDb) throws Exception {
      String retour = "update " + this.getNomTable() + " set ";
      Field[] fieldlist = ListeColonneTable.getChampBase(this, cDb);

      for(int i = 0; i < fieldlist.length; ++i) {
         Field fld = fieldlist[i];
         String valStr = "''";
         Object valeurChamp = this.getValField(fld);
         if (valeurChamp == null) {
            valStr = "null";
         } else if (valeurChamp != null) {
            switch (this.getTypeMAPField(fld)) {
               case 0:
                  valStr = "'" + (Boolean)this.getValField(fld) + "'";
                  break;
               case 1:
                  valStr = "'" + (Byte)this.getValField(fld) + "'";
                  break;
               case 2:
                  valStr = "'" + (Byte)this.getValField(fld) + "'";
                  break;
               case 3:
                  Integer it = (Integer)this.getValField(fld);
                  valStr = "" + it + "";
                  break;
               case 4:
                  Long lo = (Long)this.getValField(fld);
                  valStr = "" + lo + "";
                  break;
               case 5:
                  valStr = "" + (Float)this.getValField(fld) + "";
                  break;
               case 6:
                  valStr = "" + (Double)this.getValField(fld) + "";
               case 7:
               case 8:
               case 9:
               case 11:
               case 12:
               case 13:
               case 14:
               case 15:
               case 16:
               case 17:
               case 18:
               case 19:
               case 20:
               case 22:
               case 23:
               case 24:
               case 25:
               case 26:
               case 27:
               case 28:
               case 29:
               case 30:
               case 31:
               case 32:
               case 33:
               case 34:
               default:
                  break;
               case 10:
                  String valeurString = (String)valeurChamp;
                  valStr = valeurString.compareTo("") == 0 ? "null" : "'" + valeurString.replace("'", "`") + "'";
                  break;
               case 21:
                  if ((Date)this.getValField(fld) != null) {
                     valStr = "'" + Utilitaire.formatterDatySql((Date)this.getValField(fld)) + "'";
                  } else {
                     valStr = "'null'";
                  }
                  break;
               case 35:
                  if ((Timestamp)this.getValField(fld) != null) {
                     valStr = "TO_TIMESTAMP('" + (Timestamp)this.getValField(fld) + "','YYYY-MM-DD HH24:MI:SS:FF')";
                  } else {
                     valStr = "null";
                  }
            }
         }

         retour = retour + fld.getName() + " = " + valStr + " ";
         if (i + 1 < fieldlist.length) {
            retour = retour + ", ";
         }
      }

      retour = retour + " where " + this.getAttributIDName() + "='" + this.getTuppleID() + "'";
      return retour;
   }

   public int updateToTable(Connection cDb) throws Exception {
      String tableName = this.getNomTable();
      PreparedStatement stmt = null;
      PreparedStatement insertHistoSync = null;
      Field fld = null;
      String sqlQry = String.valueOf(String.valueOf((new StringBuffer("UPDATE ")).append(tableName).append(" SET ")));

      int var33;
      try {
         Field[] fieldlist = ListeColonneTable.getChampBase(this, cDb);

         for(int i = 0; i < fieldlist.length; ++i) {
            fld = fieldlist[i];
            sqlQry = String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(sqlQry)))).append(fld.getName()).append(" = ? ")));
            if (i + 1 < fieldlist.length) {
               sqlQry = String.valueOf(String.valueOf(sqlQry)).concat(", ");
            }
         }

         sqlQry = String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(sqlQry)))).append(" WHERE ").append(this.getAttributIDName()).append(" = ? ")));
         stmt = cDb.prepareStatement(sqlQry);
         String enTete = "UPDATE " + tableName + " SET ";

         for(int i = 0; i < fieldlist.length; ++i) {
            fld = fieldlist[i];
            String valStr = "";
            switch (this.getTypeMAPField(fld)) {
               case 0:
                  stmt.setBoolean(i + 1, (Boolean)this.getValField(fld));
                  valStr = "'" + (Boolean)this.getValField(fld) + "'";
                  break;
               case 1:
                  stmt.setByte(i + 1, (Byte)this.getValField(fld));
                  valStr = "'" + (Byte)this.getValField(fld) + "'";
                  break;
               case 2:
                  stmt.setShort(i + 1, (Short)this.getValField(fld));
                  valStr = "'" + (Byte)this.getValField(fld) + "'";
                  break;
               case 3:
                  Integer it = (Integer)this.getValField(fld);
                  stmt.setInt(i + 1, it);
                  valStr = "" + it + "";
                  break;
               case 4:
                  Long lo = (Long)this.getValField(fld);
                  stmt.setLong(i + 1, lo);
                  valStr = "" + lo + "";
                  break;
               case 5:
                  stmt.setFloat(i + 1, (Float)this.getValField(fld));
                  valStr = "" + (Float)this.getValField(fld) + "";
                  break;
               case 6:
                  stmt.setDouble(i + 1, (Double)this.getValField(fld));
                  valStr = "" + (Double)this.getValField(fld) + "";
               case 7:
               case 8:
               case 9:
               case 11:
               case 12:
               case 13:
               case 14:
               case 15:
               case 16:
               case 17:
               case 18:
               case 19:
               case 20:
               case 23:
               case 24:
               case 25:
               case 26:
               case 27:
               case 28:
               case 29:
               case 30:
               case 31:
               case 32:
               case 34:
               default:
                  break;
               case 10:
                  String valeurString = (String)this.getValField(fld);
                  if (valeurString != null && valeurString.compareTo("") == 0) {
                     valeurString = null;
                  }

                  stmt.setString(i + 1, valeurString);
                  valStr = valeurString == null ? "null" : "'" + valeurString.replace("'", "`") + "'";
                  break;
               case 21:
                  stmt.setDate(i + 1, (Date)this.getValField(fld));
                  if ((Date)this.getValField(fld) != null) {
                     valStr = "'" + Utilitaire.formatterDatySql((Date)this.getValField(fld)) + "'";
                  } else {
                     valStr = "'null'";
                  }
                  break;
               case 22:
                  stmt.setTime(i + 1, (Time)this.getValField(fld));
                  break;
               case 33:
                  stmt.setInt(i + 1, (Integer)this.getValField(fld));
                  break;
               case 35:
                  stmt.setTimestamp(i + 1, (Timestamp)this.getValField(fld));
                  if ((Timestamp)this.getValField(fld) != null) {
                     valStr = "TO_TIMESTAMP('" + (Timestamp)this.getValField(fld) + "','YYYY-MM-DD HH24:MI:SS:FF')";
                  } else {
                     valStr = "null";
                  }
            }

            valStr = valStr.compareToIgnoreCase("'null'") == 0 ? null : valStr;
            if (i + 1 < fieldlist.length) {
               enTete = enTete + fld.getName() + "=" + valStr + ", ";
            } else {
               enTete = enTete + fld.getName() + "=" + valStr + " ";
            }
         }

         stmt.setString(fieldlist.length + 1, this.getTuppleID());
         int retour = stmt.executeUpdate();
         if (retour == 0) {
            throw new Exception("Erreur modification dans la table");
         }

         enTete = enTete + " WHERE " + this.getAttributIDName() + " = '" + this.getTuppleID() + "'";
         if (UtilDB.properties.getProperty("apj.debug") != null && UtilDB.properties.getProperty("apj.debug").equalsIgnoreCase("true")) {
            System.out.println("Requete update : " + enTete);
         }

         if (this.isSynchro() & retour == 1 && tableName.compareTo("REQUETE_A_ENVOYER") != 0 && tableName.compareToIgnoreCase("HISTORIQUE") != 0) {
            String query = "INSERT INTO REQUETE_A_ENVOYER (ID,ACTION,TABLECONCERNE,REQUETE,DATY,HEURE,SERVEUR) VALUES ('RQ'||getSeqRequeteAEnvoyer(),?,?,?,?,?,null)";
            insertHistoSync = cDb.prepareCall(query);
            insertHistoSync.setString(1, "INSERT");
            insertHistoSync.setString(2, tableName);
            insertHistoSync.setString(3, enTete);
            insertHistoSync.setDate(4, Utilitaire.dateDuJourSql());
            insertHistoSync.setString(5, Utilitaire.heureCourante());
            insertHistoSync.executeUpdate();
         }

         int j = 1;
         var33 = j;
      } catch (Exception e) {
         e.printStackTrace();
         if (cDb != null) {
            cDb.rollback();
         }

         throw new Exception("Erreur update dans la table " + this.getNomTable() + " message " + e.getMessage());
      } finally {
         try {
            if (stmt != null) {
               stmt.close();
            }
         } catch (SQLException var20) {
            Log.setLog(String.valueOf(String.valueOf(this.getClassName())).concat(" - probleme de fermeture d'1 Statement "));
         }

      }

      return var33;
   }

   public int updateToTableMultiple(String col, String valCol, String[] id, Connection c) throws Exception {
      String apresSet = col + "='" + valCol + "'";
      String aWhere = Utilitaire.tabToString(id, "'", ",");
      aWhere = " where id in(" + aWhere + ")";
      return this.updateToTable(apresSet + aWhere, c);
   }

   public int updateToTableMultiple(String col, String valCol, String[] id, String apresWhere, Connection c) throws Exception {
      String apresSet = col + "='" + valCol + "'";
      String aWhere = Utilitaire.tabToString(id, "'", ",");
      aWhere = " where id in(" + aWhere + ")";
      if (apresWhere == null) {
         apresWhere = "";
      }

      return this.updateToTable(apresSet + aWhere + " " + apresWhere, c);
   }

   public int updateToTableMultiple(String col, Timestamp date, String[] id, Connection c) throws Exception {
      String apresSet = col + "=TO_TIMESTAMP('" + date + "','YYYY-MM-DD HH24:MI:SS:FF')";
      String aWhere = Utilitaire.tabToString(id, "'", ",");
      aWhere = " where id in(" + aWhere + ")";
      return this.updateToTable(apresSet + aWhere, c);
   }

   public int updateToTableMultiple(String col, Timestamp date, String[] id, String apresWhere, Connection c) throws Exception {
      String apresSet = col + "=TO_TIMESTAMP('" + date + "','YYYY-MM-DD HH24:MI:SS:FF')";
      String aWhere = Utilitaire.tabToString(id, "'", ",");
      aWhere = " where id in(" + aWhere + ")";
      if (apresWhere == null) {
         apresWhere = "";
      }

      return this.updateToTable(apresSet + aWhere + " " + apresWhere, c);
   }

   public int updateToTable(String apresSet, Connection cDb) throws Exception {
      String tableName = this.getNomTable();
      Statement stmt = null;

      int var7;
      try {
         String sqlQry = "UPDATE " + tableName + " SET " + apresSet;
         if (UtilDB.properties.getProperty("apj.debug") != null && UtilDB.properties.getProperty("apj.debug").equalsIgnoreCase("true")) {
            System.out.println("Requete update : " + sqlQry);
         }

         stmt = cDb.createStatement();
         int retour = stmt.executeUpdate(sqlQry);
         if (retour == 0) {
            throw new Exception("Erreur modification dans la table");
         }

         this.saveSynchronisation(this.isSynchro(), cDb, retour, "UPDATE", sqlQry);
         var7 = retour;
      } catch (Exception e) {
         e.printStackTrace();
         if (cDb != null) {
            cDb.rollback();
         }

         throw new Exception("Erreur update dans la table " + this.getNomTable() + " message " + e.getMessage());
      } finally {
         try {
            if (stmt != null) {
               stmt.close();
            }
         } catch (SQLException var15) {
            Log.setLog(String.valueOf(String.valueOf(this.getClassName())).concat(" - probleme de fermeture d'1 Statement "));
         }

      }

      return var7;
   }

   public String getListeChampAInserer(Connection c) throws Exception {
      Champ[] listeC = ListeColonneTable.getFromListe(this, c);
      String retour = "(";

      for(int i = 0; i < listeC.length; ++i) {
         if (i < listeC.length - 1) {
            retour = retour + listeC[i].getNomColonne() + ",";
         } else {
            retour = retour + listeC[i].getNomColonne() + ")";
         }
      }

      return retour;
   }

   public String getComandeInsert(Connection c) throws Exception {
      Champ[] listeC = ListeColonneTable.getFromListe(this, c);
      String comande = "insert into " + this.getNomTable() + " " + this.getListeChampAInserer(c) + " values (";
      comande = comande + "'" + CGenUtil.getValeurFieldByMethod(this, listeC[0].getNomColonne()) + "'";

      for(int i = 1; i < listeC.length; ++i) {
         comande = comande + ",";
         Object valeurChamp = CGenUtil.getValeurFieldByMethod(this, listeC[i].getNomColonne());
         if (valeurChamp != null && (!listeC[i].getTypeColonne().contains("char") || valeurChamp.toString().compareTo("") != 0)) {
            String valeurInsert = valeurChamp.toString();
            if (listeC[i].getTypeColonne().compareToIgnoreCase("date") == 0) {
               valeurInsert = "'" + Utilitaire.formatterDatySql((Date)CGenUtil.getValeurFieldByMethod(this, listeC[i].getNomColonne())) + "'";
            }

            if (listeC[i].getTypeColonne().contains("char")) {
               if (valeurInsert != null) {
                  valeurInsert = valeurInsert.replace("'", " ");
               }

               valeurInsert = "'" + valeurInsert + "'";
            }

            if (listeC[i].getTypeColonne().compareToIgnoreCase("timestamp") == 0) {
               valeurInsert = "TO_TIMESTAMP('" + (Timestamp)CGenUtil.getValeurFieldByMethod(this, listeC[i].getNomColonne()) + "','YYYY-MM-DD HH24:MI:SS:FF')";
            }

            comande = comande + valeurInsert;
         } else {
            comande = comande + " null ";
         }
      }

      comande = comande + ")";
      return comande;
   }

   public int executeWithRequete(String requete, Connection cDb) throws Exception {
      Statement stmt = null;

      int var5;
      try {
         stmt = cDb.createStatement();
         int retour = stmt.executeUpdate(requete);
         if (retour == 0) {
            throw new Exception("Erreur modification dans la table");
         }

         var5 = retour;
      } catch (Exception e) {
         e.printStackTrace();
         if (cDb != null) {
            cDb.rollback();
         }

         throw new Exception("Erreur update dans la table " + this.getNomTable() + " message " + e.getMessage());
      } finally {
         try {
            if (stmt != null) {
               stmt.close();
            }
         } catch (SQLException var13) {
            Log.setLog(String.valueOf(String.valueOf(this.getClassName())).concat(" - probleme de fermeture d'1 Statement "));
         }

      }

      return var5;
   }

   public int updateToTable(String nomAttributValeur, String valeur, String nomAttributFiltre, String[] valeurFiltre, Connection cDb) throws Exception {
      String apresSet = nomAttributValeur + "=" + valeur + " where ";
      if (nomAttributFiltre != null && valeurFiltre != null && valeurFiltre.length != 0) {
         apresSet = apresSet + nomAttributFiltre + " in (";

         for(int i = 0; i < valeurFiltre.length; ++i) {
            apresSet = apresSet + "'" + valeurFiltre[i] + "'";
            if (i < valeurFiltre.length - 1) {
               apresSet = apresSet + ",";
            }
         }

         apresSet = apresSet + ")";
         return this.updateToTable(apresSet, cDb);
      } else {
         return this.updateToTable(apresSet + "1<2", cDb);
      }
   }

   public int upDateToTable() {
      UtilDB util = new UtilDB();
      Connection c = null;

      int e1;
      try {
         try {
            c = util.GetConn();
            c.setAutoCommit(false);
            int i = this.updateToTable(c);
            c.commit();
            e1 = i;
            return e1;
         } catch (Exception var16) {
            if (c != null) {
               try {
                  c.rollback();
               } catch (SQLException e1) {
                  e1.printStackTrace();
               }
            }
         }

         int j = 0;
         e1 = j;
      } finally {
         try {
            if (c != null) {
               c.close();
            }

            util.close_connection();
         } catch (Exception var14) {
         }

      }

      return e1;
   }

   private Historique_valeur genereHistorique(ClassMAPTable objet, MapHistorique histo, String idHistoriqueValeur, Connection c) throws Exception {
      Historique_valeur valeur = new Historique_valeur();
      Champ[] champs = ListeColonneTable.getFromListe(objet, c);

      for(int i = 0; i < champs.length; ++i) {
         int temp = i + 1;
         valeur.setValChamp("val" + temp, champs[i].getNomColonne() + ":" + objet.getValInsert(champs[i].getNomColonne()));
      }

      valeur.setIdhisto(histo.getIdHistorique());
      valeur.setRefhisto(objet.getTuppleID());
      valeur.setNom_table(objet.getValInsert("nomTable"));
      valeur.setNom_classe(objet.getClassName());
      valeur.setVal40(this.getMemo());
      valeur.setIpuser(idHistoriqueValeur);
      valeur.construirePK(c);
      return valeur;
   }

   public String getNomTableHistoriqueValeur() {
      return this.nomTableHistoriqueValeur == null ? this.nomTable : this.nomTableHistoriqueValeur;
   }

   public void setNomTableHistoriqueValeur(String nomTableHistoriqueValeur) {
      this.nomTableHistoriqueValeur = nomTableHistoriqueValeur;
   }

   public int updateToTableWithHisto(String refUser, Connection c) throws Exception {
      boolean estOuvert = false;

      int var21;
      try {
         if (c == null) {
            c = (new UtilDB()).GetConn();
            estOuvert = true;
         }

         String temps = refUser;
         if (refUser != null && refUser.contains("/")) {
            String[] g = Utilitaire.split(refUser, "/");
            refUser = g[0];
         }

         String action = "Modification";
         if (this instanceof ClassEtat && this.getActionValidation() != null && !this.getActionValidation().equalsIgnoreCase("")) {
            action = "Validation";
         }

         MapHistorique histo = new MapHistorique(this.getNomTable(), action + " par " + temps, refUser, this.getTuppleID(), c);
         histo.setObjet(this.getClassName());
         ClassMAPTable obj = (ClassMAPTable)Class.forName(this.getClassName()).newInstance();
         if (obj != null) {
            ClassMAPTable[] tabObj = null;
            if (this.getEstHistorise()) {
               obj.setNomTableSelect(this.getNomTableHistoriqueValeur());
               tabObj = (ClassMAPTable[])CGenUtil.rechercher(obj, (String[])null, (String[])null, c, " and " + obj.getAttributIDName() + " = '" + this.getTuppleID() + "'");
            }

            if (tabObj != null && tabObj.length != 0) {
               Historique_valeur valeur = this.genereHistorique(tabObj[0], histo, (String)null, c);
               valeur.insertToTable(c);
               if (this instanceof ClassMere) {
                  ClassMere mere = (ClassMere)this;
                  ClassFille classFille = (ClassFille)Class.forName(mere.getNomClasseFille()).newInstance();
                  ClassFille[] filles = mere.getFille(classFille.getNomTableHistoriqueValeur(), c, "");

                  for(int i = 0; i < filles.length; ++i) {
                     Historique_valeur historiqueFille = this.genereHistorique(filles[i], histo, valeur.getId(), c);
                     historiqueFille.insertToTable(c);
                  }
               }
            }
         }

         var21 = this.updateToTableWithHisto((ClassMAPTable)histo, c);
      } catch (Exception e) {
         e.printStackTrace();
         throw new Exception("ERREUR UPDATE 2" + e.getMessage() + " message erruer " + e.getMessage());
      } finally {
         if (c != null && estOuvert) {
            c.close();
         }

      }

      return var21;
   }

   public int updateToTableWithHisto(String refUser) throws Exception {
      UtilDB util = new UtilDB();
      Connection c = null;

      int var5;
      try {
         c = util.GetConn();
         c.setAutoCommit(false);
         int i = this.updateToTableWithHisto(refUser, c);
         c.commit();
         var5 = i;
      } catch (Exception e) {
         if (c != null) {
            try {
               c.rollback();
            } catch (SQLException e1) {
               e1.printStackTrace();
            }
         }

         throw new Exception("ERREUR Update 1 ".concat(String.valueOf(String.valueOf(e.getMessage()))));
      } finally {
         try {
            if (c != null) {
               c.close();
            }
         } catch (Exception var14) {
         }

      }

      return var5;
   }

   public int insertToTableWithHisto(String refUser) throws Exception {
      try {
         String temps = refUser;
         if (refUser != null && refUser.contains("/")) {
            String[] g = Utilitaire.split(refUser, "/");
            refUser = g[0];
         }

         MapHistorique histo = new MapHistorique(this.getNomTable(), "Insertion par " + temps, refUser, this.getTuppleID());
         int i = this.insertToTable((ClassMAPTable)histo);
         if (this.getEstIndexable()) {
            HistoInsert histoInsert = new HistoInsert(this.getClassName(), "Insertion par " + temps, refUser, this.getTuppleID());
            histoInsert.setRemarque(this.findRemarque());
            histoInsert.insertToTable();
         }

         return i;
      } catch (Exception e) {
         throw e;
      }
   }

   public void saveSynchronisation(boolean isMirroring, Connection c, int retour, String action, String requette) throws Exception {
      PreparedStatement insertHistoSync = null;

      try {
         if (this.isSynchro() && this.isSynchro() & retour == 1 && this.getNomTable().compareTo("REQUETE_A_ENVOYER") != 0) {
            String query = "INSERT INTO REQUETE_A_ENVOYER (ID,ACTION,TABLECONCERNE,REQUETE,DATY,HEURE) VALUES ('RAE00'||getSeqRequeteAEnvoyer(),?,?,?,?,?)";
            insertHistoSync = c.prepareCall(query);
            insertHistoSync.setString(1, action);
            insertHistoSync.setString(2, this.getNomTable());
            insertHistoSync.setString(3, requette);
            insertHistoSync.setDate(4, Utilitaire.dateDuJourSql());
            insertHistoSync.setString(5, Utilitaire.heureCouranteHMS());
            insertHistoSync.executeUpdate();
         }
      } catch (Exception e) {
         c.rollback();
         throw e;
      } finally {
         if (insertHistoSync != null) {
            insertHistoSync.close();
         }

      }

   }

   public int updateToTableDirecte(String req, Connection c) throws Exception {
      boolean estOuvert = false;

      int var6;
      try {
         if (c == null) {
            c = (new UtilDB()).GetConn();
            estOuvert = false;
         }

         Statement s = c.createStatement();
         int valiny = s.executeUpdate(req);
         this.saveSynchronisation(this.isSynchro(), c, valiny, "UPDATE", req);
         var6 = valiny;
      } catch (Exception e) {
         throw e;
      } finally {
         if (c != null && estOuvert) {
            c.close();
         }

      }

      return var6;
   }

   public ClassMAPTable getFK(String attributName, ClassMAPTable classeFK, String nT, Connection c) throws Exception {
      String valAttr = CGenUtil.getValeurInsert(this, attributName);
      classeFK.setTuppleId(valAttr);
      if (nT != null && nT.compareToIgnoreCase("") != 0) {
         classeFK.setNomTable(nT);
      }

      return classeFK.getById(classeFK.getTuppleID(), (String)null, c);
   }

   public String findRemarque(Connection c) throws Exception {
      String remarques = "";

      try {
         Champ[] fields = ListeColonneTable.getFromListe(this, c);

         for(int i = 0; i < fields.length; ++i) {
            if (fields[i].getNomColonne().compareToIgnoreCase("remarque") == 0) {
               remarques = remarques + CGenUtil.getValeurInsert(this, "remarque");
               remarques = remarques + " ";
            } else if (fields[i].getNomColonne().compareToIgnoreCase("libelle") == 0) {
               remarques = remarques + CGenUtil.getValeurInsert(this, "libelle");
               remarques = remarques + " ";
            } else if (fields[i].getNomColonne().compareToIgnoreCase("designation") == 0) {
               remarques = remarques + CGenUtil.getValeurInsert(this, "designation");
               remarques = remarques + " ";
            } else if (fields[i].getNomColonne().compareToIgnoreCase("val") == 0) {
               remarques = remarques + CGenUtil.getValeurInsert(this, "val");
               remarques = remarques + " ";
            } else if (fields[i].getNomColonne().compareToIgnoreCase("explication") == 0) {
               remarques = remarques + CGenUtil.getValeurInsert(this, "explication");
               remarques = remarques + " ";
            } else if (fields[i].getNomColonne().compareToIgnoreCase("numero") == 0) {
               remarques = remarques + CGenUtil.getValeurInsert(this, "numero");
               remarques = remarques + " ";
            }
         }

         return remarques;
      } catch (Exception e) {
         throw e;
      }
   }

   public String findRemarque() throws Exception {
      String remarques = "";

      try {
         Champ[] fields = ListeColonneTable.getFromListe(this, (Connection)null);

         for(int i = 0; i < fields.length; ++i) {
            if (fields[i].getNomColonne().compareToIgnoreCase("remarque") == 0) {
               remarques = remarques + CGenUtil.getValeurInsert(this, "remarque");
               remarques = remarques + " ";
            } else if (fields[i].getNomColonne().compareToIgnoreCase("libelle") == 0) {
               remarques = remarques + CGenUtil.getValeurInsert(this, "libelle");
               remarques = remarques + " ";
            } else if (fields[i].getNomColonne().compareToIgnoreCase("designation") == 0) {
               remarques = remarques + CGenUtil.getValeurInsert(this, "designation");
               remarques = remarques + " ";
            } else if (fields[i].getNomColonne().compareToIgnoreCase("val") == 0) {
               remarques = remarques + CGenUtil.getValeurInsert(this, "val");
               remarques = remarques + " ";
            } else if (fields[i].getNomColonne().compareToIgnoreCase("explication") == 0) {
               remarques = remarques + CGenUtil.getValeurInsert(this, "explication");
               remarques = remarques + " ";
            } else if (fields[i].getNomColonne().compareToIgnoreCase("numero") == 0) {
               remarques = remarques + CGenUtil.getValeurInsert(this, "numero");
               remarques = remarques + " ";
            }
         }

         return remarques;
      } catch (Exception e) {
         throw e;
      }
   }

   public ResultatEtSomme rechercherPage(String[] colInt, String[] valInt, int numPage, String apresWhere, String[] nomColSomme, Connection c, int npp) throws Exception {
      return CGenUtil.rechercherPage(this, colInt, valInt, numPage, apresWhere, nomColSomme, c, npp);
   }

   public ResultatEtSomme rechercherPageGroupe(ClassMAPTable e, String[] groupe, String[] sommeGroupe, String[] colInt, String[] valInt, int numPage, String apresWhere, String[] nomColSomme, String ordre, Connection c, int npp) throws Exception {
      return CGenUtil.rechercherPageGroupe(e, groupe, sommeGroupe, colInt, valInt, numPage, apresWhere, nomColSomme, ordre, c, npp);
   }

   public String rajoutRemarque(Connection c) throws Exception {
      return "";
   }

   public int insertToTableWithHisto(String refUser, Connection c) throws Exception {
      try {
         String temps = refUser;
         if (refUser != null && refUser.contains("/")) {
            String[] g = Utilitaire.split(refUser, "/");
            refUser = g[0];
         }

         MapHistorique histo = new MapHistorique(this.getNomTable(), "Insertion par " + temps, refUser, this.getTuppleID(), c);
         histo.setObjet(this.getClassName());
         int i = this.insertToTable(histo, c);
         if (this.getEstIndexable()) {
            HistoInsert histoInsert = new HistoInsert(this.getClassName(), "Insertion par " + temps, refUser, this.getTuppleID(), c);
            histoInsert.setRemarque(this.findRemarque());
            histoInsert.setRemarque(histoInsert.getRemarque() + " " + this.rajoutRemarque(c));
            histoInsert.insertToTable(c);
         }

         return i;
      } catch (Exception e) {
         e.printStackTrace();
         c.rollback();
         throw e;
      }
   }

   public int updateToTableWithHisto(ClassMAPTable histo, Connection c) throws Exception {
      new UtilDB();

      try {
         histo.insertToTable(c);
         int i = this.updateToTable(c);
         if (this.getEstIndexable()) {
            histo.getClass().getDeclaredMethod("getIdUtilisateur").invoke(histo).toString();
            HistoInsert histoInsert = new HistoInsert();
            histoInsert.setRefObjet(this.getTuppleID());
            HistoInsert[] histotable = (HistoInsert[])CGenUtil.rechercher(histoInsert, (String[])null, (String[])null, c, "");
            if (histotable != null && histotable.length != 0) {
               histotable[0].setRemarque(this.findRemarque());
               histotable[0].updateToTable(c);
            } else {
               System.out.println("HISTORIQUE INSERT DE CETTE OBJECT NULL");
            }
         }

         return i;
      } catch (Exception e) {
         e.printStackTrace();
         throw new Exception("ERREUR Modification table 3 " + e.getMessage());
      }
   }

   public int updateToTableWithHisto(ClassMAPTable histo) throws ErreurDAO {
      UtilDB util = new UtilDB();
      Connection c = null;

      int var19;
      try {
         c = util.GetConn();
         c.setAutoCommit(false);
         histo.insertToTable(c);
         this.updateToTable(c);
         if (this.getEstIndexable()) {
            histo.getClass().getDeclaredMethod("getIdUtilisateur").invoke(histo).toString();
            HistoInsert histoInsert = new HistoInsert();
            histoInsert.setRefObjet(this.getTuppleID());
            HistoInsert[] histotable = (HistoInsert[])CGenUtil.rechercher(histoInsert, (String[])null, (String[])null, c, "");
            if (histotable != null && histotable.length != 0) {
               histotable[0].setRemarque(this.findRemarque());
               histotable[0].updateToTable(c);
            } else {
               System.out.println("HISTORIQUE INSERT DE CETTE OBJECT NULL");
            }
         }

         c.commit();
         int j = 1;
         var19 = j;
      } catch (Exception e) {
         if (c != null) {
            try {
               c.rollback();
            } catch (SQLException e1) {
               e1.printStackTrace();
            }
         }

         throw new ErreurDAO(String.valueOf(String.valueOf((new StringBuffer("ERREUR UPDATE_TABLE ")).append(this.getNomTable()).append(" ").append(e.getMessage()))));
      } finally {
         try {
            if (c != null) {
               c.close();
            }

            util.close_connection();
         } catch (Exception var15) {
         }

      }

      return var19;
   }

   public int insertToTable(ClassMAPTable histo, Connection c) throws Exception {
      try {
         this.insertToTable(c);
         return histo.insertToTable(c);
      } catch (Exception e) {
         if (c != null) {
            c.rollback();
         }

         throw e;
      }
   }

   public int insertToTable(ClassMAPTable histo) throws Exception {
      UtilDB util = new UtilDB();
      Connection c = null;

      int var5;
      try {
         c = util.GetConn();
         c.setAutoCommit(false);
         int i = this.insertToTable(histo, c);
         c.commit();
         var5 = i;
      } catch (Exception e) {
         if (c != null) {
            try {
               c.rollback();
            } catch (SQLException e1) {
               e1.printStackTrace();
               throw new Exception(e.getMessage());
            }
         }

         throw new Exception("ERREUR INSERT_TABLE ".concat(String.valueOf(String.valueOf(e.getMessage()))));
      } finally {
         try {
            if (c != null) {
               c.close();
            }

            util.close_connection();
         } catch (Exception var14) {
         }

      }

      return var5;
   }

   public int insertToTable() throws Exception {
      UtilDB util = new UtilDB();
      Connection c = null;
      int retour = 0;

      int var5;
      try {
         c = util.GetConn();
         c.setAutoCommit(false);
         retour = this.insertToTable(c);
         c.commit();
         var5 = retour;
      } catch (Exception e) {
         if (c != null) {
            try {
               c.rollback();
            } catch (SQLException e1) {
               e1.printStackTrace();
            }
         }

         throw e;
      } finally {
         try {
            if (c != null) {
               c.close();
            }

            util.close_connection();
         } catch (Exception var14) {
         }

      }

      return var5;
   }

   public int insertToTableWithId(Connection cDb) throws Exception {
      String tableName = this.getNomTable();
      PreparedStatement stmt = null;
      Field fld = null;
      String sqlQry = "INSERT INTO " + tableName + " ( ";
      String sqlTmp = " ) VALUES ( ";
      if (this instanceof ClassEtat) {
         ClassEtat temp = (ClassEtat)this;
         if (temp.getIduser() == null || temp.getIduser().compareTo("") == 0) {
            temp.setIduser("0");
         }
      }

      if (this instanceof ClassUser) {
         ClassUser temp = (ClassUser)this;
         if (temp.getIduser() == null || temp.getIduser().compareTo("") == 0) {
            temp.setIduser("0");
         }
      }

      int var35;
      try {
         Field[] fieldlist = ListeColonneTable.getChampBase(this, cDb);

         for(int i = 0; i < fieldlist.length; ++i) {
            fld = fieldlist[i];
            sqlQry = sqlQry + fld.getName() + " ";
            if (fld.getName().compareToIgnoreCase(this.getAttributIDName()) == 0) {
               sqlTmp = sqlTmp + "'" + this.getValInsert(this.getAttributIDName()) + "'";
            } else {
               sqlTmp = sqlTmp + "? ";
            }

            if (i + 1 < fieldlist.length) {
               sqlQry = sqlQry + ", ";
               sqlTmp = sqlTmp + ", ";
            }
         }

         sqlQry = sqlQry + sqlTmp + " ) ";
         stmt = cDb.prepareStatement(sqlQry);
         int indicePrepared = 0;

         for(int i = 1; i < fieldlist.length; ++indicePrepared) {
            fld = fieldlist[i];
            switch (this.getTypeMAPField(fld)) {
               case 0:
                  stmt.setBoolean(indicePrepared + 1, (Boolean)this.getValField(fld));
                  break;
               case 1:
                  stmt.setByte(indicePrepared + 1, (Byte)this.getValField(fld));
                  break;
               case 2:
                  stmt.setShort(indicePrepared + 1, (Short)this.getValField(fld));
                  break;
               case 3:
                  Integer it = (Integer)this.getValField(fld);
                  stmt.setInt(indicePrepared + 1, it);
                  break;
               case 4:
                  Long lo = (Long)this.getValField(fld);
                  stmt.setLong(indicePrepared + 1, lo);
                  break;
               case 5:
                  stmt.setFloat(indicePrepared + 1, (Float)this.getValField(fld));
                  break;
               case 6:
                  stmt.setDouble(indicePrepared + 1, (Double)this.getValField(fld));
               case 7:
               case 8:
               case 9:
               case 11:
               case 12:
               case 13:
               case 14:
               case 15:
               case 16:
               case 17:
               case 18:
               case 19:
               case 20:
               case 22:
               case 23:
               case 24:
               case 25:
               case 26:
               case 27:
               case 28:
               case 29:
               case 30:
               case 31:
               case 32:
               default:
                  break;
               case 10:
                  String valeurString = (String)this.getValField(fld);
                  if (valeurString != null && valeurString.compareTo("") == 0) {
                     valeurString = null;
                  }

                  if (fld.getName().compareToIgnoreCase(this.getAttributIDName()) == 0 && this.getNomSequenceDirecte() != null && this.getNomSequenceDirecte().compareToIgnoreCase("") != 0) {
                     --indicePrepared;
                  } else {
                     stmt.setString(indicePrepared + 1, valeurString == null ? null : valeurString.replace("'", "`"));
                  }
                  break;
               case 21:
                  stmt.setDate(indicePrepared + 1, (Date)this.getValField(fld));
                  break;
               case 33:
                  stmt.setInt(indicePrepared + 1, (Integer)this.getValField(fld));
                  break;
               case 34:
                  stmt.setInt(indicePrepared + 1, (Integer)this.getValField(fld));
                  break;
               case 35:
                  stmt.setTimestamp(indicePrepared + 1, (Timestamp)this.getValField(fld));
            }

            ++i;
         }

         int retour = stmt.executeUpdate();
         if (retour == 0) {
            throw new Exception("Erreur insertion dans la table ");
         }

         int j = 1;
         var35 = j;
      } catch (Exception var23) {
         Exception e = var23;

         try {
            if (cDb != null) {
               cDb.rollback();
            }

            e.printStackTrace();
            throw new Exception("Erreur insertion dans la table " + this.getNomTable() + " " + e.getMessage() + " ref= " + this.getTuppleID());
         } catch (Exception var22) {
            byte i = 0;
            return i;
         }
      } finally {
         try {
            if (stmt != null) {
               stmt.close();
            }
         } catch (SQLException var21) {
            Log.setLog(String.valueOf(String.valueOf(this.getClassName())).concat(" - probleme de fermeture d'1 Statement "));
         }

      }

      return var35;
   }

   public int insertIntoTablePaieEdition(String refUser, Connection cDb, String idpersonnel, String idelementpaie, int mois, int annee, Date datedebut, Date datefin, double gain, double retenue) throws Exception {
      PreparedStatement stmt = null;

      int var17;
      try {
         String sqlQry = "INSERT INTO PAIE_EDITION(ID, IDPERSONNEL , IDELEMENTPAIE, MOIS, ANNEE, GAIN, RETENUE, DATEDEBUT, DATEFIN) VALUES (";
         String sqlTmp = "'ELP'||seq_paie_edition.nextval";
         sqlTmp = sqlTmp + " , ? , ? , ? , ? , ? , ? , ? , ? ";
         sqlQry = sqlQry + sqlTmp + ")";
         stmt = cDb.prepareStatement(sqlQry);
         if (idpersonnel != null && idpersonnel.compareTo("") == 0) {
            idpersonnel = null;
         }

         if (idelementpaie != null && idelementpaie.compareTo("") == 0) {
            idelementpaie = null;
         }

         stmt.setString(1, idpersonnel);
         stmt.setString(2, idelementpaie);
         stmt.setInt(3, mois);
         stmt.setInt(4, annee);
         stmt.setDouble(5, Double.valueOf(gain));
         stmt.setDouble(6, Double.valueOf(retenue));
         stmt.setDate(7, datedebut);
         stmt.setDate(8, datefin);
         int retour = stmt.executeUpdate();
         if (retour == 0) {
            throw new Exception("Erreur insertion dans la table paie_edition");
         }

         var17 = this.insertPaieEditionIntoHistorique(cDb, refUser);
      } catch (Exception var29) {
         try {
            cDb.rollback();
            throw new Exception("Erreur insertion dans la table paie_edition ref= " + this.getTuppleID());
         } catch (Exception var28) {
            byte retour = 0;
            return retour;
         }
      } finally {
         try {
            if (stmt != null) {
               stmt.close();
            }
         } catch (SQLException var27) {
            Log.setLog("paie_edition - probleme de fermeture d'1 Statement ");
         }

      }

      return var17;
   }

   public Object getValeur(String nomChamp) throws Exception {
      return CGenUtil.getValeurFieldByMethod(this, nomChamp);
   }

   public int insertPaieEditionIntoHistorique(Connection cDb, String refUser) throws Exception {
      PreparedStatement stmt = null;

      int var9;
      try {
         String temps = refUser;
         if (refUser != null && refUser.contains("/")) {
            String[] g = Utilitaire.split(refUser, "/");
            refUser = g[0];
         }

         String sqlQry = "INSERT INTO HISTORIQUE(IDHISTORIQUE , DATEHISTORIQUE, HEURE, OBJET, ACTION, IDUTILISATEUR, REFOBJET) VALUES (";
         String sqlTmp = "'ELP'||SEQ_HISTORIQUE.nextval";
         sqlTmp = sqlTmp + " , ? , ? , ? , ? , ? , ? ";
         sqlQry = sqlQry + sqlTmp + ")";
         stmt = cDb.prepareStatement(sqlQry);
         stmt.setDate(1, Utilitaire.dateDuJourSql());
         stmt.setString(2, Utilitaire.heureCourante());
         stmt.setString(3, this.getClassName());
         stmt.setString(4, "Insertion par " + temps);
         stmt.setString(5, refUser);
         stmt.setString(6, this.getTuppleID());
         int retour = stmt.executeUpdate();
         if (retour == 0) {
            throw new Exception("Erreur insertion dans la table historique");
         }

         int j = 1;
         var9 = j;
      } catch (Exception var21) {
         try {
            if (cDb != null) {
               cDb.rollback();
            }

            throw new Exception("Erreur insertion dans la table HISTORIQUE ref= " + this.getTuppleID());
         } catch (Exception var20) {
            byte sqlTmp = 0;
            return sqlTmp;
         }
      } finally {
         try {
            if (stmt != null) {
               stmt.close();
            }
         } catch (SQLException var19) {
            Log.setLog("HISTORIQUE - probleme de fermeture d'1 Statement ");
         }

      }

      return var9;
   }

   public int insertToTable(Connection cDb) throws Exception {
      String tableName = this.getNomTable();
      PreparedStatement stmt = null;
      PreparedStatement insertHistoSync = null;
      Field fld = null;
      String sqlQry = "INSERT INTO " + tableName + " ( ";
      String sqlTmp = " ) VALUES ( ";
      if (this.getTuppleID() == null || this.getTuppleID().compareToIgnoreCase("") == 0 || this.getTuppleID().equalsIgnoreCase("null")) {
         this.construirePK(cDb);
      }

      if (this instanceof ClassEtat || this instanceof ClassUser) {
         ClassEtat temp = (ClassEtat)this;
         if (temp.getIduser() == null || temp.getIduser().compareTo("") == 0) {
            temp.setIduser("0");
         }
      }

      int gson;
      try {
         Field[] fieldlist = ListeColonneTable.getChampBase(this, cDb);

         for(int i = 0; i < fieldlist.length; ++i) {
            fld = fieldlist[i];
            sqlQry = sqlQry + fld.getName() + " ";
            if (fld.getName().compareToIgnoreCase(this.getAttributIDName()) != 0 || this.getNomSequenceDirecte() == null || this.getNomSequenceDirecte().compareToIgnoreCase("") == 0 || this.getTuppleID() != null && this.getTuppleID().compareToIgnoreCase("") != 0) {
               sqlTmp = sqlTmp + "? ";
            } else {
               sqlTmp = sqlTmp + "'" + this.getINDICE_PK() + "'||" + this.getNomSequenceDirecte() + ".nextval";
            }

            if (i + 1 < fieldlist.length) {
               sqlQry = sqlQry + ", ";
               sqlTmp = sqlTmp + ", ";
            }
         }

         String enTete = sqlQry + ") values ( ";
         sqlQry = sqlQry + sqlTmp + " ) ";
         stmt = cDb.prepareStatement(sqlQry);
         int indicePrepared = 0;

         for(int i = 0; i < fieldlist.length; ++indicePrepared) {
            fld = fieldlist[i];
            String valStr = "";
            new Gson();
            this.getValField(fld);
            switch (this.getTypeMAPField(fld)) {
               case 0:
                  stmt.setBoolean(indicePrepared + 1, (Boolean)this.getValField(fld));
                  valStr = "'" + (Boolean)this.getValField(fld) + "'";
                  break;
               case 1:
                  stmt.setByte(indicePrepared + 1, (Byte)this.getValField(fld));
                  valStr = "'" + (Byte)this.getValField(fld) + "'";
                  break;
               case 2:
                  stmt.setShort(indicePrepared + 1, (Short)this.getValField(fld));
                  valStr = "" + (Short)this.getValField(fld) + "";
                  break;
               case 3:
                  Integer it = (Integer)this.getValField(fld);
                  stmt.setInt(indicePrepared + 1, it);
                  valStr = "" + it + "";
                  break;
               case 4:
                  Long lo = (Long)this.getValField(fld);
                  stmt.setLong(indicePrepared + 1, lo);
                  valStr = "" + lo + "";
                  break;
               case 5:
                  stmt.setFloat(indicePrepared + 1, (Float)this.getValField(fld));
                  valStr = "" + (Float)this.getValField(fld) + "";
                  break;
               case 6:
                  stmt.setDouble(indicePrepared + 1, (Double)this.getValField(fld));
                  valStr = "" + (Double)this.getValField(fld) + "";
               case 7:
               case 8:
               case 9:
               case 11:
               case 12:
               case 13:
               case 14:
               case 15:
               case 16:
               case 17:
               case 18:
               case 19:
               case 20:
               case 23:
               case 24:
               case 25:
               case 26:
               case 27:
               case 28:
               case 29:
               case 30:
               case 31:
               case 32:
               default:
                  break;
               case 10:
                  String val = (String)this.getValField(fld);
                  if (val != null && val.compareTo("") == 0) {
                     val = null;
                  } else if (val != null) {
                     val = val.replace("'", "''");
                  }

                  if (fld.getName().compareToIgnoreCase(this.getAttributIDName()) == 0 && this.getNomSequenceDirecte() != null && this.getNomSequenceDirecte().compareToIgnoreCase("") != 0) {
                     --indicePrepared;
                  } else {
                     stmt.setString(indicePrepared + 1, val == null ? null : (String)this.getValField(fld));
                  }

                  valStr = val == null ? "null" : "'" + val + "'";
                  break;
               case 21:
                  stmt.setDate(indicePrepared + 1, (Date)this.getValField(fld));
                  if ((Date)this.getValField(fld) != null) {
                     valStr = "'" + Utilitaire.formatterDatySql((Date)this.getValField(fld)) + "'";
                  } else {
                     valStr = "'null'";
                  }
                  break;
               case 22:
                  stmt.setTime(i + 1, (Time)this.getValField(fld));
                  break;
               case 33:
                  stmt.setInt(indicePrepared + 1, (Integer)this.getValField(fld));
                  valStr = "'" + (Integer)this.getValField(fld) + "'";
                  break;
               case 34:
                  stmt.setInt(indicePrepared + 1, (Integer)this.getValField(fld));
                  break;
               case 35:
                  stmt.setTimestamp(indicePrepared + 1, (Timestamp)this.getValField(fld));
                  if ((Timestamp)this.getValField(fld) != null) {
                     valStr = "TO_TIMESTAMP('" + (Timestamp)this.getValField(fld) + "','YYYY-MM-DD HH24:MI:SS:FF')";
                  } else {
                     valStr = "null";
                  }
            }

            valStr = valStr.compareToIgnoreCase("'null'") == 0 ? null : valStr;
            if (i + 1 < fieldlist.length) {
               enTete = enTete + valStr + ",";
            } else {
               enTete = enTete + valStr;
            }

            ++i;
         }

         if (UtilDB.properties.getProperty("apj.debug") != null && UtilDB.properties.getProperty("apj.debug").equalsIgnoreCase("true")) {
            System.out.println("Requete d'insertion : " + enTete);
         }

         int retour = stmt.executeUpdate();
         if (retour == 0) {
            throw new Exception("Erreur insertion dans la table ");
         }

         enTete = enTete + ")";
         if (this.isSynchro() & retour == 1 && tableName.compareTo("REQUETE_A_ENVOYER") != 0 && tableName.compareToIgnoreCase("HISTORIQUE") != 0) {
            String query = "INSERT INTO REQUETE_A_ENVOYER (ID,ACTION,TABLECONCERNE,REQUETE,DATY,HEURE,SERVEUR) VALUES ('RQ'||getSeqRequeteAEnvoyer(),?,?,?,?,?,null)";
            insertHistoSync = cDb.prepareCall(query);
            insertHistoSync.setString(1, "INSERT");
            insertHistoSync.setString(2, tableName);
            insertHistoSync.setString(3, enTete);
            insertHistoSync.setDate(4, Utilitaire.dateDuJourSql());
            insertHistoSync.setString(5, Utilitaire.heureCourante());
            insertHistoSync.executeUpdate();
         }

         int j = 1;
         gson = j;
      } catch (Exception var27) {
         Exception e = var27;

         try {
            e.printStackTrace();
            if (cDb != null) {
               cDb.rollback();
            }

            throw new Exception("Erreur insertion dans la table " + this.getNomTable() + " " + e.getMessage() + " ref= " + this.getTuppleID());
         } catch (Exception ex) {
            throw ex;
         }
      } finally {
         try {
            if (stmt != null) {
               stmt.close();
            }
         } catch (SQLException var25) {
            Log.setLog(String.valueOf(String.valueOf(this.getClassName())).concat(" - probleme de fermeture d'1 Statement "));
         }

      }

      return gson;
   }

   public void getInfoFromCursor(ResultSet rs) throws ClassMAPTableException {
      try {
         Field[] fieldlist = this.getFieldList();
         int typeClass = 0;

         for(int i = 0; i < fieldlist.length; ++i) {
            Field fld = fieldlist[i];
            this.getTypeMAPField(fld);
            switch (this.getTypeMAPField(fld)) {
               case 0:
                  fld.setBoolean(this, rs.getBoolean(fld.getName()));
                  Log.setLog(String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(this.getClassName())))).append(" - Valeur boolean : ").append(fld.getBoolean(this)))));
                  break;
               case 1:
                  fld.setByte(this, rs.getByte(fld.getName()));
                  Log.setLog(String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(this.getClassName())))).append(" - Valeur byte : ").append(fld.getByte(this)))));
                  break;
               case 2:
                  fld.setShort(this, rs.getShort(fld.getName()));
                  Log.setLog(String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(this.getClassName())))).append(" - Valeur Short : ").append(fld.getShort(this)))));
                  break;
               case 3:
                  fld.setInt(this, rs.getInt(fld.getName()));
                  Log.setLog(String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(this.getClassName())))).append(" - Valeur int : ").append(fld.getInt(this)))));
                  break;
               case 4:
                  fld.setLong(this, rs.getLong(fld.getName()));
                  Log.setLog(String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(this.getClassName())))).append(" - Valeur long : ").append(fld.getLong(this)))));
                  break;
               case 5:
                  fld.setFloat(this, rs.getFloat(fld.getName()));
                  Log.setLog(String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(this.getClassName())))).append(" - Valeur Float : ").append(fld.getFloat(this)))));
                  break;
               case 6:
                  fld.setDouble(this, rs.getDouble(fld.getName()));
                  Log.setLog(String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(this.getClassName())))).append(" - Valeur double : ").append(fld.getDouble(this)))));
               case 7:
               case 8:
               case 9:
               default:
                  break;
               case 10:
                  Log.setLog(String.valueOf(String.valueOf(this.getClassName())).concat(" - TYPE STRING "));
                  fld.set(this, rs.getString(fld.getName()));
                  Log.setLog(String.valueOf(String.valueOf((new StringBuffer(String.valueOf(String.valueOf(this.getClassName())))).append(" - Valeur String : ").append((String)fld.get(this)))));
            }
         }

      } catch (Exception e) {
         throw new ClassMAPTableException(e.getMessage());
      }
   }

   public static int getMaxColonneFactFin(String daty) {
      UtilDB util = new UtilDB();
      Connection c = null;
      PreparedStatement cs = null;
      ResultSet rs = null;

      int var8;
      try {
         String an = Utilitaire.getAnnee(daty);
         Connection var21 = null;
         c = util.GetConn();
         cs = c.prepareStatement(String.valueOf(String.valueOf((new StringBuffer("select * from  seqFact where daty<='31/12/")).append(an).append("' and daty>='01/01/").append(an).append("'"))));
         rs = cs.executeQuery();
         int i = 0;
         if (rs.next()) {
            ++i;
         }

         if (i != 0) {
            int l = new Integer(rs.getString(1));
            var8 = l;
            return var8;
         }

         int k = 0;
         var8 = k;
      } catch (SQLException var19) {
         int j = 0;
         int i = j;
         return i;
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }

            if (cs != null) {
               cs.close();
            }

            if (c != null) {
               c.close();
            }

            util.close_connection();
         } catch (SQLException var18) {
         }

      }

      return var8;
   }

   public static int getMaxColonneFactFinEntite(String daty, String entite) {
      UtilDB util = new UtilDB();
      Connection c = null;
      PreparedStatement cs = null;
      ResultSet rs = null;

      int var9;
      try {
         String an = Utilitaire.getAnnee(daty);
         Connection var22 = null;
         c = util.GetConn();
         cs = c.prepareStatement(String.valueOf(String.valueOf((new StringBuffer("select * from  seqFact where entite='" + entite + "' and daty<='31/12/")).append(an).append("' and daty>='01/01/").append(an).append("'"))));
         rs = cs.executeQuery();
         int i = 0;
         if (rs.next()) {
            ++i;
         }

         if (i != 0) {
            int l = new Integer(rs.getString(1));
            var9 = l;
            return var9;
         }

         int k = 0;
         var9 = k;
      } catch (SQLException var20) {
         int j = 0;
         int i = j;
         return i;
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }

            if (cs != null) {
               cs.close();
            }

            if (c != null) {
               c.close();
            }
         } catch (SQLException var19) {
         }

      }

      return var9;
   }

   public int compareTo(ClassMAPTable c, String nomChamp) throws Exception {
      Object valeurArgument = CGenUtil.getValeurFieldByMethod(c, nomChamp);
      Object valeur = CGenUtil.getValeurFieldByMethod(this, nomChamp);
      if (valeur == null && valeurArgument == null) {
         return 0;
      } else if (valeur != null && valeurArgument == null) {
         return 1;
      } else if (valeur == null && valeurArgument != null) {
         return -1;
      } else if (valeur instanceof String) {
         return ((String)valeur).compareToIgnoreCase((String)valeurArgument);
      } else if (valeur instanceof Number) {
         Double valDouble = ((Number)valeur).doubleValue();
         Double valDoubleArg = ((Number)valeurArgument).doubleValue();
         return (int)(valDouble - valDoubleArg);
      } else {
         return valeur instanceof Date ? Utilitaire.compareDaty((Date)valeur, (Date)valeurArgument) : 0;
      }
   }

   public int getNombreChamp() {
      return this.nombreChamp;
   }

   public void preparePk(String indicePK, String fonct) throws Exception {
      this.setIndicePk(indicePK);
      this.setNomProcedureSequence(fonct);
   }

   public void genererPKInterne() throws Exception {
      String nomMethode = "set" + Utilitaire.convertDebutMajuscule(this.getAttributIDName());
      String[] args = new String[]{this.makePK()};
      Class[] paramT = new Class[]{(new String()).getClass()};
      this.getClass().getMethod(nomMethode, paramT).invoke(this, args);
   }

   public void setValChamp(String nomChamp, Object valeur) throws Exception {
      Field f = this.getFieldByName(nomChamp);
      String nomMethode = "set" + Utilitaire.convertDebutMajuscule(nomChamp);
      Object[] args = new Object[]{valeur};
      Class[] paramT = new Class[]{f.getType()};
      if (f.getType().getName().compareToIgnoreCase("java.lang.String") == 0) {
         if (valeur == null) {
            args[0] = null;
         } else {
            String val = String.valueOf(valeur);
            if (!val.equalsIgnoreCase("null") && !val.trim().isEmpty()) {
               args[0] = val;
            } else {
               args[0] = null;
            }
         }
      } else if (valeur != null && f.getType().getName().compareToIgnoreCase("java.sql.Date") == 0 && valeur instanceof String && ((String)valeur).compareToIgnoreCase("") != 0) {
         args[0] = Date.valueOf(String.valueOf(valeur));
      } else if (f.getType().getName().compareToIgnoreCase("double") == 0 && valeur instanceof String) {
         args[0] = new Double(Utilitaire.stringToDouble(String.valueOf(valeur)));
      } else if (f.getType().getName().compareToIgnoreCase("int") == 0 && valeur instanceof String) {
         if (valeur != null && String.valueOf(valeur).compareToIgnoreCase("") != 0) {
            args[0] = new Integer(String.valueOf(valeur));
         } else {
            args[0] = new Integer(0);
         }
      } else if (f.getType().getName().compareToIgnoreCase("float") == 0 && valeur instanceof String) {
         args[0] = new Float(Utilitaire.stringToFloat(String.valueOf(valeur)));
      } else if (f.getType().getName().compareToIgnoreCase("java.sql.Timestamp") == 0 && valeur instanceof String) {
         args[0] = Utilitaire.convertStringToTimestampHour(String.valueOf(valeur), ":");
      }

      this.getClass().getMethod(nomMethode, paramT).invoke(this, args);
   }

   public void setValChamp(Field f, Object valeur) throws Exception {
      String nomMethode = "set" + Utilitaire.convertDebutMajuscule(f.getName());
      Object[] args = new Object[]{valeur};
      Class[] paramT = new Class[]{f.getType()};
      if (f.getType().getName().compareToIgnoreCase("java.lang.String") == 0) {
      }

      if (f.getType().getName().compareToIgnoreCase("java.sql.Date") == 0 && valeur instanceof String) {
         if (valeur != null && !((String)valeur).equalsIgnoreCase("null")) {
            args[0] = Utilitaire.stringToDate("yyyy-MM-dd", String.valueOf(valeur));
         } else {
            args[0] = null;
         }
      }

      if (f.getType().getName().compareToIgnoreCase("double") == 0 && valeur == null) {
         args[0] = new Double((double)0.0F);
      }

      if (f.getType().getName().compareToIgnoreCase("double") == 0 && valeur instanceof String) {
         if (valeur != null && String.valueOf(valeur).compareToIgnoreCase("") != 0) {
            args[0] = new Double(Utilitaire.stringToDouble(String.valueOf(valeur)));
         } else {
            args[0] = new Double((double)0.0F);
         }
      }

      if (f.getType().getName().compareToIgnoreCase("int") == 0 && valeur == null) {
         args[0] = new Integer(0);
      }

      if (f.getType().getName().compareToIgnoreCase("int") == 0 && valeur instanceof String) {
         if (valeur != null && String.valueOf(valeur).compareToIgnoreCase("") != 0) {
            args[0] = new Integer(String.valueOf(valeur));
         } else {
            args[0] = new Integer(0);
         }
      }

      if (f.getType().getName().compareToIgnoreCase("float") == 0 && valeur == null) {
         args[0] = new Float(0.0F);
      }

      if (f.getType().getName().compareToIgnoreCase("float") == 0 && valeur instanceof String) {
         args[0] = new Float(Utilitaire.stringToFloat(String.valueOf(valeur)));
      }

      if (f.getType().getName().compareToIgnoreCase("java.sql.Timestamp") == 0 && valeur instanceof String) {
         args[0] = Utilitaire.convertStringToTimestampHour(String.valueOf(valeur), ":");
      }

      this.getClass().getMethod(nomMethode, paramT).invoke(this, args);
   }

   public Field getFieldByName(String name) throws Exception {
      Field[] t = this.getFieldList();

      for(int i = 0; i < t.length; ++i) {
         if (t[i].getName().compareTo(name) == 0) {
            return t[i];
         }
      }

      return null;
   }

   public Object getValField(Field f) {
      try {
         String nomMethode = "get" + Utilitaire.convertDebutMajuscule(f.getName());
         Object o = this.getClass().getMethod(nomMethode, (Class[])null).invoke(this, (Object[])null);
         return o;
      } catch (Exception ex) {
         ex.printStackTrace();
         return null;
      }
   }

   public String getValInsert(String nomCol) {
      String o = null;

      try {
         String nomMethode = "get" + Utilitaire.convertDebutMajuscule(nomCol);
         if (this.getClass().getMethod(nomMethode, (Class[])null).invoke(this, (Object[])null) != null) {
            o = this.getClass().getMethod(nomMethode, (Class[])null).invoke(this, (Object[])null).toString();
         }

         return o;
      } catch (Exception ex) {
         ex.printStackTrace();
         return null;
      }
   }

   public Object getValeur(int numColonne) {
      try {
         Object o = this.getValField(this.getFieldList()[numColonne]);
         return o;
      } catch (Exception var3) {
         return null;
      }
   }

   public void setNomTableSelect(String nomTableSelect) {
      this.nomTableSelect = nomTableSelect;
   }

   public String getNomTableSelect() {
      return this.nomTableSelect != null && this.nomTableSelect != "" ? this.nomTableSelect : this.getNomTable();
   }

   public String getNomProcedureSequence() {
      return this.nomProcedureSequence;
   }

   public int getLonguerClePrimaire() {
      return this.longuerClePrimaire;
   }

   public String getINDICE_PK() {
      return this.INDICE_PK;
   }

   public void setINDICE_PK(String INDICE_PK) {
      this.INDICE_PK = INDICE_PK;
   }

   public void setMode(String mode) {
      this.mode = mode;
   }

   public String getMode() {
      return this.mode;
   }

   public void setTYPE_CLASS_MAP_DOUBLE(int type) {
   }

   public void setTYPE_CLASS_MAP_FLOAT(int type) {
   }

   public void setTYPE_CLASS_MAP_BOOLEAN(int type) {
   }

   public void setTYPE_CLASS_MAP_BYTE(int type) {
   }

   public void setTYPE_CLASS_MAP_SHORT(int type) {
   }

   public void setTYPE_CLASS_MAP_INT(int type) {
   }

   public void setTYPE_CLASS_MAP_LONG(int type) {
   }

   public String getColumnlibelle() {
      return this.columnlibelle;
   }

   public void setColumnlibelle(String columnlibelle) {
      this.columnlibelle = columnlibelle;
   }

   public Vector getChamp() {
      return this.champ;
   }

   public void setChamp(Vector champ) {
      this.champ = champ;
   }

   public String getMemo() {
      return this.memo;
   }

   public void setMemo(String memo) {
      this.memo = memo;
   }

   public boolean getEstHistorise() {
      return this.estHistorise;
   }

   public void setEstHistorise(boolean estHistorise) {
      this.estHistorise = estHistorise;
   }

   public String getNomSequenceDirecte() {
      return this.nomSequenceDirecte;
   }

   public void setNomSequenceDirecte(String nomSequenceDirecte) {
      this.nomSequenceDirecte = nomSequenceDirecte;
   }

   public void setNomSequenceDirecte(String nomSequenceDirecte, String indicePK) {
      this.setNomSequenceDirecte(nomSequenceDirecte);
      this.setIndicePk(indicePK);
   }

   public int getNombrepargroupe() {
      return this.nombrepargroupe;
   }

   public void setNombrepargroupe(int nombrepargroupe) {
      this.nombrepargroupe = nombrepargroupe;
   }

   public Class getCls() {
      return this.cls;
   }

   public void setCls(Class cls) {
      this.cls = cls;
   }

   public boolean getGroupee() {
      return this.groupee;
   }

   public void setGroupee(boolean groupee) {
      this.groupee = groupee;
   }

   public void controlerDelete(Connection c) throws Exception {
   }

   public String[] getMotCles() {
      String[] t = new String[1];
      t[0] = this.getAttributIDName();
      return t;
   }

   public String[] getValMotCles() {
      return this.getMotCles();
   }

   public static String toJsonStandard(ClassMAPTable[] mapTables) throws Exception {
      StringBuilder retour = new StringBuilder("[");

      for(int i = 0; i < mapTables.length; ++i) {
         retour.append(mapTables[i].toJson());
         if (i < mapTables.length - 1) {
            retour.append(",");
         }
      }

      retour.append("]");
      return retour.toString();
   }

   public String toJson() throws Exception {
      String retour = "{";
      Champ[] listeChamp = ListeColonneTable.getFromListe(this, (Connection)null);

      for(int i = 0; i < listeChamp.length; ++i) {
         retour = retour + "\"" + listeChamp[i].getNomColonne() + "\":\"" + CGenUtil.getValeurFieldByMethod(this, listeChamp[i].getNomColonne()) + "\"";
         if (i < listeChamp.length - 1) {
            retour = retour + ",";
         }
      }

      retour = retour + "}";
      return retour;
   }

   public static String toJson(ClassMAPTable[] mapTables) throws Exception {
      StringBuilder retour = new StringBuilder("[");

      for(int i = 0; i < mapTables.length; ++i) {
         retour.append("\"").append(mapTables[i].toJson());
         if (i < mapTables.length - 1) {
            retour.append(",");
         }
      }

      retour.append("]");
      return retour.toString();
   }

   public void controleAnnule(Connection c) throws Exception {
   }

   public String getAttrMere() {
      return this.attrMere;
   }

   public void setAttrMere(String attrMere) {
      this.attrMere = attrMere;
   }

   public String getClassMere() {
      return this.classMere;
   }

   public void setClassMere(String classMere) {
      this.classMere = classMere;
   }

   public String getSQLinsert(Connection cDb) throws Exception {
      String ret = null;
      this.setMode("modif");
      String tableName = this.getNomTable();
      Field fld = null;
      if (this.getTuppleID() == null) {
         this.construirePK(cDb);
      }

      String sqlQry = "INSERT INTO " + tableName + " ( ";
      String sqlTmp = " ) VALUES ( ";
      if (this.getTuppleID() == null || this.getTuppleID().compareToIgnoreCase("") == 0 || this.getTuppleID().compareToIgnoreCase("null") == 0) {
         this.construirePK(cDb);
      }

      try {
         Field[] fieldlist = ListeColonneTable.getChampBase(this, cDb);

         for(int i = 0; i < fieldlist.length; ++i) {
            fld = fieldlist[i];
            sqlQry = sqlQry + fld.getName() + " ";
            switch (this.getTypeMAPField(fld)) {
               case 0:
                  sqlTmp = sqlTmp + (Boolean)this.getValField(fld) + " ";
                  break;
               case 1:
                  sqlTmp = sqlTmp + (Byte)this.getValField(fld) + " ";
                  break;
               case 2:
                  sqlTmp = sqlTmp + (Short)this.getValField(fld) + " ";
                  break;
               case 3:
                  Integer it = (Integer)this.getValField(fld);
                  sqlTmp = sqlTmp + it.toString() + " ";
                  break;
               case 4:
                  Long lo = (Long)this.getValField(fld);
                  sqlTmp = sqlTmp + lo.toString() + " ";
                  break;
               case 5:
                  sqlTmp = sqlTmp + ((Float)this.getValField(fld)).toString() + " ";
                  break;
               case 6:
                  sqlTmp = sqlTmp + ((Double)this.getValField(fld)).toString() + " ";
               case 7:
               case 8:
               case 9:
               case 11:
               case 12:
               case 13:
               case 14:
               case 15:
               case 16:
               case 17:
               case 18:
               case 19:
               case 20:
               case 23:
               case 24:
               case 25:
               case 26:
               case 27:
               case 28:
               case 29:
               case 30:
               case 31:
               case 32:
               case 33:
               case 34:
               default:
                  break;
               case 10:
                  String valeurString = (String)this.getValField(fld);
                  sqlTmp = sqlTmp + (valeurString != null && valeurString.compareTo("") != 0 ? "'" + valeurString + "' " : "null ");
                  break;
               case 21:
                  sqlTmp = sqlTmp + "to_date('" + ((Date)this.getValField(fld)).toString() + "','yyyy-mm-dd') ";
                  break;
               case 22:
                  sqlTmp = sqlTmp + "to_date('" + ((Time)this.getValField(fld)).toString() + "','hh24-mi-ss') ";
                  break;
               case 35:
                  sqlTmp = sqlTmp + "to_timestamp('" + ((Timestamp)this.getValField(fld)).toString() + "','yyyy-mm-dd hh24:mi:ss.ff') ";
            }

            if (i + 1 < fieldlist.length) {
               sqlQry = sqlQry + ", ";
               sqlTmp = sqlTmp + ", ";
            }
         }

         sqlQry = sqlQry + sqlTmp + " ) ";
         ret = sqlQry;
      } catch (SQLException ex) {
         throw ex;
      } catch (Exception var14) {
         Exception e = var14;

         try {
            cDb.rollback();
            e.printStackTrace();
            throw new ErreurDAO(String.valueOf(String.valueOf((new StringBuffer("Erreur insertiooooooooooooooooooon dans la table ")).append(this.getNomTable()).append(" ").append(e.getMessage()).append(" ref= ").append(this.getTuppleID()))));
         } catch (Exception ex) {
            ex.printStackTrace();
         }
      }

      return ret;
   }

   public void executeBatchDirecte(String[] req, Statement st, String table, Connection c) throws Exception {
      boolean estOuvert = false;

      try {
         if (c == null) {
            c = (new UtilDB()).GetConn();
            estOuvert = true;
            c.setAutoCommit(false);
         }

         String action = "";
         if (req.length != 0) {
            action = req[0].split(" ")[0];
         }

         for(int i = 0; i < req.length; ++i) {
            req[i].replace("'", "''");
            st.addBatch(req[i]);
            st.addBatch(this.sqlAenvoyer(action, req[i], table));
         }

         st.executeBatch();
         if (c != null && estOuvert) {
            c.commit();
         }
      } catch (Exception e) {
         if (c != null && estOuvert) {
            c.rollback();
         }

         throw e;
      } finally {
         if (c != null && estOuvert) {
            c.close();
         }

      }

   }

   public String sqlAenvoyer(String action, String requete, String table) {
      String sql = null;
      if (this.isSynchro()) {
         sql = "INSERT INTO REQUETE_A_ENVOYER (ID,ACTION,TABLECONCERNE,REQUETE,DATY,HEURE) VALUES ('RAE00'||getSeqRequeteAEnvoyer,'%s','%s','%s',%s,'%s')";
         sql = String.format(sql, action, table, requete.replace("'", "`"), "sysdate", Utilitaire.heureCouranteHMS());
      }

      return sql;
   }

   public int insertUpdateWithHisto(String refuser, String nomcolonne, Connection c) throws Exception {
      int retour = 0;
      int verif = 0;

      try {
         if (c == null) {
            c = (new UtilDB()).GetConn();
            c.setAutoCommit(false);
            verif = 1;
         }

         ClassMAPTable obj = (ClassMAPTable)Class.forName(this.getClassName()).newInstance();
         obj.setNomTable(this.getNomTable());
         if (nomcolonne == null || nomcolonne.compareToIgnoreCase("") == 0) {
            nomcolonne = this.getAttributIDName();
         }

         Object valeurcol = CGenUtil.getValeurFieldByMethod(this, nomcolonne);
         ClassMAPTable[] ls = (ClassMAPTable[])CGenUtil.rechercher(obj, (String[])null, (String[])null, c, " and " + nomcolonne + "='" + valeurcol + "'");
         if (ls != null && ls.length != 0) {
            retour = this.updateToTableWithHisto(refuser, c);
         } else {
            if (this.getTuppleID() == null || this.getTuppleID().compareToIgnoreCase("") == 0) {
               this.construirePK(c);
            }

            retour = this.insertToTableWithHisto(refuser, c);
         }

         if (verif == 1) {
            c.commit();
         }
      } catch (Exception e) {
         if (c != null) {
            c.rollback();
         }

         e.printStackTrace();
         throw new Exception("Erreur insertion update dans la table " + this.getNomTable() + " " + e.getMessage() + " ref= " + this.getTuppleID());
      } finally {
         if (c != null && verif == 1) {
            c.close();
         }

      }

      return retour;
   }

   public void testDelete(Connection c) throws Exception {
      try {
         if (this instanceof ClassEtat) {
            String id = this.getValInsert("id");
            if (Utilitaire.stringToInt(this.getValInsert("etat")) >= ConstanteEtat.getEtatValider()) {
               throw new Exception("IMPOSSIBLE DE SUPPRIMER. OBJET DEJA VISER");
            }
         }

         if (this.getAttrMere() != null && this.getClassMere() != null) {
            ClassMAPTable crt = (ClassMAPTable)Class.forName(this.getClassMere()).newInstance();
            crt.setTuppleId(this.getValInsert(this.getAttrMere()));
            ClassMAPTable[] listeMere = (ClassMAPTable[])CGenUtil.rechercher(crt, (String[])null, (String[])null, c, "");
            if (listeMere.length > 0) {
               listeMere[0].testDelete(c);
            }
         }

      } catch (Exception e) {
         e.printStackTrace();
         throw e;
      }
   }

   public void controleVisa(Connection c) throws Exception {
   }

   public MapUtilisateur[] getAll(Connection c) throws Exception {
      int verif = 0;

      MapUtilisateur[] var4;
      try {
         if (c == null) {
            c = (new UtilDB()).GetConn();
            verif = 1;
         }

         MapUtilisateur[] utilisateurs = (MapUtilisateur[])CGenUtil.rechercher(new MapUtilisateur(), (String[])null, (String[])null, (String)"");
         var4 = utilisateurs;
      } catch (Exception e) {
         throw e;
      } finally {
         if (c != null && verif == 1) {
            c.close();
         }

      }

      return var4;
   }

   public static int getMaxColonneFactFinEntiteProforma(String daty, String entite) {
      UtilDB util = new UtilDB();
      Connection c = null;
      PreparedStatement cs = null;
      ResultSet rs = null;

      int var9;
      try {
         String an = Utilitaire.getAnnee(daty);
         Connection var22 = null;
         c = util.GetConn();
         cs = c.prepareStatement(String.valueOf(String.valueOf((new StringBuffer("select * from  seqFactProforma where entite='" + entite + "' and daty<='31/12/")).append(an).append("' and daty>='01/01/").append(an).append("'"))));
         rs = cs.executeQuery();
         int i = 0;
         if (rs.next()) {
            ++i;
         }

         if (i != 0) {
            int l = new Integer(rs.getString(1));
            var9 = l;
            return var9;
         }

         int k = 0;
         var9 = k;
      } catch (SQLException var20) {
         int j = 0;
         int i = j;
         return i;
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }

            if (cs != null) {
               cs.close();
            }

            if (c != null) {
               c.close();
            }

            util.close_connection();
         } catch (SQLException var19) {
         }

      }

      return var9;
   }

   public static int getMaxColonneFactFinEntiteProforma(String daty, String entite, Connection c) {
      PreparedStatement cs = null;
      ResultSet rs = null;

      int var8;
      try {
         String an = Utilitaire.getAnnee(daty);
         cs = c.prepareStatement(String.valueOf(String.valueOf((new StringBuffer("select * from  seqFactProforma where entite='" + entite + "' and daty<='31/12/")).append(an).append("' and daty>='01/01/").append(an).append("'"))));
         rs = cs.executeQuery();
         int i = 0;
         if (rs.next()) {
            ++i;
         }

         if (i != 0) {
            int l = new Integer(rs.getString(1));
            var8 = l;
            return var8;
         }

         int k = 0;
         var8 = k;
      } catch (SQLException var19) {
         int j = 0;
         int i = j;
         return i;
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }

            if (cs != null) {
               cs.close();
            }
         } catch (SQLException var18) {
         }

      }

      return var8;
   }

   public static int getMaxColonneFactFinEntite(String daty, String entite, Connection c) {
      PreparedStatement cs = null;
      ResultSet rs = null;

      int var8;
      try {
         String an = Utilitaire.getAnnee(daty);
         cs = c.prepareStatement(String.valueOf(String.valueOf((new StringBuffer("select * from  seqFact where entite='" + entite + "' and daty<='31/12/")).append(an).append("' and daty>='01/01/").append(an).append("'"))));
         rs = cs.executeQuery();
         int i = 0;
         if (rs.next()) {
            ++i;
         }

         if (i != 0) {
            int l = new Integer(rs.getString(1));
            var8 = l;
            return var8;
         }

         int k = 0;
         var8 = k;
      } catch (SQLException var19) {
         int j = 0;
         int i = j;
         return i;
      } finally {
         try {
            if (rs != null) {
               rs.close();
            }

            if (cs != null) {
               cs.close();
            }
         } catch (SQLException var18) {
         }

      }

      return var8;
   }

   public String makePKCFinEntite(String daty, String entite, Connection c) {
      int maxSeq = getMaxColonneFactFinEntite(daty, entite, c) + 1;
      String nombre = Utilitaire.completerInt(this.longuerClePrimaire, maxSeq);
      return this.INDICE_PK + nombre;
   }

   public String makePKCFinEntiteProforma(String daty, String entite) {
      int maxSeq = getMaxColonneFactFinEntiteProforma(daty, entite) + 1;
      String nombre = Utilitaire.completerInt(this.longuerClePrimaire, maxSeq);
      return this.INDICE_PK + nombre;
   }

   public Historique_valeur[] getHistoriqueValeurs(String nomTable, Connection c) throws Exception {
      boolean estOuvert = false;

      Historique_valeur[] var6;
      try {
         if (c == null) {
            estOuvert = true;
            c = (new UtilDB()).GetConn();
         }

         Historique_valeur historiqueValeur = new Historique_valeur();
         historiqueValeur.setRefhisto(this.getTuppleID());
         historiqueValeur.setNomTable("HISTORIQUE_VALEUR_LIB");
         if (nomTable != null && nomTable.compareToIgnoreCase("") != 0) {
            historiqueValeur.setNomTable(nomTable);
         }

         Historique_valeur[] retour = (Historique_valeur[])CGenUtil.rechercher(historiqueValeur, (String[])null, (String[])null, c, " ORDER BY dateHistoriquevaleur ASC");
         var6 = retour;
      } catch (Exception e) {
         throw e;
      } finally {
         if (c != null && estOuvert) {
            c.close();
         }

      }

      return var6;
   }

   public Object[] restituerHistorique(String nomTable, Connection c) throws Exception {
      boolean estOuvert = false;

      Object[] var14;
      try {
         if (c == null) {
            estOuvert = true;
            c = (new UtilDB()).GetConn();
         }

         Historique_valeur[] historiqueValeurs = this.getHistoriqueValeurs(nomTable, c);
         ClassMAPTable[] retour = new ClassMAPTable[historiqueValeurs.length];

         for(int i = 0; i < historiqueValeurs.length; ++i) {
            retour[i] = historiqueValeurs[i].toClassMAPtable();
         }

         Object[] temp = Array.newInstance(this.getClass(), retour.length);

         for(int i = 0; i < retour.length; ++i) {
            temp[i] = retour[i];
         }

         var14 = temp;
      } catch (Exception e) {
         throw e;
      } finally {
         if (c != null && estOuvert) {
            c.close();
         }

      }

      return var14;
   }

   public void remplacerChampFormule(ClassMAPTable[] listeConfig) throws Exception {
      Field[] lc = this.getFieldList();

      for(Field f : lc) {
         String valIns = this.getValInsert(f.getName());
         if (valIns != null && valIns.contains("[") && valIns.contains("]")) {
            String valeur = UtilitaireFormule.remplacerRubriqueParChiffre(this, valIns, listeConfig);
            if (valeur != null) {
               CGenUtil.setValChamp(this, f, valeur);
            }
         }
      }

   }

   public String getIdLibelle() {
      return this.getTuppleID();
   }

   public void changerDyn(ClassMAPTable o, String colonne, String newValeur, String oldValeur, Connection c) throws Exception {
      try {
         ClassMAPTable[] data = (ClassMAPTable[])CGenUtil.rechercherPrecis(o, (String[])null, (String[])null, c, "");
         Class<?> clazz = o.getClass();
         Field field = clazz.getDeclaredField(colonne);
         data[0].setNomTable(o.getNomTable());
         CGenUtil.setValChamp(data[0], field, newValeur);
         data[0].updateToTable(c);
      } catch (Exception e) {
         e.printStackTrace();
         throw new Exception("Erreur lors de l'action : " + e.getMessage());
      }
   }

   public void changerDyn(ClassMAPTable o, String colonne, String newValeur, String oldValeur) throws Exception {
      Connection c = null;

      try {
         c = (new UtilDB()).GetConn();
         c.setAutoCommit(false);
         this.changerDyn(o, colonne, newValeur, oldValeur, c);
         c.commit();
      } catch (Exception e) {
         if (c != null) {
            c.rollback();
         }

         throw new Exception("Erreur lors de l'action : " + e.getMessage());
      } finally {
         if (c != null) {
            c.close();
         }

      }

   }

   public void creerNotification(String u, Connection c) throws Exception {
      Notification notif = new Notification();
      notif.setMessage(this.getMessageNotif());
      MapUtilisateur[] users = (MapUtilisateur[])CGenUtil.rechercher(new MapUtilisateur(), (String[])null, (String[])null, c, this.getNotifAWhere() == null ? "" : this.getNotifAWhere());
      notif.creerNotificationMultiple(u, users, c);
   }

   public ClassMAPTable[] dupliquerSansBase(Object[] valeurs, String col) throws Exception {
      try {
         ClassMAPTable[] retour = (ClassMAPTable[])Array.newInstance(this.getClass(), valeurs.length);

         for(int i = 0; i < valeurs.length; ++i) {
            ClassMAPTable classMAPTable = (ClassMAPTable)Class.forName(this.getClassName()).newInstance();
            Field[] listeC = this.getFieldList();

            for(Field f : listeC) {
               CGenUtil.setValChamp(classMAPTable, f, CGenUtil.getValeurFieldByMethod(this, f));
            }

            retour[i] = classMAPTable;
            CGenUtil.setValChamp(retour[i], this.getFieldByName(col), valeurs[i]);
         }

         return retour;
      } catch (Exception e) {
         throw e;
      }
   }

   public void createObjectDupliquerBatch(String u, Connection c, ClassMAPTable[] duplications) throws Exception {
      Statement st = c.createStatement();

      for(int i = 0; i < duplications.length; ++i) {
         duplications[i].createObjectBatch(u, st);
      }

      st.executeBatch();
   }

   public String getGroupeTable() throws Exception {
      String retour = (String)ListeColonneTable.getClasseEtPackage().get(this.getClassName());
      return (retour == null || retour.compareToIgnoreCase("") == 0) && this.getClass().getPackage() != null ? this.getClass().getPackage().getName() : retour;
   }

   public boolean estDansleGroupeTable(String groupeTable) throws Exception {
      String gp = this.getGroupeTable();
      return gp.toLowerCase().contains(groupeTable.toLowerCase());
   }

   public void fichierUploadInsert(String u, Connection c) {
      try {
         String fichierUploadInsertData = this.getFichierUploadInsertData();
         String fichierUploadInsertName = this.getFichierUploadInsertName();
         if (fichierUploadInsertData != null && !fichierUploadInsertData.trim().isEmpty()) {
            String extension = "";
            int posPoint = fichierUploadInsertName.lastIndexOf(46);
            if (posPoint > 0) {
               extension = fichierUploadInsertName.substring(posPoint + 1);
            }

            String nomFichierFinal = fichierUploadInsertName.substring(0, posPoint > 0 ? posPoint : fichierUploadInsertName.length()) + "-" + Utilitaire.heureCourante() + Utilitaire.dateDuJour() + "." + extension;
            nomFichierFinal = nomFichierFinal.replace(":", "").replace("/", "-").replace(" ", "");
            String baseDir = System.getProperty("jboss.server.base.dir");
            if (baseDir == null) {
               baseDir = System.getProperty("catalina.base");
            }

            String path = baseDir + UtilDB.properties.getProperty("apj.upload.path");
            String dossierUpload = path + File.separator + "async" + File.separator + this.getNomTable();
            File dirFile = new File(dossierUpload);
            if (!dirFile.exists()) {
               dirFile.mkdirs();
            }

            String cheminComplet = dossierUpload + File.separator + nomFichierFinal;
            byte[] contenuFichier = Base64.getDecoder().decode(fichierUploadInsertData);
            FileOutputStream fos = new FileOutputStream(cheminComplet);
            fos.write(contenuFichier);
            fos.close();
            UploadPj fichier = new UploadPj("ATTACHER_FICHIER", "GETSEQ_ATTACHER_FICHIER", "FLE", "", nomFichierFinal, this.getTuppleID());
            fichier.construirePK(c);
            fichier.insertToTableWithHisto(u, c);

            try {
               this.setValChamp((String)"image", this.getNomTable() + "/" + nomFichierFinal);
            } catch (Exception var17) {
            }
         }
      } catch (Exception e) {
         System.err.println("Erreur lors de l’enregistrement du fichier uploadé : " + e.getMessage());
      }

   }
}
