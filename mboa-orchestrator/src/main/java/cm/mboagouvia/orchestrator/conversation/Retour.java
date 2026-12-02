package cm.mboagouvia.orchestrator.conversation;

import java.time.LocalDateTime;

import cm.mboagouvia.orchestrator.compte.Utilisateur;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Avis 👍 / 👎 de l'usager sur une réponse de l'assistant (un seul avis par réponse).
 * Ces avis alimentent les statistiques de l'administrateur (maquette 08).
 */
@Entity
@Table(name = "retour")
public class Retour {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean utile;

    @Column(columnDefinition = "text")
    private String commentaire;

    private LocalDateTime date;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "message_id")
    private Message message;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    protected Retour() {
        // requis par JPA
    }

    public Retour(Message message, Utilisateur utilisateur, boolean utile, LocalDateTime date) {
        this.message = message;
        this.utilisateur = utilisateur;
        changer(utile, date);
    }

    /** L'usager change d'avis : on garde une seule ligne, mise à jour. */
    public void changer(boolean estUtile, LocalDateTime maintenant) {
        this.utile = estUtile;
        this.date = maintenant;
    }

    public Long getId() {
        return id;
    }

    public boolean isUtile() {
        return utile;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public Message getMessage() {
        return message;
    }
}
