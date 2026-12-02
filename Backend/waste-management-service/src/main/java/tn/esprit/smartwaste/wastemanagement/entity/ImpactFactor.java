package tn.esprit.smartwaste.wastemanagement.entity;

import jakarta.persistence.*;

/**
 * Facteurs moyens économisés par kg recyclé d'une catégorie (CO2 en kg, énergie en kWh, eau en litres).
 * Ce sont des ESTIMATIONS issues de sources publiques (à citer dans "source").
 */
@Entity
@Table(name = "impact_factor")
public class ImpactFactor extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Un seul jeu de facteurs par catégorie. */
    @Column(nullable = false, unique = true, length = 40)
    private String categoryCode;

    @Column(nullable = false)
    private double co2PerKg;

    @Column(nullable = false)
    private double energyPerKg;

    @Column(nullable = false)
    private double waterPerKg;

    @Column(nullable = false, length = 500)
    private String source;

    protected ImpactFactor() { }

    public ImpactFactor(String categoryCode, double co2PerKg, double energyPerKg, double waterPerKg, String source) {
        this.categoryCode = categoryCode;
        this.co2PerKg = co2PerKg;
        this.energyPerKg = energyPerKg;
        this.waterPerKg = waterPerKg;
        this.source = source;
    }

    public Long getId() { return id; }
    public String getCategoryCode() { return categoryCode; }
    public double getCo2PerKg() { return co2PerKg; }
    public void setCo2PerKg(double co2PerKg) { this.co2PerKg = co2PerKg; }
    public double getEnergyPerKg() { return energyPerKg; }
    public void setEnergyPerKg(double energyPerKg) { this.energyPerKg = energyPerKg; }
    public double getWaterPerKg() { return waterPerKg; }
    public void setWaterPerKg(double waterPerKg) { this.waterPerKg = waterPerKg; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}
