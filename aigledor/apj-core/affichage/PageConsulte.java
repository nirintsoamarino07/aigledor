package affichage;

import bean.CGenUtil;
import bean.ClassEtat;
import bean.ClassMAPTable;
import bean.ListeColonneTable;
import configuration.CynthiaConf;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import javax.servlet.http.HttpServletRequest;
import mg.spat.AttacherFichier;
import service.UploadService;
import user.UserEJB;
import utilitaire.Utilitaire;

public class PageConsulte extends Page {
   private Champ[] listeChamp;
   private ClassMAPTable critere;
   private String[] libAffichage;
   private String cssTableau = "monographe";
   private String apres;
   private String apresLienPage = "";
   private String donnee;
   private String titre;
   private boolean canUploadFile = true;
   private String fichier_table_cible = "ATTACHER_FICHIER";
   private String fichier_table_procedure = "getSeq_attacher_fichier";
   private String nomClasseFilleADuplique = "";
   private String nomColonneMere = "";
   private String nomtable = "";
   String[] ordre = null;
   Button[] buttons = null;
   OngletOP[] onglets = null;
   String[] listeCritere = new String[0];
   private String dossier;
   private String pageSaisie;
   private String pagePdf;
   private String pdfApercu;
   private String pdfName;
   private LinkedHashMap<String, String[]> rubrique;

   public String getPagePdf() {
      return this.pagePdf;
   }

   public void setPagePdf(String pagePdf) {
      this.pagePdf = pagePdf;
   }

   public String getPdfApercu() {
      return this.pdfApercu;
   }

   public void setPdfApercu(String pdfApercu) {
      this.pdfApercu = pdfApercu;
   }

   public String getPdfName() {
      return this.pdfName;
   }

   public void setPdfName(String pdfName) {
      this.pdfName = pdfName;
   }

   public String getPageSaisie() {
      return this.pageSaisie;
   }

   public void setPageSaisie(String pageSaisie) {
      this.pageSaisie = pageSaisie;
   }

   public String getDossier() {
      return this.dossier;
   }

   public void setDossier(String dossier) {
      if (dossier != null) {
         dossier = dossier.toUpperCase();
      }

      this.dossier = dossier;
   }

   public LinkedHashMap<String, String[]> getRubrique() {
      return this.rubrique;
   }

   public void setRubrique(LinkedHashMap<String, String[]> rubrique) {
      this.rubrique = rubrique;
   }

   public String[] getListeCritere() {
      return this.listeCritere;
   }

   public void setListeCritere(String[] listeCritere) throws Exception {
      this.listeCritere = listeCritere;
      this.formu = new Formulaire();
      this.formu.setObjet(this.getCritere());
      this.formu.makeChampFormu(listeCritere, new String[0], 4);
      if (this.getReq().getParameter(listeCritere[0]) != null) {
         this.makeCriterePlus();
         this.getData();
         this.makeChamp();
      }

   }

   public void setButtons(Button[] buttons) {
      if (buttons != null && buttons.length > 0) {
         List<Button> buttonList = new ArrayList(Arrays.asList(buttons));
         buttonList.add(new Button(this.getLien() + "?but=pageupload.jsp", "&id=" + this.getBase().getTuppleID() + "&dossier=" + this.getBase().getClass().getSimpleName() + "&nomtable=ATTACHER_FICHIER&procedure=GETSEQ_ATTACHER_FICHIER&bute=" + this.getReq().getQueryString().split("&")[0].split("=")[1] + "&nomprj=" + this.getBase().getClass().getSimpleName(), "Attacher Fichier", "btn btn-info", (String)null, (String)null));
         this.buttons = (Button[])buttonList.toArray(new Button[0]);
      } else {
         this.buttons = buttons;
      }

   }

   public void setButtons(List<Button> buttons) {
      if (buttons != null && !buttons.isEmpty()) {
         buttons.add(new Button(this.getLien() + "?but=pageupload.jsp", "&id=" + this.getBase().getTuppleID() + "&dossier=" + this.getBase().getClass().getSimpleName() + "&nomtable=ATTACHER_FICHIER&procedure=GETSEQ_ATTACHER_FICHIER&bute=" + this.getReq().getQueryString().split("&")[0].split("=")[1] + "&nomprj=" + this.getBase().getClass().getSimpleName(), "Attacher Fichier", "btn btn-info", (String)null, (String)null));
         this.buttons = (Button[])buttons.toArray(new Button[0]);
      } else {
         this.buttons = (Button[])buttons.toArray(new Button[0]);
      }

   }

   public Button[] getButtons() {
      return this.buttons;
   }

   public void setOnglets(OngletOP[] onglets) {
      this.onglets = onglets;
      if (onglets != null && onglets.length > 0) {
         for(int i = 0; i < onglets.length; ++i) {
            onglets[i].setOnePage(this.isOnePage());
         }
      }

   }

   public void setOnglets(List<OngletOP> onglets) {
      this.setOnglets((OngletOP[])onglets.toArray(new OngletOP[0]));
   }

   public OngletOP[] getOnglets() {
      return this.onglets;
   }

   public String[] getOrdre() {
      return this.ordre;
   }

   public Button getButton(String nom) {
      for(int i = 0; i < this.buttons.length; ++i) {
         if (this.buttons[i].getNom() != null && this.buttons[i].getNom().compareToIgnoreCase(nom) == 0) {
            return this.buttons[i];
         }
      }

      return null;
   }

   public String getOngletsHtml() {
      String retour = "";
      if (this.onglets != null && this.onglets.length > 0) {
         for(int i = 0; i < this.onglets.length; ++i) {
            retour = retour + this.onglets[i].getHtml();
         }
      }

      return retour;
   }

   public String getButtonsHtml() {
      String retour = "";
      if (this.buttons != null && this.buttons.length > 0) {
         for(int i = 0; i < this.buttons.length; ++i) {
            retour = retour + this.buttons[i].getHtml();
         }
      }

      return retour;
   }

   private String escapeHtmlAttribute(String value) {
      return value == null ? "" : value.replace("&", "&amp;").replace("\"", "&quot;").replace("'", "&#39;").replace("<", "&lt;").replace(">", "&gt;");
   }

   private String getFicheActionsCss() {
      StringBuilder css = new StringBuilder();
      css.append("<style>\n");
      css.append(".apj-fiche-actions-pending > .box-footer {\n");
      css.append("    visibility: hidden !important;\n");
      css.append("}\n");
      css.append(".apj-fiche-generic-actions {\n");
      css.append("    display: flex;\n");
      css.append("    flex-wrap: wrap;\n");
      css.append("    align-items: center;\n");
      css.append("    justify-content: flex-end;\n");
      css.append("    gap: 8px;\n");
      css.append("    margin: 0 0 20px 0;\n");
      css.append("}\n");
      css.append(".apj-fiche-generic-actions .btn i {\n");
      css.append("    font-size: 20px;\n");
      css.append("}\n");
      css.append(".apj-fiche-generic-actions .btn:hover {\n");
      css.append("    background-color: var(--Onyx-035);\n");
      css.append("}\n");
      css.append(".apj-fiche-more {\n");
      css.append("    display: inline-block;\n");
      css.append("    position: relative;\n");
      css.append("}\n");
      css.append(".dropup.apj-fiche-more.pull-right {\n");
      css.append("    margin-top: 0;\n");
      css.append("    margin-right: 8px;\n");
      css.append("    margin-left: 0;\n");
      css.append("}\n");
      css.append(".apj-fiche-more .dropdown-menu {\n");
      css.append("    left: 0;\n");
      css.append("    right: auto;\n");
      css.append("    min-width: 220px;\n");
      css.append("    padding: 4px 0;\n");
      css.append("}\n");
      css.append(".apj-fiche-more.open > .dropdown-menu {\n");
      css.append("    display: block;\n");
      css.append("}\n");
      css.append(".apj-fiche-more .dropdown-menu > li > a,\n");
      css.append(".apj-fiche-more .dropdown-menu > li > button,\n");
      css.append(".apj-fiche-more .dropdown-menu > li > form {\n");
      css.append("    display: block;\n");
      css.append("    width: 100%;\n");
      css.append("    margin: 0 !important;\n");
      css.append("    float: none !important;\n");
      css.append("    text-align: left;\n");
      css.append("}\n");
      css.append(".apj-fiche-more .dropdown-menu .btn {\n");
      css.append("    display: block;\n");
      css.append("    width: 100%;\n");
      css.append("    margin: 0 !important;\n");
      css.append("    padding: 8px 16px;\n");
      css.append("    border: 0;\n");
      css.append("    float: none !important;\n");
      css.append("    background: transparent;\n");
      css.append("    text-align: left;\n");
      css.append("    color: var(--Text-primary, #333);\n");
      css.append("}\n");
      css.append(".apj-fiche-more .dropdown-menu .btn:hover {\n");
      css.append("    background: var(--Onyx-025, #f5f5f5);\n");
      css.append("}\n");
      css.append(".apj-fiche-more .dropdown-menu .btn-danger {\n");
      css.append("    color: var(--Error-base, #E22424);\n");
      css.append("}\n");
      css.append(".apj-fiche-more .dropdown-menu .divider {\n");
      css.append("    margin: 4px 0;\n");
      css.append("}\n");
      css.append("</style>\n");
      return css.toString();
   }

