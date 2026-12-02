package tn.esprit.smartwaste.wastemanagement.entity;

import jakarta.persistence.*;

/** Ce que devient une catégorie après la collecte (procédé, résultat), avec la source publique citée. */
@Entity
@Table(name = "valorisation_info")
public class ValorisationInfo extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String categoryCode;

    @Column(nullable = false, length = 1000)
    private String process;

    @Column(length = 1000)
    private String result;

    @Column(length = 500)
    private String sourceReference;

    protected ValorisationInfo() { }

    public ValorisationInfo(String categoryCode, String process, String result, String sourceReference) {
        this.categoryCode = categoryCode;
        this.process = process;
        this.result = result;
        this.sourceReference = sourceReference;
    }

    public Long getId() { return id; }
    public String getCategoryCode() { return categoryCode; }
    public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }
    public String getProcess() { return process; }
    public void setProcess(String process) { this.process = process; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public String getSourceReference() { return sourceReference; }
    public void setSourceReference(String sourceReference) { this.sourceReference = sourceReference; }
}
