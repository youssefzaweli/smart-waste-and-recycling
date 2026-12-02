package tn.esprit.smartwaste.wastemanagement.entity;

import jakarta.persistence.*;

/** Objet concret (boîte de pizza, pile, pot de yaourt...) avec ses noms en français, arabe et anglais. */
@Entity
@Table(name = "waste_item")
public class WasteItem extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Référence par code vers WasteCategory (pas de jointure : même règle qu'entre microservices). */
    @Column(nullable = false, length = 40)
    private String categoryCode;

    @Column(nullable = false, length = 150)
    private String nameFr;

    @Column(length = 150)
    private String nameAr;

    @Column(length = 150)
    private String nameEn;

    @Column(length = 100)
    private String material;

    /** Bac par défaut quand aucune règle ne s'applique (ex. "Bac jaune"). */
    @Column(length = 100)
    private String binType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemStatus status = ItemStatus.DRAFT;

    protected WasteItem() { }

    public WasteItem(String categoryCode, String nameFr, String nameAr, String nameEn,
                     String material, String binType) {
        this.categoryCode = categoryCode;
        this.nameFr = nameFr;
        this.nameAr = nameAr;
        this.nameEn = nameEn;
        this.material = material;
        this.binType = binType;
    }

    public Long getId() { return id; }
    public String getCategoryCode() { return categoryCode; }
    public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }
    public String getNameFr() { return nameFr; }
    public void setNameFr(String nameFr) { this.nameFr = nameFr; }
    public String getNameAr() { return nameAr; }
    public void setNameAr(String nameAr) { this.nameAr = nameAr; }
    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public String getBinType() { return binType; }
    public void setBinType(String binType) { this.binType = binType; }
    public ItemStatus getStatus() { return status; }
    public void setStatus(ItemStatus status) { this.status = status; }
}
