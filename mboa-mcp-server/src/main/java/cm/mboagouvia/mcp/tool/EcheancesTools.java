package cm.mboagouvia.mcp.tool;

import java.util.List;
import java.util.Map;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import cm.mboagouvia.common.echeance.TypeContribuable;
import cm.mboagouvia.mcp.domain.StatutExecution;
import cm.mboagouvia.mcp.service.EcheanceService;
import cm.mboagouvia.mcp.service.EcheanceService.EcheanceProchaine;
import cm.mboagouvia.mcp.service.JournalExecutionService;

/** Outil MCP de l'échéancier (CU-09) : les dates viennent du référentiel, jamais de la mémoire de l'IA. */
@Component
public class EcheancesTools {

    static final String NOM = "lister_echeances";

    private final EcheanceService echeanceService;
    private final JournalExecutionService journal;

    public EcheancesTools(EcheanceService echeanceService, JournalExecutionService journal) {
        this.echeanceService = echeanceService;
        this.journal = journal;
    }

    @McpTool(name = NOM, description = """
            Liste les prochaines échéances fiscales et sociales au Cameroun (TVA, CNPS, IRPP, IGS, DSF),
            avec leur date exacte et le nombre de jours restants, de la plus proche à la plus lointaine.
            À utiliser quand l'usager demande ses prochaines échéances, une date limite de déclaration
            ou de paiement, ou ce qu'il doit déclarer bientôt.""")
    public List<EcheanceProchaine> listerEcheances(
            @McpToolParam(description = "Public concerné : PARTICULIER, ENTREPRISE, ENTREPRISE_REEL, "
                    + "ENTREPRISE_SIMPLIFIE ou TOUS (par défaut)", required = false)
            String pour,
            @McpToolParam(description = "Langue des libellés : FR ou EN", required = false)
            String langue) {

        long debut = System.nanoTime();
        TypeContribuable choix = lirePublic(pour);
        List<EcheanceProchaine> resultat = echeanceService.prochaines(choix, "EN".equalsIgnoreCase(langue));
        journal.enregistrer(NOM, Map.of("pour", String.valueOf(choix), "langue", String.valueOf(langue)),
                resultat.size() + " échéance(s)", StatutExecution.SUCCES, (System.nanoTime() - debut) / 1_000_000);
        return resultat;
    }

    /** Une valeur inconnue (ou absente) affiche toutes les échéances plutôt que de faire échouer l'outil. */
    static TypeContribuable lirePublic(String pour) {
        if (pour == null || pour.isBlank()) {
            return TypeContribuable.TOUS;
        }
        try {
            return TypeContribuable.valueOf(pour.strip().toUpperCase());
        } catch (IllegalArgumentException e) {
            return TypeContribuable.TOUS;
        }
    }
}
