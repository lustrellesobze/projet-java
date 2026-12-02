package cm.mboagouvia.mcp.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cm.mboagouvia.common.echeance.Periodicite;
import cm.mboagouvia.common.echeance.TypeContribuable;
import cm.mboagouvia.mcp.domain.Echeance;
import cm.mboagouvia.mcp.domain.SourceOfficielle;
import cm.mboagouvia.mcp.repository.EcheanceRepository;
import cm.mboagouvia.mcp.service.EcheanceService.EcheanceProchaine;

@ExtendWith(MockitoExtension.class)
class EcheanceServiceTest {

    @Mock
    private EcheanceRepository echeances;

    private EcheanceService service;

    private final SourceOfficielle dgi = new SourceOfficielle("Calendrier", null, "DGI", LocalDate.of(2026, 12, 2));

    @BeforeEach
    void preparer() {
        // Nous sommes le 2 décembre 2026 à Douala.
        Clock horloge = Clock.fixed(Instant.parse("2026-12-02T09:00:00Z"), ZoneId.of("Africa/Douala"));
        service = new EcheanceService(echeances, horloge);
        when(echeances.toutesAvecSource()).thenReturn(List.of(
                new Echeance("DSF", "DSF", TypeContribuable.ENTREPRISE_REEL, Periodicite.ANNUELLE, 15, 3, dgi),
                new Echeance("TVA", "VAT", TypeContribuable.ENTREPRISE, Periodicite.MENSUELLE, 15, null, dgi),
                new Echeance("IRPP annuel", "Income tax", TypeContribuable.PARTICULIER, Periodicite.ANNUELLE, 30, 6,
                        dgi)));
    }

    @Test
    void trie_de_la_plus_proche_a_la_plus_lointaine_avec_les_jours_restants() {
        List<EcheanceProchaine> liste = service.prochaines(TypeContribuable.TOUS, false);

        assertThat(liste).extracting(EcheanceProchaine::libelle).containsExactly("TVA", "DSF", "IRPP annuel");
        assertThat(liste.get(0).date()).isEqualTo(LocalDate.of(2026, 12, 15));
        assertThat(liste.get(0).joursRestants()).isEqualTo(13);
    }

    @Test
    void un_particulier_ne_voit_que_ses_echeances_et_en_anglais() {
        List<EcheanceProchaine> liste = service.prochaines(TypeContribuable.PARTICULIER, true);

        assertThat(liste).extracting(EcheanceProchaine::libelle).containsExactly("Income tax");
    }
}
