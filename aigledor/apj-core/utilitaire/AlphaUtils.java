package utilitaire;

public class AlphaUtils {
   public static String indexToColumnItr(int index, char[] alphabet) {
      if (index <= 0) {
         throw new IndexOutOfBoundsException("index must be a positive number");
      } else if (index <= alphabet.length) {
         return Character.toString(alphabet[index - 1]);
      } else {
         StringBuffer sb;
         for(sb = new StringBuffer(); index > 0; index /= alphabet.length) {
            --index;
            sb.insert(0, alphabet[index % alphabet.length]);
         }

         return sb.toString();
      }
   }

   public static String indexToColumnRec(int index, char[] alphabet) {
      if (index <= 0) {
         throw new IndexOutOfBoundsException("index must be a positive number");
      } else if (index <= alphabet.length) {
         return Character.toString(alphabet[index - 1]);
      } else {
         StringBuilder var10000 = new StringBuilder();
         --index;
         return var10000.append(indexToColumnRec(index / alphabet.length, alphabet)).append(alphabet[index % alphabet.length]).toString();
      }
   }

   public static String[] generateSequence(int size) {
      String[] sequence = new String[size];
      int i = 0;

      for(AlphaIterator it = new AlphaIterator(size); it.hasNext(); ++i) {
         sequence[i] = it.next();
      }

      return sequence;
   }
}
