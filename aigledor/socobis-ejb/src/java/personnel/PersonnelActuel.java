package personnel;

import bean.ClassMAPTable;
import java.sql.Date;

/**
 * Entite d'affichage de la situation actuelle du personnel.
 * Mappe sur la vue V_PERSONNEL_ACTUEL.
 * Les noms des getters suivent exactement les noms de colonnes SQL de la vue.
 */
public class PersonnelActuel extends ClassMAPTable {
    private String id;
    private String nom;
    private String telephone;
    private String mail;
    private String adresse;
    private String idmouvement;
    private String idposte;
    private String postelib;
    private String iddepartement;
    private String departementlib;
    private String idmagasin;
    private String magasinlib;
    private Date datederniermouvement;
    private String statut;
    private Date dateembauche;

    public PersonnelActuel() {
        this.setNomTable("v_personnel_actuel");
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

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getIdmouvement() {
        return idmouvement;
    }

    public void setIdmouvement(String idmouvement) {
        this.idmouvement = idmouvement;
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

    public Date getDatederniermouvement() {
        return datederniermouvement;
    }

    public void setDatederniermouvement(Date datederniermouvement) {
        this.datederniermouvement = datederniermouvement;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Date getDateembauche() {
        return dateembauche;
    }

    public void setDateembauche(Date dateembauche) {
        this.dateembauche = dateembauche;
    }
}
