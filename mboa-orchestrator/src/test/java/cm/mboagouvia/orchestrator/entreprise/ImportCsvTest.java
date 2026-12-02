package cm.mboagouvia.orchestrator.entreprise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class ImportCsvTest {

    @Test
    void litLesLignesValidesEtIgnoreLEnTete() {
        ImportCsv.Resultat r = ImportCsv.lire("""
                nom;salaire;date
                Awa Ngono;180 000;01/03/2024
                Paul Etoa,250000,2023-11-15
                Marie Fouda;95000
                """);

        assertThat(r.rejetees()).isEmpty();
        assertThat(r.valides()).hasSize(3);
        assertThat(r.valides().get(0).salaire()).isEqualByComparingTo(new BigDecimal("180000"));
        assertThat(r.valides().get(0).dateEmbauche()).isEqualTo(LocalDate.of(2024, 3, 1));
        assertThat(r.valides().get(1).dateEmbauche()).isEqualTo(LocalDate.of(2023, 11, 15));
        assertThat(r.valides().get(2).dateEmbauche()).isNull();
    }

    @Test
    void signaleChaqueLigneRejeteeAvecSonNumero() {
        ImportCsv.Resultat r = ImportCsv.lire("""
                Awa Ngono;abc
                ;150000
                Paul Etoa;0
                Marie Fouda;95000;32/13/2024
                Jean Mbarga
                Luc Ndi;120000
                """);

        assertThat(r.valides()).extracting(ImportCsv.LigneValide::nom).containsExactly("Luc Ndi");
        assertThat(r.rejetees()).extracting(ImportCsv.LigneRejetee::numero).containsExactly(1, 2, 3, 4, 5);
    }

    @Test
    void refuseUnFichierTropLong() {
        String contenu = "Awa;100000\n".repeat(ImportCsv.MAX_LIGNES + 2);
        assertThatThrownBy(() -> ImportCsv.lire(contenu)).isInstanceOf(IllegalArgumentException.class);
    }
}
