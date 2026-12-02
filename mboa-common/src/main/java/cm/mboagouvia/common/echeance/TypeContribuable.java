package cm.mboagouvia.common.echeance;

import java.util.Set;

/** Public concerné par une échéance. */
public enum TypeContribuable {
    PARTICULIER,
    /** Toutes les entreprises, quel que soit leur régime fiscal. */
    ENTREPRISE,
    ENTREPRISE_REEL,
    ENTREPRISE_SIMPLIFIE,
    TOUS;

    /**
     * L'échéance de ce type concerne-t-elle le public choisi par l'usager ?
     * Choisir « ENTREPRISE » montre toutes les échéances d'entreprise ; choisir un régime précis
     * montre celles de ce régime et celles de toutes les entreprises. {@code null} : tout afficher.
     */
    public boolean concerne(TypeContribuable choix) {
        if (choix == null || choix == TOUS || this == TOUS) {
            return true;
        }
        return switch (choix) {
            case PARTICULIER -> this == PARTICULIER;
            case ENTREPRISE -> Set.of(ENTREPRISE, ENTREPRISE_REEL, ENTREPRISE_SIMPLIFIE).contains(this);
            case ENTREPRISE_REEL, ENTREPRISE_SIMPLIFIE -> this == ENTREPRISE || this == choix;
            default -> false;
        };
    }
}
