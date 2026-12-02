package cm.mboagouvia.orchestrator.auth;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cm.mboagouvia.orchestrator.auth.AuthDtos.DemandeConnexion;
import cm.mboagouvia.orchestrator.auth.AuthDtos.DemandeGoogle;
import cm.mboagouvia.orchestrator.auth.AuthDtos.DemandeInscription;
import cm.mboagouvia.orchestrator.auth.AuthDtos.ReponseConnexion;
import cm.mboagouvia.orchestrator.auth.AuthDtos.TypeCompte;
import cm.mboagouvia.orchestrator.compte.Citoyen;
import cm.mboagouvia.orchestrator.compte.Langue;
import cm.mboagouvia.orchestrator.compte.RepresentantEntreprise;
import cm.mboagouvia.orchestrator.compte.Utilisateur;
import cm.mboagouvia.orchestrator.compte.UtilisateurRepository;
import cm.mboagouvia.orchestrator.config.MboaProperties;
import cm.mboagouvia.orchestrator.erreur.AuthException;

/** Inscription (CU-01) et authentification (CU-02), par mot de passe ou avec Google. */
@Service
public class AuthService {

    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder encodeur;
    private final JetonService jetons;
    private final MboaProperties proprietes;
    private final Clock horloge;
    private final VerificateurGoogle verificateurGoogle;

    public AuthService(UtilisateurRepository utilisateurs, PasswordEncoder encodeur, JetonService jetons,
            MboaProperties proprietes, Clock horloge, VerificateurGoogle verificateurGoogle) {
        this.utilisateurs = utilisateurs;
        this.encodeur = encodeur;
        this.jetons = jetons;
        this.proprietes = proprietes;
        this.horloge = horloge;
        this.verificateurGoogle = verificateurGoogle;
    }

    @Transactional
    public ReponseConnexion inscrire(DemandeInscription demande) {
        if (utilisateurs.existsByEmailIgnoreCase(demande.email())) {
            throw new AuthException(HttpStatus.CONFLICT, "Un compte existe déjà avec cette adresse e-mail.");
        }
        String hache = encodeur.encode(demande.motDePasse());
        Utilisateur nouveau = demande.typeCompte() == TypeCompte.ENTREPRISE
                ? new RepresentantEntreprise(demande.email(), hache, demande.nom(), demande.langue())
                : new Citoyen(demande.email(), hache, demande.nom(), demande.langue());
        return reponse(utilisateurs.save(nouveau), null);
    }

    @Transactional(noRollbackFor = AuthException.class)
    public ReponseConnexion connecter(DemandeConnexion demande) {
        Utilisateur utilisateur = utilisateurs.findByEmailIgnoreCase(demande.email())
                .orElseThrow(AuthException::identifiantsInvalides);

        LocalDateTime maintenant = LocalDateTime.now(horloge);
        if (utilisateur.estVerrouille(maintenant)) {
            throw new AuthException(HttpStatus.LOCKED, "Compte temporairement verrouillé. Réessayez plus tard.");
        }

        if (encodeur.matches(demande.motDePasse(), utilisateur.getMotDePasseHache())) {
            utilisateur.reinitialiserEchecs();
            utilisateurs.save(utilisateur);
            return reponse(utilisateur, null);
        }

        utilisateur.enregistrerEchecConnexion(proprietes.maxTentatives(), proprietes.dureeVerrouillage(), maintenant);
        utilisateurs.save(utilisateur);
        throw AuthException.identifiantsInvalides();
    }

    /**
     * Connexion ou inscription avec Google. Le jeton est d'abord vérifié auprès de Google.
     * Compte existant (même adresse e-mail) : l'usager est connecté.
     * Compte inexistant : il est créé seulement si l'interface envoie le type de compte et le consentement,
     * c'est-à-dire depuis l'écran « Créer un compte ».
     */
    @Transactional
    public ReponseConnexion connecterAvecGoogle(DemandeGoogle demande) {
        IdentiteGoogle identite = verificateurGoogle.verifier(demande.jeton());

        var existant = utilisateurs.findByEmailIgnoreCase(identite.email());
        if (existant.isPresent()) {
            Utilisateur utilisateur = existant.get();
            if (utilisateur.estVerrouille(LocalDateTime.now(horloge))) {
                throw new AuthException(HttpStatus.LOCKED, "Compte temporairement verrouillé. Réessayez plus tard.");
            }
            utilisateur.reinitialiserEchecs();
            utilisateurs.save(utilisateur);
            return reponse(utilisateur, identite.photo());
        }

        if (demande.typeCompte() == null) {
            throw new AuthException(HttpStatus.NOT_FOUND,
                    "Aucun compte n'est associé à cette adresse Google. Créez d'abord votre compte.");
        }
        if (!demande.aConsenti()) {
            throw new AuthException(HttpStatus.BAD_REQUEST, "Le consentement est obligatoire pour créer un compte.");
        }
        // Pas de mot de passe choisi : on stocke le haché d'une valeur aléatoire que personne ne connaît.
        String hache = encodeur.encode(UUID.randomUUID().toString());
        String nom = identite.nom() == null || identite.nom().isBlank()
                ? identite.email().substring(0, identite.email().indexOf('@'))
                : identite.nom();
        Langue langue = demande.langue() == null ? Langue.FR : demande.langue();
        Utilisateur nouveau = demande.typeCompte() == TypeCompte.ENTREPRISE
                ? new RepresentantEntreprise(identite.email(), hache, nom, langue)
                : new Citoyen(identite.email(), hache, nom, langue);
        return reponse(utilisateurs.save(nouveau), identite.photo());
    }

    private ReponseConnexion reponse(Utilisateur u, String photo) {
        return new ReponseConnexion(jetons.emettre(u), u.role(), u.getLangue().name(), u.getTheme().name(),
                u.getTailleTexte(), u.getNom(), photo);
    }
}
