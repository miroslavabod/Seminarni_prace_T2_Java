import java.text.Normalizer;
import java.util.Locale;


/** Pomocné metody pro práci s textem, který zadává hráč. */
public final class Text {

   private Text() {
   }


   /**
    * Převede text na malá písmena bez diakritiky a bez nadbytečných mezer,
    * např. " Energeťák " -> "energetak". Hráč tak může psát s háčky i bez nich.
    */
   public static String normalizuj(String text) {
       if (text == null) {
           return "";
       }
       String bezDiakritiky = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
       return bezDiakritiky.toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", " ");
   }
}
