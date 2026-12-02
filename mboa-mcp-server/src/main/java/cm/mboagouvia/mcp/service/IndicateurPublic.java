package cm.mboagouvia.mcp.service;

import java.util.Arrays;
import java.util.Optional;

/**
 * Indicateurs publics proposés à l'IA (catalogue fermé : l'IA ne peut pas demander n'importe quel code).
 * Les codes sont ceux des « World Development Indicators » de la Banque mondiale.
 */
public enum IndicateurPublic {
    POPULATION("SP.POP.TOTL", "Population totale", "Total population", "habitants"),
    PIB("NY.GDP.MKTP.CD", "Produit intérieur brut (PIB)", "Gross domestic product (GDP)", "dollars US courants"),
    PIB_PAR_HABITANT("NY.GDP.PCAP.CD", "PIB par habitant", "GDP per capita", "dollars US courants"),
    CROISSANCE_PIB("NY.GDP.MKTP.KD.ZG", "Croissance du PIB", "GDP growth", "% par an"),
    INFLATION("FP.CPI.TOTL.ZG", "Inflation (prix à la consommation)", "Inflation (consumer prices)", "% par an"),
    ESPERANCE_DE_VIE("SP.DYN.LE00.IN", "Espérance de vie à la naissance", "Life expectancy at birth", "années"),
    POPULATION_URBAINE("SP.URB.TOTL.IN.ZS", "Population urbaine", "Urban population", "% de la population"),
    ACCES_ELECTRICITE("EG.ELC.ACCS.ZS", "Accès à l'électricité", "Access to electricity", "% de la population"),
    CHOMAGE("SL.UEM.TOTL.ZS", "Chômage", "Unemployment", "% de la population active");

    private final String code;
    private final String libelleFr;
    private final String libelleEn;
    private final String unite;

    IndicateurPublic(String code, String libelleFr, String libelleEn, String unite) {
        this.code = code;
        this.libelleFr = libelleFr;
        this.libelleEn = libelleEn;
        this.unite = unite;
    }

    /** Accepte le nom (« population ») ou le code de la Banque mondiale (« SP.POP.TOTL »). */
    public static Optional<IndicateurPublic> depuis(String valeur) {
        if (valeur == null) {
            return Optional.empty();
        }
        String v = valeur.strip();
        return Arrays.stream(values())
                .filter(i -> i.name().equalsIgnoreCase(v) || i.code.equalsIgnoreCase(v))
                .findFirst();
    }

    public String code() {
        return code;
    }

    public String libelle(boolean anglais) {
        return anglais ? libelleEn : libelleFr;
    }

    public String unite() {
        return unite;
    }
}