   private String getFicheActionsJs() {
      StringBuilder js = new StringBuilder();
      js.append("<script>\n");
      js.append("(function (window, document) {\n");
      js.append("    'use strict';\n\n");
      js.append("    function boot() {\n");
      js.append("        if (window.ApjFicheActions) {\n");
      js.append("            window.ApjFicheActions.initAll();\n");
      js.append("            return;\n");
      js.append("        }\n\n");
      js.append("        var api = {};\n");
      js.append("        var scheduled = false;\n\n");
      js.append("        function textOf(node) {\n");
      js.append("            if (!node) { return ''; }\n");
      js.append("            var clone = node.cloneNode(true);\n");
      js.append("            var icons = clone.querySelectorAll ? clone.querySelectorAll('i, svg, .material-symbols-rounded, .glyphicon, .fa') : [];\n");
      js.append("            for (var i = 0; i < icons.length; i++) {\n");
      js.append("                if (icons[i].parentNode) { icons[i].parentNode.removeChild(icons[i]); }\n");
      js.append("            }\n");
      js.append("            return (clone.textContent || '').replace(/\\s+/g, ' ').trim().toLowerCase();\n");
      js.append("        }\n\n");
      js.append("        function isGenericLabel(label) {\n");
      js.append("            return label === 'modifier' || label === 'dupliquer' || label === 'nouveau' ||\n");
      js.append("                label === 'imprimer' || label === 'imprimer en pdf' ||\n");
      js.append("                label === 'attacher fichier' || label === 'attacher un fichier';\n");
      js.append("        }\n\n");
      js.append("        function actionButton(root) {\n");
      js.append("            if (!root) { return null; }\n");
      js.append("            if (root.classList && root.classList.contains('btn')) { return root; }\n");
      js.append("            return root.querySelector ? root.querySelector('.btn') : null;\n");
      js.append("        }\n\n");
      js.append("        function addQuery(url, key, value) {\n");
      js.append("            if (!url) { return ''; }\n");
      js.append("            return url + (url.indexOf('?') >= 0 ? '&' : '?') + key + '=' + encodeURIComponent(value == null ? '' : value);\n");
      js.append("        }\n\n");
      js.append("        function saisieUrl(marker, configuredPage) {\n");
      js.append("            var page = configuredPage || '';\n");
      js.append("            if (!page) { return ''; }\n");
      js.append("            if (/^https?:\\/\\//i.test(page) || page.charAt(0) === '/' || page.indexOf('?but=') >= 0 || page.indexOf('module.jsp?') >= 0) {\n");
      js.append("                return page;\n");
      js.append("            }\n");
      js.append("            var moduleUrl = marker.getAttribute('data-module-url') || 'module.jsp';\n");
      js.append("            var query = '';\n");
      js.append("            var queryIndex = page.indexOf('?');\n");
      js.append("            if (queryIndex >= 0) {\n");
      js.append("                query = page.substring(queryIndex + 1);\n");
      js.append("                page = page.substring(0, queryIndex);\n");
      js.append("            }\n");
      js.append("            var result = moduleUrl + (moduleUrl.indexOf('?') >= 0 ? '&' : '?') + 'but=' + page;\n");
      js.append("            return query ? result + '&' + query : result;\n");
      js.append("        }\n\n");
      js.append("        function hrefOf(action) {\n");
      js.append("            return action && action.button ? action.button.getAttribute('href') || '' : '';\n");
      js.append("        }\n\n");
      js.append("        function deriveSaisieUrl(href, mode, id) {\n");
      js.append("            if (!href) { return ''; }\n");
      js.append("            try {\n");
      js.append("                var url = new window.URL(href, document.baseURI);\n");
      js.append("                if (mode === 'nouveau') {\n");
      js.append("                    url.searchParams.delete('id');\n");
      js.append("                    url.searchParams.delete('acte');\n");
      js.append("                } else {\n");
      js.append("                    url.searchParams.set('id', id || '');\n");
      js.append("                    url.searchParams.set('acte', mode);\n");
      js.append("                }\n");
      js.append("                return url.href;\n");
      js.append("            } catch (error) {\n");
      js.append("                return '';\n");
      js.append("            }\n");
      js.append("        }\n\n");
      js.append("        function makeLink(label, href, icon) {\n");
      js.append("            var link = document.createElement('a');\n");
      js.append("            link.className = 'btn btn-tertiary pull-right';\n");
      js.append("            link.href = href;\n");
      js.append("            link.innerHTML = '<i class=\"material-symbols-rounded\">' + icon + '</i><span>' + label + '</span>';\n");
      js.append("            return link;\n");
      js.append("        }\n\n");
      js.append("        function decorateExisting(action, label, icon) {\n");
      js.append("            if (!action || !action.button) { return null; }\n");
      js.append("            action.button.classList.remove('btn-primary', 'btn-secondary', 'btn-danger', 'btn-default', 'btn-info', 'btn-success', 'btn-warning');\n");
      js.append("            action.button.classList.remove('pull-left', 'pull-right');\n");
      js.append("            if (action.root !== action.button && action.root.classList) { action.root.classList.remove('pull-left', 'pull-right'); }\n");
      js.append("            action.button.classList.add('btn-tertiary', 'pull-right');\n");
      js.append("            action.button.innerHTML = '<i class=\"material-symbols-rounded\">' + icon + '</i><span>' + label + '</span>';\n");
      js.append("            return action.root;\n");
      js.append("        }\n\n");
      js.append("        function makePdfButton(downloadUrl, previewUrl, name) {\n");
      js.append("            var button = document.createElement('button');\n");
      js.append("            button.type = 'button';\n");
      js.append("            button.className = 'btn btn-tertiary pull-right';\n");
      js.append("            button.setAttribute('data-url', previewUrl);\n");
      js.append("            button.setAttribute('data-dl', downloadUrl);\n");
      js.append("            button.setAttribute('data-kind', 'pdf');\n");
      js.append("            button.setAttribute('data-name', name || 'PDF');\n");
      js.append("            button.innerHTML = '<i class=\"material-symbols-rounded\">print</i><span>Imprimer</span>';\n");
      js.append("            button.addEventListener('click', function () {\n");
      js.append("                if (typeof window.openPreview === 'function') {\n");
      js.append("                    window.openPreview(button.dataset.url, button.dataset.kind, button.dataset.name, button.dataset.dl);\n");
      js.append("                } else {\n");
      js.append("                    window.open(button.dataset.url, '_blank');\n");
      js.append("                }\n");
      js.append("            });\n");
      js.append("            return button;\n");
      js.append("        }\n\n");
      js.append("        function findTitle(root) {\n");
      js.append("            if (!root) { return null; }\n");
      js.append("            var children = root.children;\n");
      js.append("            for (var i = 0; i < children.length; i++) {\n");
      js.append("                if (children[i].classList && children[i].classList.contains('box-title')) { return children[i]; }\n");
      js.append("            }\n");
      js.append("            return root.querySelector('.box-title');\n");
      js.append("        }\n\n");
      js.append("        function directFooter(body) {\n");
      js.append("            if (!body) { return null; }\n");
      js.append("            for (var i = 0; i < body.children.length; i++) {\n");
      js.append("                if (body.children[i].classList && body.children[i].classList.contains('box-footer')) { return body.children[i]; }\n");
      js.append("            }\n");
      js.append("            return body.querySelector('.box-footer');\n");
      js.append("        }\n\n");
      js.append("        function normalizeType(button) {\n");
      js.append("            var supported = ['btn-danger', 'btn-primary', 'btn-secondary', 'btn-tertiary'];\n");
      js.append("            for (var i = 0; i < supported.length; i++) {\n");
      js.append("                if (button.classList.contains(supported[i])) { return supported[i]; }\n");
      js.append("            }\n");
      js.append("            var legacy = ['btn-default', 'btn-info', 'btn-success', 'btn-warning'];\n");
      js.append("            for (var j = 0; j < legacy.length; j++) { button.classList.remove(legacy[j]); }\n");
      js.append("            button.classList.add('btn-secondary');\n");
      js.append("            return 'btn-secondary';\n");
      js.append("        }\n\n");
      js.append("        function collectFooter(footer) {\n");
      js.append("            var result = [];\n");
      js.append("            var group = 0;\n");
      js.append("            var primarySeen = false;\n");
      js.append("            var children = Array.prototype.slice.call(footer.children);\n");
      js.append("            for (var i = 0; i < children.length; i++) {\n");
      js.append("                var root = children[i];\n");
      js.append("                if (root.classList && root.classList.contains('separator')) { group++; continue; }\n");
      js.append("                var button = actionButton(root);\n");
      js.append("                if (!button) { continue; }\n");
      js.append("                var type = normalizeType(button);\n");
      js.append("                if (type === 'btn-primary') {\n");
      js.append("                    if (primarySeen) { button.classList.remove('btn-primary'); button.classList.add('btn-secondary'); type = 'btn-secondary'; }\n");
      js.append("                    else { primarySeen = true; }\n");
      js.append("                }\n");
      js.append("                result.push({ root: root, button: button, label: textOf(button), type: type, group: group, index: i });\n");
      js.append("            }\n");
      js.append("            return result;\n");
      js.append("        }\n\n");
      js.append("        function priority(action) {\n");
      js.append("            if (action.type === 'btn-primary') { return 0; }\n");
      js.append("            if (action.type === 'btn-secondary') { return 1; }\n");
      js.append("            if (action.type === 'btn-tertiary') { return 2; }\n");
      js.append("            return 3;\n");
      js.append("        }\n\n");
      js.append("        function sortActions(actions) {\n");
      js.append("            return actions.sort(function (a, b) {\n");
      js.append("                var difference = priority(a) - priority(b);\n");
      js.append("                return difference === 0 ? a.index - b.index : difference;\n");
      js.append("            });\n");
      js.append("        }\n\n");
      js.append("        function removeRoot(action) {\n");
      js.append("            if (action && action.root && action.root.parentNode) { action.root.parentNode.removeChild(action.root); }\n");
      js.append("        }\n\n");
      js.append("        function menuItem(menu, action, lastGroup) {\n");
      js.append("            if (lastGroup.value !== null && action.group !== lastGroup.value) {\n");
      js.append("                var divider = document.createElement('li');\n");
      js.append("                divider.className = 'divider';\n");
      js.append("                divider.setAttribute('role', 'separator');\n");
      js.append("                menu.appendChild(divider);\n");
      js.append("            }\n");
      js.append("            var item = document.createElement('li');\n");
      js.append("            item.appendChild(action.root);\n");
      js.append("            menu.appendChild(item);\n");
      js.append("            lastGroup.value = action.group;\n");
      js.append("        }\n\n");
      js.append("        function closeDropdowns(except) {\n");
      js.append("            var opened = document.querySelectorAll('.apj-fiche-more.open');\n");
      js.append("            for (var i = 0; i < opened.length; i++) {\n");
      js.append("                if (opened[i] === except) { continue; }\n");
      js.append("                opened[i].classList.remove('open');\n");
      js.append("                var button = opened[i].querySelector('.dropdown-toggle');\n");
      js.append("                if (button) { button.setAttribute('aria-expanded', 'false'); }\n");
      js.append("            }\n");
      js.append("        }\n\n");
      js.append("        function makeDropdown(actions) {\n");
      js.append("            var wrapper = document.createElement('div');\n");
      js.append("            wrapper.className = 'dropup apj-fiche-more pull-right';\n");
      js.append("            var toggle = document.createElement('button');\n");
      js.append("            toggle.type = 'button';\n");
      js.append("            toggle.className = 'btn btn-secondary dropdown-toggle';\n");
      js.append("            toggle.setAttribute('aria-haspopup', 'true');\n");
      js.append("            toggle.setAttribute('aria-expanded', 'false');\n");
      js.append("            toggle.setAttribute('aria-label', 'Autres actions');\n");
      js.append("            toggle.innerHTML = '<span>Autres actions</span><i class=\"material-symbols-rounded\">more_horiz</i>';\n");
      js.append("            var menu = document.createElement('ul');\n");
      js.append("            menu.className = 'dropdown-menu dropdown-menu-right';\n");
      js.append("            var lastGroup = { value: null };\n");
      js.append("            for (var i = 0; i < actions.length; i++) { menuItem(menu, actions[i], lastGroup); }\n");
      js.append("            toggle.addEventListener('click', function (event) {\n");
      js.append("                event.preventDefault();\n");
      js.append("                event.stopPropagation();\n");
      js.append("                var opening = !wrapper.classList.contains('open');\n");
      js.append("                closeDropdowns(wrapper);\n");
      js.append("                wrapper.classList.toggle('open', opening);\n");
      js.append("                toggle.setAttribute('aria-expanded', opening ? 'true' : 'false');\n");
      js.append("            });\n");
      js.append("            wrapper.appendChild(toggle);\n");
      js.append("            wrapper.appendChild(menu);\n");
      js.append("            return wrapper;\n");
      js.append("        }\n\n");
      js.append("        function appendPrintAction(bar, marker, generic) {\n");
      js.append("            var existing = generic.imprimer || generic['imprimer en pdf'];\n");
      js.append("            var explicitlyConfigured = marker.hasAttribute('data-page-pdf') || marker.hasAttribute('data-pdf-apercu');\n");
      js.append("            if (!explicitlyConfigured) {\n");
      js.append("                var existingRoot = decorateExisting(existing, 'Imprimer', 'print');\n");
      js.append("                if (existingRoot) { bar.appendChild(existingRoot); }\n");
      js.append("                return;\n");
      js.append("            }\n");
      js.append("            removeRoot(existing);\n");
      js.append("            var downloadUrl = marker.getAttribute('data-page-pdf') || '';\n");
      js.append("            var previewUrl = marker.getAttribute('data-pdf-apercu') || '';\n");
      js.append("            if (downloadUrl && previewUrl) {\n");
      js.append("                bar.appendChild(makePdfButton(downloadUrl, previewUrl, marker.getAttribute('data-pdf-name') || 'PDF'));\n");
      js.append("            }\n");
      js.append("        }\n\n");
      js.append("        function appendUploadAction(bar, generic) {\n");
      js.append("            var upload = generic['attacher fichier'] || generic['attacher un fichier'];\n");
      js.append("            var root = decorateExisting(upload, 'Attacher un fichier', 'attach_file');\n");
      js.append("            if (root) { bar.appendChild(root); }\n");
      js.append("        }\n\n");
      js.append("        function appendSaisieActions(bar, marker, generic, id) {\n");
      js.append("            var modifier = generic.modifier;\n");
      js.append("            var duplicate = generic.dupliquer;\n");
      js.append("            var nouveau = generic.nouveau;\n");
      js.append("            if (marker.hasAttribute('data-page-saisie')) {\n");
      js.append("                removeRoot(modifier); removeRoot(duplicate); removeRoot(nouveau);\n");
      js.append("                var configuredPage = marker.getAttribute('data-page-saisie') || '';\n");
      js.append("                var base = saisieUrl(marker, configuredPage);\n");
      js.append("                if (!base) { return; }\n");
      js.append("                bar.appendChild(makeLink('Dupliquer', addQuery(addQuery(base, 'id', id), 'acte', 'dupliquer'), 'content_copy'));\n");
      js.append("                bar.appendChild(makeLink('Modifier', addQuery(addQuery(base, 'id', id), 'acte', 'update'), 'edit'));\n");
      js.append("                bar.appendChild(makeLink('Nouveau', base, 'add'));\n");
      js.append("                return;\n");
      js.append("            }\n");
      js.append("            var modifierHref = hrefOf(modifier);\n");
      js.append("            var duplicateRoot = decorateExisting(duplicate, 'Dupliquer', 'content_copy');\n");
      js.append("            if (duplicateRoot) { bar.appendChild(duplicateRoot); }\n");
      js.append("            else {\n");
      js.append("                var duplicateHref = deriveSaisieUrl(modifierHref, 'dupliquer', id);\n");
      js.append("                if (duplicateHref) { bar.appendChild(makeLink('Dupliquer', duplicateHref, 'content_copy')); }\n");
      js.append("            }\n");
      js.append("            var modifierRoot = decorateExisting(modifier, 'Modifier', 'edit');\n");
      js.append("            if (modifierRoot) { bar.appendChild(modifierRoot); }\n");
      js.append("            var nouveauRoot = decorateExisting(nouveau, 'Nouveau', 'add');\n");
      js.append("            if (nouveauRoot) { bar.appendChild(nouveauRoot); }\n");
      js.append("            else {\n");
      js.append("                var nouveauHref = deriveSaisieUrl(modifierHref, 'nouveau', id);\n");
      js.append("                if (nouveauHref) { bar.appendChild(makeLink('Nouveau', nouveauHref, 'add')); }\n");
      js.append("            }\n");
      js.append("        }\n\n");
      js.append("        function insertGenericBar(body, title, bar) {\n");
      js.append("            if (!bar.children.length) { return; }\n");
      js.append("            if (title) { title.parentNode.insertBefore(bar, title.nextSibling); return; }\n");
      js.append("            var fiche = body.closest ? body.closest('.box-fiche') : null;\n");
      js.append("            if (fiche && fiche.parentNode) { fiche.parentNode.insertBefore(bar, fiche); }\n");
      js.append("            else { body.insertBefore(bar, body.firstChild); }\n");
      js.append("        }\n\n");
      js.append("        function process(marker) {\n");
      js.append("            if (!marker || marker.getAttribute('data-apj-actions-ready') === 'true') { return; }\n");
      js.append("            var body = marker.closest ? marker.closest('.box-body') : null;\n");
      js.append("            var footer = directFooter(body);\n");
      js.append("            if (!body || !footer) { return; }\n");
      js.append("            marker.setAttribute('data-apj-actions-ready', 'true');\n");
      js.append("            var pageRoot = marker.closest ? marker.closest('.content-wrapper') : null;\n");
      js.append("            var title = findTitle(pageRoot);\n");
      js.append("            var actions = collectFooter(footer);\n");
      js.append("            var generic = {};\n");
      js.append("            var specifics = [];\n");
      js.append("            for (var i = 0; i < actions.length; i++) {\n");
      js.append("                var action = actions[i];\n");
      js.append("                if (isGenericLabel(action.label)) {\n");
      js.append("                    if (!generic[action.label]) { generic[action.label] = action; }\n");
      js.append("                    else { removeRoot(action); }\n");
      js.append("                } else { specifics.push(action); }\n");
      js.append("            }\n");
      js.append("            var bar = document.createElement('div');\n");
      js.append("            bar.className = 'apj-fiche-generic-actions';\n");
      js.append("            var id = marker.getAttribute('data-object-id') || '';\n");
      js.append("            appendPrintAction(bar, marker, generic);\n");
      js.append("            appendUploadAction(bar, generic);\n");
      js.append("            appendSaisieActions(bar, marker, generic, id);\n");
      js.append("            insertGenericBar(body, title, bar);\n\n");
      js.append("            var candidates = [];\n");
      js.append("            for (var s = 0; s < specifics.length; s++) {\n");
      js.append("                var specific = specifics[s];\n");
      js.append("                var isPullLeft = specific.root.classList.contains('pull-left') || specific.button.classList.contains('pull-left');\n");
      js.append("                if (specific.label !== 'supprimer' && !isPullLeft) { candidates.push(specific); }\n");
      js.append("            }\n");
      js.append("            sortActions(candidates);\n");
      js.append("            var visibleCount = 0;\n");
      js.append("            var overflow = [];\n");
      js.append("            for (var c = 0; c < candidates.length; c++) {\n");
      js.append("                if (candidates[c].type !== 'btn-danger' && visibleCount < 3) { visibleCount++; }\n");
      js.append("                else { overflow.push(candidates[c]); }\n");
      js.append("            }\n");
      js.append("            if (overflow.length >= 2) {\n");
      js.append("                sortActions(overflow);\n");
      js.append("                footer.appendChild(makeDropdown(overflow));\n");
      js.append("            }\n");
      js.append("            body.classList.remove('apj-fiche-actions-pending');\n");
      js.append("        }\n\n");
      js.append("        api.markPending = function () {\n");
      js.append("            var markers = document.querySelectorAll('.apj-fiche-actions-config:not([data-apj-actions-ready=\"true\"])');\n");
      js.append("            for (var i = 0; i < markers.length; i++) {\n");
      js.append("                var body = markers[i].closest ? markers[i].closest('.box-body') : null;\n");
      js.append("                if (body) { body.classList.add('apj-fiche-actions-pending'); }\n");
      js.append("            }\n");
      js.append("        };\n\n");
      js.append("        api.initAll = function () {\n");
      js.append("            api.markPending();\n");
      js.append("            var markers = document.querySelectorAll('.apj-fiche-actions-config:not([data-apj-actions-ready=\"true\"])');\n");
      js.append("            for (var i = 0; i < markers.length; i++) { process(markers[i]); }\n");
      js.append("        };\n\n");
      js.append("        api.schedule = function () {\n");
      js.append("            if (scheduled) { return; }\n");
      js.append("            scheduled = true;\n");
      js.append("            window.setTimeout(function () { scheduled = false; api.initAll(); }, 0);\n");
      js.append("        };\n\n");
      js.append("        window.ApjFicheActions = api;\n");
      js.append("        document.addEventListener('click', function () { closeDropdowns(null); });\n");
      js.append("        document.addEventListener('keydown', function (event) {\n");
      js.append("            if (event.key === 'Escape' || event.keyCode === 27) { closeDropdowns(null); }\n");
      js.append("        });\n");
      js.append("        document.addEventListener('DOMContentLoaded', api.schedule);\n");
      js.append("        document.addEventListener('dynamicContentLoaded', api.schedule);\n");
      js.append("        api.markPending();\n");
      js.append("        api.schedule();\n");
      js.append("    }\n\n");
      js.append("    boot();\n");
      js.append("})(window, document);\n");
      js.append("</script>\n");
      return js.toString();
   }

