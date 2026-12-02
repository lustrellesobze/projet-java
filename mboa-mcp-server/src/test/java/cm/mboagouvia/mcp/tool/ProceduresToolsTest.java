package cm.mboagouvia.mcp.tool;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cm.mboagouvia.mcp.domain.StatutExecution;
import cm.mboagouvia.mcp.service.JournalExecutionService;
import cm.mboagouvia.mcp.service.ProcedureService;

@ExtendWith(MockitoExtension.class)
class ProceduresToolsTest {

    @Mock
    private ProcedureService procedureService;

    @Mock
    private JournalExecutionService journal;

    @InjectMocks
    private ProceduresTools outils;

    @Test
    void sans_resultat_l_outil_interdit_d_inventer_et_trace_l_appel() {
        when(procedureService.rechercher("permis de conduire", false)).thenReturn(List.of());

        ProceduresTools.ResultatRecherche resultat = outils.rechercherProcedure("permis de conduire", "FR");

        assertThat(resultat.procedures()).isEmpty();
        assertThat(resultat.message()).contains("pas encore couverte");
        verify(journal).enregistrer(eq(ProceduresTools.NOM), any(), any(), eq(StatutExecution.SUCCES), anyLong());
    }

    @Test
    void la_langue_en_demande_les_textes_anglais() {
        when(procedureService.rechercher("passport", true)).thenReturn(List.of());

        outils.rechercherProcedure("passport", "en");

        verify(procedureService).rechercher("passport", true);
    }
}
