package cm.mboagouvia.orchestrator.echeance;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cm.mboagouvia.common.echeance.TypeContribuable;
import cm.mboagouvia.orchestrator.echeance.EcheancierService.EcheanceAVenir;

/** Écran Échéancier : public, comme l'assistant (voir SecurityConfig). */
@RestController
public class EcheancierController {

    private final EcheancierService echeancierService;

    public EcheancierController(EcheancierService echeancierService) {
        this.echeancierService = echeancierService;
    }

    /** Exemple : GET /api/echeances?pour=ENTREPRISE&langue=EN */
    @GetMapping("/api/echeances")
    public List<EcheanceAVenir> prochaines(@RequestParam(defaultValue = "TOUS") TypeContribuable pour,
            @RequestParam(defaultValue = "FR") String langue) {
        return echeancierService.prochaines(pour, "EN".equalsIgnoreCase(langue));
    }
}
