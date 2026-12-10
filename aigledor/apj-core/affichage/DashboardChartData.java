package affichage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DashboardChartData {
   private final List<Item> items = new ArrayList();

   public DashboardChartData addItem(String label, double value, String color) {
      return this.addItem(label, value, color, (String)null);
   }

   public DashboardChartData addItem(String label, double value, String color, String displayValue) {
      if (!Double.isNaN(value) && !Double.isInfinite(value) && !(value < (double)0.0F)) {
         this.items.add(new Item(label, value, color, displayValue));
         return this;
      } else {
         throw new IllegalArgumentException("La valeur du graphique doit etre positive et finie");
      }
   }

   public List<Item> getItems() {
      return Collections.unmodifiableList(this.items);
   }

   public static final class Item {
      private final String label;
      private final double value;
      private final String color;
      private final String displayValue;

      private Item(String label, double value, String color, String displayValue) {
         this.label = label;
         this.value = value;
         this.color = color;
         this.displayValue = displayValue;
      }

      public String getLabel() {
         return this.label;
      }

      public double getValue() {
         return this.value;
      }

      public String getColor() {
         return this.color;
      }

      public String getDisplayValue() {
         return this.displayValue;
      }
   }
}
