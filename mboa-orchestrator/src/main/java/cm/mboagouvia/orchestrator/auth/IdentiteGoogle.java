package cm.mboagouvia.orchestrator.auth;

/**
 * Informations du compte Google, lues dans le jeton signé par Google après vérification.
 *
 * @param email adresse e-mail, vérifiée par Google
 * @param nom   nom complet affiché sur le compte Google
 * @param photo adresse de la photo de profil (peut être nulle)
 */
public record IdentiteGoogle(String email, String nom, String photo) {
}
