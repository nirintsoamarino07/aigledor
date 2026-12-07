<%@page import="user.UserEJB"%>
<%@page import="utilitaire.Utilitaire"%>
<%@page import="affichage.PageUpdate"%>
<%@page import="affichage.Champ"%>
<%@page import="affichage.Liste"%>
<%@page import="bean.TypeObjet"%>
<%@page import="personnel.EngagementPersonnel"%>
<%@page import="personnel.EngagementPersonnelFin"%>

<%
try {
    String idEngagement = request.getParameter("id");
    String idPersonnel = request.getParameter("idpersonnel");
    if (idEngagement == null || idEngagement.trim().isEmpty()) {
        throw new IllegalArgumentException("La periode d'emploi a cloturer n'est pas precisee.");
    }

    EngagementPersonnel engagement = new EngagementPersonnel();
    EngagementPersonnel[] periodes = (EngagementPersonnel[]) bean.CGenUtil.rechercher(
        engagement, null, null, " and id = '" + idEngagement.replace("'", "''") + "'"
    );
    if (periodes == null || periodes.length == 0) {
        throw new IllegalArgumentException("La periode d'emploi demandee est introuvable.");
    }
    if (periodes[0].getDatedebauche() != null) {
        throw new IllegalArgumentException("Cette periode d'emploi est deja cloturee.");
    }
    idPersonnel = periodes[0].getIdpersonnel();

    EngagementPersonnelFin fin = new EngagementPersonnelFin();
    fin.setId(idEngagement);
    PageUpdate pu = new PageUpdate(fin, request, (UserEJB) session.getValue("u"));
    pu.setLien((String) session.getValue("lien"));
    pu.setTitre("Enregistrer le d&eacute;part");

    Champ[] listes = new Champ[1];
    TypeObjet typeDepart = new TypeObjet();
    typeDepart.setNomTable("type_depart");
    listes[0] = new Liste("idtypedebauche", typeDepart, "val", "id");
    pu.getFormu().changerEnChamp(listes);

    pu.getFormu().getChamp("id").setVisible(false);
    pu.getFormu().getChamp("datedebauche").setLibelle("Date de d&eacute;part");
    pu.getFormu().getChamp("datedebauche").setDefaut(Utilitaire.dateDuJour());
    pu.getFormu().getChamp("idtypedebauche").setLibelle("Type de d&eacute;part");
    pu.getFormu().getChamp("idtypedebauche").setAutre("required");
    pu.getFormu().getChamp("motif_debauche").setLibelle("Motif du d&eacute;part");
    pu.getFormu().getChamp("motif_debauche").setAutre("required");
    pu.preparerDataFormu();
    pu.getFormu().makeHtmlInsertTabIndex();
    String lien = pu.getLien();
%>
<div class="content-wrapper">
    <h1 align="center">Enregistrer le d&eacute;part</h1>
    <form action="<%= lien %>?but=apresTarif.jsp&id=<%= idEngagement %>" method="post" data-parsley-validate>
        <%
            out.println(pu.getFormu().getHtmlInsert());
            out.println(pu.getHtmlAddOnPopup());
        %>
        <input name="acte" type="hidden" value="update">
        <input name="bute" type="hidden" value="personnel/personnel-engagement.jsp">
        <input name="classe" type="hidden" value="personnel.EngagementPersonnelFin">
        <input name="rajoutLien" type="hidden" value="idpersonnel-<%= idPersonnel %>">
        <input name="nomtable" type="hidden" value="personnel_engagement">
    </form>
</div>
<%
} catch (Exception e) {
    e.printStackTrace();
    out.println("<div class='content-wrapper'><div class='alert alert-danger' style='margin:20px'><b>Erreur : </b>"
        + e.getClass().getName() + " - " + e.getMessage() + "</div></div>");
}
%>