   public String getFicheActionsHtml() {
      String id = this.getBase() == null ? "" : this.getBase().getTuppleID();
      Object sessionLink = this.getReq() == null ? null : this.getReq().getSession().getAttribute("lien");
      String moduleUrl = sessionLink == null ? "module.jsp" : sessionLink.toString();
      String resolvedPdfName = this.getPdfName();
      if (resolvedPdfName == null || resolvedPdfName.trim().length() == 0) {
         resolvedPdfName = this.getTitre() != null && this.getTitre().trim().length() != 0 ? this.getTitre() : "PDF";
         if (id.length() > 0) {
            resolvedPdfName = resolvedPdfName + " " + id;
         }
      }

      StringBuilder html = new StringBuilder();
      html.append("<span class=\"apj-fiche-actions-config\" hidden");
      if (this.getPageSaisie() != null) {
         html.append(" data-page-saisie=\"").append(this.escapeHtmlAttribute(this.getPageSaisie())).append("\"");
      }

      if (this.getPagePdf() != null) {
         html.append(" data-page-pdf=\"").append(this.escapeHtmlAttribute(this.getPagePdf())).append("\"");
      }

      if (this.getPdfApercu() != null) {
         html.append(" data-pdf-apercu=\"").append(this.escapeHtmlAttribute(this.getPdfApercu())).append("\"");
      }

      html.append(" data-pdf-name=\"").append(this.escapeHtmlAttribute(resolvedPdfName)).append("\"").append(" data-object-id=\"").append(this.escapeHtmlAttribute(id)).append("\"").append(" data-module-url=\"").append(this.escapeHtmlAttribute(moduleUrl)).append("\"></span>\n");
      html.append(this.getFicheActionsCss());
      html.append(this.getFicheActionsJs());
      return html.toString();
   }

