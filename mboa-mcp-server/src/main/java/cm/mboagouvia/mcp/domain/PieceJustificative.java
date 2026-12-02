package cm.mboagouvia.mcp.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Pièce à fournir pour une procédure (composition : elle n'existe pas sans sa procédure). */
@Entity
@Table(name = "piece_justificative")
public class PieceJustificative {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String libelleFr;

    private String libelleEn;

    private boolean obligatoire;

    private int ordre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "procedure_id")
    private Procedure procedure;

    protected PieceJustificative() {
        // requis par JPA
    }

    public PieceJustificative(String libelleFr, String libelleEn, boolean obligatoire, int ordre) {
        this.libelleFr = libelleFr;
        this.libelleEn = libelleEn;
        this.obligatoire = obligatoire;
        this.ordre = ordre;
    }

    void rattacherA(Procedure parent) {
        this.procedure = parent;
    }

    public String libelle(boolean anglais) {
        return anglais ? libelleEn : libelleFr;
    }

    public boolean isObligatoire() {
        return obligatoire;
    }

    public int getOrdre() {
        return ordre;
    }
}
