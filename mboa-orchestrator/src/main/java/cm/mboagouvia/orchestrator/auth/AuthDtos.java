package cm.mboagouvia.orchestrator.auth;

import cm.mboagouvia.orchestrator.compte.Langue;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Objets échangés avec l'interface pour l'inscription et la connexion. */
public final class AuthDtos {

    private AuthDtos() {
    }

    public enum TypeCompte {
        CITOYEN,
        ENTREPRISE
    }

    public record DemandeInscription(
            @NotNull TypeCompte typeCompte,
            @NotBlank String nom,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, message = "8 caractères minimum") String motDePasse,
            Langue langue,
            @AssertTrue(message = "Le consentement est obligatoire (loi n° 2024/017)") boolean consentement) {
    }

    public record DemandeConnexion(
            @NotBlank @Email String email,
            @NotBlank String motDePasse) {
    }

    /**
     * Connexion ou inscription avec Google.
     * Pour une connexion, seul le jeton est envoyé. Pour une inscription, l'interface envoie
     * aussi le type de compte choisi et le consentement (loi n° 2024/017).
     * {@code consentement} est un {@link Boolean} (et non un {@code boolean}) : absent pour une simple
     * connexion, il vaut alors {@code null}, ce qu'un type primitif refuserait.
     */
    public record DemandeGoogle(
            @NotBlank String jeton,
            TypeCompte typeCompte,
            Langue langue,
            Boolean consentement) {

        /** Vrai seulement si l'usager a explicitement coché la case. */
        public boolean aConsenti() {
            return Boolean.TRUE.equals(consentement);
        }
    }

    /**
     * @param nom   nom de l'usager, affiché dans l'en-tête
     * @param photo photo de profil Google (nulle pour une connexion par mot de passe)
     */
    public record ReponseConnexion(
            String jeton,
            String role,
            String langue,
            String theme,
            int tailleTexte,
            String nom,
            String photo) {
    }
}
