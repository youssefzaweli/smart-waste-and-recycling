package tn.esprit.smartwaste.wastemanagement.engine;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TextNormalizerTest {

    @Test
    void removesFrenchAccentsCaseAndPunctuation() {
        assertThat(TextNormalizer.normalize("  Boîte de PIZZA ! ")).isEqualTo("boite de pizza");
    }

    @Test
    void unifiesArabicLettersAndRemovesDiacritics() {
        // بطّارية (avec shadda) doit être identique à بطارية
        assertThat(TextNormalizer.normalize("بطّارية")).isEqualTo(TextNormalizer.normalize("بطارية"));
        // أ et ا sont considérés comme la même lettre
        assertThat(TextNormalizer.normalize("أكياس")).isEqualTo(TextNormalizer.normalize("اكياس"));
    }

    @Test
    void nullBecomesEmpty() {
        assertThat(TextNormalizer.normalize(null)).isEmpty();
    }
}
