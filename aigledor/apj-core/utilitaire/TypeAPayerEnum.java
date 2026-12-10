package utilitaire;

public enum TypeAPayerEnum {
   ECOLAGE("TAP1", (double)1610000.0F),
   INSCRIPTION("TAP2", (double)145000.0F),
   ASSURANCE("TAP3", (double)20000.0F);

   private final String id;
   private final double montant;

   private TypeAPayerEnum(String id, double montant) {
      this.id = id;
      this.montant = montant;
   }

   public String id() {
      return this.id;
   }

   public double montant() {
      return this.montant;
   }
}
