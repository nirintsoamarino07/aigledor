package historique;

import bean.CGenUtil;
import bean.ClassMAPTable;
import bean.ErreurDAO;
import java.sql.Connection;
import javax.ejb.CreateException;
import javax.ejb.SessionBean;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import mg.cnaps.utilisateur.CNAPSUser;
import utilitaire.UtilDB;
import utilitaire.Utilitaire;

@Stateless
public class HistoriqueBean implements HistoriqueRemote, HistoriqueLocal, SessionBean {
   SessionContext sessionContext;

   public void ejbCreate() throws CreateException {
   }

   public void ejbRemove() {
   }

   public void ejbActivate() {
   }

   public void ejbPassivate() {
   }

   public void setSessionContext(SessionContext sessionContext) {
      this.sessionContext = sessionContext;
   }

   public MapHistorique[] findHistorique(String refuser, String refObjet, String objet, String action, String daty1, String daty2) throws Exception {
      try {
         HistoriqueUtil hu = new HistoriqueUtil();
         int[] a = new int[]{4, 5, 6, 7};
         String[] val = new String[a.length];
         val[3] = new String(refObjet);
         val[0] = new String(objet);
         val[1] = new String(action);
         val[2] = new String(refuser);
         if (daty1.compareTo("") == 0 & daty2.compareTo("") == 0) {
            return (MapHistorique[])hu.rechercher(a, val, " order by idHistorique desc");
         } else if (daty1.compareTo("") > 0 & daty2.compareTo("") == 0) {
            return (MapHistorique[])hu.rechercher(a, val, " and datehistorique>='" + daty1 + "' order by idHistorique desc");
         } else if (daty1.compareTo("") == 0 & daty2.compareTo("") > 0) {
            return (MapHistorique[])hu.rechercher(a, val, " and datehistorique<='" + daty2 + "' order by idHistorique desc");
         } else {
            return daty1.compareTo("") != 0 & daty2.compareTo("") != 0 ? (MapHistorique[])((MapHistorique[])hu.rechercher(a, val, " and datehistorique>='" + daty1 + "' and datehistorique<='" + daty2 + "'  order by idHistorique desc")) : null;
         }
      } catch (Exception ex) {
         throw new Exception(ex.getMessage());
      }
   }

   public MapHistorique[] findHistoriquePage(String refuser, String refObjet, String objet, String action, String daty1, String daty2, int numPage) throws Exception {
      try {
         HistoriqueUtil hu = new HistoriqueUtil();
         int[] a = new int[]{4, 5, 6, 7};
         String[] val = new String[a.length];
         val[3] = new String(refObjet);
         val[0] = new String(objet);
         val[1] = new String(action);
         val[2] = new String(refuser);
         if (daty1.compareTo("") == 0 & daty2.compareTo("") == 0) {
            return (MapHistorique[])hu.rechercher(a, val, " order by idHistorique desc", numPage);
         } else if (daty1.compareTo("") > 0 & daty2.compareTo("") == 0) {
            return (MapHistorique[])hu.rechercher(a, val, " and datehistorique>='" + daty1 + "' order by idHistorique desc", numPage);
         } else if (daty1.compareTo("") == 0 & daty2.compareTo("") > 0) {
            return (MapHistorique[])hu.rechercher(a, val, " and datehistorique<='" + daty2 + "' order by idHistorique desc", numPage);
         } else {
            return daty1.compareTo("") != 0 & daty2.compareTo("") != 0 ? (MapHistorique[])((MapHistorique[])hu.rechercher(a, val, " and datehistorique>='" + daty1 + "' and datehistorique<='" + daty2 + "'  order by idHistorique desc", numPage)) : null;
         }
      } catch (Exception ex) {
         throw new Exception(ex.getMessage());
      }
   }

