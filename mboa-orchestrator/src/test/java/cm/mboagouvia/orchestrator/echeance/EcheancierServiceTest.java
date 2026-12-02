package cm.mboagouvia.orchestrator.echeance;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import cm.mboagouvia.common.echeance.Periodicite;
import cm.mboagouvia.common.echeance.TypeContribuable;
import cm.mboagouvia.orchestrator.echeance.EcheancierService.EcheanceAVenir;
import cm.mboagouvia.orchestrator.echeance.EcheancierService.Regle;

class EcheancierServiceTest {

    private static final LocalDate DEUX_DECEMBRE = LocalDate.of(2026, 12, 2);

    private static final List<Regle> REGLES = List.of(
            new Regle("DSF", "DSF", TypeContribuable.ENTREPRISE_REEL, Periodicite.ANNUELLE, 15, 3, "DGI", null),
            new Regle("TVA", "VAT", TypeContribuable.ENTREPRISE, Periodicite.MENSUELLE, 15, null, "DGI", null),
            new Regle("IRPP", "Income tax", TypeContribuable.PARTICULIER, Periodicite.ANNUELLE, 30, 6, "DGI", null));

    @Test
    void trie_par_date_et_compte_les_jours_restants() {
        List<EcheanceAVenir> liste = EcheancierService.calculer(REGLES, TypeContribuable.TOUS, false, DEUX_DECEMBRE);

        assertThat(liste).extracting(EcheanceAVenir::libelle).containsExactly("TVA", "DSF", "IRPP");
        assertThat(liste.get(0).joursRestants()).isEqualTo(13);
    }

    @Test
    void filtre_les_entreprises_et_traduit() {
        List<EcheanceAVenir> liste = EcheancierService.calculer(REGLES, TypeContribuable.ENTREPRISE, true,
                DEUX_DECEMBRE);

        assertThat(liste).extracting(EcheanceAVenir::libelle).containsExactly("VAT", "DSF");
    }
}
