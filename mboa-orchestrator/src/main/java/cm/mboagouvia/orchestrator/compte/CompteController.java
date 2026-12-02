package cm.mboagouvia.orchestrator.compte;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cm.mboagouvia.orchestrator.compte.CompteDtos.DemandePreferences;
import cm.mboagouvia.orchestrator.compte.CompteDtos.Profil;

/** Compte de l'usager connecté (jeton JWT obligatoire, voir SecurityConfig). */
@RestController
@RequestMapping("/api/compte")
public class CompteController {

    private final CompteService compteService;

    public CompteController(CompteService compteService) {
        this.compteService = compteService;
    }

    @GetMapping
    public Profil profil(@AuthenticationPrincipal Jwt jeton) {
        return compteService.profil(Long.valueOf(jeton.getSubject()));
    }

    /** CU-15 : langue, thème et taille du texte, retrouvés sur tous les appareils de l'usager. */
    @PatchMapping("/preferences")
    public Profil modifierPreferences(@AuthenticationPrincipal Jwt jeton, @RequestBody DemandePreferences demande) {
        return compteService.modifierPreferences(Long.valueOf(jeton.getSubject()), demande);
    }
}
