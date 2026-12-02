package tn.esprit.smartwaste.wastemanagement.entity;

/** Décision renvoyée au citoyen par le moteur de tri. */
public enum SortingDecision {
    RECYCLER,            // bac de tri / recyclage
    POUBELLE_ORDINAIRE,  // déchets ordinaires
    DEPOT_DANGEREUX,     // point de collecte des déchets dangereux (piles, produits chimiques...)
    CENTRE_UNIQUEMENT    // à déposer dans un centre de recyclage (encombrants, électronique...)
}
