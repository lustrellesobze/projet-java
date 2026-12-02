package cm.mboagouvia.mcp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import cm.mboagouvia.mcp.domain.Echeance;

public interface EcheanceRepository extends JpaRepository<Echeance, Long> {

    @Query("select e from Echeance e join fetch e.source")
    List<Echeance> toutesAvecSource();
}
