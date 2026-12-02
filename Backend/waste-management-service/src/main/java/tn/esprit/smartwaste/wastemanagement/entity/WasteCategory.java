package tn.esprit.smartwaste.wastemanagement.entity;

import jakarta.persistence.*;

/** Catégorie de déchet (PLASTIC, GLASS...). Les autres services ne gardent que son code. */
@Entity
@Table(name = "waste_category")
public class WasteCategory extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Code stable partagé avec MS1, MS3 et MS6 (ex. PLASTIC). */
    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    /** Couleur du bac conseillé (ex. jaune). */
    @Column(length = 40)
    private String binColor;

    @Column(nullable = false)
    private boolean recyclable;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CategoryStatus status = CategoryStatus.ACTIVE;

    protected WasteCategory() { }

    public WasteCategory(String code, String name, String binColor, boolean recyclable) {
        this.code = code;
        this.name = name;
        this.binColor = binColor;
        this.recyclable = recyclable;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBinColor() { return binColor; }
    public void setBinColor(String binColor) { this.binColor = binColor; }
    public boolean isRecyclable() { return recyclable; }
    public void setRecyclable(boolean recyclable) { this.recyclable = recyclable; }
    public CategoryStatus getStatus() { return status; }
    public void setStatus(CategoryStatus status) { this.status = status; }
}
