package cm.mboagouvia.orchestrator.conversation;

import java.time.LocalDateTime;

/** Objets envoyés à l'interface pour la liste des conversations et leur contenu. */
public final class ConversationDtos {

    private ConversationDtos() {
    }

    public record ResumeConversation(Long id, String titre, LocalDateTime dateMaj) {

        static ResumeConversation depuis(Conversation c) {
            return new ResumeConversation(c.getId(), c.getTitre(), c.getDateMaj());
        }
    }

    /** avis : true (👍), false (👎) ou null si l'usager n'a pas donné d'avis. */
    public record MessageAffiche(Long id, String role, String contenu, LocalDateTime horodatage, Boolean avis) {

        static MessageAffiche depuis(Message m, Boolean avis) {
            return new MessageAffiche(m.getId(), m.getRole().name(), m.getContenu(), m.getHorodatage(), avis);
        }
    }

    /** utile : true (👍), false (👎) ou null pour retirer son avis. */
    public record DemandeAvis(Boolean utile) {
    }

    public record AvisEnregistre(Boolean utile) {
    }
}
