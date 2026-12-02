package cm.mboagouvia.mcp.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Ce que l'outil MCP renvoie à l'IA pour une procédure. Les montants sont en FCFA ;
 * {@code coutFcfa} est null quand il n'est pas confirmé (l'IA doit alors le dire).
 */
public record FicheProcedure(
        String titre,
        String categorie,
        BigDecimal coutFcfa,
        Integer delaiJours,
        String lieu,
        List<Piece> pieces,
        String remarque,
        String source,
        String urlSource,
        LocalDate miseAJour) {

    public record Piece(String libelle, boolean obligatoire) {
    }
}
