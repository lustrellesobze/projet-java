package cm.mboagouvia.orchestrator.assistant;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import cm.mboagouvia.orchestrator.config.GoogleProperties;

/**
 * État affiché dans l'en-tête (« Serveur MCP connecté ») et dans la barre latérale.
 * Le serveur MCP est considéré connecté s'il répond et expose au moins un outil.
 * L'identifiant client Google (public) est aussi transmis : l'interface n'affiche
 * le bouton « Se connecter avec Google » que s'il est configuré.
 */
@RestController
public class StatutController {

    public record Statut(boolean serveurMcp, int nombreOutils, String googleClientId) {
    }

    private final ObjectProvider<ToolCallbackProvider> outilsMcp;
    private final GoogleProperties google;

    public StatutController(ObjectProvider<ToolCallbackProvider> outilsMcp, GoogleProperties google) {
        this.outilsMcp = outilsMcp;
        this.google = google;
    }

    @GetMapping("/api/statut")
    public Statut statut() {
        try {
            int nombre = outilsMcp.orderedStream().mapToInt(f -> f.getToolCallbacks().length).sum();
            return new Statut(nombre > 0, nombre, clientGoogle());
        }
        catch (RuntimeException ex) {
            return new Statut(false, 0, clientGoogle());
        }
    }

    private String clientGoogle() {
        return google.estConfigure() ? google.clientId() : null;
    }
}
