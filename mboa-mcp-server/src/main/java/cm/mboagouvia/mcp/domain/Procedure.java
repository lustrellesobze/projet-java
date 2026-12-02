package cm.mboagouvia.mcp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * Procédure administrative du référentiel (CU-06) : coût, délai, lieu, pièces à fournir et source.
 * Les textes existent en français et en anglais ; l'outil MCP renvoie la langue demandée.
 */
@Entity
@Table(name = "procedure")
public class Procedure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titreFr;

    private String titreEn;

    @Enumerated(EnumType.STRING)
    private CategorieProcedure categorie;

    /** En FCFA ; null quand le montant n'est pas confirmé. */
    private BigDecimal cout;

    private Integer delaiJours;

    private String lieu;

    private LocalDate dateMaj;

    /** Mots utilisés pour retrouver la procédure à partir de la question de l'usager (FR et EN, sans accents). */
    private String motsCles;

    private String remarqueFr;

    private String remarqueEn;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_id")
    private SourceOfficielle source;

    @OneToMany(mappedBy = "procedure", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre")
    private List<PieceJustificative> pieces = new ArrayList<>();

    protected Procedure() {
        // requis par JPA
    }

    public Procedure(String titreFr, String titreEn, CategorieProcedure categorie, BigDecimal cout, Integer delaiJours,
            String lieu, String motsCles, SourceOfficielle source, LocalDate dateMaj) {
        this.titreFr = titreFr;
        this.titreEn = titreEn;
        this.categorie = categorie;
        this.cout = cout;
        this.delaiJours = delaiJours;
        this.lieu = lieu;
        this.motsCles = motsCles;
        this.source = source;
        this.dateMaj = dateMaj;
    }

    public void ajouterPiece(PieceJustificative piece) {
        piece.rattacherA(this);
        pieces.add(piece);
    }

    public void definirRemarques(String fr, String en) {
        this.remarqueFr = fr;
        this.remarqueEn = en;
    }

    /** Tout le texte dans lequel on cherche les mots de la question. */
    public String texteIndexe() {
        return titreFr + " " + titreEn + " " + motsCles;
    }

    public String titre(boolean anglais) {
        return anglais ? titreEn : titreFr;
    }

    public String remarque(boolean anglais) {
        return anglais ? remarqueEn : remarqueFr;
    }

    public Long getId() {
        return id;
    }

    public CategorieProcedure getCategorie() {
        return categorie;
    }

    public BigDecimal getCout() {
        return cout;
    }

    public Integer getDelaiJours() {
        return delaiJours;
    }

    public String getLieu() {
        return lieu;
    }

    public LocalDate getDateMaj() {
        return dateMaj;
    }

    public SourceOfficielle getSource() {
        return source;
    }

    public List<PieceJustificative> getPieces() {
        return Collections.unmodifiableList(pieces);
    }
}
