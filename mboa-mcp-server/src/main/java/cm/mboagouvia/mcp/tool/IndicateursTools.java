package cm.mboagouvia.mcp.tool;

import java.util.Map;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import cm.mboagouvia.mcp.domain.StatutExecution;
import cm.mboagouvia.mcp.service.BanqueMondialeService;
import cm.mboagouvia.mcp.service.BanqueMondialeService.ApiIndisponibleException;
import cm.mboagouvia.mcp.service.IndicateurPublic;
import cm.mboagouvia.mcp.service.JournalExecutionService;
import cm.mboagouvia.mcp.service.ResultatIndicateur;

/** Outil MCP des indicateurs publics (CU-10), alimenté par l'API ouverte de la Banque mondiale. */
@Component
public class IndicateursTools {

    static final String NOM = "consulter_indicateur_public";

    private final BanqueMondialeService banqueMondiale;
    private final JournalExecutionService journal;

    public IndicateursTools(BanqueMondialeService banqueMondiale, JournalExecutionService journal) {
        this.banqueMondiale = banqueMondiale;
        this.journal = journal;
    }

    @McpTool(name = NOM, description = """
            Donne les dernières valeurs publiées par la Banque mondiale pour un indicateur public d'un pays
            (par défaut le Cameroun), avec l'année de chaque valeur et la source.
            Indicateurs disponibles : POPULATION, PIB, PIB_PAR_HABITANT, CROISSANCE_PIB, INFLATION,
            ESPERANCE_DE_VIE, POPULATION_URBAINE, ACCES_ELECTRICITE, CHOMAGE.
            À utiliser pour toute question sur la population, l'économie ou le niveau de vie d'un pays.
            Cite toujours l'année de la valeur : les données publiques ont souvent un ou deux ans de retard.""")
    public ResultatIndicateur consulterIndicateurPublic(
            @McpToolParam(description = "Nom de l'indicateur, par exemple POPULATION ou INFLATION", required = true)
            String indicateur,
            @McpToolParam(description = "Code ISO à 3 lettres du pays, par exemple CMR (Cameroun) ; CMR par défaut",
                    required = false)
            String pays,
            @McpToolParam(description = "Langue du libellé : FR ou EN", required = false)
            String langue) {

        long debut = System.nanoTime();
        Map<String, Object> parametres = Map.of("indicateur", String.valueOf(indicateur), "pays", String.valueOf(pays));
        IndicateurPublic choisi = IndicateurPublic.depuis(indicateur).orElse(null);
        if (choisi == null) {
            String message = "Indicateur inconnu : " + indicateur + ". Choisissez parmi POPULATION, PIB, "
                    + "PIB_PAR_HABITANT, CROISSANCE_PIB, INFLATION, ESPERANCE_DE_VIE, POPULATION_URBAINE, "
                    + "ACCES_ELECTRICITE, CHOMAGE.";
            journal.enregistrer(NOM, parametres, message, StatutExecution.ERREUR_VALIDATION, dureeMs(debut));
            throw new IllegalArgumentException(message);
        }
        try {
            ResultatIndicateur resultat = banqueMondiale.consulter(choisi, pays, "EN".equalsIgnoreCase(langue));
            journal.enregistrer(NOM, parametres, resultat.valeurs().size() + " valeur(s)", StatutExecution.SUCCES,
                    dureeMs(debut));
            return resultat;
        }
        catch (IllegalArgumentException ex) {
            journal.enregistrer(NOM, parametres, ex.getMessage(), StatutExecution.ERREUR_VALIDATION, dureeMs(debut));
            throw ex;
        }
        catch (ApiIndisponibleException ex) {
            journal.enregistrer(NOM, parametres, ex.getMessage(), StatutExecution.ERREUR_EXTERNE, dureeMs(debut));
            throw ex;
        }
    }

    private static long dureeMs(long debutNano) {
        return (System.nanoTime() - debutNano) / 1_000_000;
    }
}
