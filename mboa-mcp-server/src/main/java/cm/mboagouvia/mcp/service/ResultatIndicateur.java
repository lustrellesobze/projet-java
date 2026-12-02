package cm.mboagouvia.mcp.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Valeurs d'un indicateur public pour un pays, de la plus récente à la plus ancienne.
 * Les années sans donnée publiée sont omises : l'IA ne doit jamais les deviner.
 */
public record ResultatIndicateur(
        String indicateur,
        String code,
        String pays,
        String unite,
        List<Valeur> valeurs,
        String source,
        String urlSource,
        LocalDate consulteLe) {

    public record Valeur(int annee, BigDecimal valeur) {
    }
}
