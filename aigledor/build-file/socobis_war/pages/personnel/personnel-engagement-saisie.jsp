<%@page import="user.UserEJB"%>
<%@page import="utilitaire.Utilitaire"%>
<%@page import="affichage.PageInsert"%>
<%@page import="affichage.Liste"%>
<%@page import="bean.CGenUtil"%>
<%@page import="personnel.EngagementPersonnel"%>
<%@page import="personnel.PersonnelActuel"%>

<%
try {
    String idPersonnelParam = request.getParameter("idpersonnel");
    if (idPersonnelParam == null || idPersonnelParam.trim().isEmpty()) {
        idPersonnelParam = request.getParameter("id");
    }

    EngagementPersonnel engagement = new EngagementPersonnel();
    PageInsert pi = new PageInsert(engagement, request, (UserEJB) session.getValue("u"));
    pi.setLien((String) session.getValue("lien"));

    Liste[] listes = new Liste[4];
    listes[0] = new Liste("idpersonnel", new personnel.Personnel(), "nom", "id");
    listes[1] = new Liste("idposte", new annexe.Poste(), "val", "id");
    listes[2] = new Liste("iddepartement", new paie.annexe.Departement(), "val", "id");
    magasin.Magasin magasin = new magasin.Magasin();
    magasin.setNomTable("magasin2");
    listes[3] = new Liste("idmagasin", magasin, "val", "id");
    pi.getFormu().changerEnChamp(listes);

    pi.getFormu().getChamp("id").setVisible(false);
    pi.getFormu().getChamp("datedebauche").setVisible(false);
    pi.getFormu().getChamp("idtypedebauche").setVisible(false);
    pi.getFormu().getChamp("motif_debauche").setVisible(false);

    pi.getFormu().getChamp("idpersonnel").setLibelle("Personnel");
    pi.getFormu().getChamp("idpersonnel").setAutre("required");
    pi.getFormu().getChamp("dateembauche").setLibelle("Date d'embauche");
    pi.getFormu().getChamp("dateembauche").setAutre("required");
    pi.getFormu().getChamp("dateembauche").setDefaut(Utilitaire.dateDuJour());
    pi.getFormu().getChamp("idposte").setLibelle("Poste initial");
    pi.getFormu().getChamp("iddepartement").setLibelle("D&eacute;partement / Lieu initial");
    pi.getFormu().getChamp("idmagasin").setLibelle("Magasin initial");
    pi.getFormu().getChamp("remarque").setLibelle("Remarque");

    if (idPersonnelParam != null && !idPersonnelParam.trim().isEmpty()) {
        pi.getFormu().getChamp("idpersonnel").setDefaut(idPersonnelParam);
        PersonnelActuel[] situation = (PersonnelActuel[]) CGenUtil.rechercher(
            new PersonnelActuel(), null, null,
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

    pi.preparerDataFormu();
    pi.getFormu().makeHtmlInsertTabIndex();
%>
<div class="content-wrapper">
    <h1 align="center">Embauche / R&eacute;embauche</h1>
    <form action="<%= pi.getLien() %>?but=apresTarif.jsp" method="post" data-parsley-validate>
        <%
            out.println(pi.getFormu().getHtmlInsert());
            out.println(pi.getHtmlAddOnPopup());
        %>
        <input name="acte" type="hidden" value="insert">
        <input name="bute" type="hidden" value="personnel/personnel-pro-liste.jsp">
        <input name="classe" type="hidden" value="personnel.EngagementPersonnel">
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
