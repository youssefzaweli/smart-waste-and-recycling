package tn.esprit.smartwaste.wastemanagement.dto;

/** Un résultat de recherche : l'objet, la langue du nom qui a correspondu (fr, ar, en) et un score (3 = exact). */
public record ItemSearchResult(ItemResponse item, String matchedLanguage, int score) {
}
