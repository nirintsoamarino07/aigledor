<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ page import="user.*" %>
<%@ page import="candidat.Candidat" %>
<%@ page import="personnel.Personnel" %>
<%@ page import="utilitaire.Utilitaire" %>

<%
    String lien = (String) session.getValue("lien");
    String id = request.getParameter("id");
    UserEJB u = (UserEJB) session.getAttribute("u");

    try {
        if (id == null || id.trim().isEmpty()) {
            throw new Exception("Identifiant du candidat manquant.");
        }

        Candidat cnd = new Candidat();
        cnd.setId(id);

        String userId = (u != null && u.getUser() != null) ? u.getUser().getTuppleID() : "ADMIN";
        Personnel pers = cnd.embaucher(userId, null);
%>
        <script language="JavaScript">
            alert("Embauche effectuee avec succes ! Le personnel a ete cree avec l'identifiant : <%= pers.getId() %>.");
            document.location.replace("<%= lien %>?but=candidat/candidat-fiche.jsp&id=<%= id %>");
        </script>
<%
    } catch (Exception e) {
        e.printStackTrace();
        String errorMsg = e.getMessage() != null 
            ? e.getMessage().replace("\"", "'").replace("\n", " ").replace("\r", " ") 
            : "Erreur lors de l'embauche.";
%>
        <script language="JavaScript">
            alert("<%= errorMsg %>");
            history.back();
        </script>
<%
    }
%>
