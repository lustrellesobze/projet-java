package cm.mboagouvia.orchestrator.conversation;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cm.mboagouvia.orchestrator.compte.UtilisateurRepository;
import cm.mboagouvia.orchestrator.erreur.AuthException;

/**
 * « Cette réponse vous a aidé ? » : l'usager connecté donne, change ou retire son avis
 * sur une réponse de l'assistant de l'une de SES conversations.
 */
@Service
public class AvisService {

    private final MessageRepository messages;
    private final ConversationRepository conversations;
    private final RetourRepository retours;
    private final UtilisateurRepository utilisateurs;
    private final Clock horloge;

    public AvisService(MessageRepository messages, ConversationRepository conversations, RetourRepository retours,
            UtilisateurRepository utilisateurs, Clock horloge) {
        this.messages = messages;
        this.conversations = conversations;
        this.retours = retours;
        this.utilisateurs = utilisateurs;
        this.horloge = horloge;
    }

    /**
     * @param utile true pour 👍, false pour 👎, null pour retirer l'avis
     * @return l'avis enregistré (null s'il a été retiré)
     */
    @Transactional
    public Boolean donner(Long utilisateurId, Long messageId, Boolean utile) {
        Message message = messages.findById(messageId)
                .filter(m -> m.getRole() == RoleMessage.ASSISTANT)
                .orElseThrow(AvisService::introuvable);
        // Le message doit appartenir à une conversation de cet usager : sinon, même réponse qu'un message inconnu.
        Long conversationId = message.getConversation().getId();
        if (conversations.findByIdAndUtilisateurId(conversationId, utilisateurId).isEmpty()) {
            throw introuvable();
        }

        LocalDateTime maintenant = LocalDateTime.now(horloge);
        var existant = retours.findByMessageId(messageId);
        if (utile == null) {
            existant.ifPresent(retours::delete);
            return null;
        }
        if (existant.isPresent()) {
            existant.get().changer(utile, maintenant);
        } else {
            retours.save(new Retour(message, utilisateurs.getReferenceById(utilisateurId), utile, maintenant));
        }
        return utile;
    }

    /** Message absent, pas une réponse de l'assistant, ou appartenant à un autre usager : même 404. */
    private static AuthException introuvable() {
        return new AuthException(HttpStatus.NOT_FOUND, "Réponse introuvable.");
    }
}
