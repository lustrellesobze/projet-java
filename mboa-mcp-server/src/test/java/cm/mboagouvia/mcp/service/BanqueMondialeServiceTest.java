package cm.mboagouvia.mcp.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class BanqueMondialeServiceTest {

    /** Forme réelle d'une réponse de l'API : [ page, [ lignes… ] ], la plus récente en premier. */
    private static final Object REPONSE = List.of(
            Map.of("page", 1, "pages", 1, "total", 3),
            List.of(
                    Map.of("date", "2024", "value", 29_123_744),
                    Map.of("date", "2023", "value", 28_372_687),
                    new java.util.HashMap<>(Map.of("date", "2025"))));  // année sans valeur publiée

    @Test
    void garde_les_annees_publiees_de_la_plus_recente_a_la_plus_ancienne() {
        List<ResultatIndicateur.Valeur> valeurs = BanqueMondialeService.lireValeurs(REPONSE);

        assertThat(valeurs).extracting(ResultatIndicateur.Valeur::annee).containsExactly(2024, 2023);
        assertThat(valeurs.get(0).valeur()).isEqualByComparingTo("29123744");
    }

    @Test
    void une_reponse_d_erreur_de_l_api_est_signalee() {
        // Pour un code inconnu, l'API renvoie un seul objet « message ».
        Object erreur = List.of(Map.of("message", List.of(Map.of("id", "120", "value", "Invalid value"))));

        assertThatThrownBy(() -> BanqueMondialeService.lireValeurs(erreur)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void le_catalogue_accepte_le_nom_ou_le_code() {
        assertThat(IndicateurPublic.depuis("population")).contains(IndicateurPublic.POPULATION);
        assertThat(IndicateurPublic.depuis("SP.POP.TOTL")).contains(IndicateurPublic.POPULATION);
        assertThat(IndicateurPublic.depuis("nombre de lions")).isEmpty();
    }
}
