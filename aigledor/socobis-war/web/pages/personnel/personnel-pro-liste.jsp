<%@page import="affichage.PageRecherche"%>
<%@page import="personnel.PersonnelActuel"%>
<%@page import="user.UserEJB"%>

<%
try {
    PersonnelActuel t = new PersonnelActuel();
    t.setNomTable("v_personnel_actuel");

    String[] listeCrt = {"nom", "postelib", "departementlib", "magasinlib", "statut", "dateembauche"};
    String[] listeInt = {"dateembauche"};
    String[] libEntete = {"id", "nom", "postelib", "departementlib", "magasinlib", "dateembauche", "statut"};
    final String[] colonnesMotsCles = {"id", "nom", "postelib", "departementlib", "magasinlib", "statut"};
    
    PageRecherche pr = new PageRecherche(t, request, listeCrt, listeInt, 3, libEntete, libEntete.length) {
        @Override
        public void preparerDataList(java.sql.Connection connection) throws Exception {
            String[] colonnesAffichees = getTableauAfficheDefaut();
            setTableauAfficheDefaut(colonnesMotsCles);
            try {
                super.preparerDataList(connection);
            } finally {
                setTableauAfficheDefaut(colonnesAffichees);
            }
        }
    };
    pr.setTitre("Liste du Personnel - Informations Professionnelles");
    pr.setUtilisateur((UserEJB) session.getValue("u"));
    pr.setLien((String) session.getValue("lien"));
    pr.setApres("personnel/personnel-pro-liste.jsp");

    pr.getFormu().getChamp("nom").setLibelle("Nom du personnel");
    pr.getFormu().getChamp("postelib").setLibelle("Poste");
    pr.getFormu().getChamp("departementlib").setLibelle("D&eacute;partement / Lieu");
    if (pr.getFormu().getChamp("magasinlib") != null) {
        pr.getFormu().getChamp("magasinlib").setLibelle("Magasin");
    }
    pr.getFormu().getChamp("statut").setLibelle("Statut");
    if (pr.getFormu().getChamp("dateembauche1") != null) {
        pr.getFormu().getChamp("dateembauche1").setLibelle("Date embauche Min");
    }
    if (pr.getFormu().getChamp("dateembauche2") != null) {
        pr.getFormu().getChamp("dateembauche2").setLibelle("Date embauche Max");
    }

    String[] colSomme = null;
    pr.creerObjetPage(libEntete, colSomme);

    String[] lienTableau = {
        pr.getLien() + "?but=personnel/personnel-mouvement-saisie.jsp",
        pr.getLien() + "?but=personnel/personnel-mouvement-historique.jsp"
    };
    
    String[] colonneLien = {"nom", "id"};
    String[] attLien = {"idpersonnel", "idpersonnel"};
    String[] valeurLien = {"id", "id"};
    pr.getTableau().setLien(lienTableau);
    pr.getTableau().setAttLien(attLien);
    pr.getTableau().setValeurLien(valeurLien);
    pr.getTableau().setColonneLien(colonneLien);

    // Libelles d'entete affiches dans le tableau
    String[] libEnteteAffiche = {
        "Historique (ID)",
        "Personnel (Modifier info)",
        "Poste actuel",
        "D&eacute;partement / Lieu",
        "Magasin",
        "Date d'embauche",
        "Statut"
    };
    pr.getTableau().setLibelleAffiche(libEnteteAffiche);

    pr.getFormu().setAnotherButton(
        "<a class=\"btn btn-primary pull-right\" href=\"" + pr.getLien() + "?but=personnel/personnel-mouvement-saisie.jsp\" style=\"margin-left: 10px;\">" +
        "<i class=\"fa fa-plus\"></i> Nouveau mouvement</a>"
    );
%>

<div class="content-wrapper">
    <section class="content-header">
        <h1><%= pr.getTitre() %></h1>
    </section>
    <section class="content">
        <form action="<%= pr.getLien() %>?but=<%= pr.getApres() %>" method="post">
            <%
                out.println(pr.getFormu().getHtmlEnsemble());
            %>
        </form>
        <%
            out.println(pr.getTableauRecap().getHtml());
        %>
        <br>
        <%
            out.println(pr.getTableau().getHtml());
            out.println(pr.getBasPage());
        %>
    </section>
</div>

<%
} 
catch (Exception e) {
    e.printStackTrace();
    out.println("<div class='content-wrapper'><div class='alert alert-danger' style='margin:20px'><b>Erreur : </b>" + e.getClass().getName() + " - " + e.getMessage() + "</div></div>");
}
%>