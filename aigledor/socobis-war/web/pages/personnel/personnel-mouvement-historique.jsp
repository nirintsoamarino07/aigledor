<%@page import="affichage.PageRecherche"%>
<%@page import="personnel.MouvementHistoriqueLib"%>
<%@page import="user.UserEJB"%>

<%
    try {
        String idPersonnelParam = request.getParameter("idpersonnel");
        if (idPersonnelParam == null || idPersonnelParam.trim().isEmpty()) {
            idPersonnelParam = request.getParameter("id");
        }

        MouvementHistoriqueLib t = new MouvementHistoriqueLib();
        t.setNomTable("v_mouvement_historique_lib");

        String[] listeCrt = {
            "idpersonnel", "personnelnom", "postelib", "departementlib", "magasinlib", "statut", "datemouvement"
        };
        String[] listeInt = {
            "datemouvement"
        };
        String[] libEntete = {
            "id", "idpersonnel", "personnelnom", "datemouvement", "postelib", "departementlib", "magasinlib", "statut", "remarque"
        }
        ;
        final String[] colonnesMotsCles = {
            "id", "idpersonnel", "personnelnom", "postelib", "departementlib", "magasinlib", "statut", "remarque"
        }
        ;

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
        }
        ;
        pr.setTitre("Historique des Mouvements Professionnels");
        pr.setUtilisateur((UserEJB) session.getValue("u"));
        pr.setLien((String) session.getValue("lien"));
        pr.setApres("personnel/personnel-mouvement-historique.jsp");

        if (idPersonnelParam != null && !idPersonnelParam.trim().isEmpty()) {
            pr.setAWhere(" and idpersonnel = '" + idPersonnelParam + "' order by datemouvement desc, id desc");
            pr.setTitre("Historique des Mouvements Professionnels - Employ&eacute; [" + idPersonnelParam + "]");
        }
        else {
            pr.setAWhere(" order by datemouvement desc, id desc");
        }

        // Libelles des criteres de recherche avec verification null-safe
        if (pr.getFormu().getChamp("idpersonnel") != null) {
            pr.getFormu().getChamp("idpersonnel").setLibelle("ID Personnel");
            if (idPersonnelParam != null && !idPersonnelParam.trim().isEmpty()) {
                pr.getFormu().getChamp("idpersonnel").setDefaut(idPersonnelParam);
            }
        }
        if (pr.getFormu().getChamp("personnelnom") != null) {
            pr.getFormu().getChamp("personnelnom").setLibelle("Nom");
        }
        if (pr.getFormu().getChamp("postelib") != null) {
            pr.getFormu().getChamp("postelib").setLibelle("Poste");
        }
        if (pr.getFormu().getChamp("departementlib") != null) {
            pr.getFormu().getChamp("departementlib").setLibelle("D&eacute;partement / Lieu");
        }
        if (pr.getFormu().getChamp("magasinlib") != null) {
            pr.getFormu().getChamp("magasinlib").setLibelle("Magasin");
        }
        if (pr.getFormu().getChamp("statut") != null) {
            pr.getFormu().getChamp("statut").setLibelle("Statut");
        }
        if (pr.getFormu().getChamp("datemouvement1") != null) {
            pr.getFormu().getChamp("datemouvement1").setLibelle("Date Min");
        }
        if (pr.getFormu().getChamp("datemouvement2") != null) {
            pr.getFormu().getChamp("datemouvement2").setLibelle("Date Max");
        }

        String[] colSomme = null;
        pr.creerObjetPage(libEntete, colSomme);

        // Libelles d'entete du tableau
        String[] libEnteteAffiche = {
            "R&eacute;f.",
            "ID Personnel",
            "Personnel",
            "Date du mouvement",
            "Poste",
            "D&eacute;partement / Lieu",
            "Magasin",
            "Statut",
            "Remarque"
        }
        ;
        pr.getTableau().setLibelleAffiche(libEnteteAffiche);

        // Boutons de navigation rapide
        String lienRetour = pr.getLien() + "?but=personnel/personnel-pro-liste.jsp";
        String lienAjoutMvt = pr.getLien() + "?but=personnel/personnel-mouvement-saisie.jsp" + (idPersonnelParam != null ? "&idpersonnel=" + idPersonnelParam : "");

        pr.getFormu().setAnotherButton(
        "<a class=\"btn btn-default pull-left\" href=\"" + lienRetour + "\" style=\"margin-right: 10px;\">" +
        "<i class=\"fa fa-arrow-left\"></i> Retour liste du personnel</a> " +
        "<a class=\"btn btn-primary pull-right\" href=\"" + lienAjoutMvt + "\">" +
        "<i class=\"fa fa-plus\"></i> Nouveau mouvement</a>"
        );

%>

<div class="content-wrapper">
    <section class="content-header">
        <h1><%= pr.getTitre() %></h1>
    </section>
    <section class="content">
        <form action="<%= pr.getLien() %>?but=<%= pr.getApres() %>" method="post">
            <% out.println(pr.getFormu().getHtmlEnsemble()); %>
        </form>
        <% out.println(pr.getTableauRecap().getHtml()); %>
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
        out.println("<div class='content-wrapper'><div class='alert alert-danger' style='margin:20px'><b>Erreur : </b>" + e.getClass().getName() + " - " + e.getMessage() + "</div></div>");
    }

%>
