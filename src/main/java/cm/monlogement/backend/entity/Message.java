package cm.monlogement.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Entité représentant un message dans une conversation
 */
@Entity
@Table(name = "messages")
@EntityListeners(AuditingEntityListener.class)
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le contenu du message est requis")
    @Size(max = 1000, message = "Le message ne peut pas dépasser 1000 caractères")
    @Column(nullable = false, length = 1000)
    private String contenu;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_message")
    private TypeMessage type = TypeMessage.TEXT;

    @Column(nullable = false)
    private Boolean lu = false;

    @CreatedDate
    @Column(name = "date_envoi", nullable = false, updatable = false)
    private LocalDateTime dateEnvoi;

    @Column(name = "date_lecture")
    private LocalDateTime dateLecture;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expediteur_id", nullable = false)
    private User expediteur;

    // Constructeurs
    public Message() {}

    public Message(String contenu, User expediteur, Conversation conversation) {
        this.contenu = contenu;
        this.expediteur = expediteur;
        this.conversation = conversation;
        this.type = TypeMessage.TEXT;
    }

    public Message(String contenu, TypeMessage type, User expediteur, Conversation conversation) {
        this.contenu = contenu;
        this.type = type;
        this.expediteur = expediteur;
        this.conversation = conversation;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public TypeMessage getType() { return type; }
    public void setType(TypeMessage type) { this.type = type; }

    public Boolean getLu() { return lu; }
    public void setLu(Boolean lu) { this.lu = lu; }

    public LocalDateTime getDateEnvoi() { return dateEnvoi; }
    public void setDateEnvoi(LocalDateTime dateEnvoi) { this.dateEnvoi = dateEnvoi; }

    public LocalDateTime getDateLecture() { return dateLecture; }
    public void setDateLecture(LocalDateTime dateLecture) { this.dateLecture = dateLecture; }

    public Conversation getConversation() { return conversation; }
    public void setConversation(Conversation conversation) { this.conversation = conversation; }

    public User getExpediteur() { return expediteur; }
    public void setExpediteur(User expediteur) { this.expediteur = expediteur; }

    // Méthodes utilitaires
    public void marquerCommeLu() {
        this.lu = true;
        this.dateLecture = LocalDateTime.now();
    }

    public boolean isEnvoyePar(User user) {
        return expediteur != null && expediteur.equals(user);
    }

    public String getContenuTronque(int maxLength) {
        if (contenu == null) return "";
        if (contenu.length() <= maxLength) return contenu;
        return contenu.substring(0, maxLength) + "...";
    }

    @Override
    public String toString() {
        return "Message{" +
                "id=" + id +
                ", contenu='" + getContenuTronque(50) + '\'' +
                ", type=" + type +
                ", expediteur=" + (expediteur != null ? expediteur.getEmail() : null) +
                ", lu=" + lu +
                ", dateEnvoi=" + dateEnvoi +
                '}';
    }
}
