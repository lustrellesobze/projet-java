package cm.mboagouvia.mcp.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cm.mboagouvia.common.erreur.ReferentielIncompletException;
import cm.mboagouvia.mcp.domain.Taux;
import cm.mboagouvia.mcp.domain.TypeTaux;
import cm.mboagouvia.mcp.repository.TauxRepository;

/**
 * CU-07 : brouillon de déclaration de TVA. Calcul en BigDecimal, avec les taux en vigueur
 * le premier jour du mois :
 * TVA principale = CA HT × taux ; centimes additionnels = TVA principale × taux CAC ;
 * TVA collectée = les deux ; montant net = TVA collectée − TVA déductible.
 */
@Service
public class TvaService {

    private static final BigDecimal CENT = BigDecimal.valueOf(100);

    /** La déclaration mensuelle se fait avant le 15 du mois suivant (fiche TVA de la DGI). */
    static final int JOUR_LIMITE = 15;

    static final String REMARQUE = "Brouillon pour une entreprise au régime réel ou simplifié. Les opérations "
            + "exonérées (exportations, produits de première nécessité…) ne doivent pas être comptées. "
            + "Vérifiez avec votre comptable avant de déclarer sur le portail de la DGI.";

    private final TauxRepository tauxRepository;

    public TvaService(TauxRepository tauxRepository) {
        this.tauxRepository = tauxRepository;
    }

    @Transactional(readOnly = true)
    public ResultatTva calculer(YearMonth periode, BigDecimal chiffreAffairesHt, BigDecimal tvaDeductible) {
        if (chiffreAffairesHt == null || chiffreAffairesHt.signum() < 0) {
            throw new IllegalArgumentException("Le chiffre d'affaires HT doit être un montant positif ou nul.");
        }
        BigDecimal deductible = tvaDeductible == null ? BigDecimal.ZERO : tvaDeductible;
        if (deductible.signum() < 0) {
            throw new IllegalArgumentException("La TVA déductible ne peut pas être négative.");
        }

        LocalDate date = periode.atDay(1);
        Taux tva = enVigueur(TypeTaux.TVA, date);
        Taux cac = enVigueur(TypeTaux.TVA_CENTIMES_ADDITIONNELS, date);

        BigDecimal tvaPrincipale = pourcentage(chiffreAffairesHt, tva.getValeur());
        BigDecimal centimes = pourcentage(tvaPrincipale, cac.getValeur());
        BigDecimal collectee = tvaPrincipale.add(centimes);
        BigDecimal solde = collectee.subtract(deductible);

        // 17,5 % × (1 + 10 %) = 19,25 % : le taux réellement appliqué au prix HT
        BigDecimal tauxGlobal = tva.getValeur().multiply(CENT.add(cac.getValeur())).divide(CENT, 2, RoundingMode.HALF_UP);

        return new ResultatTva(periode.toString(), chiffreAffairesHt, tva.getValeur().stripTrailingZeros(),
                tvaPrincipale, cac.getValeur().stripTrailingZeros(), centimes, collectee, deductible,
                solde.max(BigDecimal.ZERO), solde.negate().max(BigDecimal.ZERO), tauxGlobal,
                periode.plusMonths(1).atDay(JOUR_LIMITE), REMARQUE, tva.getSource().libelleCitation());
    }

    private Taux enVigueur(TypeTaux type, LocalDate date) {
        return tauxRepository.trouverEnVigueur(type, date)
                .orElseThrow(() -> new ReferentielIncompletException("Aucun taux " + type + " en vigueur au " + date
                        + ". Le référentiel doit être complété par un administrateur."));
    }

    /** montant × taux / 100, arrondi au franc le plus proche. */
    private static BigDecimal pourcentage(BigDecimal montant, BigDecimal taux) {
        return montant.multiply(taux).divide(CENT, 0, RoundingMode.HALF_UP);
    }
}