   public int calculHistoriquePage(String refuser, String refObjet, String objet, String action, String daty1, String daty2) throws Exception {
      try {
         HistoriqueUtil hu = new HistoriqueUtil();
         int[] a = new int[]{4, 5, 6, 7};
         String[] val = new String[a.length];
         val[3] = new String(refObjet);
         val[0] = new String(objet);
         val[1] = new String(action);
         val[2] = new String(refuser);
         if (daty1.compareTo("") == 0 & daty2.compareTo("") == 0) {
            return hu.calculNombreLigne(a, val, " order by idHistorique desc");
         } else if (daty1.compareTo("") > 0 & daty2.compareTo("") == 0) {
            return hu.calculNombreLigne(a, val, " and datehistorique>='" + daty1 + "' order by idHistorique desc");
         } else if (daty1.compareTo("") == 0 & daty2.compareTo("") > 0) {
            return hu.calculNombreLigne(a, val, " and datehistorique<='" + daty2 + "' order by idHistorique desc");
         } else {
            return daty1.compareTo("") != 0 & daty2.compareTo("") != 0 ? hu.calculNombreLigne(a, val, " and datehistorique>='" + daty1 + "' and datehistorique<='" + daty2 + "'  order by idHistorique desc") : 0;
         }
      } catch (Exception ex) {
         throw new Exception(ex.getMessage());
      }
   }

   public Objet[] findObjet(String obj, String des) throws Exception {
      try {
         ObjetUtil ou = new ObjetUtil();
         int[] a = new int[]{1, 2};
         String[] val = new String[a.length];
         val[0] = obj;
         val[1] = des;
         return (Objet[])ou.rechercher(a, val);
      } catch (CreateException ex) {
         throw new Exception(ex.getMessage());
      }
   }

   public MapRoles[] findRole(String rol) {
      return (MapRoles[])(new RoleUtil()).rechercher(1, rol);
   }

   public String createUtilisateurs(String loginuser, String pwduser, String nomuser, String adruser, String teluser, String idrole, String refUser) throws Exception {
      Connection c = null;

      String var16;
      try {
         c = (new UtilDB()).GetConn();
         c.setAutoCommit(false);
         MapUtilisateur[] uT = this.findUtilisateurs("%", loginuser, "%", "%", "%", "%", "%");
         if (uT.length > 0) {
            throw new Exception("Login dejaï¿½ utilise!");
         }

         String passCrypt = null;
         int niveau = (int)Math.round(Math.random() * (double)10.0F);
         int sens = (int)Math.round(Math.random());
         if (niveau == 0) {
            niveau = -5;
         }

         if (sens == 0) {
            passCrypt = Utilitaire.cryptWord(pwduser.toLowerCase(), niveau, true);
         } else {
            passCrypt = Utilitaire.cryptWord(pwduser.toLowerCase(), niveau, false);
         }

         MapUtilisateur u = new MapUtilisateur(loginuser, passCrypt, nomuser, adruser, teluser, idrole);
         u.insertToTableWithHisto(refUser, c);
         CNAPSUser cnapsUser = new CNAPSUser(idrole, "1", "1", "1", loginuser, "1", u.getTuppleID());
         cnapsUser.insertToTableWithHisto(refUser, c);
         ParamCrypt pc = new ParamCrypt(niveau, sens, u.getTuppleID());
         pc.insertToTable(c);
         c.commit();
         var16 = u.getTuppleID();
      } catch (CreateException ex) {
         ex.printStackTrace();
         c.rollback();
         throw new Exception(ex.getMessage());
      } finally {
         if (c != null) {
            c.close();
         }

      }

      return var16;
   }

   public String updateUtilisateurs(String iduser, String loginuser, String pwduser, String nomuser, String adruser, String teluser, String idrole, String refUser) throws Exception {
      try {
         ParamCrypt[] pc = (ParamCrypt[])(new ParamCryptUtil()).rechercher(4, iduser);
         if (pc.length == 0) {
            throw new Exception("Pas de cryptage associe");
         } else {
            String passCrypt = Utilitaire.cryptWord(pwduser, pc[0].getNiveau(), pc[0].getCroissante());
            MapUtilisateur u = new MapUtilisateur(iduser, loginuser, passCrypt, nomuser, adruser, teluser, idrole);
            MapHistorique h = new MapHistorique("Utilisateurs", "update", refUser, u.getTuppleID());
            u.updateToTableWithHisto(h);
            return u.getTuppleID();
         }
      } catch (Exception ex) {
         throw new Exception(ex.getMessage());
      }
   }

