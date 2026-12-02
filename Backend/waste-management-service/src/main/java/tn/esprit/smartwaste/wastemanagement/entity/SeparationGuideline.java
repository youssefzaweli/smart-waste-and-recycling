package tn.esprit.smartwaste.wastemanagement.entity;

import jakarta.persistence.*;

/** Consignes de séparation d'une catégorie : préparation avant dépôt, ce qui est accepté ou refusé. */
@Entity
@Table(name = "separation_guideline")
public class SeparationGuideline extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String categoryCode;

    @Column(nullable = false, length = 1000)
    private String preparation;

    @Column(length = 1000)
    private String accepted;

    @Column(length = 1000)
    private String refused;

    protected SeparationGuideline() { }

    public SeparationGuideline(String categoryCode, String preparation, String accepted, String refused) {
        this.categoryCode = categoryCode;
        this.preparation = preparation;
        this.accepted = accepted;
        this.refused = refused;
    }

    public Long getId() { return id; }
    public String getCategoryCode() { return categoryCode; }
    public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }
    public String getPreparation() { return preparation; }
    public void setPreparation(String preparation) { this.preparation = preparation; }
    public String getAccepted() { return accepted; }
    public void setAccepted(String accepted) { this.accepted = accepted; }
    public String getRefused() { return refused; }
    public void setRefused(String refused) { this.refused = refused; }
}
