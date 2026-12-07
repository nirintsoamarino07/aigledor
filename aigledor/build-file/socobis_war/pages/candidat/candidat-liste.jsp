<%@page import="affichage.PageRecherche"%>
<%@page import="candidat.CandidatLib"%>

<%
try {
    CandidatLib t = new CandidatLib();
    t.setNomTable("v_candidat_lib");
    
    String listeCrt[] = {"id", "nom", "telephone", "postelib"};
    String listeInt[] = {};
    String libEntete[] = {"id", "nom", "telephone", "postelib", "scorequalif", "statutlib"};
    
    PageRecherche pr = new PageRecherche(t, request, listeCrt, listeInt, 3, libEntete, libEntete.length);
    pr.setTitre("Liste des Candidats");
    
    if (pr.getFormu().getChamp("telephone") != null) {
        pr.getFormu().getChamp("telephone").setLibelle("T&eacute;l&eacute;phone");
    }
    if (pr.getFormu().getChamp("postelib") != null) {
        pr.getFormu().getChamp("postelib").setLibelle("Poste");
    }
    
    pr.setUtilisateur((user.UserEJB) session.getValue("u"));
    pr.setLien((String) session.getValue("lien"));
    pr.setApres("candidat/candidat-liste.jsp");
    
    String[] colSomme = null;
    pr.creerObjetPage(libEntete, colSomme);
    
    // Liens sur l'id et sur le nom pour ouvrir la fiche du candidat
    String lienTableau[] = {
        pr.getLien() + "?but=candidat/candidat-fiche.jsp",
        pr.getLien() + "?but=candidat/candidat-fiche.jsp"
    };
    String colonneLien[] = {"id", "nom"};
    pr.getTableau().setLien(lienTableau);
    pr.getTableau().setColonneLien(colonneLien);
    
    // Libelles des colonnes
    String libEnteteAffiche[] = {"ID", "Nom", "T&eacute;l&eacute;phone", "Poste", "Score Qualif.", "Statut"};
    pr.getTableau().setLibelleAffiche(libEnteteAffiche);
    
    // Bouton de saisie de candidat en haut et raccourci Personnel
    pr.getFormu().setAnotherButton(
        "<a class=\"btn btn-primary pull-right\" href=\"" + pr.getLien() + "?but=candidat/candidat-saisie.jsp\" style=\"margin-left: 10px;\"><i class=\"fa fa-user-plus\"></i> Nouveau Candidat</a>" +
        "<a class=\"btn btn-info pull-right\" href=\"" + pr.getLien() + "?but=personnel/personnel-pro-liste.jsp\" style=\"margin-left: 10px;\"><i class=\"fa fa-users\"></i> Liste Personnel</a>"
    );
%>

<div class="content-wrapper">
    <section class="content-header">
        <h1><%= pr.getTitre() %></h1>
    </section>
    <section class="content">
        <form action="<%=pr.getLien()%>?but=<%= pr.getApres() %>" method="post">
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
} catch (Exception e) {
    e.printStackTrace();
}
%>