   public OngletOP getOnglet(String name) {
      for(int i = 0; i < this.onglets.length; ++i) {
         if (this.onglets[i].getNom().compareToIgnoreCase(name) == 0) {
            return this.onglets[i];
         }
      }

      return null;
   }

   public void setOrdre(String[] ordre) {
      this.ordre = ordre;
      Champ[] listeChamp = this.getListeChamp();
      Champ[] listeVaovao = new Champ[listeChamp.length];
      int index = 0;

      for(String nomOrdre : ordre) {
         for(Champ champ : listeChamp) {
            if (champ.getNom().equalsIgnoreCase(nomOrdre)) {
               listeVaovao[index++] = champ;
               break;
            }
         }
      }

      for(Champ champ : listeChamp) {
         boolean dejaPris = false;

         for(String nomOrdre : ordre) {
            if (champ.getNom().equalsIgnoreCase(nomOrdre)) {
               dejaPris = true;
               break;
            }
         }

         if (!dejaPris && index < listeVaovao.length) {
            listeVaovao[index++] = champ;
         }
      }

      this.setListeChamp(listeVaovao);
   }

   public String getNomColonneMere() {
      return this.nomColonneMere;
   }

   public void setNomColonneMere(String nomColonneMere) {
      this.nomColonneMere = nomColonneMere;
   }

   public String getNomClasseFilleADuplique() {
      return this.nomClasseFilleADuplique;
   }

   public void setNomClasseFilleADuplique(String nomClasseFilleADuplique) {
      this.nomClasseFilleADuplique = nomClasseFilleADuplique;
   }

   public String getTitre() {
      return this.titre;
   }

   public void setTitre(String titre) {
      this.titre = titre;
   }

   public PageConsulte() {
   }

   public boolean isCanUploadFile() {
      return this.canUploadFile;
   }

   public void setCanUploadFile(boolean canUploadFile) {
      this.canUploadFile = canUploadFile;
   }

   public String getFichier_table_cible() {
      return this.fichier_table_cible;
   }

   public void setFichier_table_cible(String fichier_table_cible) {
      this.fichier_table_cible = fichier_table_cible;
   }

   public String getFichier_table_procedure() {
      return this.fichier_table_procedure;
   }

   public void setFichier_table_procedure(String fichier_table_procedure) {
      this.fichier_table_procedure = fichier_table_procedure;
   }

   public PageConsulte(ClassMAPTable o, HttpServletRequest req, UserEJB u) throws Exception {
      this.setCritere(o);
      if (req == null || req.getParameter(o.getAttributIDName()) != null && !req.getParameter(o.getAttributIDName()).equalsIgnoreCase("")) {
         this.setReq(req);
         this.makeCritere();
         this.setUtilisateur(u);
         this.getData();
         this.makeChamp();
      } else {
         throw new Exception("Pas d identifiant");
      }
   }

   public void getData() throws Exception {
      ClassMAPTable[] result = (ClassMAPTable[])this.getUtilisateur().getData(this.getCritere(), (String[])null, (String[])null, (Connection)null, "");
      if (result != null && result.length != 0) {
         result[0].setNomTable(this.getCritere().getNomTable());
         this.setBase(result[0]);
      } else {
         throw new Exception("Pas de resultat pour votre consultation");
      }
   }

   public void makeChamp() throws Exception {
      Champ[] listeChamp = null;
      bean.Champ[] t = ListeColonneTable.getFromListe(this.getBase(), (Connection)null);
      listeChamp = new Champ[t.length];

      for(int i = 0; i < t.length; ++i) {
         listeChamp[i] = new Champ(t[i].getNomColonne());
         listeChamp[i].setObjet(this.getBase());
         listeChamp[i].setLibelle(t[i].getLibelleAfficheAnnotation());
         Object tempVal = CGenUtil.getValeurFieldByMethod(this.getBase(), t[i].getNomColonne());
         String valeur = String.valueOf(tempVal);
         if (valeur != null && valeur.contains("'")) {
            valeur = valeur.replaceAll("'", "&apos;");
         }

         if (valeur != null && valeur.contains("\"")) {
            valeur = valeur.replaceAll("\"", " ");
         }

         if (tempVal == null) {
            valeur = "";
         } else if (t[i].getTypeJava().compareToIgnoreCase("java.sql.Date") == 0) {
            valeur = Utilitaire.formatterDaty(valeur);
         } else if (t[i].getTypeJava().compareToIgnoreCase("double") == 0) {
            valeur = Utilitaire.formaterAr(valeur);
         }

         listeChamp[i].setValeur(valeur);
         listeChamp[i].setUserEJB(this.getUtilisateur());
      }

      this.setListeChamp(listeChamp);
   }

   public void makeCritere() throws Exception {
      String valeur = this.getReq().getParameter(this.getCritere().getAttributIDName());
      Field f = CGenUtil.getField(this.getCritere(), this.getCritere().getAttributIDName());
      if ((f.getName().compareToIgnoreCase("refuser") != 0 || !f.getType().equals("int")) && !f.getType().equals("Integer")) {
         CGenUtil.setValChamp(this.getCritere(), f, valeur);
      } else {
         CGenUtil.setValChamp(this.getCritere(), f, Integer.parseInt(valeur));
      }

   }

   public void makeCriterePlus() throws Exception {
      Field id = CGenUtil.getField(this.getCritere(), this.getCritere().getAttributIDName());
      if ((id.getName().compareToIgnoreCase("refuser") != 0 || !id.getType().equals("int")) && !id.getType().equals("Integer")) {
         CGenUtil.setValChamp(this.getCritere(), id, "");
      } else {
         CGenUtil.setValChamp(this.getCritere(), id, Integer.parseInt(""));
      }

      for(int i = 0; i < this.getListeCritere().length; ++i) {
         String valeur = this.getReq().getParameter(this.getListeCritere()[i]);
         Field f = CGenUtil.getField(this.getCritere(), this.getListeCritere()[i]);
         CGenUtil.setValChamp(this.getCritere(), f, valeur);
      }

   }

   public Champ[] getListeChamp() {
      return this.listeChamp;
   }

   public void setListeChamp(Champ[] listeChamp) {
      this.listeChamp = listeChamp;
   }

   public String getDuplicateButtonJS(String pageModif, String id) {
      pageModif = pageModif.split("&")[0];
      return "<script>document.addEventListener('DOMContentLoaded', function () {\n    // CrÃ©ation du lien\n    const btnLink = document.createElement('a');\n\n    // Classes Bootstrap (Ã  adapter selon tes besoins)\n    btnLink.classList.add('btn', 'btn-secondary', 'pull-right');\n    btnLink.style.marginRight = '10px';\n\n    // Attributs de base\n    btnLink.href = '" + this.getReq().getSession().getValue("lien") + "?but=" + pageModif + "&acte=dupliquer&id=" + id + "';\n    btnLink.textContent = 'Dupliquer';\n\n    // Endroit oÃ¹ l'insÃ©rer\n    const container = document.querySelector('.box-footer');\n    if (container) {\n        // On cherche tous les .btn-secondary du container\n        const secondaryBtns = container.querySelectorAll('.btn-secondary');\n        if (secondaryBtns.length > 0) {\n            // On l'insÃ¨re aprÃ¨s le DERNIER btn-secondary\n            const lastSecondary = secondaryBtns[secondaryBtns.length - 1];\n            lastSecondary.insertAdjacentElement('afterend', btnLink);\n        } else {\n            const primaryBtns = container.querySelectorAll('.btn-primary');\n            if (primaryBtns.length > 0) {\n                // Aucun secondary, on l'insÃ¨re aprÃ¨s le DERNIER btn-primary\n                const lastPrimary = primaryBtns[primaryBtns.length - 1];\n                lastPrimary.insertAdjacentElement('afterend', btnLink);\n            } else {\n                // Ni secondary ni primary, on ajoute normalement\n                container.appendChild(btnLink);\n            }\n        }\n    }\n});</script>";
   }

