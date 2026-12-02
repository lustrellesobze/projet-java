package cm.mboagouvia.orchestrator.entreprise;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Salarié d'une entreprise (composition : il n'existe pas sans elle).
 * Son nom ne quitte jamais Mboa Gouvia : l'IA ne reçoit que « Employé 1, 2, 3 » et le salaire.
 */
@Entity
@Table(name = "employe")
public class Employe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    private BigDecimal salaireBrutMensuel;

    private LocalDate dateEmbauche;

    private boolean actif = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entreprise_id")
    private Entreprise entreprise;

    protected Employe() {
        // requis par JPA
    }

    public Employe(Entreprise entreprise, String nom, BigDecimal salaireBrutMensuel, LocalDate dateEmbauche) {
        this.entreprise = entreprise;
        modifier(nom, salaireBrutMensuel, dateEmbauche, true);
    }

    public void modifier(String nouveauNom, BigDecimal salaire, LocalDate embauche, boolean estActif) {
        if (nouveauNom == null || nouveauNom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'employé est obligatoire.");
        }
        if (salaire == null || salaire.signum() <= 0) {
            throw new IllegalArgumentException("Le salaire brut mensuel doit être supérieur à 0.");
        }
        this.nom = nouveauNom.strip();
        this.salaireBrutMensuel = salaire;
        this.dateEmbauche = embauche;
        this.actif = estActif;
    }

    public boolean appartientA(Entreprise e) {
        return entreprise.getId().equals(e.getId());
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public BigDecimal getSalaireBrutMensuel() {
        return salaireBrutMensuel;
    }

    public LocalDate getDateEmbauche() {
        return dateEmbauche;
    }

    public boolean isActif() {
        return actif;
    }
}
