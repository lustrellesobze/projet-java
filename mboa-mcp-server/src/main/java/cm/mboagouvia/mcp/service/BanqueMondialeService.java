package cm.mboagouvia.mcp.service;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * CU-10 : indicateurs publics de l'API ouverte de la Banque mondiale (sans clé).
 * Les réponses sont gardées 24 h en mémoire : moins d'appels, et une réponse reste possible
 * si l'API est momentanément injoignable.
 */
@Service
public class BanqueMondialeService {

    static final String URL_API = "https://api.worldbank.org/v2";
    static final String SOURCE = "Banque mondiale : World Development Indicators";
    static final Duration DUREE_CACHE = Duration.ofHours(24);
    /** Nombre d'années demandées (les plus récentes publiées). */
    static final int NOMBRE_ANNEES = 5;

    /** L'API est injoignable ou a répondu de façon inattendue. */
    public static class ApiIndisponibleException extends RuntimeException {
        public ApiIndisponibleException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private record EnCache(List<ResultatIndicateur.Valeur> valeurs, Instant obtenuLe) {
    }

    private final RestClient client;
    private final Clock horloge;
    private final Map<String, EnCache> cache = new ConcurrentHashMap<>();

    public BanqueMondialeService(Clock horloge) {
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        JdkClientHttpRequestFactory fabrique = new JdkClientHttpRequestFactory(http);
        fabrique.setReadTimeout(Duration.ofSeconds(8));
        this.client = RestClient.builder().baseUrl(URL_API).requestFactory(fabrique).build();
        this.horloge = horloge;
    }

    /**
     * @param pays code ISO à 3 lettres, par exemple CMR pour le Cameroun
     */
    public ResultatIndicateur consulter(IndicateurPublic indicateur, String pays, boolean anglais) {
        String codePays = pays == null || pays.isBlank() ? "CMR" : pays.strip().toUpperCase(Locale.ROOT);
        if (!codePays.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Code pays invalide : utilisez un code ISO à 3 lettres, par exemple CMR.");
        }
        String cle = codePays + "|" + indicateur.code();
        Instant maintenant = horloge.instant();
        EnCache enCache = cache.get(cle);

        List<ResultatIndicateur.Valeur> valeurs;
        if (enCache != null && enCache.obtenuLe().plus(DUREE_CACHE).isAfter(maintenant)) {
            valeurs = enCache.valeurs();
        } else {
            try {
                valeurs = lireValeurs(telecharger(codePays, indicateur.code()));
                cache.put(cle, new EnCache(valeurs, maintenant));
            } catch (RestClientException | IllegalStateException e) {
                if (enCache == null) {
                    throw new ApiIndisponibleException("L'API de la Banque mondiale ne répond pas pour le moment.", e);
                }
                valeurs = enCache.valeurs(); // dernière réponse connue, même ancienne
            }
        }
        String url = "https://data.worldbank.org/indicator/" + indicateur.code() + "?locations=" + codePays.substring(0, 2);
        return new ResultatIndicateur(indicateur.libelle(anglais), indicateur.code(), codePays, indicateur.unite(),
                valeurs, SOURCE, url, LocalDate.now(horloge));
    }

    private Object telecharger(String pays, String code) {
        return client.get()
                .uri("/country/{pays}/indicator/{code}?format=json&mrv={n}", pays, code, NOMBRE_ANNEES)
                .retrieve()
                .body(Object.class);
    }

    /**
     * L'API renvoie [ {page…}, [ {date: "2024", value: 29123456, …}, … ] ].
     * On garde les années qui ont une valeur, de la plus récente à la plus ancienne.
     */
    static List<ResultatIndicateur.Valeur> lireValeurs(Object reponse) {
        if (!(reponse instanceof List<?> parties) || parties.size() < 2 || !(parties.get(1) instanceof List<?> lignes)) {
            throw new IllegalStateException("Réponse inattendue de la Banque mondiale (pays ou indicateur inconnu ?).");
        }
        List<ResultatIndicateur.Valeur> valeurs = new ArrayList<>();
        for (Object ligne : lignes) {
            if (ligne instanceof Map<?, ?> m && m.get("value") instanceof Number n && m.get("date") != null) {
                valeurs.add(new ResultatIndicateur.Valeur(Integer.parseInt(m.get("date").toString()),
                        new BigDecimal(n.toString())));
            }
        }
        valeurs.sort((a, b) -> Integer.compare(b.annee(), a.annee()));
        return valeurs;
    }
}
