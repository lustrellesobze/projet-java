package cm.mboagouvia.orchestrator.entreprise;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cm.mboagouvia.orchestrator.compte.RepresentantEntreprise;
import cm.mboagouvia.orchestrator.compte.UtilisateurRepository;
import cm.mboagouvia.orchestrator.entreprise.EntrepriseDtos.DemandeEmploye;
import cm.mboagouvia.orchestrator.entreprise.EntrepriseDtos.DemandeEntreprise;
import cm.mboagouvia.orchestrator.entreprise.EntrepriseDtos.EmployeAffiche;
import cm.mboagouvia.orchestrator.entreprise.EntrepriseDtos.InfosEntreprise;
import cm.mboagouvia.orchestrator.entreprise.EntrepriseDtos.ResultatImport;
import cm.mboagouvia.orchestrator.erreur.AuthException;

/** CU-18 et CU-19 : l'entreprise du représentant connecté et ses employés. */
@Service
public class EntrepriseService {

    private final EntrepriseRepository entreprises;
    private final EmployeRepository employes;
    private final UtilisateurRepository utilisateurs;

    public EntrepriseService(EntrepriseRepository entreprises, EmployeRepository employes,
            UtilisateurRepository utilisateurs) {
        this.entreprises = entreprises;
        this.employes = employes;
        this.utilisateurs = utilisateurs;
    }

    @Transactional(readOnly = true)
    public Optional<InfosEntreprise> monEntreprise(Long representantId) {
        return entreprises.findByRepresentantId(representantId).map(InfosEntreprise::de);
    }

    @Transactional
    public InfosEntreprise enregistrer(Long representantId, DemandeEntreprise demande) {
        Entreprise entreprise = entreprises.findByRepresentantId(representantId).orElseGet(() -> nouvelle(representantId));
        String niu = demande.niu().strip().toUpperCase();
        boolean niuPris = entreprise.getId() == null ? entreprises.existsByNiu(niu)
                : entreprises.existsByNiuAndIdNot(niu, entreprise.getId());
        if (niuPris) {
            throw new AuthException(HttpStatus.CONFLICT, "Ce NIU est déjà utilisé par une autre entreprise.");
        }
        try {
            entreprise.modifier(demande.raisonSociale(), niu, demande.regimeFiscal(), demande.ville());
        } catch (IllegalArgumentException e) {
            throw new AuthException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return InfosEntreprise.de(entreprises.save(entreprise));
    }

    @Transactional(readOnly = true)
    public List<EmployeAffiche> employes(Long representantId) {
        return employes.findByEntrepriseIdOrderByNomAsc(exiger(representantId).getId()).stream()
                .map(EmployeAffiche::de).toList();
    }

    @Transactional
    public EmployeAffiche ajouter(Long representantId, DemandeEmploye demande) {
        Employe employe = new Employe(exiger(representantId), demande.nom(), demande.salaireBrutMensuel(),
                demande.dateEmbauche());
        return EmployeAffiche.de(employes.save(employe));
    }

    @Transactional
    public EmployeAffiche modifier(Long representantId, Long employeId, DemandeEmploye demande) {
        Employe employe = employeDe(representantId, employeId);
        employe.modifier(demande.nom(), demande.salaireBrutMensuel(), demande.dateEmbauche(),
                demande.actif() == null || demande.actif());
        return EmployeAffiche.de(employe);
    }

    @Transactional
    public void supprimer(Long representantId, Long employeId) {
        employes.delete(employeDe(representantId, employeId));
    }

    /** Import CSV : les lignes valides sont ajoutées, les autres sont listées avec leur raison. */
    @Transactional
    public ResultatImport importer(Long representantId, String contenu) {
        Entreprise entreprise = exiger(representantId);
        ImportCsv.Resultat lecture;
        try {
            lecture = ImportCsv.lire(contenu);
        } catch (IllegalArgumentException e) {
            throw new AuthException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        lecture.valides().forEach(l -> employes.save(new Employe(entreprise, l.nom(), l.salaire(), l.dateEmbauche())));
        return new ResultatImport(lecture.valides().size(), lecture.rejetees());
    }

    /**
     * Pour l'assistant : les salaires des employés actifs, SANS leurs noms
     * (« Employé 1 : 180000 FCFA »). Vide si l'usager n'a pas d'entreprise ou pas d'employé.
     */
    @Transactional(readOnly = true)
    public String contexteSalairesPseudonymises(Long representantId) {
        return entreprises.findByRepresentantId(representantId)
                .map(e -> {
                    List<Employe> actifs = employes.findByEntrepriseIdAndActifTrueOrderByIdAsc(e.getId());
                    if (actifs.isEmpty()) {
                        return "";
                    }
                    AtomicInteger numero = new AtomicInteger();
                    StringBuilder texte = new StringBuilder("Employés actifs enregistrés par l'usager "
                            + "(noms masqués), à utiliser s'il demande les cotisations de « ses employés » :");
                    actifs.forEach(a -> texte.append("\n- Employé ").append(numero.incrementAndGet()).append(" : ")
                            .append(a.getSalaireBrutMensuel().stripTrailingZeros().toPlainString())
                            .append(" FCFA brut par mois"));
                    texte.append("\nRégime fiscal de l'entreprise : ").append(e.getRegimeFiscal());
                    return texte.toString();
                })
                .orElse("");
    }

    private Entreprise nouvelle(Long representantId) {
        return utilisateurs.findById(representantId)
                .filter(RepresentantEntreprise.class::isInstance)
                .map(u -> new Entreprise((RepresentantEntreprise) u))
                .orElseThrow(() -> new AuthException(HttpStatus.FORBIDDEN, "Réservé aux comptes entreprise."));
    }

    private Entreprise exiger(Long representantId) {
        return entreprises.findByRepresentantId(representantId).orElseThrow(() -> new AuthException(
                HttpStatus.NOT_FOUND, "Renseignez d'abord les informations de votre entreprise."));
    }

    private Employe employeDe(Long representantId, Long employeId) {
        Entreprise entreprise = exiger(representantId);
        return employes.findById(employeId).filter(e -> e.appartientA(entreprise))
                .orElseThrow(() -> new AuthException(HttpStatus.NOT_FOUND, "Employé introuvable."));
    }
}
