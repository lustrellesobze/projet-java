package cm.mboagouvia.mcp.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.Test;

class RechercheTexteTest {

    private static final String CNI = "Carte nationale d'identité : renouvellement National identity card: renewal "
            + "cni carte nationale identite renouvellement renouveler renewal renew";
    private static final String PASSEPORT = "Passeport biométrique Biometric passport passeport passport voyage";

    @Test
    void enleve_les_accents_les_majuscules_et_la_ponctuation() {
        assertThat(RechercheTexte.normaliser("Carte d'Identité ! (CNI)")).isEqualTo("carte d identite cni");
    }

    @Test
    void garde_seulement_les_mots_utiles() {
        assertThat(RechercheTexte.motsUtiles("Quels papiers pour renouveler ma CNI ?"))
                .isEqualTo(Set.of("renouveler", "cni"));
    }

    @Test
    void la_question_sur_la_cni_choisit_la_cni_et_pas_le_passeport() {
        Set<String> mots = RechercheTexte.motsUtiles("Comment renouveler ma carte d'identité ?");

        assertThat(RechercheTexte.score(CNI, mots)).isGreaterThan(RechercheTexte.score(PASSEPORT, mots));
        assertThat(RechercheTexte.score(PASSEPORT, mots)).isZero();
    }

    @Test
    void fonctionne_aussi_en_anglais() {
        Set<String> mots = RechercheTexte.motsUtiles("What documents do I need for a passport?");

        assertThat(RechercheTexte.score(PASSEPORT, mots)).isPositive();
        assertThat(RechercheTexte.score(CNI, mots)).isZero();
    }
}
