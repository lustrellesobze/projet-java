package cm.mboagouvia.mcp.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cm.mboagouvia.common.echeance.TypeContribuable;
import cm.mboagouvia.mcp.repository.EcheanceRepository;

/** CU-09 : les prochaines échéances, triées de la plus proche à la plus lointaine. */
@Service
public class EcheanceService {

    /** Une prochaine échéance, prête à être lue par l'IA. */
    public record EcheanceProchaine(String libelle, LocalDate date, long joursRestants, String periodicite,
            String concerne, String source) {
    }

    private final EcheanceRepository echeances;
    private final Clock horloge;

    public EcheanceService(EcheanceRepository echeances, Clock horloge) {
        this.echeances = echeances;
        this.horloge = horloge;
    }

    @Transactional(readOnly = true)
    public List<EcheanceProchaine> prochaines(TypeContribuable pour, boolean anglais) {
        LocalDate aujourdhui = LocalDate.now(horloge);
        return echeances.toutesAvecSource().stream()
                .filter(e -> e.getTypeContribuable().concerne(pour))
                .map(e -> {
                    LocalDate date = e.prochaineDate(aujourdhui);
                    return new EcheanceProchaine(e.libelle(anglais), date, ChronoUnit.DAYS.between(aujourdhui, date),
                            e.getPeriodicite().name(), e.getTypeContribuable().name(),
                            e.getSource().libelleCitation());
                })
                .sorted(Comparator.comparing(EcheanceProchaine::date))
                .toList();
    }
}
