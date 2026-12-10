import java.text.Normalizer;

public class Text {

    // Upravi text, aby sel porovnat s tim, co zadal hrac: bez diakritiky, malymi pismeny,
    // podtrzitko = mezera. Napr. "Energeťák" -> "energetak", "POKOJ_315" -> "pokoj 315".
    public static String normalizuj(String text) {
        String bezDiakritiky = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return bezDiakritiky.toLowerCase().replace('_', ' ').trim().replaceAll("\\s+", " ");
    }
}