   public void makeHtml() {
      Properties prop = CynthiaConf.load();
      String temp = "";
      Class[] var10000 = new Class[]{Integer.TYPE};
      if (this.getListeChamp().length < 13) {
         temp = temp + "<div class='row'>";
         temp = temp + "<div class='col-md-12'>";
         temp = temp + "<table class='table table-bordered'>";
         int nbChampAdditionel = 0;
         if (this.getChampAdditionnel() != null) {
            nbChampAdditionel = this.getChampAdditionnel().length;
         }

         for(int i = 0; i < this.getListeChamp().length + nbChampAdditionel; ++i) {
            Champ champ;
            if (i < this.getListeChamp().length) {
               champ = this.getListeChamp()[i];
            } else {
               champ = this.getListeChamp()[i - this.getListeChamp().length];
            }

            String lienDebut = champ.getLien() == null ? "" : " <a href='" + champ.getLien().getLien() + "&" + champ.getLien().getQueryString() + champ.getValeur() + "'>";
            String lienFin = champ.getLien() == null ? "" : "</a>";
            if (champ.getTypeData().compareToIgnoreCase("date") == 0) {
            }

            if (champ.isPhoto()) {
               temp = temp + "<tr>";
               temp = temp + "<td class='" + champ.getCssLibelle() + "'><B>" + champ.getLibelleAfficheAnnotation() + "</B></td>";
               temp = temp + "<td>" + lienDebut + "<img src='" + prop.getProperty("cdnReadUri") + champ.getValeur() + "' alt='" + champ.getValeur() + "' style='width:100%;'/>" + lienFin + " </td>";
               temp = temp + "</tr>";
            } else if (champ.getVisible()) {
               temp = temp + "<tr>";
               temp = temp + "<td class='" + champ.getCssLibelle() + "'><B>" + champ.getLibelleAfficheAnnotation() + "</B></td>";
               if (champ.getNom().compareToIgnoreCase("etat") == 0 && this.getBase() instanceof ClassEtat) {
                  temp = temp + "<td>" + lienDebut + "<b>" + ((ClassEtat)this.getBase()).chaineEtat() + "</b>" + lienFin + "</td>";
               } else {
                  String css = "";
                  if (champ.getLibelleAfficheAnnotation().contains("mail")) {
                     css = "style='text-transform: lowercase;'";
                  }

                  temp = temp + "<td " + css + ">" + lienDebut + champ.getValeur() + lienFin + "</td>";
               }

               temp = temp + "</tr>";
            }
         }

         temp = temp + "<input type='hidden' name='id' value='" + this.getListeChamp()[0].getValeur() + "'/>";
         temp = temp + "</table>";
         temp = temp + "</div></div>";
      } else {
         int nb2 = this.getListeChamp().length / 2;
         temp = temp + "<div class='row'>";
         temp = temp + "<div class='col-md-6'>";
         temp = temp + "<table class='table table-bordered'>";

         for(int i = 0; i < nb2; ++i) {
            Champ champ = this.getListeChamp()[i];
            String lienDebut = champ.getLien() == null ? "" : " <a href='" + champ.getLien().getLien() + "&" + champ.getLien().getQueryString() + this.getListeChamp()[i].getValeur() + "'>";
            String lienFin = champ.getLien() == null ? "" : "</a>";
            if (this.getListeChamp()[i].getTypeData().compareToIgnoreCase("date") == 0) {
            }

            if (this.getListeChamp()[i].isPhoto()) {
               temp = temp + "<tr>";
               temp = temp + "<td class='" + this.getListeChamp()[i].getCssLibelle() + "'><B>" + this.getListeChamp()[i].getLibelleAfficheAnnotation() + "</B></td>";
               temp = temp + "<td>" + lienDebut + "<img src='" + prop.getProperty("cdnReadUri") + this.getListeChamp()[i].getValeur() + "' alt='" + this.getListeChamp()[i].getValeur() + "' style='width:100%;'/>" + lienFin + " </td>";
               temp = temp + "</tr>";
            } else if (this.getListeChamp()[i].getVisible()) {
               temp = temp + "<tr>";
               temp = temp + "<td class='" + this.getListeChamp()[i].getCssLibelle() + "'><B>" + this.getListeChamp()[i].getLibelleAfficheAnnotation() + "</B></td>";
               if (this.getListeChamp()[i].getNom().compareToIgnoreCase("etat") == 0 && this.getBase() instanceof ClassEtat) {
                  temp = temp + "<td>" + lienDebut + "<b>" + ((ClassEtat)this.getBase()).chaineEtat() + "</b>" + lienFin + "</td>";
               } else {
                  String css = "";
                  if (this.getListeChamp()[i].getLibelleAfficheAnnotation().contains("mail")) {
                     css = "style='text-transform: lowercase;'";
                  }

                  temp = temp + "<td " + css + ">" + lienDebut + this.getListeChamp()[i].getValeur() + lienFin + "</td>";
               }

               temp = temp + "</tr>";
            }
         }

         temp = temp + "</table>";
         temp = temp + "</div>";
         temp = temp + "<div class='col-md-6'>";
         temp = temp + "<table class='table table-bordered'>";

         for(int i = nb2; i < this.getListeChamp().length; ++i) {
            Champ champ = this.getListeChamp()[i];
            String lienDebut = champ.getLien() == null ? "" : " <a href='" + champ.getLien().getLien() + "&" + champ.getLien().getQueryString() + this.getListeChamp()[i].getValeur() + "'>";
            String lienFin = champ.getLien() == null ? "" : "</a>";
            if (this.getListeChamp()[i].getTypeData().compareToIgnoreCase("date") == 0) {
            }

            if (this.getListeChamp()[i].isPhoto()) {
               temp = temp + "<tr>";
               temp = temp + "<td class='" + this.getListeChamp()[i].getCssLibelle() + "'><B>" + this.getListeChamp()[i].getLibelleAfficheAnnotation() + "</B></td>";
               temp = temp + "<td>" + lienDebut + "<img src='" + prop.getProperty("cdnReadUri") + this.getListeChamp()[i].getValeur() + "' alt='" + this.getListeChamp()[i].getValeur() + "' style='width:100%;'/>" + lienFin + " </td>";
               temp = temp + "</tr>";
            } else if (this.getListeChamp()[i].getVisible()) {
               temp = temp + "<tr>";
               temp = temp + "<td class='" + this.getListeChamp()[i].getCssLibelle() + "'><B>" + this.getListeChamp()[i].getLibelleAfficheAnnotation() + "</B></td>";
               if (this.getListeChamp()[i].getNom().compareToIgnoreCase("etat") == 0 && this.getBase() instanceof ClassEtat) {
                  temp = temp + "<td>" + lienDebut + "<b>" + ((ClassEtat)this.getBase()).chaineEtat() + "</b>" + lienFin + "</td>";
               } else {
                  temp = temp + "<td>" + lienDebut + this.getListeChamp()[i].getValeur() + lienFin + "</td>";
               }

               temp = temp + "</tr>";
            }
         }

         temp = temp + "</table>";
         temp = temp + "</div>";
         temp = temp + "</div>";
      }

      this.setHtml(temp);
   }

