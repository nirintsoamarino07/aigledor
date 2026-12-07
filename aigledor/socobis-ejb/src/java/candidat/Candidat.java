package candidat;

import java.sql.Connection;
import java.sql.Date;
import bean.ClassMAPTable;
import bean.CGenUtil;
import annexe.Poste;
import personnel.Personnel;
import personnel.MouvementHistorique;
import utilitaire.UtilDB;
import utilitaire.Utilitaire;

public class Candidat extends ClassMAPTable {
    private String id;
    private String nom;
    private String telephone;
    private String mail;
    private String adresse;
    private String remarque;
    private String compte;
    private String idposte;
    private double scorequalif;
    private int statut;

    public Candidat() {
        setNomTable("candidat");
        this.statut = 1;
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
        this.preparePk("CAN", "get_seq_candidat");
        this.setId(makePK(c));
    }

    @Override
    public String[] getMotCles() {
        return new String[]{"id", "nom", "telephone", "idposte"};
    }

    @Override
    public String[] getValMotCles() {
        return new String[]{"id", "nom", "telephone", "idposte"};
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

    public String getIdPoste() {
        return idposte;
    }

    public void setIdPoste(String idPoste) {
        this.idposte = idPoste;
    }

    public double getScorequalif() {
        return scorequalif;
    }

    public void setScorequalif(double scorequalif) {
        this.scorequalif = scorequalif;
    }

    public double getScoreQualif() {
        return scorequalif;
    }

    public void setScoreQualif(double scoreQualif) {
        this.scorequalif = scoreQualif;
    }

    public int getStatut() {
        return statut;
    }

    public void setStatut(int statut) {
        this.statut = statut;
    }

    /**
     * Embauche le candidat :
     * 1. Verifie si scoreQualif >= qualif_min du poste choisi
     * 2. Si oui : insertion dans personnel avec date_embauche par defaut (date du jour + 7 jours),
     *    ajout d'un mouvement historique (EMBAUCHE) et statut candidat passe a 11
     * 3. Si non : levee d'exception indiquant que le candidat n'a pas le score requis
     */
    public Personnel embaucher(String user, Connection c) throws Exception {
        boolean estOuvert = false;
        try {
            if (c == null) {
                estOuvert = true;
                c = new UtilDB().GetConn();
                c.setAutoCommit(false);
            }

            if (this.getId() == null || this.getId().trim().isEmpty()) {
                throw new Exception("Identifiant du candidat invalide.");
            }

            // Charger les informations completes du candidat
            Candidat[] candidats = (Candidat[]) CGenUtil.rechercher(
                new Candidat(), null, null, c, " and id = '" + this.getId().replace("'", "''") + "'"
            );
            if (candidats == null || candidats.length == 0) {
                throw new Exception("Candidat introuvable : " + this.getId());
            }
            Candidat cnd = candidats[0];

            if (cnd.getStatut() == 11) {
                throw new Exception("Ce candidat a deja ete embauche.");
            }

            if (cnd.getIdposte() == null || cnd.getIdposte().trim().isEmpty()) {
                throw new Exception("Le candidat n'a aucun poste attribue.");
            }

            // Recuperer le poste pour verifier qualif_min
            Poste p = new Poste();
            Poste[] postes = (Poste[]) CGenUtil.rechercher(
                p, null, null, c, " and id = '" + cnd.getIdposte().replace("'", "''") + "'"
            );
            if (postes == null || postes.length == 0) {
                throw new Exception("Poste introuvable : " + cnd.getIdposte());
            }
            Poste poste = postes[0];

            // Verification de la qualification
            if (cnd.getScorequalif() < poste.getQualif_min()) {
                throw new Exception("Le candidat n'a pas le score requis (Score: " 
                    + cnd.getScorequalif() + ", Minimum requis: " + poste.getQualif_min() + ").");
            }

            long future = System.currentTimeMillis() + (86400L * 7L * 1000L);
            Date nextweek = new Date(future);

            Personnel pers = new Personnel();
            pers.setNom(cnd.getNom());
            pers.setTelephone(cnd.getTelephone());
            pers.setMail(cnd.getMail());
            pers.setAdresse(cnd.getAdresse());
            pers.setRemarque(cnd.getRemarque());
            pers.setCompte(cnd.getCompte());
            pers.setDate_embauche(nextweek);
            pers.construirePK(c);
            pers.insertToTable(c);

            // 2. Historique de mouvement de l'embauche avec le poste choisi
            MouvementHistorique mvt = new MouvementHistorique();
            mvt.setIdpersonnel(pers.getId());
            mvt.setIdposte(cnd.getIdposte());
            mvt.setDatemouvement(nextweek);
            mvt.setStatut("EMBAUCHE");
            mvt.setRemarque("Embauche candidat " + cnd.getId() + (cnd.getNom() != null ? " (" + cnd.getNom() + ")" : ""));
            mvt.construirePK(c);
            mvt.insertToTable(c);

            // 3. Mise a jour du statut du candidat a 11
            cnd.setStatut(11);
            cnd.updateToTable(c);

            if (estOuvert) {
                c.commit();
            }

            return pers;
        } catch (Exception e) {
            if (estOuvert && c != null) {
                try {
                    c.rollback();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (estOuvert && c != null) {
                try {
                    c.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
}
