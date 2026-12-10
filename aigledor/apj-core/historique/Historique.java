package historique;

import bean.ClassMAPTable;
import bean.ErreurDAO;
import java.rmi.RemoteException;
import javax.ejb.EJBObject;

public interface Historique extends EJBObject {
   MapHistorique[] findHistorique(String var1, String var2, String var3, String var4, String var5, String var6) throws Exception, RemoteException;

   MapHistorique[] findHistoriquePage(String var1, String var2, String var3, String var4, String var5, String var6, int var7) throws Exception, RemoteException;

   int calculHistoriquePage(String var1, String var2, String var3, String var4, String var5, String var6) throws Exception, RemoteException;

   Objet[] findObjet(String var1, String var2) throws Exception, RemoteException;

   MapRoles[] findRole(String var1) throws RemoteException;

   int deleteUtilisateurs(String var1, String var2) throws RemoteException;

   String createHistorique(String var1, String var2, String var3, String var4, String var5, String var6) throws RemoteException;

   String updateHistorique(String var1, String var2, String var3, String var4, String var5, String var6, String var7) throws RemoteException;

   int deleteHistorique(String var1, String var2) throws RemoteException;

   String createHistoriqueEtat(String var1, String var2, String var3, String var4) throws RemoteException;

   String updateHistoriqueEtat(String var1, String var2, String var3, String var4, String var5) throws RemoteException;

   int deleteHistoriqueEtat(String var1, String var2) throws RemoteException;

   HistoriqueEtat[] findHistoriqueEtat(String var1, String var2, String var3, String var4, String var5) throws RemoteException;

   int desactiveUtilisateur(String var1, String var2) throws Exception, RemoteException;

   int activeUtilisateur(String var1, String var2) throws ErreurDAO, RemoteException;

   MapUtilisateur testeValide(String var1, String var2) throws Exception, RemoteException;

   int annulerSortie(String var1) throws RemoteException;

   int testException() throws ErreurDAO, RemoteException;

   int create(ClassMAPTable var1, MapUtilisateur var2) throws Exception, RemoteException;

   int update(ClassMAPTable var1, MapUtilisateur var2) throws Exception, RemoteException;

   int delete(ClassMAPTable var1, MapUtilisateur var2) throws Exception, RemoteException;

   String createUtilisateurs(String var1, String var2, String var3, String var4, String var5, String var6, String var7) throws Exception, RemoteException;

   String updateUtilisateurs(String var1, String var2, String var3, String var4, String var5, String var6, String var7, String var8) throws Exception, RemoteException;

   MapUtilisateur[] findUtilisateurs(String var1, String var2, String var3, String var4, String var5, String var6, String var7) throws Exception, RemoteException;
}
