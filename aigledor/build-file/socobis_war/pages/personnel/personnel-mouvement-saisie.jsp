<%--
  Document   : personnel-mouvement-saisie.jsp
  Description: Saisie d'un mouvement professionnel (Embauche, Debauche, Poste, Departement)
--%>
<%@page import="user.UserEJB"%>
<%@page import="utilitaire.Utilitaire"%>
<%@page import="affichage.PageInsert"%>
<%@page import="affichage.Liste"%>
<%@page import="bean.CGenUtil"%>
<%@page import="personnel.MouvementHistorique"%>
<%@page import="personnel.PersonnelActuel"%>

<%
try {
    String idPersonnelParam = request.getParameter("idpersonnel");
    if (idPersonnelParam == null || idPersonnelParam.trim().isEmpty()) {
        idPersonnelParam = request.getParameter("id");
    }

    MouvementHistorique mvt = new MouvementHistorique();
    PageInsert pi = new PageInsert(mvt, request, (UserEJB) session.getValue("u"));
    pi.setLien((String) session.getValue("lien"));

    // Listes deroulantes dynamiques via APJ
    Liste[] liste = new Liste[5];
    liste[0] = new Liste("idpersonnel", new personnel.Personnel(), "nom", "id");
    liste[1] = new Liste("idposte", new annexe.Poste(), "val", "id");
    liste[2] = new Liste("iddepartement", new paie.annexe.Departement(), "val", "id");
    magasin.Magasin magasin = new magasin.Magasin();
    magasin.setNomTable("magasin2");
    liste[4] = new Liste("idmagasin", magasin, "val", "id");

    Liste listeStatut = new Liste("statut");
    String[] valStatut = {"EMBAUCHE", "DEBAUCHE"};
    String[] libStatut = {"Embauch&eacute;", "D&eacute;bauch&eacute;"};
    listeStatut.ajouterValeur(valStatut, libStatut);
    liste[3] = listeStatut;

    pi.getFormu().changerEnChamp(liste);

    // Cacher l'ID technique pour laisser la sequence generer la cle primaire
    if (pi.getFormu().getChamp("id") != null) {
        pi.getFormu().getChamp("id").setVisible(false);
    }

    // Libelles et valeurs par defaut
    pi.getFormu().getChamp("idpersonnel").setLibelle("Personnel");
    if (idPersonnelParam != null && !idPersonnelParam.trim().isEmpty()) {
        pi.getFormu().getChamp("idpersonnel").setDefaut(idPersonnelParam);

        PersonnelActuel[] situation = (PersonnelActuel[]) CGenUtil.rechercher(
            new PersonnelActuel(),
            null,
            null,
            " and id = '" + idPersonnelParam.replace("'", "''") + "'"
        );
        if (situation != null && situation.length > 0) {
            if (situation[0].getIdposte() != null) {
                pi.getFormu().getChamp("idposte").setDefaut(situation[0].getIdposte());
            }
            if (situation[0].getIddepartement() != null) {
                pi.getFormu().getChamp("iddepartement").setDefaut(situation[0].getIddepartement());
            }
            if (situation[0].getIdmagasin() != null) {
                pi.getFormu().getChamp("idmagasin").setDefaut(situation[0].getIdmagasin());
            }
        }
    }
    pi.getFormu().getChamp("idposte").setLibelle("Poste");
    pi.getFormu().getChamp("iddepartement").setLibelle("D&eacute;partement / Lieu");
    pi.getFormu().getChamp("idmagasin").setLibelle("Magasin");
    pi.getFormu().getChamp("statut").setLibelle("Statut");
    pi.getFormu().getChamp("statut").setDefaut("EMBAUCHE");
    pi.getFormu().getChamp("datemouvement").setLibelle("Date d'effet");
    pi.getFormu().getChamp("datemouvement").setDefaut(Utilitaire.dateDuJour());
    pi.getFormu().getChamp("remarque").setLibelle("Remarque / Motif");

    // Variables APJ standards
    String classe = "personnel.MouvementHistorique";
    String butApresPost = "personnel/personnel-pro-liste.jsp";
    String nomTable = "mouvement_historique";
    String titre = "Saisie d'un Mouvement Professionnel";

    pi.preparerDataFormu();
    pi.getFormu().makeHtmlInsertTabIndex();
%>

<div class="content-wrapper">
    <h1 align="center"><%= titre %></h1>
    <form action="<%= pi.getLien() %>?but=apresTarif.jsp" method="post" data-parsley-validate>
        <%
            out.println(pi.getFormu().getHtmlInsert());
            out.println(pi.getHtmlAddOnPopup());
        %>
        <input name="acte" type="hidden" id="nature" value="insert">
        <input name="bute" type="hidden" id="bute" value="<%= butApresPost %>">
        <input name="classe" type="hidden" id="classe" value="<%= classe %>">
        <input name="nomtable" type="hidden" id="nomtable" value="<%= nomTable %>">
    </form>
    <script>
        (function () {
            var statut = document.getElementById("statut");
            var champsAffectation = ["idposte", "iddepartement", "idmagasin"];

            if (!statut) {
                return;
            }

            function synchroniserAffectation() {
                var debauche = statut.value === "DEBAUCHE";
                for (var i = 0; i < champsAffectation.length; i++) {
                    var champ = document.getElementById(champsAffectation[i]);
                    if (champ) {
                        if (debauche) {
                            champ.value = "";
                        }
                        champ.disabled = debauche;
                    }
                }
            }

            statut.addEventListener("change", synchroniserAffectation);
            synchroniserAffectation();
        })();
    </script>
</div>

<%
} catch (Exception e) {
    e.printStackTrace();
}
%>
