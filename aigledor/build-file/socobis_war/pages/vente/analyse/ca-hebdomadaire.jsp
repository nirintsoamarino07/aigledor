<%@ page import="vente.CaHebdomadaire" %>
<%@ page import="utils.CalendarUtil" %>
<%@ page import="java.sql.Connection" %>
<%@ page import="java.time.LocalDate" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="java.util.List" %>
<style>
    #ca-hebdomadaire .table-container {
        max-width: 100%;
        max-height: 80vh;
        overflow-y: auto;
        overflow-x: auto;
        border: 1px solid #ccc;
        padding: 0;
        background: #fff;
    }

    #ca-hebdomadaire table {
        border-collapse: collapse;
        width: 100%;
        table-layout: auto;
        min-width: fit-content;
    }

    #ca-hebdomadaire th,
    #ca-hebdomadaire td {
        border: 1px solid #999;
        padding: 6px 10px;
        font-size: 12px;
    }

    /* En-têtes figés en haut */
    #ca-hebdomadaire th {
        background-color: #f2f2f2;
        text-align: center;
        position: sticky;
        top: 0;
        z-index: 2;
    }

    /* Première colonne "Semaine" figée à gauche */
    #ca-hebdomadaire .colonne-semaine {
        text-align: left;
        position: sticky;
        left: 0;
        background: #fff;
        z-index: 3;
        min-width: 110px;
        max-width: 110px;
        white-space: nowrap;
        font-weight: bold;
    }

    /* Colonnes de dates et de montants */
    #ca-hebdomadaire .colonne-date {
        text-align: center;
        white-space: nowrap;
        min-width: 150px;
    }

    #ca-hebdomadaire .colonne-montant {
        text-align: right;
        white-space: nowrap;
        min-width: 140px;
        font-variant-numeric: tabular-nums;
    }

    /* Lignes de synthèse en bas du tableau */
    #ca-hebdomadaire .ligne-total {
        font-weight: bold;
        background-color: #f5f5f5;
    }

    #ca-hebdomadaire tfoot td {
        border-top: 2px solid #333;
    }
