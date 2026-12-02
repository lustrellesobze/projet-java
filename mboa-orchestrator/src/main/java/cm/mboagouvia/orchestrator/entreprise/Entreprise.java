package cm.mboagouvia.orchestrator.entreprise;

import java.util.regex.Pattern;

import cm.mboagouvia.orchestrator.compte.RepresentantEntreprise;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/** Entreprise d'un représentant (diagramme de classes : RepresentantEntreprise 1 — 1 Entreprise). */
@Entity
@Table(name = "entreprise")
public class Entreprise {

    /**
     * Format du numéro d'identifiant unique (NIU) : une lettre, 12 chiffres, une lettre,
     * par exemple M012345678901A. Seul le format est vérifié, pas le registre de la DGI.
     */
    static final Pattern FORMAT_NIU = Pattern.compile("[A-Z]\\d{12}[A-Z]");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String raisonSociale;

    private String niu;

    @Enumerated(EnumType.STRING)
    private RegimeFiscal regimeFiscal;

    private String ville;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "representant_id")
    private RepresentantEntreprise representant;

    protected Entreprise() {
        // requis par JPA
    }

    public Entreprise(RepresentantEntreprise representant) {
        this.representant = representant;
    }

    /** Met à jour les informations, après avoir vérifié le format du NIU. */
    public void modifier(String raisonSociale, String niu, RegimeFiscal regimeFiscal, String ville) {
        String niuNormalise = niu == null ? "" : niu.strip().toUpperCase();
        if (!FORMAT_NIU.matcher(niuNormalise).matches()) {
            throw new IllegalArgumentException(
                    "NIU invalide : une lettre, 12 chiffres et une lettre, par exemple M012345678901A.");
        }
        this.raisonSociale = raisonSociale.strip();
        this.niu = niuNormalise;
        this.regimeFiscal = regimeFiscal;
        this.ville = ville == null || ville.isBlank() ? null : ville.strip();
    }

    public Long getId() {
        return id;
    }

    public String getRaisonSociale() {
        return raisonSociale;
    }

    public String getNiu() {
        return niu;
    }

    public RegimeFiscal getRegimeFiscal() {
        return regimeFiscal;
    }

    public String getVille() {
        return ville;
    }
}
