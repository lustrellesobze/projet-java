package cm.mboagouvia.orchestrator.echeance;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

import cm.mboagouvia.common.echeance.CalendrierEcheances;
import cm.mboagouvia.common.echeance.Periodicite;
import cm.mboagouvia.common.echeance.TypeContribuable;

/**
 * Écran Échéancier (CU-09). Lit les échéances en lecture seule dans la base partagée (le serveur MCP
 * en est propriétaire) et calcule les dates avec la même règle que l'outil MCP, venue de mboa-common.
 */
@Service
public class EcheancierService {

    /** Une échéance telle que stockée en base. */
    record Regle(String libelle, String libelleEn, TypeContribuable typeContribuable, Periodicite periodicite,
            int jourLimite, Integer moisLimite, String source, String urlSource) {
    }

    /** Une échéance à venir, affichée à l'écran. */
    public record EcheanceAVenir(String libelle, LocalDate date, long joursRestants, Periodicite periodicite,
            TypeContribuable concerne, String source, String urlSource) {
    }

    private final JdbcClient jdbc;
    private final Clock horloge;

    public EcheancierService(JdbcClient jdbc, Clock horloge) {
        this.jdbc = jdbc;
        this.horloge = horloge;
    }

    public List<EcheanceAVenir> prochaines(TypeContribuable pour, boolean anglais) {
        List<Regle> regles = jdbc.sql("""
                select e.libelle, e.libelle_en, e.type_contribuable, e.periodicite, e.jour_limite, e.mois_limite,
                       s.organisme || ' : ' || s.intitule as source, s.url
                from echeance e join source_officielle s on s.id = e.source_id
                """)
                .query((rs, i) -> new Regle(rs.getString(1), rs.getString(2),
                        TypeContribuable.valueOf(rs.getString(3)), Periodicite.valueOf(rs.getString(4)), rs.getInt(5),
                        rs.getObject(6, Integer.class), rs.getString(7), rs.getString(8)))
                .list();
        return calculer(regles, pour, anglais, LocalDate.now(horloge));
    }

    /** Séparé de la lecture en base pour être testé sans base de données. */
    static List<EcheanceAVenir> calculer(List<Regle> regles, TypeContribuable pour, boolean anglais,
            LocalDate aujourdhui) {
        return regles.stream()
                .filter(r -> r.typeContribuable().concerne(pour))
                .map(r -> {
                    LocalDate date = CalendrierEcheances.prochaineDate(r.periodicite(), r.jourLimite(), r.moisLimite(),
                            aujourdhui);
                    String libelle = anglais && r.libelleEn() != null ? r.libelleEn() : r.libelle();
                    return new EcheanceAVenir(libelle, date, ChronoUnit.DAYS.between(aujourdhui, date),
                            r.periodicite(), r.typeContribuable(), r.source(), r.urlSource());
                })
                .sorted(Comparator.comparing(EcheanceAVenir::date))
                .toList();
    }
}
