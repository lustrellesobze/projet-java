package cm.mboagouvia.orchestrator.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;

import cm.mboagouvia.orchestrator.config.GoogleProperties;
import cm.mboagouvia.orchestrator.erreur.AuthException;

class VerificateurGoogleTest {

    private static final String CLIENT = "123-mboa.apps.googleusercontent.com";
    private final OAuth2TokenValidator<Jwt> validateur = VerificateurGoogle.validateur(CLIENT);

    private static Jwt jeton(String emetteur, String audience, Instant expiration) {
        return Jwt.withTokenValue("x")
                .header("alg", "RS256")
                .claim("iss", emetteur)
                .claim("aud", List.of(audience))
                .issuedAt(expiration.minusSeconds(3600))
                .expiresAt(expiration)
                .build();
    }

    @Test
    void accepte_un_jeton_google_destine_a_mboa_gouvia() {
        Jwt valide = jeton("https://accounts.google.com", CLIENT, Instant.now().plusSeconds(600));
        assertThat(validateur.validate(valide).hasErrors()).isFalse();
    }

    @Test
    void refuse_un_jeton_destine_a_une_autre_application() {
        Jwt autreAppli = jeton("https://accounts.google.com", "autre-appli", Instant.now().plusSeconds(600));
        assertThat(validateur.validate(autreAppli).hasErrors()).isTrue();
    }

    @Test
    void refuse_un_jeton_qui_ne_vient_pas_de_google() {
        Jwt fauxEmetteur = jeton("https://pirate.exemple", CLIENT, Instant.now().plusSeconds(600));
        assertThat(validateur.validate(fauxEmetteur).hasErrors()).isTrue();
    }

    @Test
    void refuse_un_jeton_expire() {
        Jwt expire = jeton("accounts.google.com", CLIENT, Instant.now().minusSeconds(3600));
        assertThat(validateur.validate(expire).hasErrors()).isTrue();
    }

    @Test
    void sans_identifiant_client_la_connexion_google_est_desactivee() {
        VerificateurGoogle verificateur = new VerificateurGoogle(new GoogleProperties(""));
        assertThatThrownBy(() -> verificateur.verifier("x"))
                .isInstanceOfSatisfying(AuthException.class,
                        ex -> assertThat(ex.getStatut()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE));
    }
}
