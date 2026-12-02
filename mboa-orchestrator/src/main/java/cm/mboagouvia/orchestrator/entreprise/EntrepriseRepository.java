package cm.mboagouvia.orchestrator.entreprise;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    Optional<Entreprise> findByRepresentantId(Long representantId);

    boolean existsByNiuAndIdNot(String niu, Long id);

    boolean existsByNiu(String niu);
}
