package cm.mboagouvia.mcp.tool;

import java.util.List;
import java.util.Map;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import cm.mboagouvia.mcp.domain.StatutExecution;
import cm.mboagouvia.mcp.service.FicheProcedure;
import cm.mboagouvia.mcp.service.JournalExecutionService;
import cm.mboagouvia.mcp.service.ProcedureService;

/**
 * Outil MCP des procédures administratives (CU-06). Les informations viennent du référentiel
 * en base, jamais de la mémoire de l'IA : coût, délai, lieu, pièces à fournir et source.
 */
@Component
public class ProceduresTools {

    static final String NOM = "rechercher_procedure";

    /** Réponse de l'outil : les procédures trouvées, ou un message clair si aucune ne correspond. */
    public record ResultatRecherche(List<FicheProcedure> procedures, String message) {
    }

    private final ProcedureService procedureService;
    private final JournalExecutionService journal;

    public ProceduresTools(ProcedureService procedureService, JournalExecutionService journal) {
        this.procedureService = procedureService;
        this.journal = journal;
    }

    @McpTool(name = NOM, description = """
            Recherche une procédure administrative au Cameroun dans le référentiel officiel de Mboa Gouvia :
            pièces à fournir, coût en FCFA, délai, lieu et source. Procédures couvertes : carte nationale
            d'identité (première demande, renouvellement, perte), passeport, extrait de casier judiciaire,
            création d'entreprise individuelle et de SARL.
            À utiliser dès que l'usager demande quels documents fournir, combien coûte ou combien de temps
            prend une démarche. Ne pas utiliser pour la CNPS ni la TVA.""")
    public ResultatRecherche rechercherProcedure(
            @McpToolParam(description = "La démarche recherchée, avec les mots de l'usager, par exemple "
                    + "« renouveler ma carte d'identité » ou « créer une SARL »", required = true)
            String recherche,
            @McpToolParam(description = "Langue de la réponse : FR ou EN", required = false)
            String langue) {

        long debut = System.nanoTime();
        boolean anglais = "EN".equalsIgnoreCase(langue);
        List<FicheProcedure> trouvees = procedureService.rechercher(recherche, anglais);
        String message = trouvees.isEmpty()
                ? "Aucune procédure du référentiel ne correspond. Ne donne ni coût, ni délai, ni liste de pièces : "
                        + "indique que cette démarche n'est pas encore couverte par Mboa Gouvia."
                : trouvees.size() + " procédure(s) trouvée(s).";
        ResultatRecherche resultat = new ResultatRecherche(trouvees, message);
        journal.enregistrer(NOM, Map.of("recherche", String.valueOf(recherche), "langue", String.valueOf(langue)),
                message, StatutExecution.SUCCES, (System.nanoTime() - debut) / 1_000_000);
        return resultat;
    }
}
