package cm.mboagouvia.orchestrator.auth;

import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import cm.mboagouvia.orchestrator.config.GoogleProperties;
import cm.mboagouvia.orchestrator.erreur.AuthException;

/**
 * Vérifie le jeton d'identité envoyé par le bouton « Se connecter avec Google ».
 * On ne fait jamais confiance au navigateur : le jeton n'est accepté que si
 * 1. sa signature correspond aux clés publiques de Google ;
 * 2. il a été émis par Google ;
 * 3. il est destiné à Mboa Gouvia (notre identifiant client) ;
 * 4. il n'a pas expiré ;
 * 5. Google confirme que l'adresse e-mail est vérifiée.
 */
@Component
public class VerificateurGoogle {

    private static final Logger JOURNAL = LoggerFactory.getLogger(VerificateurGoogle.class);

    /** Clés publiques de Google, téléchargées et mises en cache par Spring. */
    static final String CLES_GOOGLE = "https://www.googleapis.com/oauth2/v3/certs";
    static final Set<String> EMETTEURS_GOOGLE = Set.of("accounts.google.com", "https://accounts.google.com");

    private final GoogleProperties proprietes;
    private JwtDecoder decodeur;

    public VerificateurGoogle(GoogleProperties proprietes) {
        this.proprietes = proprietes;
    }

    public IdentiteGoogle verifier(String jetonGoogle) {
        if (!proprietes.estConfigure()) {
            throw new AuthException(HttpStatus.SERVICE_UNAVAILABLE, "La connexion avec Google n'est pas configurée.");
        }
        Jwt jeton;
        try {
            jeton = decodeur().decode(jetonGoogle);
        } catch (JwtException e) {
            // La raison exacte (signature, audience, expiration, clés Google injoignables…) va dans le terminal.
            JOURNAL.warn("Jeton Google refusé : {}", e.getMessage());
            throw new AuthException(HttpStatus.UNAUTHORIZED, "Connexion Google refusée : jeton invalide ou expiré.");
        }
        if (!Boolean.TRUE.equals(jeton.getClaimAsBoolean("email_verified"))) {
            JOURNAL.warn("Jeton Google refusé : adresse e-mail non vérifiée ({})", jeton.getClaimAsString("email"));
            throw new AuthException(HttpStatus.UNAUTHORIZED, "Adresse e-mail Google non vérifiée.");
        }
        return new IdentiteGoogle(jeton.getClaimAsString("email"), jeton.getClaimAsString("name"),
                jeton.getClaimAsString("picture"));
    }

    /** Construit le décodeur au premier usage (pas d'appel réseau au démarrage). */
    private synchronized JwtDecoder decodeur() {
        if (decodeur == null) {
            NimbusJwtDecoder nimbus = NimbusJwtDecoder.withJwkSetUri(CLES_GOOGLE).build();
            nimbus.setJwtValidator(validateur(proprietes.clientId()));
            decodeur = nimbus;
        }
        return decodeur;
    }

    static OAuth2TokenValidator<Jwt> validateur(String clientId) {
        return new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(),
                // « iss » peut être lu comme texte ou comme URL selon la version : on compare sa forme texte.
                new JwtClaimValidator<Object>("iss", iss -> iss != null && EMETTEURS_GOOGLE.contains(iss.toString())),
                new JwtClaimValidator<List<String>>("aud", aud -> aud != null && aud.contains(clientId)));
    }
}
