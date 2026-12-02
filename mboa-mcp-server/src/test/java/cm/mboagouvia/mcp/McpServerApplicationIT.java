package cm.mboagouvia.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import cm.mboagouvia.common.cotisation.LigneSalaire;
import cm.mboagouvia.common.cotisation.ResultatCotisations;
import cm.mboagouvia.common.echeance.TypeContribuable;
import cm.mboagouvia.mcp.service.CotisationService;
import cm.mboagouvia.mcp.service.EcheanceService;
import cm.mboagouvia.mcp.service.FicheProcedure;
import cm.mboagouvia.mcp.service.ProcedureService;
import cm.mboagouvia.mcp.service.ResultatTva;
import cm.mboagouvia.mcp.service.TvaService;

/**
 * Test d'intégration : démarre l'application complète sur une vraie base PostgreSQL
 * (fournie par GitHub Actions ou par docker compose en local), applique les migrations
 * Flyway et calcule avec les données de démonstration.
 */
@SpringBootTest
class McpServerApplicationIT {

    @Autowired
    private CotisationService cotisationService;

    @Autowired
    private ProcedureService procedureService;

    @Autowired
    private TvaService tvaService;

    @Autowired
    private EcheanceService echeanceService;

    @Test
    void calcule_avec_le_referentiel_de_la_base() {
        ResultatCotisations resultat = cotisationService.calculer(YearMonth.of(2026, 10),
                List.of(new LigneSalaire("Employé A", new BigDecimal("200000"))));

        assertThat(resultat.totalSalarie()).isEqualByComparingTo("8400");
        assertThat(resultat.source()).contains("CNPS");
    }

    /** Vérifie la migration V3 et le mapping JPA des procédures sur la vraie base. */
    @Test
    void retrouve_le_passeport_avec_ses_pieces_et_sa_source() {
        List<FicheProcedure> fiches = procedureService.rechercher("Quelles pièces pour un passeport ?", false);

        assertThat(fiches).isNotEmpty();
        FicheProcedure passeport = fiches.get(0);
        assertThat(passeport.titre()).isEqualTo("Passeport biométrique");
        assertThat(passeport.pieces()).hasSize(5);
        assertThat(passeport.pieces().get(0).libelle()).contains("carte nationale d'identité");
        assertThat(passeport.source()).contains("DGSN");
    }

    /** Vérifie la migration V4 : taux de 17,5 % et centimes additionnels de 10 %, soit 19,25 %. */
    @Test
    void calcule_la_tva_avec_les_taux_de_la_dgi() {
        ResultatTva resultat = tvaService.calculer(YearMonth.of(2026, 10), new BigDecimal("1000000"), null);

        assertThat(resultat.tvaCollectee()).isEqualByComparingTo("192500");
        assertThat(resultat.source()).contains("DGI");
    }

    /** Vérifie la migration V5 : 7 échéances, dont 3 mensuelles pour les entreprises. */
    @Test
    void liste_les_echeances_de_la_base() {
        assertThat(echeanceService.prochaines(TypeContribuable.TOUS, false)).hasSize(7);
        assertThat(echeanceService.prochaines(TypeContribuable.PARTICULIER, false)).hasSize(1);
    }
}