   public int deleteUtilisateurs(String iduser, String refUser) {
      return 0;
   }

   public MapUtilisateur[] findUtilisateurs(String refuser, String loginuser, String pwduser, String nomuser, String adruser, String teluser, String idrole) throws Exception {
      try {
         MapUtilisateur mapUtilisateur = new MapUtilisateur();
         mapUtilisateur.setNomTable("utilisateur");
         mapUtilisateur.setLoginuser(loginuser);
         return (MapUtilisateur[])CGenUtil.rechercher(mapUtilisateur, (String[])null, (String[])null, (String)"");
      } catch (Exception ex) {
         throw new Exception(ex.getMessage());
      }
   }

   public String createHistorique(String dateHistorique, String heure, String objet, String action, String refuser, String refObjet) {
      return null;
   }

   public String updateHistorique(String idHistorique, String dateHistorique, String heure, String objet, String action, String refuser, String refObjet) {
      return null;
   }

   public int deleteHistorique(String idHistorique, String refUser) {
      return 0;
   }

   public String createHistoriqueEtat(String idMere, String idUser, String idEtat, String dateModification) {
      return null;
   }

   public String updateHistoriqueEtat(String idHistoriqueEtat, String idMere, String idUser, String idEtat, String dateModification) {
      return null;
   }

   public int deleteHistoriqueEtat(String idHistoriqueEtat, String refUser) {
      return 0;
   }

   public HistoriqueEtat[] findHistoriqueEtat(String idHistoriqueEtat, String idMere, String idUser, String idEtat, String dateModification) {
      return null;
   }

   public int desactiveUtilisateur(String ref, String refUser) throws Exception {
      try {
         AnnulationUtilisateur au = new AnnulationUtilisateur(ref);
         MapHistorique h = new MapHistorique("Utilisateurs", "annule", refUser, ref);
         au.insertToTable(h);
         return 1;
      } catch (ErreurDAO ex) {
         throw new ErreurDAO(ex.getMessage());
      }
   }

   public int activeUtilisateur(String ref, String refUser) throws ErreurDAO {
      try {
         AnnulationUtilisateur[] au = (AnnulationUtilisateur[])(new AnnulationUtilisateurUtil()).rechercher(2, ref);
         MapHistorique h = new MapHistorique("Utilisateurs", "active", refUser, ref);

         for(int i = 0; i < au.length; ++i) {
            au[i].deleteToTable(h);
         }

         return 1;
      } catch (ErreurDAO ex) {
         throw new ErreurDAO(ex.getMessage());
      }
   }

   public MapUtilisateur testeValide(String user, String pass) throws Exception {
      try {
         UtilisateurUtil uI = new UtilisateurUtil();
         return uI.testeValide(user, pass);
      } catch (Exception ex) {
         ex.printStackTrace();
         throw new Exception(ex.getMessage());
      }
   }

   public int annulerSortie(String idSortie) {
      return 0;
   }

   public int testException() throws ErreurDAO {
      HistoriqueUtil hl = new HistoriqueUtil();

      try {
         hl.testException();
         return 0;
      } catch (Exception ex) {
         throw new ErreurDAO(ex.getMessage());
      }
   }

   public int create(ClassMAPTable value1, MapUtilisateur value2) throws Exception {
      return 0;
   }

   public int update(ClassMAPTable value1, MapUtilisateur value2) throws Exception {
      return 0;
   }

   public int delete(ClassMAPTable value1, MapUtilisateur value2) throws Exception {
      return 0;
   }

   public MapUtilisateur testeValide(String user, String pass, String interim, String service) throws Exception {
      throw new UnsupportedOperationException("Unimplemented method 'testeValide'");
   }
}
