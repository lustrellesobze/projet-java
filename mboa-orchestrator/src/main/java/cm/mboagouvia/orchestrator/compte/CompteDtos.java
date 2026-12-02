package cm.mboagouvia.orchestrator.compte;

/** Objets échangés avec l'interface pour le compte de l'usager connecté. */
public final class CompteDtos {

    private CompteDtos() {
    }

    /** Ce que l'interface affiche et applique pour l'usager connecté. */
    public record Profil(String nom, String email, String role, Langue langue, Theme theme, int tailleTexte) {

        static Profil de(Utilisateur u) {
            return new Profil(u.getNom(), u.getEmail(), u.role(), u.getLangue(), u.getTheme(), u.getTailleTexte());
        }
    }

    /** Préférences modifiées ; un champ absent (null) n'est pas changé. */
    public record DemandePreferences(Langue langue, Theme theme, Integer tailleTexte) {
    }
}
