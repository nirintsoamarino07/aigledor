package personnel;

import bean.ClassMAPTable;
import java.sql.Connection;
import java.sql.Date;

/**
 * Entite de mapping pour la table MOUVEMENT_HISTORIQUE.
 * Les noms des getters/setters suivent exactement les noms de colonnes SQL (minuscules)
 * car APJ (apj-core.jar) utilise la reflexion Java sur les getters pour construire
 * les champs du formulaire et le mapping ORM.
 */
public class MouvementHistorique extends ClassMAPTable {
    private String id;
    private String idpersonnel;
    private String idposte;
    private String iddepartement;
    private String idmagasin;
    private Date datemouvement;
    private String statut;
    private String remarque;

    public MouvementHistorique() {
        this.setNomTable("mouvement_historique");
    }

    @Override
    public String getTuppleID() {
        return id;
    }

    @Override
    public String getAttributIDName() {
        return "id";
    }

    @Override
    public void construirePK(Connection c) throws Exception {
        this.preparePk("MVT", "get_seq_mouvement_historique");
        this.setId(makePK(c));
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

    public String getIdposte() {
        return idposte;
    }

    public void setIdposte(String idposte) {
        this.idposte = idposte;
    }

    public String getIddepartement() {
        return iddepartement;
    }

    public void setIddepartement(String iddepartement) {
        this.iddepartement = iddepartement;
    }

    public String getIdmagasin() {
        return idmagasin;
    }

    public void setIdmagasin(String idmagasin) {
        this.idmagasin = idmagasin;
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
