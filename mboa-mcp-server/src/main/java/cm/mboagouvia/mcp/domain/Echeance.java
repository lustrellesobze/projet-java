package cm.mboagouvia.mcp.domain;

import java.time.LocalDate;

import cm.mboagouvia.common.echeance.CalendrierEcheances;
import cm.mboagouvia.common.echeance.Periodicite;
import cm.mboagouvia.common.echeance.TypeContribuable;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Échéance fiscale ou sociale récurrente (CU-09), par exemple « TVA : le 15 de chaque mois ». */
@Entity
@Table(name = "echeance")
public class Echeance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String libelle;

    private String libelleEn;

    @Enumerated(EnumType.STRING)
    private TypeContribuable typeContribuable;

    @Enumerated(EnumType.STRING)
    private Periodicite periodicite;

    private int jourLimite;

    /** Seulement pour une échéance annuelle. */
    private Integer moisLimite;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_id")
    private SourceOfficielle source;

    protected Echeance() {
        // requis par JPA
    }

    public Echeance(String libelle, String libelleEn, TypeContribuable typeContribuable, Periodicite periodicite,
            int jourLimite, Integer moisLimite, SourceOfficielle source) {
        this.libelle = libelle;
        this.libelleEn = libelleEn;
        this.typeContribuable = typeContribuable;
        this.periodicite = periodicite;
        this.jourLimite = jourLimite;
        this.moisLimite = moisLimite;
        this.source = source;
    }

    /** La prochaine fois que cette échéance tombe, à partir de la date donnée (incluse). */
    public LocalDate prochaineDate(LocalDate aPartirDe) {
        return CalendrierEcheances.prochaineDate(periodicite, jourLimite, moisLimite, aPartirDe);
    }

    public String libelle(boolean anglais) {
        return anglais && libelleEn != null ? libelleEn : libelle;
    }

    public Long getId() {
        return id;
    }

    public TypeContribuable getTypeContribuable() {
        return typeContribuable;
    }

    public Periodicite getPeriodicite() {
        return periodicite;
    }

    public SourceOfficielle getSource() {
        return source;
    }
}