   public void makeHtmlTemplate() throws Exception {
      Properties prop = CynthiaConf.load();
      String temp = "";
      Class[] var10000 = new Class[]{Integer.TYPE};
      if (this.getRubrique() == null) {
         temp = temp + "<div class='fiche-details-container'>";

         for(int i = 0; i < this.getListeChamp().length; ++i) {
            if (this.getListeChamp()[i].getNom().equalsIgnoreCase("id")) {
               this.getListeChamp()[i].setVisible(false);
            }

            if (this.getListeChamp()[i].getNom().equalsIgnoreCase("motsClesss")) {
               this.getListeChamp()[i].setVisible(false);
            }

            Champ champ = this.getListeChamp()[i];
            String lien = champ.getLien() == null ? "" : champ.getLien().getLien();
            String lienDebut = champ.getLien() == null ? "" : " <a href='" + champ.getLien().getLien() + "&" + champ.getLien().getQueryString() + this.getListeChamp()[i].getValeur() + "'>";
            String lienFin = champ.getLien() == null ? "" : "</a>";
            if (this.getListeChamp()[i].isPhoto()) {
               temp = temp + "<div class='fiche-details' style='margin: 0px 0px 20px 0;'>";
               temp = temp + "<div class='" + this.getListeChamp()[i].getCssLibelle() + "'><span class=\"fiche-label Body14pxRegular\">" + Character.toUpperCase(this.getListeChamp()[i].getLibelleAfficheAnnotation().charAt(0)) + this.getListeChamp()[i].getLibelleAfficheAnnotation().substring(1) + "</span></div>";
               temp = temp + "<div>" + lienDebut + "<img src='" + prop.getProperty("cdnReadUri") + this.getListeChamp()[i].getValeur() + "' alt='" + this.getListeChamp()[i].getValeur() + "' style='width:100%;'/>" + lienFin + " </div>";
               temp = temp + "</div>";
            } else if (this.getListeChamp()[i].getVisible()) {
               temp = temp + "<div class='fiche-details' style='margin-bottom: 15px;'>";
               temp = temp + "<div class='" + this.getListeChamp()[i].getCssLibelle() + "'><span class=\"fiche-label Body14pxRegular\" multi-lang>" + Character.toUpperCase(this.getListeChamp()[i].getLibelleAfficheAnnotation().charAt(0)) + this.getListeChamp()[i].getLibelleAfficheAnnotation().substring(1) + "</span></div>";
               temp = temp + "<div>";
               if (this.getListeChamp()[i].getNom().compareToIgnoreCase("etat") == 0 && this.getBase() instanceof ClassEtat) {
                  temp = temp + lienDebut + "<span style=\"font-size: 14px;\" class=\"fiche-label Body14pxRegular\">" + ((ClassEtat)this.getBase()).getEtatText(Utilitaire.stringToInt(this.getListeChamp()[i].getValeur())) + "</span>" + lienFin;
               } else {
                  String css = "class='h617pxSemibold fiche-details'";
                  if (this.getListeChamp()[i].getLibelleAfficheAnnotation().contains("mail")) {
                     css = "class='h617pxSemibold fiche-details lower-case'";
                  }

                  if (this.getListeChamp()[i].getValeur().equals("")) {
                     temp = temp + "<span " + css + ">-</span>";
                  } else if (!this.isModalOnClick()) {
                     temp = temp + "<span " + css + ">" + lienDebut + this.getListeChamp()[i].getValeur() + lienFin + "</span>";
                  } else if (!lien.equalsIgnoreCase("")) {
                     String lienLeger = lien.replace("module.jsp", "moduleLeger.jsp");
                     String lienModal = lienLeger + "&" + champ.getLien().getQueryString() + this.getListeChamp()[i].getValeur();
                     lienDebut = "<a href='#' onclick=\"ouvrirModal(event, '" + lienModal + "&ismodal=true','modalContent')\">";
                     temp = temp + "<span " + css + ">" + lienDebut + this.getListeChamp()[i].getValeur() + lienFin + "</span>";
                  } else {
                     temp = temp + "<span " + css + ">" + this.getListeChamp()[i].getValeur() + "</span>";
                  }
               }

               temp = temp + "</div>";
               temp = temp + "</div>";
            }
         }

         temp = temp + "</div>";
      } else {
         Set<String> champsAssignes = new HashSet();

         for(Map.Entry<String, String[]> entry : this.getRubrique().entrySet()) {
            for(String nomChamp : (String[])entry.getValue()) {
               champsAssignes.add(nomChamp.toLowerCase());
            }
         }

         List<Map.Entry<String, String[]>> sections = new ArrayList();
         if (this.ordre == null) {
            sections.addAll(this.getRubrique().entrySet());
         } else {
            LinkedHashMap<String, List<String>> champsParRubrique = new LinkedHashMap();

            for(Champ champOrdonne : this.getListeChamp()) {
               if (champOrdonne.getVisible() && !champOrdonne.getNom().equalsIgnoreCase("id") && !champOrdonne.getNom().equalsIgnoreCase("motsClesss")) {
                  String titre = "Autres";
                  boolean trouve = false;

                  for(Map.Entry<String, String[]> rubriqueEntry : this.getRubrique().entrySet()) {
                     for(String nomChamp : (String[])rubriqueEntry.getValue()) {
                        if (champOrdonne.getNom().equalsIgnoreCase(nomChamp)) {
                           titre = (String)rubriqueEntry.getKey();
                           trouve = true;
                           break;
                        }
                     }

                     if (trouve) {
                        break;
                     }
                  }

                  if (!champsParRubrique.containsKey(titre)) {
                     champsParRubrique.put(titre, new ArrayList());
                  }

                  ((List)champsParRubrique.get(titre)).add(champOrdonne.getNom());
               }
            }

            for(Map.Entry<String, List<String>> rubriqueEntry : champsParRubrique.entrySet()) {
               List<String> noms = (List)rubriqueEntry.getValue();
               sections.add(new AbstractMap.SimpleEntry(rubriqueEntry.getKey(), noms.toArray(new String[noms.size()])));
            }
         }

         for(Map.Entry<String, String[]> entry : sections) {
            String titreRubrique = (String)entry.getKey();
            String[] nomsChamps = (String[])entry.getValue();
            temp = temp + "<div class='rubrique-section' style='margin-bottom: 25px;'>";
            temp = temp + "<div class='rubrique-header' style='border-bottom: 0.5px solid #e0e0e0; padding-bottom: 8px; margin-bottom: 15px;'>";
            temp = temp + "<h5 class='Body14pxSemiBold' >" + titreRubrique + "</h5>";
            temp = temp + "</div>";
            temp = temp + "<div class='fiche-details-container'>";

            for(int i = 0; i < this.getListeChamp().length; ++i) {
               if (this.getListeChamp()[i].getNom().equalsIgnoreCase("id")) {
                  this.getListeChamp()[i].setVisible(false);
               }

               if (this.getListeChamp()[i].getNom().equalsIgnoreCase("motsClesss")) {
                  this.getListeChamp()[i].setVisible(false);
               }

               Champ champ = this.getListeChamp()[i];
               boolean appartientRubrique = false;

               for(String nomChamp : nomsChamps) {
                  if (champ.getNom().equalsIgnoreCase(nomChamp)) {
                     appartientRubrique = true;
                     break;
                  }
               }

               if (appartientRubrique) {
                  String lien = champ.getLien() == null ? "" : champ.getLien().getLien();
                  String lienDebut = champ.getLien() == null ? "" : " <a href='" + champ.getLien().getLien() + "&" + champ.getLien().getQueryString() + this.getListeChamp()[i].getValeur() + "'>";
                  String lienFin = champ.getLien() == null ? "" : "</a>";
                  if (this.getListeChamp()[i].isPhoto()) {
                     temp = temp + "<div class='fiche-details' style='margin: 0px 0px 20px 0;'>";
                     temp = temp + "<div class='" + this.getListeChamp()[i].getCssLibelle() + "'><span class=\"fiche-label Body14pxRegular\">" + Character.toUpperCase(this.getListeChamp()[i].getLibelleAfficheAnnotation().charAt(0)) + this.getListeChamp()[i].getLibelleAfficheAnnotation().substring(1) + "</span></div>";
                     temp = temp + "<div>" + lienDebut + "<img src='" + prop.getProperty("cdnReadUri") + this.getListeChamp()[i].getValeur() + "' alt='" + this.getListeChamp()[i].getValeur() + "' style='width:100%;'/>" + lienFin + " </div>";
                     temp = temp + "</div>";
                  } else if (this.getListeChamp()[i].getVisible()) {
                     temp = temp + "<div class='fiche-details' style='margin-bottom: 15px;'>";
                     temp = temp + "<div class='" + this.getListeChamp()[i].getCssLibelle() + "'><span class=\"fiche-label Body14pxRegular\" multi-lang>" + Character.toUpperCase(this.getListeChamp()[i].getLibelleAfficheAnnotation().charAt(0)) + this.getListeChamp()[i].getLibelleAfficheAnnotation().substring(1) + "</span></div>";
                     temp = temp + "<div>";
                     if (this.getListeChamp()[i].getNom().compareToIgnoreCase("etat") == 0 && this.getBase() instanceof ClassEtat) {
                        temp = temp + lienDebut + "<span style=\"font-size: 14px;\" class=\"fiche-label Body14pxRegular\">" + ((ClassEtat)this.getBase()).getEtatText(Utilitaire.stringToInt(this.getListeChamp()[i].getValeur())) + "</span>" + lienFin;
                     } else {
                        String css = "class='h617pxSemibold fiche-details'";
                        if (this.getListeChamp()[i].getLibelleAfficheAnnotation().contains("mail")) {
                           css = "class='h617pxSemibold fiche-details lower-case'";
                        }

                        if (this.getListeChamp()[i].getValeur().equals("")) {
                           temp = temp + "<span " + css + ">-</span>";
                        } else if (!this.isModalOnClick()) {
                           temp = temp + "<span " + css + ">" + lienDebut + this.getListeChamp()[i].getValeur() + lienFin + "</span>";
                        } else if (!lien.equalsIgnoreCase("")) {
                           String lienLeger = lien.replace("module.jsp", "moduleLeger.jsp");
                           String lienModal = lienLeger + "&" + champ.getLien().getQueryString() + this.getListeChamp()[i].getValeur();
                           lienDebut = "<a href='#' onclick=\"ouvrirModal(event, '" + lienModal + "&ismodal=true','modalContent')\">";
                           temp = temp + "<span " + css + ">" + lienDebut + this.getListeChamp()[i].getValeur() + lienFin + "</span>";
                        } else {
                           temp = temp + "<span " + css + ">" + this.getListeChamp()[i].getValeur() + "</span>";
                        }
                     }

                     temp = temp + "</div>";
                     temp = temp + "</div>";
                  }
               }
            }

            temp = temp + "</div>";
            temp = temp + "</div>";
         }

         boolean hasAutres = false;

         for(int i = 0; i < this.getListeChamp().length; ++i) {
            Champ champ = this.getListeChamp()[i];
            if (!champsAssignes.contains(champ.getNom().toLowerCase()) && champ.getVisible()) {
               hasAutres = true;
               break;
            }
         }

         if (hasAutres && this.ordre == null) {
            temp = temp + "<div class='rubrique-section' style='margin-bottom: 25px;'>";
            temp = temp + "<div class='rubrique-header' style='border-bottom: 0.5px solid #e0e0e0; padding-bottom: 8px; margin-bottom: 15px;'>";
            temp = temp + "<h5 class='Body14pxSemiBold' >Autres</h5>";
            temp = temp + "</div>";
            temp = temp + "<div class='fiche-details-container'>";

            for(int i = 0; i < this.getListeChamp().length; ++i) {
               Champ champ = this.getListeChamp()[i];
               if (!champsAssignes.contains(champ.getNom().toLowerCase()) && champ.getVisible()) {
                  String lien = champ.getLien() == null ? "" : champ.getLien().getLien();
                  String lienDebut = champ.getLien() == null ? "" : " <a href='" + champ.getLien().getLien() + "&" + champ.getLien().getQueryString() + this.getListeChamp()[i].getValeur() + "'>";
                  String lienFin = champ.getLien() == null ? "" : "</a>";
                  if (this.getListeChamp()[i].isPhoto()) {
                     temp = temp + "<div class='fiche-details' style='margin: 0px 0px 20px 0;'>";
                     temp = temp + "<div class='" + this.getListeChamp()[i].getCssLibelle() + "'><span class=\"fiche-label Body14pxRegular\">" + Character.toUpperCase(this.getListeChamp()[i].getLibelleAfficheAnnotation().charAt(0)) + this.getListeChamp()[i].getLibelleAfficheAnnotation().substring(1) + "</span></div>";
                     temp = temp + "<div>" + lienDebut + "<img src='" + prop.getProperty("cdnReadUri") + this.getListeChamp()[i].getValeur() + "' alt='" + this.getListeChamp()[i].getValeur() + "' style='width:100%;'/>" + lienFin + " </div>";
                     temp = temp + "</div>";
                  } else if (this.getListeChamp()[i].getVisible()) {
                     temp = temp + "<div class='fiche-details' style='margin-bottom: 15px;'>";
                     temp = temp + "<div class='" + this.getListeChamp()[i].getCssLibelle() + "'><span class=\"fiche-label Body14pxRegular\" multi-lang>" + Character.toUpperCase(this.getListeChamp()[i].getLibelleAfficheAnnotation().charAt(0)) + this.getListeChamp()[i].getLibelleAfficheAnnotation().substring(1) + "</span></div>";
                     temp = temp + "<div>";
                     if (this.getListeChamp()[i].getNom().compareToIgnoreCase("etat") == 0 && this.getBase() instanceof ClassEtat) {
                        temp = temp + lienDebut + "<span style=\"font-size: 14px;\" class=\"fiche-label Body14pxRegular\">" + ((ClassEtat)this.getBase()).getEtatText(Utilitaire.stringToInt(this.getListeChamp()[i].getValeur())) + "</span>" + lienFin;
                     } else {
                        String css = "class='h617pxSemibold fiche-details'";
                        if (this.getListeChamp()[i].getLibelleAfficheAnnotation().contains("mail")) {
                           css = "class='h617pxSemibold fiche-details lower-case'";
                        }

                        if (this.getListeChamp()[i].getValeur().equals("")) {
                           temp = temp + "<span " + css + ">-</span>";
                        } else if (!this.isModalOnClick()) {
                           temp = temp + "<span " + css + ">" + lienDebut + this.getListeChamp()[i].getValeur() + lienFin + "</span>";
                        } else if (!lien.equalsIgnoreCase("")) {
                           String lienLeger = lien.replace("module.jsp", "moduleLeger.jsp");
                           String lienModal = lienLeger + "&" + champ.getLien().getQueryString() + this.getListeChamp()[i].getValeur();
                           lienDebut = "<a href='#' onclick=\"ouvrirModal(event, '" + lienModal + "&ismodal=true','modalContent')\">";
                           temp = temp + "<span " + css + ">" + lienDebut + this.getListeChamp()[i].getValeur() + lienFin + "</span>";
                        } else {
                           temp = temp + "<span " + css + ">" + this.getListeChamp()[i].getValeur() + "</span>";
                        }
                     }

                     temp = temp + "</div>";
                     temp = temp + "</div>";
                  }
               }
            }

            temp = temp + "</div>";
            temp = temp + "</div>";
         }
      }

      temp = temp + "<input type='hidden' name='id' value='" + this.getListeChamp()[0].getValeur() + "'/>";
      if (this.isOnePage()) {
         temp = temp + "\n<div class=\"box-footer\">\n" + this.getButtonsHtml() + "</div>\n";
      }

      temp = temp + this.getFicheActionsHtml();
      this.setHtml(temp);
   }

