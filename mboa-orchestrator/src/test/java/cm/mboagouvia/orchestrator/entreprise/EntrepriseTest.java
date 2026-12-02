package cm.mboagouvia.orchestrator.entreprise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class EntrepriseTest {

    @Test
    void accepteUnNiuAuBonFormatEtLeMetEnMajuscules() {
        Entreprise e = new Entreprise(null);
        e.modifier(" Boulangerie du Littoral ", " m012345678901a ", RegimeFiscal.REEL, " Douala ");

        assertThat(e.getNiu()).isEqualTo("M012345678901A");
        assertThat(e.getRaisonSociale()).isEqualTo("Boulangerie du Littoral");
        assertThat(e.getVille()).isEqualTo("Douala");
    }

    @Test
    void refuseUnNiuMalForme() {
        Entreprise e = new Entreprise(null);
        assertThatThrownBy(() -> e.modifier("X", "M01234567890A", RegimeFiscal.REEL, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> e.modifier("X", null, RegimeFiscal.REEL, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void unEmployeExigeUnNomEtUnSalairePositif() {
        Entreprise e = new Entreprise(null);
        assertThatThrownBy(() -> new Employe(e, " ", new BigDecimal("100000"), null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Employe(e, "Awa", BigDecimal.ZERO, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(new Employe(e, " Awa ", new BigDecimal("100000"), null).getNom()).isEqualTo("Awa");
    }
}
