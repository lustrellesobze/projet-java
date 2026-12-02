package cm.mboagouvia.orchestrator.conversation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import cm.mboagouvia.orchestrator.compte.Citoyen;
import cm.mboagouvia.orchestrator.compte.Langue;
import cm.mboagouvia.orchestrator.compte.UtilisateurRepository;
import cm.mboagouvia.orchestrator.erreur.AuthException;

@ExtendWith(MockitoExtension.class)
class AvisServiceTest {

    @Mock
    private MessageRepository messages;

    @Mock
    private ConversationRepository conversations;

    @Mock
    private RetourRepository retours;

    @Mock
    private UtilisateurRepository utilisateurs;

    private AvisService service;

    private final Citoyen awa = new Citoyen("awa@exemple.cm", "hache", "Awa", Langue.FR);
    private final Conversation conversation = new Conversation(awa, "CNPS", null);
    private final Message reponse = new Message(conversation, RoleMessage.ASSISTANT, "Voici…", Langue.FR, null);

    @BeforeEach
    void preparer() {
        Clock horloge = Clock.fixed(Instant.parse("2026-12-02T16:00:00Z"), ZoneId.of("Africa/Douala"));
        service = new AvisService(messages, conversations, retours, utilisateurs, horloge);
    }

    private void reponseDeAwa() {
        when(messages.findById(5L)).thenReturn(Optional.of(reponse));
        when(conversations.findByIdAndUtilisateurId(any(), eq(7L))).thenReturn(Optional.of(conversation));
    }

    @Test
    void un_premier_avis_est_enregistre() {
        reponseDeAwa();
        when(retours.findByMessageId(5L)).thenReturn(Optional.empty());
        when(utilisateurs.getReferenceById(7L)).thenReturn(awa);

        assertThat(service.donner(7L, 5L, true)).isTrue();

        ArgumentCaptor<Retour> enregistre = ArgumentCaptor.forClass(Retour.class);
        verify(retours).save(enregistre.capture());
        assertThat(enregistre.getValue().isUtile()).isTrue();
        assertThat(enregistre.getValue().getMessage()).isSameAs(reponse);
    }

    @Test
    void changer_d_avis_met_a_jour_la_meme_ligne() {
        reponseDeAwa();
        Retour existant = new Retour(reponse, awa, true, null);
        when(retours.findByMessageId(5L)).thenReturn(Optional.of(existant));

        assertThat(service.donner(7L, 5L, false)).isFalse();

        assertThat(existant.isUtile()).isFalse();
        verify(retours, never()).save(any());
    }

    @Test
    void retirer_son_avis_supprime_la_ligne() {
        reponseDeAwa();
        Retour existant = new Retour(reponse, awa, true, null);
        when(retours.findByMessageId(5L)).thenReturn(Optional.of(existant));

        assertThat(service.donner(7L, 5L, null)).isNull();

        verify(retours).delete(existant);
    }

    @Test
    void on_ne_peut_pas_noter_la_reponse_d_un_autre_usager() {
        when(messages.findById(5L)).thenReturn(Optional.of(reponse));
        when(conversations.findByIdAndUtilisateurId(any(), eq(99L))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.donner(99L, 5L, true))
                .isInstanceOfSatisfying(AuthException.class,
                        e -> assertThat(e.getStatut()).isEqualTo(HttpStatus.NOT_FOUND));
        verify(retours, never()).save(any());
    }

    @Test
    void on_ne_note_que_les_reponses_de_l_assistant() {
        Message question = new Message(conversation, RoleMessage.USER, "CNPS ?", Langue.FR, null);
        when(messages.findById(4L)).thenReturn(Optional.of(question));

        assertThatThrownBy(() -> service.donner(7L, 4L, true)).isInstanceOf(AuthException.class);
    }
}
