package vente;

import bean.CGenUtil;
import bean.ClassMAPTable;
import utilitaire.UtilDB;

import java.sql.Connection;
import java.sql.Date;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CaHebdomadaire extends ClassMAPTable {
    private Date dateDebutSemaine;
    private Date dateFinSemaine;
    private int annee;
    private int mois;
    private int numSemaine;
    private int anneeIso;
    private String semaine;
    private double montant;
    private  double nombreventes;
    public static final String[] NOMS_MOIS = {
        "Janvier", "F\u00E9vrier", "Mars", "Avril", "Mai", "Juin",
        "Juillet", "Ao\u00FBt", "Septembre", "Octobre", "Novembre", "D\u00E9cembre"
    };
    
    public CaHebdomadaire() {
        this.setNomTable("CA_EBDOMADAIRE");
    }

    @Override
    public String getAttributIDName() { return ""; }

    @Override
    public String getTuppleID() { return ""; }

    public Date getDateDebutSemaine() { return dateDebutSemaine; }
    public void setDateDebutSemaine(Date dateDebutSemaine) { this.dateDebutSemaine = dateDebutSemaine; }

    public Date getDateFinSemaine() { return dateFinSemaine; }
    public void setDateFinSemaine(Date dateFinSemaine) { this.dateFinSemaine = dateFinSemaine; }

    public int getAnnee() { return annee; }
    public void setAnnee(int annee) { this.annee = annee; this.anneeIso = annee; }

    public int getMois() { return mois; }
    public void setMois(int mois) { this.mois = mois; }

    public int getAnneeIso() { return anneeIso; }
    public void setAnneeIso(int anneeIso) {
        this.anneeIso = anneeIso;
        if (this.annee == 0) this.annee = anneeIso;
    }

    public int getNumSemaine() { return numSemaine; }
    public void setNumSemaine(int numSemaine) { this.numSemaine = numSemaine; }

    public String getSemaine() { return semaine; }
    public void setSemaine(String semaine) { this.semaine = semaine; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }

    public double getNombreVentes() { return nombreventes; }
    public void setNombreVentes(double nombreventes) { this.nombreventes = nombreventes; }

    public static class SemaineData {
        private int numSemaine;      
        private String codeSemaine;  
        private LocalDate dateDebut; 
        private LocalDate dateFin;   
        private double montant;   
        private double nombreVentes;

        public SemaineData(int numSemaine, String codeSemaine, LocalDate dateDebut, LocalDate dateFin, double montant) {
            this.numSemaine = numSemaine;
            this.codeSemaine = codeSemaine;
            this.dateDebut = dateDebut;
            this.dateFin = dateFin;
            this.montant = montant;
        }

        public int getNumSemaine() { return numSemaine; }
        public void setNumSemaine(int numSemaine) { this.numSemaine = numSemaine; }

        public String getCodeSemaine() { return codeSemaine; }
        public void setCodeSemaine(String codeSemaine) { this.codeSemaine = codeSemaine; }

        public LocalDate getDateDebut() { return dateDebut; }
        public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

        public LocalDate getDateFin() { return dateFin; }
        public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

        public double getMontant() { return montant; }
        public void setMontant(double montant) { this.montant = montant; }

        public double getNombreVentes() { return nombreVentes; }
        public void setNombreVentes(double nombreVentes) { this.nombreVentes = nombreVentes; }

        public String getDateDebutFormatee() { return formaterDateAvecJour(dateDebut); }
        public String getDateFinFormatee() { return formaterDateAvecJour(dateFin); }
        public String getMontantFormate() { return formaterMontant(montant, nombreVentes); }
    }

    public static class MoisData {
        private int annee;
        private int mois;
        private String nomMois;              
        private List<SemaineData> listeSemaines;
        private double totalCA;             
        private  double totalGlobal;
        private double moyenneHebdomadaire; 

        public MoisData(int annee, int mois, String nomMois, List<SemaineData> listeSemaines) {
            this.annee = annee;
            this.mois = mois;
            this.nomMois = nomMois;
            this.listeSemaines = listeSemaines;
            calculerIndicateurs();
        }

        public void calculerIndicateurs() {
            totalCA = 0.0;
            totalGlobal = 0;
            for (SemaineData semaine : listeSemaines) {
                totalCA += semaine.getMontant();
            }
            if(listeSemaines.isEmpty()){
                totalCA = 0;
            }
            else{
                moyenneHebdomadaire = totalCA / listeSemaines.size();
            }
        }
    
        public int getAnnee() { return annee; }
        public int getMois() { return mois; }
        public String getNomMois() { return nomMois; }
        public List<SemaineData> getListeSemaines() { return listeSemaines; }
        public double getTotalCA() { return totalCA; }
        public double getMoyenneHebdomadaire() { return moyenneHebdomadaire; }
    }

    // fonction decoupage du mois en semaines
    public static List<SemaineData> genererSemainesDuMois(int annee, int mois) {
        List<SemaineData> listeSemaines = new ArrayList<SemaineData>();
        LocalDate premierJour = LocalDate.of(annee, mois, 1);
        LocalDate dernierJour = premierJour.withDayOfMonth(premierJour.lengthOfMonth());
        int joursVersDimanche = (7 - premierJour.getDayOfWeek().getValue()) % 7;
        LocalDate premierDimanche = premierJour.plusDays(joursVersDimanche);
        int num = 1;
        listeSemaines.add(new SemaineData(num, codeSemaine(annee, num), premierJour, premierDimanche, 0.0));
        LocalDate debut = premierDimanche.plusDays(1);
        while (!debut.isAfter(dernierJour)) {
            num++;
            LocalDate fin = debut.plusDays(6);
            if (fin.isAfter(dernierJour)) 
                fin = dernierJour;
            listeSemaines.add(new SemaineData(num, codeSemaine(annee, num), debut, fin, 0.0));
            debut = fin.plusDays(1);
        }
        return listeSemaines;
    }

    // Formate le code de semaine 
    private static String codeSemaine(int annee, int num) {
        return String.format("%04d-S%02d", annee, num);
    }

    // creation structure mois et semaine avec montant
    public static List<MoisData> initialiserStructureMois(int anneeDebut, int moisDebut, int anneeFin, int moisFin) {
        List<MoisData> resultat = new ArrayList<MoisData>();
        int annee = anneeDebut;
        int mois = moisDebut;
        if (anneeFin < anneeDebut || (anneeFin == anneeDebut && moisFin < moisDebut)) {
            int tmp;
            tmp = anneeDebut; 
            anneeDebut = anneeFin; 
            anneeFin = tmp;
            tmp = moisDebut;  
            moisDebut  = moisFin;  
            moisFin  = tmp;
            annee = anneeDebut;
            mois  = moisDebut;
        }
        while (annee < anneeFin || (annee == anneeFin && mois <= moisFin)) {
            String nomMois = NOMS_MOIS[mois - 1] + " " + annee;
            resultat.add(new MoisData(annee, mois, nomMois, genererSemainesDuMois(annee, mois)));
            mois++;
            if (mois > 12) { mois = 1; annee++; }
        }
        return resultat;
    }

    // place les montants dans les semaine correspondante
    private static void affecterMontantsEtCalculer(List<MoisData> listeMois, List<CaHebdomadaire> donnees) {
        for (CaHebdomadaire ligne : donnees) {
            for (MoisData moisData : listeMois) {
                if (moisData.getAnnee() == ligne.getAnnee() && moisData.getMois() == ligne.getMois()) {
                    for (SemaineData semaine : moisData.getListeSemaines()) {
                        if (semaine.getNumSemaine() == ligne.getNumSemaine()) {
                            semaine.setMontant(ligne.getMontant());
                            semaine.setNombreVentes(ligne.getNombreVentes());
                            break;
                        }
                    }
                }
            }
        }
        for (MoisData moisData : listeMois) {
            moisData.calculerIndicateurs();
        }
    }

    // charge les donnees depuis la base de donnee 
    public static List<MoisData> chargerDonnees(int anneeDebut, int moisDebut, int anneeFin, int moisFin, Connection connexion) throws Exception {
        List<MoisData> listeMois = initialiserStructureMois(anneeDebut, moisDebut, anneeFin, moisFin);
        LocalDate dateDebut = listeMois.get(0).getListeSemaines().get(0).getDateDebut();
        List<SemaineData> dernieresSemaines = listeMois.get(listeMois.size() - 1).getListeSemaines();
        LocalDate dateFin = dernieresSemaines.get(dernieresSemaines.size() - 1).getDateFin();
        String critere = " AND datedebutsemaine >= DATE '" + dateDebut
                       + "' AND datefinsemaine <= DATE '" + dateFin
                       + "' ORDER BY datedebutsemaine ASC";
        boolean ouvertIci = (connexion == null || connexion.isClosed());
        if (ouvertIci) 
            connexion = new UtilDB().GetConn();
        try {
            Object[] lignes = CGenUtil.rechercher(new CaHebdomadaire(), null, null, connexion, critere);
            List<CaHebdomadaire> donnees = new ArrayList<CaHebdomadaire>();
            if (lignes != null) {
                for (Object o : lignes) donnees.add((CaHebdomadaire) o);
            }
            affecterMontantsEtCalculer(listeMois, donnees);
        } finally {
            if (ouvertIci && connexion != null) try { connexion.close(); } catch (Exception e) {}
        }
        return listeMois;
    }

    // Symboles d'affichage pour les montants en Ariary
    private static DecimalFormatSymbols symbolesAriary() {
        DecimalFormatSymbols s = new DecimalFormatSymbols(Locale.FRENCH);
        s.setGroupingSeparator(' ');
        s.setDecimalSeparator(',');
        return s;
    }
 
    // formate montant 
    public static String formaterAr(double montant) {
        return new DecimalFormat("#,##0.00", symbolesAriary()).format(montant) + " Ar";
    }

    // formate montant pour affichage retourne - si le montant est mull
    public static String formaterMontant(double montant, double nombre_ventes) {
        if (montant == 0.0) return "-";
        String ventesFormatees = new DecimalFormat("#,##0", symbolesAriary()).format(nombre_ventes);
        return new DecimalFormat("#,##0.00", symbolesAriary()).format(montant)
                + " (" + ventesFormatees + " ventes)";
    }

    // Formate une date avec le nom du jour
    public static String formaterDateAvecJour(LocalDate date) {
        if (date == null) return "-";
        String jourNom = date.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, Locale.FRENCH).toLowerCase();
        return date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " (" + jourNom + ")";
    }
}