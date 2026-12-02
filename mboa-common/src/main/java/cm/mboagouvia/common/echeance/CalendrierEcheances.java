package cm.mboagouvia.common.echeance;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Calcule la prochaine date d'une échéance à partir de sa règle (« le 15 de chaque mois »,
 * « le 15 mars »…). Partagé par le serveur MCP (outil de l'IA) et l'orchestrateur (écran Échéancier)
 * pour que les deux donnent toujours la même date.
 */
public final class CalendrierEcheances {

    /** Mois où tombent les échéances trimestrielles (le mois qui suit chaque trimestre). */
    static final List<Integer> MOIS_TRIMESTRIELS = List.of(1, 4, 7, 10);

    private CalendrierEcheances() {
    }

    /**
     * @param jourLimite jour du mois (1 à 31) ; ramené au dernier jour pour les mois plus courts
     * @param moisLimite mois (1 à 12), obligatoire pour une échéance annuelle, ignoré sinon
     * @param aPartirDe  date du jour : une échéance qui tombe ce jour-là est encore à venir
     */
    public static LocalDate prochaineDate(Periodicite periodicite, int jourLimite, Integer moisLimite,
            LocalDate aPartirDe) {
        YearMonth mois = YearMonth.from(aPartirDe);
        return switch (periodicite) {
            case MENSUELLE -> {
                LocalDate date = jour(mois, jourLimite);
                yield date.isBefore(aPartirDe) ? jour(mois.plusMonths(1), jourLimite) : date;
            }
            case TRIMESTRIELLE -> {
                YearMonth candidat = mois;
                while (true) {
                    if (MOIS_TRIMESTRIELS.contains(candidat.getMonthValue())) {
                        LocalDate date = jour(candidat, jourLimite);
                        if (!date.isBefore(aPartirDe)) {
                            yield date;
                        }
                    }
                    candidat = candidat.plusMonths(1);
                }
            }
            case ANNUELLE -> {
                if (moisLimite == null) {
                    throw new IllegalArgumentException("Une échéance annuelle doit avoir un mois limite.");
                }
                LocalDate date = jour(YearMonth.of(aPartirDe.getYear(), moisLimite), jourLimite);
                yield date.isBefore(aPartirDe) ? jour(YearMonth.of(aPartirDe.getYear() + 1, moisLimite), jourLimite)
                        : date;
            }
        };
    }

    private static LocalDate jour(YearMonth mois, int jour) {
        return mois.atDay(Math.min(jour, mois.lengthOfMonth()));
    }
}
