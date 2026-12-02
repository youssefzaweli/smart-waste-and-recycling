package tn.esprit.smartwaste.wastemanagement.entity;

import jakarta.persistence.*;

import java.time.Instant;

/** Recherche sans résultat : aide l'administrateur à compléter le référentiel d'objets. */
@Entity
@Table(name = "unmatched_search")
public class UnmatchedSearch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Texte normalisé (minuscules, sans accents) : "Boîte" et "boite" comptent ensemble. */
    @Column(nullable = false, unique = true, length = 200)
    private String normalizedQuery;

    @Column(nullable = false, length = 200)
    private String lastRawQuery;

    @Column(nullable = false)
    private int searchCount;

    @Column(nullable = false)
    private Instant lastSearchedAt;

    protected UnmatchedSearch() { }

    public UnmatchedSearch(String normalizedQuery, String rawQuery) {
        this.normalizedQuery = normalizedQuery;
        this.lastRawQuery = rawQuery;
        this.searchCount = 1;
        this.lastSearchedAt = Instant.now();
    }

    public void recordAgain(String rawQuery) {
        this.lastRawQuery = rawQuery;
        this.searchCount++;
        this.lastSearchedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getNormalizedQuery() { return normalizedQuery; }
    public String getLastRawQuery() { return lastRawQuery; }
    public int getSearchCount() { return searchCount; }
    public Instant getLastSearchedAt() { return lastSearchedAt; }
}
