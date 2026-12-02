package cm.mboagouvia.mcp.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import cm.mboagouvia.common.erreur.ReferentielIncompletException;
import cm.mboagouvia.mcp.domain.SourceOfficielle;
import cm.mboagouvia.mcp.domain.Taux;
import cm.mboagouvia.mcp.domain.TypeTaux;
import cm.mboagouvia.mcp.repository.TauxRepository;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TvaServiceTest {

    @Mock
    private TauxRepository tauxRepository;

    private TvaService service;

    private final SourceOfficielle dgi = new SourceOfficielle("Fiche TVA", null, "DGI", LocalDate.of(2026, 12, 2));

    @BeforeEach
    void preparer() {
        service = new TvaService(tauxRepository);
        donner(TypeTaux.TVA, "17.5");
        donner(TypeTaux.TVA_CENTIMES_ADDITIONNELS, "10");
    }

    private void donner(TypeTaux type, String valeur) {
        Taux taux = new Taux(type, new BigDecimal(valeur), null, LocalDate.of(2026, 1, 1), null, dgi);
        when(tauxRepository.trouverEnVigueur(eq(type), any())).thenReturn(Optional.of(taux));
    }

    @Test
    void retrouve_l_exemple_de_la_dgi_un_million_hors_taxes() {
        ResultatTva r = service.calculer(YearMonth.of(2026, 10), new BigDecimal("1000000"), null);

        // 1 000 000 × 17,5 % = 175 000 ; CAC : 175 000 × 10 % = 17 500 ; total 192 500 (19,25 %)
        assertThat(r.tvaPrincipale()).isEqualByComparingTo("175000");
        assertThat(r.centimesAdditionnels()).isEqualByComparingTo("17500");
        assertThat(r.tvaCollectee()).isEqualByComparingTo("192500");
        assertThat(r.tauxGlobal()).isEqualByComparingTo("19.25");
        assertThat(r.tvaNetteAPayer()).isEqualByComparingTo("192500");
        assertThat(r.creditTva()).isZero();
        assertThat(r.source()).contains("DGI");
    }

    @Test
    void deduit_la_tva_des_achats() {
        ResultatTva r = service.calculer(YearMonth.of(2026, 10), new BigDecimal("1000000"), new BigDecimal("50000"));

        assertThat(r.tvaNetteAPayer()).isEqualByComparingTo("142500");
    }

    @Test
    void signale_un_credit_de_tva_quand_les_achats_depassent_les_ventes() {
        ResultatTva r = service.calculer(YearMonth.of(2026, 10), new BigDecimal("100000"), new BigDecimal("30000"));

        // collectée 19 250 ; déductible 30 000 → crédit de 10 750, rien à payer
        assertThat(r.tvaNetteAPayer()).isZero();
        assertThat(r.creditTva()).isEqualByComparingTo("10750");
    }

    @Test
    void la_date_limite_est_le_15_du_mois_suivant() {
        assertThat(service.calculer(YearMonth.of(2026, 12), BigDecimal.ZERO, null).dateLimite())
                .isEqualTo(LocalDate.of(2027, 1, 15));
    }

    @Test
    void refuse_un_chiffre_d_affaires_negatif() {
        assertThatThrownBy(() -> service.calculer(YearMonth.of(2026, 10), new BigDecimal("-1"), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sans_taux_en_vigueur_le_referentiel_est_signale_incomplet() {
        when(tauxRepository.trouverEnVigueur(eq(TypeTaux.TVA), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.calculer(YearMonth.of(2025, 6), new BigDecimal("1000"), null))
                .isInstanceOf(ReferentielIncompletException.class);
    }
}
