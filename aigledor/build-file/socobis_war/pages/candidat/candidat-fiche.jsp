<%@ page import="candidat.CandidatLib" %>
<%@ page import="candidat.Candidat" %>
<%@ page import="user.*" %>
<%@ page import="bean.*" %>
<%@ page import="utilitaire.*" %>
<%@ page import="affichage.*" %>

<%
    try {
        CandidatLib t = new CandidatLib();
        t.setNomTable("v_candidat_lib");
        PageConsulte pc = new PageConsulte(t, request, (user.UserEJB) session.getValue("u"));
        String id = pc.getBase().getTuppleID();
        pc.setTitre("Fiche Candidat");

        if (pc.getChampByName("telephone") != null) pc.getChampByName("telephone").setLibelle("T&eacute;l&eacute;phone");
        if (pc.getChampByName("postelib") != null) pc.getChampByName("postelib").setLibelle("Poste");
        if (pc.getChampByName("scorequalif") != null) pc.getChampByName("scorequalif").setLibelle("Score Qualification");
        if (pc.getChampByName("postequalifmin") != null) pc.getChampByName("postequalifmin").setLibelle("Qualif. minimale requise");
        if (pc.getChampByName("statutlib") != null) pc.getChampByName("statutlib").setLibelle("Statut");
        if (pc.getChampByName("idposte") != null) pc.getChampByName("idposte").setVisible(false);
        if (pc.getChampByName("statut") != null) pc.getChampByName("statut").setVisible(false);

        String lien = (String) session.getValue("lien");
        String classe = "candidat.Candidat";

        // Verification du statut pour adapter l'affichage du bouton
        Candidat cnd = (Candidat) new Candidat().getById(id, "candidat", null);
        boolean estEmbauche = (cnd != null && cnd.getStatut() == 11);
%>
<div class="content-wrapper">
    <h1 class="box-title">
        <a href="<%= lien + "?but=candidat/candidat-liste.jsp" %>"><i class="fa fa-arrow-circle-left"></i></a> <%= pc.getTitre() %>
    </h1>
    <div class="row">
        <div class="col-md-12">
            <div class="box-fiche">
                <div class="box">
                    <div class="box-body">
                        <% out.println(pc.getHtml()); %>
                        <br/>
                        <div class="box-footer">
                            <% if (estEmbauche) { %>
                                <span class="label label-success pull-right" style="font-size: 14px; padding: 8px 15px; margin-right: 10px;">
                                    <i class="fa fa-check-circle"></i> Candidat d&eacute;j&agrave; embauch&eacute;
                                </span>
                            <% } else { %>
                                <a class="btn btn-success pull-right" href="<%= lien + "?but=candidat/candidat-embaucher.jsp&id=" + id %>" style="margin-right: 10px" onclick="return confirm('Confirmer l\'embauche de ce candidat ?');">
                                    <i class="fa fa-user-plus"></i> Embaucher
                                </a>
                            <% } %>
                            <a class="btn btn-default pull-right" href="<%= lien + "?but=candidat/candidat-liste.jsp" %>" style="margin-right: 10px">
                                <i class="fa fa-list"></i> Retour &agrave; la liste
                            </a>
                            <a class="btn btn-danger pull-left" href="<%= lien + "?but=apresTarif.jsp&id=" + id + "&acte=delete&bute=candidat/candidat-liste.jsp&classe=" + classe + "&nomtable=candidat" %>" onclick="return confirm('Confirmer la suppression ?');">
                                Supprimer
                            </a>
                        </div>
                        <br/>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<%
    } catch (Exception e) {
        e.printStackTrace();
    }
%>
