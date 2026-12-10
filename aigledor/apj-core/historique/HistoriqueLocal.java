package historique;

import bean.ClassMAPTable;
import bean.ErreurDAO;
import javax.ejb.Local;

@Local
public interface HistoriqueLocal {
   MapHistorique[] findHistorique(String var1, String var2, String var3, String var4, String var5, String var6) throws Exception;

   MapHistorique[] findHistoriquePage(String var1, String var2, String var3, String var4, String var5, String var6, int var7) throws Exception;

   int calculHistoriquePage(String var1, String var2, String var3, String var4, String var5, String var6) throws Exception;

   Objet[] findObjet(String var1, String var2) throws Exception;

   MapRoles[] findRole(String var1);

   String createUtilisateurs(String var1, String var2, String var3, String var4, String var5, String var6, String var7) throws Exception;

   String updateUtilisateurs(String var1, String var2, String var3, String var4, String var5, String var6, String var7, String var8) throws Exception;

   int deleteUtilisateurs(String var1, String var2);

   MapUtilisateur[] findUtilisateurs(String var1, String var2, String var3, String var4, String var5, String var6, String var7) throws Exception;

   String createHistorique(String var1, String var2, String var3, String var4, String var5, String var6);

   String updateHistorique(String var1, String var2, String var3, String var4, String var5, String var6, String var7);

   int deleteHistorique(String var1, String var2);

   String createHistoriqueEtat(String var1, String var2, String var3, String var4);

   String updateHistoriqueEtat(String var1, String var2, String var3, String var4, String var5);

   int deleteHistoriqueEtat(String var1, String var2);

   HistoriqueEtat[] findHistoriqueEtat(String var1, String var2, String var3, String var4, String var5);

   int desactiveUtilisateur(String var1, String var2) throws Exception;

   int activeUtilisateur(String var1, String var2) throws ErreurDAO;

   MapUtilisateur testeValide(String var1, String var2, String var3, String var4) throws Exception;

   int annulerSortie(String var1);

   int testException() throws ErreurDAO;

   int create(ClassMAPTable var1, MapUtilisateur var2) throws Exception;

   int update(ClassMAPTable var1, MapUtilisateur var2) throws Exception;

   int delete(ClassMAPTable var1, MapUtilisateur var2) throws Exception;

   void ejbRemove();
}
