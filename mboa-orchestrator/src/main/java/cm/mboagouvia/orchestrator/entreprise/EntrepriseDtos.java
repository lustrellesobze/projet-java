package cm.mboagouvia.orchestrator.entreprise;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Objets échangés avec l'écran « Mon entreprise » (maquette 06). */
public final class EntrepriseDtos {

    private EntrepriseDtos() {
    }

    public record InfosEntreprise(Long id, String raisonSociale, String niu, RegimeFiscal regimeFiscal, String ville) {

        static InfosEntreprise de(Entreprise e) {
            return new InfosEntreprise(e.getId(), e.getRaisonSociale(), e.getNiu(), e.getRegimeFiscal(), e.getVille());
        }
    }

    public record DemandeEntreprise(
            @NotBlank @Size(max = 200) String raisonSociale,
            @NotBlank String niu,
            @NotNull RegimeFiscal regimeFiscal,
            @Size(max = 100) String ville) {
    }

    public record EmployeAffiche(Long id, String nom, BigDecimal salaireBrutMensuel, LocalDate dateEmbauche,
            boolean actif) {

        static EmployeAffiche de(Employe e) {
            return new EmployeAffiche(e.getId(), e.getNom(), e.getSalaireBrutMensuel(), e.getDateEmbauche(),
                    e.isActif());
        }
    }

    public record DemandeEmploye(
            @NotBlank @Size(max = 150) String nom,
            @NotNull @Positive BigDecimal salaireBrutMensuel,
            LocalDate dateEmbauche,
            Boolean actif) {
    }

    public record DemandeImport(@NotBlank String contenu) {
    }

    public record ResultatImport(int importes, List<ImportCsv.LigneRejetee> rejetees) {
    }
}
