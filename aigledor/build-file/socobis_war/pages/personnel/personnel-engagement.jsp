<%@page import="affichage.PageRecherche"%>
<%@page import="bean.CGenUtil"%>
<%@page import="personnel.EngagementPersonnel"%>
<%@page import="personnel.EngagementPersonnelLib"%>
<%@page import="user.UserEJB"%>
<%@page import="java.net.URLEncoder"%>

<%
try {
    String idPersonnel = request.getParameter("idpersonnel");
    boolean personnelSelectionne = idPersonnel != null && !idPersonnel.trim().isEmpty();
    String idPersonnelSql = personnelSelectionne ? idPersonnel.replace("'", "''") : null;
    String idPersonnelUrl = personnelSelectionne ? URLEncoder.encode(idPersonnel, "UTF-8") : null;

    EngagementPersonnelLib t = new EngagementPersonnelLib();
    String[] listeCrt = {"personnelnom", "dateembauche", "datedebauche", "type_debauche", "motif_debauche"};
    String[] listeInt = {"dateembauche", "datedebauche"};
    String[] libEntete = {
        "id", "personnelnom", "dateembauche", "datedebauche", "postelib",
        "departementlib", "magasinlib", "type_debauche", "motif_debauche", "remarque"
    };
    PageRecherche pr = new PageRecherche(t, request, listeCrt, listeInt, 3, libEntete, libEntete.length);
    pr.setTitre(personnelSelectionne
        ? "P&eacute;riodes d'emploi du personnel"
        : "Historique des p&eacute;riodes d'emploi");
    pr.setUtilisateur((UserEJB) session.getValue("u"));
    pr.setLien((String) session.getValue("lien"));
    pr.setApres("personnel/personnel-engagement.jsp");

    if (personnelSelectionne) {
        pr.setAWhere(" and idpersonnel = '" + idPersonnelSql + "' order by dateembauche desc, id desc");
    } else {
        pr.setAWhere(" order by dateembauche desc, id desc");
    }

    if (pr.getFormu().getChamp("personnelnom") != null) {
        pr.getFormu().getChamp("personnelnom").setLibelle("Personnel");
    }
    if (pr.getFormu().getChamp("dateembauche1") != null) {
        pr.getFormu().getChamp("dateembauche1").setLibelle("Date d'embauche min.");
    }
    if (pr.getFormu().getChamp("dateembauche2") != null) {
        pr.getFormu().getChamp("dateembauche2").setLibelle("Date d'embauche max.");
    }
    if (pr.getFormu().getChamp("datedebauche1") != null) {
        pr.getFormu().getChamp("datedebauche1").setLibelle("Date de d&eacute;part min.");
    }
    if (pr.getFormu().getChamp("datedebauche2") != null) {
        pr.getFormu().getChamp("datedebauche2").setLibelle("Date de d&eacute;part max.");
    }
    if (pr.getFormu().getChamp("type_debauche") != null) {
        pr.getFormu().getChamp("type_debauche").setLibelle("Type de d&eacute;part");
    }
    if (pr.getFormu().getChamp("motif_debauche") != null) {
        pr.getFormu().getChamp("motif_debauche").setLibelle("Motif du d&eacute;part");
    }

    EngagementPersonnel[] periodeActive = new EngagementPersonnel[0];
    if (personnelSelectionne) {
        periodeActive = (EngagementPersonnel[]) CGenUtil.rechercher(
            new EngagementPersonnel(), null, null,
            " and idpersonnel = '" + idPersonnelSql + "' and datedebauche is null"
        );
    }

    String[] libEnteteAffiche = {
        "R&eacute;f.", "Personnel", "Date d'embauche", "Date de d&eacute;part",
        "Poste initial", "D&eacute;partement / Lieu", "Magasin",
        "Type de d&eacute;part", "Motif du d&eacute;part", "Remarque"
    };
    pr.creerObjetPage(libEntete, null);
    pr.getTableau().setLibelleAffiche(libEnteteAffiche);

    String lien = pr.getLien();
    String boutonCycle;
    if (periodeActive != null && periodeActive.length > 0) {
        boutonCycle = "<a class=\"btn btn-danger pull-right\" href=\"" + lien
            + "?but=personnel/personnel-engagement-debauche.jsp&id=" + periodeActive[0].getId()
            + "&idpersonnel=" + idPersonnelUrl + "\"><i class=\"fa fa-sign-out\"></i> Enregistrer le d&eacute;part</a>";
    } else {
        boutonCycle = "<a class=\"btn btn-primary pull-right\" href=\"" + lien
            + "?but=personnel/personnel-engagement-saisie.jsp"
            + (personnelSelectionne ? "&idpersonnel=" + idPersonnelUrl : "")
            + "\"><i class=\"fa fa-user-plus\"></i> Embaucher / r&eacute;embaucher</a>";
    }
    String retour = "<a class=\"btn btn-default pull-left\" href=\"" + lien
        + "?but=personnel/personnel-pro-liste.jsp\"><i class=\"fa fa-arrow-left\"></i> Retour au personnel</a>";
    pr.getFormu().setAnotherButton(retour + " " + boutonCycle);
%>
<div class="content-wrapper">
    <section class="content-header">
        <h1><%= pr.getTitre() %></h1>
    </section>
    <section class="content">
        <form action="<%= lien %>?but=<%= pr.getApres() %>" method="post">
            <% out.println(pr.getFormu().getHtmlEnsemble()); %>
        </form>
        <% out.println(pr.getTableauRecap().getHtml()); %>
        <br>
        <% out.println(pr.getTableau().getHtml()); %>
        <% out.println(pr.getBasPage()); %>
    </section>
</div>
<%
} catch (Exception e) {
    e.printStackTrace();
    out.println("<div class='content-wrapper'><div class='alert alert-danger' style='margin:20px'><b>Erreur : </b>"
        + e.getClass().getName() + " - " + e.getMessage() + "</div></div>");
}
%>
