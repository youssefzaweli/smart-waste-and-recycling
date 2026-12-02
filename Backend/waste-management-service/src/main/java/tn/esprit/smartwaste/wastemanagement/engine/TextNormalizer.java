package tn.esprit.smartwaste.wastemanagement.engine;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Normalise un texte pour la recherche multilingue (FR / AR / EN) :
 * minuscules, sans accents français, sans voyelles courtes ni tatweel arabes,
 * et variantes de lettres arabes unifiées (أ إ آ -> ا, ى -> ي, ة -> ه).
 * Ainsi "Boîte" trouve "boite", et "بطّارية" trouve "بطارية".
 */
public final class TextNormalizer {

    private TextNormalizer() { }

    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String text = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")      // accents latins + diacritiques arabes (harakat, shadda)
                .replace("ـ", "")          // tatweel
                .replace('أ', 'ا')    // أ -> ا
                .replace('إ', 'ا')    // إ -> ا
                .replace('آ', 'ا')    // آ -> ا
                .replace('ى', 'ي')    // ى -> ي
                .replace('ة', 'ه')    // ة -> ه
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ")  // ponctuation -> espace
                .trim();
        return text.replaceAll("\\s+", " ");
    }
}
