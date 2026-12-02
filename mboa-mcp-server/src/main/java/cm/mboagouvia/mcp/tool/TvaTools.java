package cm.mboagouvia.mcp.tool;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Map;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import cm.mboagouvia.common.erreur.ReferentielIncompletException;
import cm.mboagouvia.mcp.domain.StatutExecution;
import cm.mboagouvia.mcp.service.JournalExecutionService;
import cm.mboagouvia.mcp.service.ResultatTva;
import cm.mboagouvia.mcp.service.TvaService;

/** Outil MCP de TVA (CU-07) : le calcul est fait en Java avec les taux officiels du référentiel. */
@Component
public class TvaTools {

    static final String NOM = "calculer_tva";

    private final TvaService tvaService;
    private final JournalExecutionService journal;

    public TvaTools(TvaService tvaService, JournalExecutionService journal) {
        this.tvaService = tvaService;
        this.journal = journal;
    }

    @McpTool(name = NOM, description = """
            Prépare le brouillon de déclaration de TVA d'une entreprise camerounaise pour un mois :
            TVA collectée (17,5 % + centimes additionnels communaux), TVA déductible, montant net à payer
            ou crédit de TVA, et date limite (le 15 du mois suivant).
            À utiliser quand l'usager demande combien de TVA il doit, ou de calculer sa TVA d'un mois.
            Les montants doivent être HORS TAXES pour le chiffre d'affaires. Ne pas utiliser pour la CNPS.""")
    public ResultatTva calculerTva(
            @McpToolParam(description = "Mois concerné au format AAAA-MM, par exemple 2026-10", required = true)
            String periode,
            @McpToolParam(description = "Chiffre d'affaires du mois HORS TAXES, en FCFA", required = true)
            BigDecimal chiffreAffairesHt,
            @McpToolParam(description = "TVA payée sur les achats du mois (TVA déductible), en FCFA ; 0 si inconnue",
                    required = false)
            BigDecimal tvaDeductible) {

        long debut = System.nanoTime();
        Map<String, Object> parametres = Map.of("periode", String.valueOf(periode),
                "chiffreAffairesHt", String.valueOf(chiffreAffairesHt),
                "tvaDeductible", String.valueOf(tvaDeductible));
        try {
            ResultatTva resultat = tvaService.calculer(YearMonth.parse(periode), chiffreAffairesHt, tvaDeductible);
            journal.enregistrer(NOM, parametres, resultat, StatutExecution.SUCCES, dureeMs(debut));
            return resultat;
        }
        catch (DateTimeParseException ex) {
            journal.enregistrer(NOM, parametres, ex.getMessage(), StatutExecution.ERREUR_VALIDATION, dureeMs(debut));
            throw new IllegalArgumentException("Période invalide : utilisez le format AAAA-MM, par exemple 2026-10.");
        }
        catch (IllegalArgumentException ex) {
            journal.enregistrer(NOM, parametres, ex.getMessage(), StatutExecution.ERREUR_VALIDATION, dureeMs(debut));
            throw ex;
        }
        catch (ReferentielIncompletException ex) {
            journal.enregistrer(NOM, parametres, ex.getMessage(), StatutExecution.ERREUR_REFERENTIEL, dureeMs(debut));
            throw ex;
        }
    }

    private static long dureeMs(long debutNano) {
        return (System.nanoTime() - debutNano) / 1_000_000;
    }
}