   public String getValeurByNom(String nomChamp) throws Exception {
      return CGenUtil.getValeurFieldByMethod(this.getBase(), nomChamp).toString();
   }

   public void setCritere(ClassMAPTable critere) {
      this.critere = critere;
   }

   public ClassMAPTable getCritere() {
      return this.critere;
   }

   public void setLibAffichage(String[] libAffichag) throws Exception {
      for(int i = 0; i < libAffichag.length; ++i) {
         Champ c = this.getListeChamp()[i];
         c.setLibelle(libAffichag[i]);
      }

   }

   public String[] getLibAffichage() {
      return this.libAffichage;
   }

   public void setCssTableau(String cssTableau) {
      this.cssTableau = cssTableau;
   }

   public String getCssTableau() {
      return this.cssTableau;
   }

   public String getBasPage() throws Exception {
      String uploadXhtml = this.isCanUploadFile() ? "<td style=\"padding:5px;\"><a class=\"btn btn-success\" href=\"" + this.getReq().getSession().getAttribute("lien") + "?but=pageupload.jsp&id=" + this.getReq().getParameter("id") + "&nomtable=" + this.fichier_table_cible + "&procedure=" + this.fichier_table_procedure + "&bute=" + this.getReq().getParameter("but") + "\">Attacher fichier</a></td>" : "";
      String retour = "";
      retour = retour + "<table border=0 cellpadding=0 cellspacing=0 align=center style=\"text-align: center;\">";
      retour = retour + "<tr>" + uploadXhtml + "<td style=\"padding:5px;\"><form action=\"" + this.getReq().getSession().getAttribute("lien") + "?but=apresTarif.jsp\" method=\"POST\"><input type=\"hidden\" name=\"nomClasseFille\" value=\"" + this.getNomClasseFilleADuplique() + "\"><input type=\"hidden\" name=\"nomColonneMere\" value=\"" + this.getNomColonneMere() + "\"><input type=\"hidden\" name=\"bute\" value=\"" + this.getReq().getParameter("but") + "\"><input type=\"hidden\" name=\"id\" value=\"" + this.getReq().getParameter("id") + "\"><input type=\"hidden\" name=\"rajoutLien\" value=\"id\"><input type=\"hidden\" name=\"acte\" value=\"dupliquer\"><input type=\"hidden\" name=\"nomtable\" value=\"" + this.getNomtable() + "\"><input type=\"hidden\" name=\"classe\" value=\"" + this.getCritere().getClassName() + "\"><td style=\"padding:5px;\"><form action=\"../ExportServlet\" method=\"POST\"><input type=\"hidden\" name=\"but\" value=\"" + this.getReq().getParameter("but") + "\"><input type=\"hidden\" name=\"titre\" value=\"" + this.getTitre() + "\"><input type=\"hidden\" name=\"htmlcontent\" value=\"" + this.getHtml() + "\"></form></td>";
      if (this.getBase().getClass().getSuperclass().getSimpleName() != null && this.getBase().getClass().getSuperclass().getSimpleName().compareToIgnoreCase("ClassEtat") == 0) {
         retour = retour + "<td style=\"padding:5px;\"><form action=\"" + this.getReq().getSession().getAttribute("lien") + "?but=apresTarif.jsp\" method=\"POST\"><input type=\"hidden\" name=\"bute\" value=\"" + this.getReq().getParameter("but") + "\"><input type=\"hidden\" name=\"id\" value=\"" + this.getReq().getParameter("id") + "\"><input type=\"hidden\" name=\"rajoutLien\" value=\"id\"><input type=\"hidden\" name=\"acte\" value=\"annulerVisa\"><input type=\"hidden\" name=\"nomtable\" value=\"" + this.getNomtable() + "\"><input type=\"hidden\" name=\"classe\" value=\"" + this.getCritere().getClassName() + "\">";
         retour = retour + "</form></td>";
      }

      retour = retour + "</tr>";
      retour = retour + "</table>";
      return retour;
   }

   public String getBasPageSansUpload() throws Exception {
      String retour = "";
      retour = retour + "<table border=0 cellpadding=0 cellspacing=0 align=center style=\"text-align: center;\">";
      retour = retour + "<tr><td style=\"padding:5px;\"><form action=\"../ExportServlet\" method=\"POST\"><input type=\"hidden\" name=\"but\" value=\"" + this.getReq().getParameter("but") + "\"><input type=\"hidden\" name=\"titre\" value=\"" + this.getTitre() + "\"><input type=\"hidden\" name=\"htmlcontent\" value=\"" + this.getHtml() + "\"><button type=\"submit\" class=\"btn btn-warning\">Export PDF</button></form></td>";
      retour = retour + "</tr>";
      retour = retour + "</table>";
      return retour;
   }

   /** @deprecated */
   public void setApres(String apres) {
      this.apres = apres;
   }

   public String getApres() {
      return this.apres;
   }

   /** @deprecated */
   public void setApresLienPage(String apresLienPage) {
      this.apresLienPage = apresLienPage;
   }

   /** @deprecated */
   public String getApresLienPage() {
      return this.apresLienPage;
   }

   public void setDonnee(String d) {
      this.getReq().getSession().setAttribute("donnee", d);
   }

   public String getDonnee() {
      return this.donnee;
   }

   public String getNomtable() {
      return this.nomtable;
   }

   public void setNomtable(String nomtable) {
      this.nomtable = nomtable;
   }

   public Champ getChampByName(String nomChamp) {
      for(int i = 0; i < this.getListeChamp().length; ++i) {
         if (this.getListeChamp()[i].getNom().compareToIgnoreCase(nomChamp) == 0) {
            return this.getListeChamp()[i];
         }
      }

      return null;
   }

   private String getExtension(String nom) {
      if (nom == null) {
         return "";
      } else {
         int i = nom.lastIndexOf(46);
         return i < 0 ? "" : nom.substring(i + 1).toLowerCase();
      }
   }

