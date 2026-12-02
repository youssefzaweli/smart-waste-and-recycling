package tn.esprit.smartwaste.wastemanagement.service;

import org.junit.jupiter.api.Test;
import tn.esprit.smartwaste.wastemanagement.engine.TextNormalizer;

import static org.assertj.core.api.Assertions.assertThat;

class ItemSearchScoreTest {

    @Test
    void exactNameScoresThree() {
        assertThat(ItemService.score("Boîte de pizza", TextNormalizer.normalize("boite de pizza"))).isEqualTo(3);
    }

    @Test
    void prefixScoresTwo() {
        assertThat(ItemService.score("Boîte de pizza", TextNormalizer.normalize("boite"))).isEqualTo(2);
    }

    @Test
    void allWordsInAnyOrderScoreOne() {
        assertThat(ItemService.score("Boîte de pizza", TextNormalizer.normalize("pizza boite"))).isEqualTo(1);
    }

    @Test
    void unrelatedNameScoresZero() {
        assertThat(ItemService.score("Pile", TextNormalizer.normalize("pizza"))).isZero();
        assertThat(ItemService.score(null, TextNormalizer.normalize("pizza"))).isZero();
    }

    @Test
    void arabicSearchWorks() {
        assertThat(ItemService.score("علبة بيتزا", TextNormalizer.normalize("بيتزا"))).isEqualTo(1);
    }
}
