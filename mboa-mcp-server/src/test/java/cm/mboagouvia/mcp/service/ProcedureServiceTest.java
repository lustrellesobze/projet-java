package cm.mboagouvia.mcp.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cm.mboagouvia.mcp.domain.CategorieProcedure;
import cm.mboagouvia.mcp.domain.PieceJustificative;
import cm.mboagouvia.mcp.domain.Procedure;
import cm.mboagouvia.mcp.domain.SourceOfficielle;
import cm.mboagouvia.mcp.repository.ProcedureRepository;

@ExtendWith(MockitoExtension.class)
class ProcedureServiceTest {

    @Mock
    private ProcedureRepository procedures;

    @InjectMocks
    private ProcedureService service;

    private static final SourceOfficielle MINJUSTICE =
            new SourceOfficielle("Casier judiciaire", "https://exemple.cm", "MINJUSTICE", LocalDate.of(2026, 12, 2));

    private static Procedure casier() {
        Procedure p = new Procedure("Extrait de casier judiciaire", "Criminal record certificate",
                CategorieProcedure.JUSTICE, new BigDecimal("2100"), 1, "Greffe du tribunal",
                "casier judiciaire criminal record", MINJUSTICE, LocalDate.of(2026, 12, 2));
        p.ajouterPiece(new PieceJustificative("Timbre fiscal", "Tax stamp", true, 2));
        p.ajouterPiece(new PieceJustificative("Photocopie de la CNI", "Copy of the ID card", true, 1));
        p.definirRemarques("Valable 3 mois.", "Valid for 3 months.");
        return p;
    }

    @Test
    void renvoie_la_fiche_dans_la_langue_demandee_avec_sa_source() {
        when(procedures.toutesAvecDetails()).thenReturn(List.of(casier()));

        List<FicheProcedure> fiches = service.rechercher("How do I get a criminal record certificate?", true);

        assertThat(fiches).hasSize(1);
        FicheProcedure fiche = fiches.get(0);
        assertThat(fiche.titre()).isEqualTo("Criminal record certificate");
        assertThat(fiche.coutFcfa()).isEqualByComparingTo("2100");
        assertThat(fiche.remarque()).isEqualTo("Valid for 3 months.");
        assertThat(fiche.source()).contains("MINJUSTICE");
        assertThat(fiche.pieces()).extracting(FicheProcedure.Piece::libelle).contains("Tax stamp");
    }

    @Test
    void aucune_procedure_quand_la_question_n_a_aucun_rapport() {
        when(procedures.toutesAvecDetails()).thenReturn(List.of(casier()));

        assertThat(service.rechercher("Quel temps fait-il à Douala ?", false)).isEmpty();
    }
}
