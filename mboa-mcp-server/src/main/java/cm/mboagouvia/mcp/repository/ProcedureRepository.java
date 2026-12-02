package cm.mboagouvia.mcp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import cm.mboagouvia.mcp.domain.Procedure;

public interface ProcedureRepository extends JpaRepository<Procedure, Long> {

    /** Toutes les procédures avec leur source et leurs pièces, chargées en une seule requête. */
    @Query("select distinct p from Procedure p join fetch p.source left join fetch p.pieces")
    List<Procedure> toutesAvecDetails();
}
