package cm.mboagouvia.mcp.service;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cm.mboagouvia.mcp.domain.Procedure;
import cm.mboagouvia.mcp.repository.ProcedureRepository;

/** CU-06 : retrouver les procédures qui correspondent à la question de l'usager. */
@Service
public class ProcedureService {

    /** Au-delà, la réponse devient trop longue pour l'usager. */
    static final int MAX_RESULTATS = 3;

    private final ProcedureRepository procedures;

    public ProcedureService(ProcedureRepository procedures) {
        this.procedures = procedures;
    }

    @Transactional(readOnly = true)
    public List<FicheProcedure> rechercher(String question, boolean anglais) {
        Set<String> mots = RechercheTexte.motsUtiles(question);
        if (mots.isEmpty()) {
            return List.of();
        }
        return procedures.toutesAvecDetails().stream()
                .map(p -> new Candidate(p, RechercheTexte.score(p.texteIndexe(), mots)))
                .filter(c -> c.score() > 0)
                .sorted(Comparator.comparingInt(Candidate::score).reversed())
                .limit(MAX_RESULTATS)
                .map(c -> fiche(c.procedure(), anglais))
                .toList();
    }

    static FicheProcedure fiche(Procedure p, boolean anglais) {
        List<FicheProcedure.Piece> pieces = p.getPieces().stream()
                .map(piece -> new FicheProcedure.Piece(piece.libelle(anglais), piece.isObligatoire()))
                .toList();
        return new FicheProcedure(p.titre(anglais), p.getCategorie().name(), p.getCout(), p.getDelaiJours(),
                p.getLieu(), pieces, p.remarque(anglais), p.getSource().libelleCitation(), p.getSource().getUrl(),
                p.getDateMaj());
    }

    private record Candidate(Procedure procedure, int score) {
    }
}
