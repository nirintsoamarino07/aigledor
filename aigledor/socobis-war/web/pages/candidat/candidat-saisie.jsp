<%@ page import="user.*" %>
<%@ page import="bean.*" %>
<%@ page import="utilitaire.*" %>
<%@ page import="affichage.*" %>
<%@ page import="candidat.Candidat" %>
<%@ page import="annexe.Poste" %>

<%
    try {
        Candidat a = new Candidat();
        PageInsert pi = new PageInsert(a, request, (user.UserEJB) session.getValue("u"));
        pi.setLien((String) session.getValue("lien"));

        // Liste deroulante des postes a partir de la table poste
        Liste[] liste = new Liste[1];
        liste[0] = new Liste("idposte", new annexe.Poste(), "val", "id");
        pi.getFormu().changerEnChamp(liste);

        // Masquer l'id technique pour laisser la sequence generer la cle
        if (pi.getFormu().getChamp("id") != null) {
            pi.getFormu().getChamp("id").setVisible(false);
        }
        
        // Statut par defaut a 1 (En attente) et masque
        if (pi.getFormu().getChamp("statut") != null) {
            pi.getFormu().getChamp("statut").setVisible(false);
            pi.getFormu().getChamp("statut").setDefaut("1");
        }

        // Libelles des champs
        if (pi.getFormu().getChamp("telephone") != null) {
            pi.getFormu().getChamp("telephone").setLibelle("T&eacute;l&eacute;phone");
        }
        if (pi.getFormu().getChamp("idposte") != null) {
            pi.getFormu().getChamp("idposte").setLibelle("Poste souhait&eacute;");
        }
        if (pi.getFormu().getChamp("scorequalif") != null) {
            pi.getFormu().getChamp("scorequalif").setLibelle("Score Qualification");
            pi.getFormu().getChamp("scorequalif").setDefaut("0");
        }

        // Variables de navigation
        String classe = "candidat.Candidat";
        String butApresPost = "candidat/candidat-liste.jsp";
        String nomTable = "candidat";
        String title = "Saisie Candidat";

        // Generer le formulaire
        pi.preparerDataFormu();
        pi.getFormu().makeHtmlInsertTabIndex();
%>
<div class="content-wrapper">
    <h1 align="center"><%= title %></h1>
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
</div>
<%
    } catch (Exception e) {
        e.printStackTrace();
    }
%>
