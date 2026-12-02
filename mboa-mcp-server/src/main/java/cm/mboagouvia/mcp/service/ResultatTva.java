package cm.mboagouvia.mcp.service;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Brouillon de déclaration de TVA d'un mois (CU-07), montants en FCFA arrondis à l'unité.
 *
 * @param tvaNetteAPayer  TVA à verser ; 0 s'il y a un crédit
 * @param creditTva       TVA déductible supérieure à la TVA collectée ; 0 sinon
 * @param dateLimite      date limite de déclaration et de paiement (le 15 du mois suivant)
 */
public record ResultatTva(
        String periode,
        BigDecimal chiffreAffairesHt,
        BigDecimal tauxTva,
        BigDecimal tvaPrincipale,
        BigDecimal tauxCentimesAdditionnels,
        BigDecimal centimesAdditionnels,
        BigDecimal tvaCollectee,
        BigDecimal tvaDeductible,
        BigDecimal tvaNetteAPayer,
        BigDecimal creditTva,
        BigDecimal tauxGlobal,
        LocalDate dateLimite,
        String remarque,
        String source) {
}
