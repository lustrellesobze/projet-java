package cm.mboagouvia.common.echeance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class CalendrierEcheancesTest {

    private static LocalDate le(int annee, int mois, int jour) {
        return LocalDate.of(annee, mois, jour);
    }

    @Test
    void mensuelle_le_15_de_ce_mois_ou_du_suivant() {
        assertThat(CalendrierEcheances.prochaineDate(Periodicite.MENSUELLE, 15, null, le(2026, 12, 2)))
                .isEqualTo(le(2026, 12, 15));
        assertThat(CalendrierEcheances.prochaineDate(Periodicite.MENSUELLE, 15, null, le(2026, 12, 16)))
                .isEqualTo(le(2027, 1, 15));
    }

    @Test
    void le_jour_meme_l_echeance_est_encore_a_venir() {
        assertThat(CalendrierEcheances.prochaineDate(Periodicite.MENSUELLE, 15, null, le(2026, 12, 15)))
                .isEqualTo(le(2026, 12, 15));
    }

    @Test
    void le_31_devient_le_dernier_jour_des_mois_courts() {
        assertThat(CalendrierEcheances.prochaineDate(Periodicite.MENSUELLE, 31, null, le(2027, 2, 1)))
                .isEqualTo(le(2027, 2, 28));
    }

    @Test
    void trimestrielle_en_janvier_avril_juillet_octobre() {
        assertThat(CalendrierEcheances.prochaineDate(Periodicite.TRIMESTRIELLE, 15, null, le(2026, 12, 2)))
                .isEqualTo(le(2027, 1, 15));
        assertThat(CalendrierEcheances.prochaineDate(Periodicite.TRIMESTRIELLE, 15, null, le(2026, 4, 20)))
                .isEqualTo(le(2026, 7, 15));
    }

    @Test
    void annuelle_cette_annee_ou_l_annee_suivante() {
        assertThat(CalendrierEcheances.prochaineDate(Periodicite.ANNUELLE, 15, 3, le(2026, 12, 2)))
                .isEqualTo(le(2027, 3, 15));
        assertThat(CalendrierEcheances.prochaineDate(Periodicite.ANNUELLE, 30, 6, le(2027, 1, 10)))
                .isEqualTo(le(2027, 6, 30));
    }

    @Test
    void une_echeance_annuelle_sans_mois_est_refusee() {
        assertThatThrownBy(() -> CalendrierEcheances.prochaineDate(Periodicite.ANNUELLE, 15, null, le(2026, 1, 1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void filtre_le_public_concerne() {
        assertThat(TypeContribuable.ENTREPRISE_REEL.concerne(TypeContribuable.ENTREPRISE)).isTrue();
        assertThat(TypeContribuable.ENTREPRISE_REEL.concerne(TypeContribuable.PARTICULIER)).isFalse();
        assertThat(TypeContribuable.ENTREPRISE.concerne(TypeContribuable.ENTREPRISE_SIMPLIFIE)).isTrue();
        assertThat(TypeContribuable.ENTREPRISE_REEL.concerne(TypeContribuable.ENTREPRISE_SIMPLIFIE)).isFalse();
        assertThat(TypeContribuable.PARTICULIER.concerne(null)).isTrue();
    }
}
