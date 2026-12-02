package cm.mboagouvia.orchestrator.conversation;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RetourRepository extends JpaRepository<Retour, Long> {

    Optional<Retour> findByMessageId(Long messageId);

    List<Retour> findByMessageIdIn(Collection<Long> messageIds);
}
