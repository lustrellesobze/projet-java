package cm.mboagouvia.orchestrator.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Connexion avec Google (préfixe {@code mboa.google} dans application.yml).
 *
 * @param clientId identifiant client OAuth créé dans la Google Cloud Console
 *                 (variable d'environnement GOOGLE_CLIENT_ID). Ce n'est pas un secret :
 *                 il figure aussi dans la page web. Vide : la connexion Google est désactivée.
 */
@ConfigurationProperties(prefix = "mboa.google")
public record GoogleProperties(String clientId) {

    /**
     * Nettoie l'identifiant collé par erreur avec des espaces, des guillemets ou « https:// » devant :
     * Google ne reconnaît que la forme « 123-abc.apps.googleusercontent.com ».
     */
    public GoogleProperties {
        if (clientId != null) {
            clientId = clientId.strip()
                    .replace("\"", "")
                    .replaceFirst("^(?i)https?://", "")
                    .replaceAll("/+$", "");
        }
    }

    public boolean estConfigure() {
        return clientId != null && !clientId.isBlank();
    }
}
