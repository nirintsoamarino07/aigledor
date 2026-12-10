package affichage;

public class ChampCompteRecherchePrecis extends Champ {
   public ChampCompteRecherchePrecis() {
      this.setRecherchePrecis(true);
   }

   public ChampCompteRecherchePrecis(String nomChamp, Formulaire f) {
      super(nomChamp);
      this.setFormulaire(f);
      if (f != null) {
         Champ c = f.getChamp(nomChamp);
         if (c != null) {
            c.setRecherchePrecis(true);
         }
      }

   }
}
