package candidat;

import bean.ClassMAPTable;

public class CandidatLib extends ClassMAPTable {
    private String id;
    private String nom;
    private String telephone;
    private String mail;
    private String adresse;
    private String remarque;
    private String compte;
    private String idposte;
    private String postelib;
    private double scorequalif;
    private int statut;
    private double postequalifmin;
    private String statutlib;

    public CandidatLib() {
        setNomTable("v_candidat_lib");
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
    public String[] getMotCles() {
        return new String[]{"id", "nom", "telephone", "postelib"};
    }

    @Override
    public String[] getValMotCles() {
        return new String[]{"id", "nom", "telephone", "postelib"};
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

    public String getRemarque() {
        return remarque;
    }

    public void setRemarque(String remarque) {
        this.remarque = remarque;
    }

    public String getCompte() {
        return compte;
    }

    public void setCompte(String compte) {
        this.compte = compte;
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

    public double getScorequalif() {
        return scorequalif;
    }

    public void setScorequalif(double scorequalif) {
        this.scorequalif = scorequalif;
    }

    public int getStatut() {
        return statut;
    }

    public void setStatut(int statut) {
        this.statut = statut;
    }

    public double getPostequalifmin() {
        return postequalifmin;
    }

    public void setPostequalifmin(double postequalifmin) {
        this.postequalifmin = postequalifmin;
    }

    public String getStatutlib() {
        return statutlib;
    }

    public void setStatutlib(String statutlib) {
        this.statutlib = statutlib;
    }
}