   private String getApercuHtml(String dossier, String chemin) {
      String ext = this.getExtension(chemin);
      String url = this.escapeHtmlAttribute("/dossier/async/" + dossier + "/" + chemin);
      switch (ext) {
         case "jpg":
         case "jpeg":
         case "png":
         case "gif":
         case "bmp":
         case "webp":
         case "svg":
            return "<img class='preview-img' src=\"" + url + "\" data-src=\"" + url + "\" onclick=\"openFilePreview(this.dataset.src,'image')\">";
         case "pdf":
            return "<canvas class='preview-img pdf-thumb' data-pdf=\"" + url + "\" data-src=\"" + url + "\" onclick=\"ouvrirModalPDF(event, this.dataset.src)\"></canvas>";
         case "xls":
         case "xlsx":
         case "csv":
            return "<div class='file-badge badge-excel'>" + ext.toUpperCase() + "</div>";
         case "doc":
         case "docx":
            return "<div class='file-badge badge-word'>" + ext.toUpperCase() + "</div>";
         case "ppt":
         case "pptx":
            return "<div class='file-badge badge-ppt'>" + ext.toUpperCase() + "</div>";
         case "zip":
         case "rar":
         case "7z":
            return "<div class='file-badge badge-zip'>" + ext.toUpperCase() + "</div>";
         default:
            return "<div class='file-badge badge-autre'>" + (ext.isEmpty() ? "FICHIER" : this.escapeHtmlAttribute(ext.toUpperCase())) + "</div>";
      }
   }

   public String getHtmlAttacherFichier() throws Exception {
      return this.getHtmlAttacherFichier("");
   }

   public String getHtmlAttacherFichier(String footerHtml) throws Exception {
      String html = "";
      String dossier = this.getBase().getClass().getSimpleName();
      if (this.getDossier() != null) {
         dossier = this.getDossier();
      }

      AttacherFichier[] fichiers = UploadService.getUploadFile(this.getReq().getParameter("id"));
      html = html + "<style>\n#imageModal {\n    display: none;\n    position: fixed;\n    inset: 0;\n    background: rgba(0,0,0,0.4);\n    justify-content: center;\n    align-items: center;\n}\n.attache-fichier .preview-img {\n    width: 100px;\n    height: 100px;\n    object-fit: cover;\n    display: block;\n    margin: 0 auto;\n    cursor: pointer;\n}\n.attache-fichier .pdf-thumb {\n    object-position: top;\n    background: #fff;\n    border: 1px solid #ccc;\n}\n.attache-fichier .file-badge {\n    width: 100px;\n    height: 100px;\n    margin: 0 auto;\n    display: flex;\n    align-items: center;\n    justify-content: center;\n    border-radius: 6px;\n    color: #fff;\n    font-weight: bold;\n    font-size: 18px;\n}\n.badge-pdf { background: #d9534f; cursor: pointer; }\n.badge-excel { background: #1d7044; }\n.badge-word { background: #2b579a; }\n.badge-ppt { background: #d24726; }\n.badge-zip { background: #f0ad4e; }\n.badge-autre { background: #777; }\n.attache-fichier td { vertical-align: middle !important; }\n</style>";
      html = html + "<div class=\"row m-0 attache-fichier\">\n<div class=\"col-md-12 nopadding bottom-vente-fiche\">\n    <div class=\"box\">\n" + (Utilitaire.champNull(footerHtml).trim().isEmpty() ? "<h2 class=\"box-title\">Les fichiers attach&eacute;s</h2>\n" : "") + "        <div class=\"box-body\">\n            <table class=\"table table-striped table-bordered table-condensed tree\" style=\"color: #4e4e4e;\">\n                <thead>\n                    <tr>\n                        <th class='contenuetable '></th>\n                        <th class='contenuetable ' style='width:20%'>Aper&ccedil;u</th>\n                        <th class='contenuetable '>Libell&eacute;</th>\n                        <th class='contenuetable '>Fichier</th>\n                        <th class='contenuetable '>Date d`upload</th>\n                        <th class='contenuetable '>T&eacute;l&eacute;charger</th>\n                     </tr>\n                </thead>\n                <tbody>";
      if (fichiers != null && fichiers.length != 0) {
         for(AttacherFichier fichier : fichiers) {
            html = html + "<tr class=\"treegrid-1 treegrid-expanded\">\n    <td><span class=\"treegrid-expander glyphicon glyphicon-minus\"></span></td>\n    <td>" + this.getApercuHtml(dossier, fichier.getChemin()) + "</td>\n    <td>" + fichier.getChemin() + "</td>\n    <td>" + Utilitaire.champNull(fichier.getLibelle()) + "</td>\n    <td>" + fichier.getDaty() + "</td>\n    <td>\n        <a href=\"" + this.getReq().getContextPath() + "/FileManager2?parent=/" + dossier + "/" + fichier.getChemin() + "\" class=\"btn btn-success\" >T&eacute;l&eacute;charger</a>\n    </td>\n</tr>";
         }
      } else {
         html = html + "<tr>\n    <td colspan=\"6\" style=\"text-align: center;\"><strong>Aucun fichier</strong></td>\n</tr>";
      }

      html = html + "</tbody>\n                </table>\n" + (!Utilitaire.champNull(footerHtml).trim().isEmpty() ? "<div class=\"box-footer\">\n" + footerHtml + "\n</div>\n" : "") + "            </div>\n        </div>\n    </div>\n</div>\n<div id=\"imageModal\" class=\"modal\">\n    <span class=\"close\" onclick=\"closeFilePreview()\">&times;</span>\n    <img class=\"modal-content\" id=\"modalImage\">\n    <iframe id=\"modalPdf\" class=\"modal-content\" style=\"display:none; width:80%; height:90%; background:#fff; border:0;\"></iframe>\n</div>\n<script>\nfunction openFilePreview(src, type) {\n    var modal = document.getElementById('imageModal');\n    var img = document.getElementById('modalImage');\n    var pdf = document.getElementById('modalPdf');\n    if (type === 'pdf') {\n        pdf.src = src; pdf.style.display = 'block'; img.style.display = 'none';\n    } else {\n        img.src = src; img.style.display = 'block'; pdf.style.display = 'none';\n    }\n    modal.style.display = 'flex';\n}\nfunction closeFilePreview() {\n    document.getElementById('imageModal').style.display = 'none';\n    document.getElementById('modalPdf').src = 'about:blank';\n}\ndocument.getElementById('imageModal').onclick = function (e) {\n    if (e.target === this) closeFilePreview();\n};\nfunction initPdfThumbs() {\n    var canvases = document.querySelectorAll('.attache-fichier .pdf-thumb');\n    function fallback(c) {\n        var d = document.createElement('div');\n        d.className = 'file-badge badge-pdf';\n        d.textContent = 'PDF';\n        d.setAttribute('data-src', c.getAttribute('data-src'));\n        d.onclick = c.onclick;\n        c.parentNode.replaceChild(d, c);\n    }\n    if (!window.pdfjsLib) { Array.prototype.forEach.call(canvases, fallback); return; }\n    pdfjsLib.GlobalWorkerOptions.workerSrc = '" + this.getReq().getContextPath() + "/assets/js/pdfjs/pdf.worker.min.js';\n    Array.prototype.forEach.call(canvases, function (c) {\n        pdfjsLib.getDocument(c.getAttribute('data-pdf')).promise\n            .then(function (pdf) { return pdf.getPage(1); })\n            .then(function (page) {\n                var v1 = page.getViewport({ scale: 1 });\n                var vp = page.getViewport({ scale: 200 / v1.width });\n                c.width = vp.width;\n                c.height = vp.height;\n                page.render({ canvasContext: c.getContext('2d'), viewport: vp });\n            })\n            .catch(function () { fallback(c); });\n    });\n}\nif (document.readyState === 'loading') {\n    document.addEventListener('DOMContentLoaded', initPdfThumbs);\n} else {\n    initPdfThumbs();\n}\n</script>\n";
      return html;
   }

   public String getHtmlAvatarImg(String classe, String imageDefaut, String pageActuel, boolean withUpdate) {
      String html = "<div class=\"avatar-wrapper\">\n      <div class=\"avatar-frame\">\n          <div class=\"avatar-photo-container\">\n              <img id=\"clientAvatarImg\" class=\"avatar-img\" src=\"/dossier/async/" + this.getChampByName("image").getValeur() + "\"\n                   alt=\"photo client\" onerror=\"this.onerror=null; this.src='" + this.getReq().getContextPath() + imageDefaut + "'\">\n";
      if (withUpdate) {
         html = html + "<button type=\"button\" class=\"avatar-edit-btn\" onclick=\"document.getElementById('avatarFileInput').click();\" title=\"Changer la photo\">\n   <i class=\"material-symbols-rounded\">photo_camera</i>\n</button>\n";
      }

      html = html + "   </div>\n       </div>\n   </div>\n\n  <form id=\"avatarUploadForm\"\n        action=\"" + this.getReq().getContextPath() + "/UploadDownloadFileServlet?dossier=" + this.getDossier() + "\"\n        method=\"POST\" enctype=\"multipart/form-data\" style=\"display:none;\">\n      <input type=\"text\" name=\"libelle1\" value=\"image\">\n      <input type=\"file\" id=\"avatarFileInput\" name=\"fichiers1\" accept=\"image/*\">\n      <input type=\"hidden\" name=\"classe\" value=\"" + classe + "\">\n      <input type=\"hidden\" name=\"nomtable\" value=\"ATTACHER_FICHIER\">\n      <input type=\"hidden\" name=\"procedure\" value=\"GETSEQ_ATTACHER_FICHIER\">\n      <input type=\"hidden\" name=\"bute\" value=\"" + pageActuel + "\">\n      <input type=\"hidden\" name=\"id\" value=\"" + this.getBase().getTuppleID() + "\">\n      <input type=\"hidden\" name=\"idDir\" value=\"" + this.getBase().getTuppleID() + "\">\n  </form>\n  <script>\n      document.getElementById('avatarFileInput').addEventListener('change', function () {\n          if (this.files && this.files.length > 0) {\n              document.getElementById('avatarUploadForm').submit();\n          }\n      });\n  </script>";
      return html;
   }

   public Champ[] getChampMultipleByName(String[] nomChamp) {
      Champ[] champs = new Champ[nomChamp.length];

      for(int i = 0; i < nomChamp.length; ++i) {
         champs[i] = this.getChampByName(nomChamp[i]);
      }

      return champs;
   }

   public void setVisibleChampMultiple(Champ[] champs) {
      for(Champ champ : champs) {
         champ.setVisible(false);
      }

   }
}