</style>
<%
    try {
        String lien = (String) session.getValue("lien");
        String bute = "vente/analyse/ca-hebdomadaire.jsp";
        int anneeEnCours = LocalDate.now().getYear();
        String paramMoisDebut = request.getParameter("moisDebut");
        String paramAnneeDebut = request.getParameter("anneeDebut");
        String paramMoisFin = request.getParameter("moisFin");
        String paramAnneeFin = request.getParameter("anneeFin");
        if (paramMoisDebut == null && paramMoisFin == null) {
            paramMoisDebut = "1";
            paramMoisFin = "1";
            paramAnneeDebut = String.valueOf(anneeEnCours);
            paramAnneeFin = String.valueOf(anneeEnCours);
        }

        LocalDate dateReference = LocalDate.now();
        String[] bornesPeriodes = CalendarUtil.getDebutFinAnnee(dateReference, paramMoisDebut, paramAnneeDebut, paramMoisFin, paramAnneeFin);
        DateTimeFormatter formatteurDate = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate dateDebut = LocalDate.parse(bornesPeriodes[0], formatteurDate);
        LocalDate dateFin = LocalDate.parse(bornesPeriodes[1], formatteurDate);
        int moisDebut = dateDebut.getMonthValue();
        int anneeDebut = dateDebut.getYear();
        int moisFin = dateFin.getMonthValue();
        int anneeFin = dateFin.getYear();

        // chargement des donnees via CaHebdomadaire 
        Connection connexion = null;
        List<CaHebdomadaire.MoisData> listeMois = null;
        int nombreMaxSemaines = 0;
        try {
            connexion = new utilitaire.UtilDB().GetConn();
            listeMois = CaHebdomadaire.chargerDonnees(anneeDebut, moisDebut, anneeFin, moisFin, connexion);
            if (listeMois != null) {
                for (CaHebdomadaire.MoisData mois : listeMois) {
                    if (mois.getListeSemaines().size() > nombreMaxSemaines) {
                        nombreMaxSemaines = mois.getListeSemaines().size();
                    }
                }
            }
        } finally {
            if (connexion != null) {
                try {
                    connexion.close();
                } catch (Exception ignored) {
                }
            }
        }

        String[] tableauNomsMois = CaHebdomadaire.NOMS_MOIS;
        String titreTableau;
        if (listeMois == null || listeMois.isEmpty()) {
            titreTableau = "CA Hebdomadaire";
        } 
        else if (listeMois.size() == 1) {
            titreTableau = "CA - " + listeMois.get(0).getNomMois();
        } 
        else {
            titreTableau = "CA - " + listeMois.get(0).getNomMois() + " &agrave; " + listeMois.get(listeMois.size() - 1).getNomMois();
        }
%>
<div id="ca-hebdomadaire" class="content-wrapper">
    <section class="content-header">
        <h1><%= titreTableau %></h1>
    </section>

    <!-- Zone des filtres par période (identique au CA journalier) -->
    <div style="width: 100%; display: flex; justify-content: space-between; align-items: end; margin-bottom: 15px; flex-wrap: wrap; gap: 10px;">
        <form class="col-md-7 col-xs-12 nopadding" action="<%= lien %>?but=<%= bute %>" method="Get"
              style="border-radius: 8px; display: flex; align-items: end; gap: 10px; flex-wrap: wrap;">
            <!-- Filtre : Mois et Année Début -->
            <div class="form-input col-md-4 col-xs-12 nopadding">
                <label class="input-label">Mois &amp; Ann&eacute;e D&eacute;but</label>
                <span style="display: flex; gap: 2px;">
                    <select class="form-control" name="moisDebut">
                    <% for (int i = 0; i < tableauNomsMois.length; i++) { %>
                        <option value="<%= i + 1 %>" <%= moisDebut == (i + 1) ? "selected" : "" %>><%= tableauNomsMois[i] %></option>
                    <% } %>
                    </select>
                    <input class="form-control" type="number" name="anneeDebut" value="<%= anneeDebut %>" required>
                </span>
            </div>

            <!-- Filtre : Mois et Année Fin -->
            <div class="form-input col-md-4 col-xs-12">
                <label class="input-label">Mois &amp; Ann&eacute;e Fin</label>
                <span style="display: flex; gap: 2px;">
                    <select class="form-control" name="moisFin">
                    <% for (int i = 0; i < tableauNomsMois.length; i++) { %>
                        <option value="<%= i + 1 %>" <%= moisFin == (i + 1) ? "selected" : "" %>><%= tableauNomsMois[i] %></option>
                    <% } %>
                    </select>
                    <input class="form-control" type="number" name="anneeFin" value="<%= anneeFin %>" required>
                </span>
            </div>

            <input type="hidden" value="<%= bute %>" name="but">
            <div class="form-input col-md-3 col-xs-12">
                <button class="btn btn-primary btn-small" style="width: 100%; height: 32px; text-align: center;" type="submit">Afficher</button>
            </div>
        </form>
        <!-- Bouton d'exportation Excel -->

    <!-- Tableau d'affichage avec colonnes dynamiques par mois -->
    <div class="table-container">
        <table id="table-ca-hebdo">
            <thead>
            <tr style="position: sticky; top: 0; z-index: 5;">
                <th class="colonne-semaine">Semaine</th>
                <% if (listeMois != null) {
                    for (CaHebdomadaire.MoisData mois : listeMois) { %>
                <th class="colonne-date">Du</th>
                <th class="colonne-date">Au</th>
                <th class="colonne-montant"><%= "CA - " + mois.getNomMois() %></th>
                <%  }
                } %>
            </tr>
            </thead>
            <tbody>
            <%
                // Affichage des lignes de semaines
                if (listeMois != null && !listeMois.isEmpty()) {
                    for (int i = 0; i < nombreMaxSemaines; i++) {
                        String codeSemaineAffiche;
                        if (listeMois.size() == 1) {
                            codeSemaineAffiche = (i < listeMois.get(0).getListeSemaines().size())
                                    ? listeMois.get(0).getListeSemaines().get(i).getCodeSemaine()
                                    : String.format("S%02d", i + 1);
                        } 
                        else {
                            codeSemaineAffiche = (anneeDebut == anneeFin)
                                    ? String.format("%04d-S%02d", anneeDebut, i + 1)
                                    : String.format("S%02d", i + 1);
                        }
            %>
            <tr>
                <td class="colonne-semaine"><%= codeSemaineAffiche %></td>
                <%
                    for (CaHebdomadaire.MoisData mois : listeMois) {
                        if (i < mois.getListeSemaines().size()) {
                            CaHebdomadaire.SemaineData semaine = mois.getListeSemaines().get(i);
                %>
                <td class="colonne-date"><%= semaine.getDateDebutFormatee() %></td>
                <td class="colonne-date"><%= semaine.getDateFinFormatee() %></td>
                <td class="colonne-montant"><%= semaine.getMontantFormate() %></td>
                <%
                        } else {
                %>
                <td class="colonne-date">-</td>
                <td class="colonne-date">-</td>
                <td class="colonne-montant">-</td>
                <%
                        }
                    }
                %>
            </tr>
            <%
                    }
                }
            %>
            </tbody>
            <tfoot>
            <%
                // affichage total CAebdo et moyenne 
                if (listeMois != null && !listeMois.isEmpty()) {
                    boolean estMoisUnique = (listeMois.size() == 1);
            %>
            <tr class="ligne-total">
                <td class="colonne-semaine" <%= estMoisUnique ? "colspan=\"3\"" : "" %>>
                    Total CA (Ar)
                </td>
                <%
                    for (CaHebdomadaire.MoisData mois : listeMois) {
                %>
                <td class="colonne-montant" <%= estMoisUnique ? "" : "colspan=\"3\"" %>>
                    <%= CaHebdomadaire.formaterAr(mois.getTotalCA()) %>
                </td>
                <%
                    }
                %>
            </tr>
            <tr class="ligne-total">
                <td class="colonne-semaine" <%= estMoisUnique ? "colspan=\"3\"" : "" %>>
                    CA hebdomadaire moyen (Ar)
                </td>
                <%
                    for (CaHebdomadaire.MoisData mois : listeMois) {
                %>
                <td class="colonne-montant" <%= estMoisUnique ? "" : "colspan=\"3\"" %>>
                    <%= CaHebdomadaire.formaterAr(mois.getMoyenneHebdomadaire()) %>
                </td>
                <%
                    }
                %>
            </tr>
            <%
                }
            %>
            </tfoot>
        </table>
    </div>
</div>
<%
    } catch (Exception e) {
        application.log("Impossible d'afficher le CA hebdomadaire.", e);
%>
<div class="content-wrapper">
    <section class="content-header">
        <h1>CA hebdomadaire</h1>
    </section>
    <section class="content">
        <div class="alert alert-danger">
            Le CA hebdomadaire ne peut pas &ecirc;tre charg&eacute;. V&eacute;rifiez la p&eacute;riode s&eacute;lectionn&eacute;e
            et consultez les journaux du serveur pour le d&eacute;tail.
        </div>
    </section>
</div>
<%
    }
%>