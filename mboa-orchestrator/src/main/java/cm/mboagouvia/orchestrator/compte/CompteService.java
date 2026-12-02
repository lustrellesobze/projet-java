package cm.mboagouvia.orchestrator.compte;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cm.mboagouvia.orchestrator.compte.CompteDtos.DemandePreferences;
import cm.mboagouvia.orchestrator.compte.CompteDtos.Profil;
import cm.mboagouvia.orchestrator.erreur.AuthException;

/** Lecture du profil et CU-15 : préférences d'affichage enregistrées dans le compte. */
@Service
public class CompteService {

    private final UtilisateurRepository utilisateurs;

    public CompteService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Transactional(readOnly = true)
    public Profil profil(Long utilisateurId) {
        return Profil.de(trouver(utilisateurId));
    }

    @Transactional
    public Profil modifierPreferences(Long utilisateurId, DemandePreferences demande) {
        Utilisateur utilisateur = trouver(utilisateurId);
        try {
            utilisateur.modifierPreferences(demande.langue(), demande.theme(), demande.tailleTexte());
        } catch (IllegalArgumentException e) {
            throw new AuthException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return Profil.de(utilisateurs.save(utilisateur));
    }

    private Utilisateur trouver(Long id) {
        // Jeton valide mais compte supprimé entre-temps : on demande de se reconnecter.
        return utilisateurs.findById(id)
                .orElseThrow(() -> new AuthException(HttpStatus.UNAUTHORIZED, "Compte introuvable. Reconnectez-vous."));
    }
}
