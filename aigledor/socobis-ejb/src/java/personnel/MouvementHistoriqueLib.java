package personnel;

import bean.ClassMAPTable;
import java.sql.Date;

/**
 * Entite d'affichage enrichie pour la vue V_MOUVEMENT_HISTORIQUE_LIB.
 * Declare explicitement tous les champs de la vue afin qu'APJ (ClassMAPTable
 * et PageRecherche) puisse inspecter tous les types (y compris datemouvement
 * Date)
 * sans probleme de reflexion lie a l'heritage.
 */
public class MouvementHistoriqueLib extends ClassMAPTable {
    private String id;
    private String idpersonnel;
    private String personnelnom;
    private String idposte;
    private String postelib;
    private String iddepartement;
    private String departementlib;
    private String idmagasin;
    private String magasinlib;
    private Date datemouvement;
    private String statut;
    private String remarque;

    public MouvementHistoriqueLib() {
        this.setNomTable("v_mouvement_historique_lib");
    }

    @Override
    public String getTuppleID() {
        return id;
    }

    @Override
    public String getAttributIDName() {
        return "id";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIdpersonnel() {
        return idpersonnel;
    }

    public void setIdpersonnel(String idpersonnel) {
        this.idpersonnel = idpersonnel;
    }

    public String getPersonnelnom() {
        return personnelnom;
    }

    public void setPersonnelnom(String personnelnom) {
        this.personnelnom = personnelnom;
    }

    public String getIdposte() {
        return idposte;
    }

    public void setIdposte(String idposte) {
        this.idposte = idposte;
    }

    public String getPostelib() {
        return postelib;
    }

    public void setPostelib(String postelib) {
        this.postelib = postelib;
    }

    public String getIddepartement() {
        return iddepartement;
    }

    public void setIddepartement(String iddepartement) {
        this.iddepartement = iddepartement;
    }

    public String getDepartementlib() {
        return departementlib;
    }

    public void setDepartementlib(String departementlib) {
        this.departementlib = departementlib;
    }

    public String getIdmagasin() {
        return idmagasin;
    }

    public void setIdmagasin(String idmagasin) {
        this.idmagasin = idmagasin;
    }

    public String getMagasinlib() {
        return magasinlib;
    }

    public void setMagasinlib(String magasinlib) {
        this.magasinlib = magasinlib;
    }

    public Date getDatemouvement() {
        return datemouvement;
    }

    public void setDatemouvement(Date datemouvement) {
        this.datemouvement = datemouvement;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getRemarque() {
        return remarque;
    }

    public void setRemarque(String remarque) {
        this.remarque = remarque;
    }
}
