package cm.mboagouvia.orchestrator.entreprise;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeRepository extends JpaRepository<Employe, Long> {

    List<Employe> findByEntrepriseIdOrderByNomAsc(Long entrepriseId);

    List<Employe> findByEntrepriseIdAndActifTrueOrderByIdAsc(Long entrepriseId);
}
