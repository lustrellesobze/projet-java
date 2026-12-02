package cm.mboagouvia.orchestrator.entreprise;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cm.mboagouvia.orchestrator.entreprise.EntrepriseDtos.DemandeEmploye;
import cm.mboagouvia.orchestrator.entreprise.EntrepriseDtos.DemandeEntreprise;
import cm.mboagouvia.orchestrator.entreprise.EntrepriseDtos.DemandeImport;
import cm.mboagouvia.orchestrator.entreprise.EntrepriseDtos.EmployeAffiche;
import cm.mboagouvia.orchestrator.entreprise.EntrepriseDtos.InfosEntreprise;
import cm.mboagouvia.orchestrator.entreprise.EntrepriseDtos.ResultatImport;
import jakarta.validation.Valid;

/** Écran « Mon entreprise » : réservé aux comptes entreprise (rôle REPRESENTANT, voir SecurityConfig). */
@RestController
@RequestMapping("/api/entreprise")
public class EntrepriseController {

    private final EntrepriseService service;

    public EntrepriseController(EntrepriseService service) {
        this.service = service;
    }

    private static Long id(Jwt jeton) {
        return Long.valueOf(jeton.getSubject());
    }

    /** 204 sans contenu tant que l'entreprise n'a pas été renseignée. */
    @GetMapping
    public ResponseEntity<InfosEntreprise> monEntreprise(@AuthenticationPrincipal Jwt jeton) {
        return service.monEntreprise(id(jeton)).map(ResponseEntity::ok).orElse(ResponseEntity.noContent().build());
    }

    @PutMapping
    public InfosEntreprise enregistrer(@AuthenticationPrincipal Jwt jeton, @Valid @RequestBody DemandeEntreprise d) {
        return service.enregistrer(id(jeton), d);
    }

    @GetMapping("/employes")
    public List<EmployeAffiche> employes(@AuthenticationPrincipal Jwt jeton) {
        return service.employes(id(jeton));
    }

    @PostMapping("/employes")
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeAffiche ajouter(@AuthenticationPrincipal Jwt jeton, @Valid @RequestBody DemandeEmploye d) {
        return service.ajouter(id(jeton), d);
    }

    @PutMapping("/employes/{employeId}")
    public EmployeAffiche modifier(@AuthenticationPrincipal Jwt jeton, @PathVariable Long employeId,
            @Valid @RequestBody DemandeEmploye d) {
        return service.modifier(id(jeton), employeId, d);
    }

    @DeleteMapping("/employes/{employeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@AuthenticationPrincipal Jwt jeton, @PathVariable Long employeId) {
        service.supprimer(id(jeton), employeId);
    }

    @PostMapping("/employes/import")
    public ResultatImport importer(@AuthenticationPrincipal Jwt jeton, @Valid @RequestBody DemandeImport d) {
        return service.importer(id(jeton), d.contenu());
    }
}
