package cm.monlogement.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant une conversation entre deux utilisateurs
 */
@Entity
@Table(name = "conversations")
@EntityListeners(AuditingEntityListener.class)
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sujet", length = 200)
    private String sujet;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "derniere_activite")
    private LocalDateTime derniereActivite;

    @CreatedDate
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logement_id")
    private Logement logement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proprietaire_id", nullable = false)
    private User proprietaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "locataire_id", nullable = false)
    private User locataire;

    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("dateEnvoi ASC")
    private List<Message> messages = new ArrayList<>();

    // Constructeurs
    public Conversation() {}

    public Conversation(User proprietaire, User locataire, Logement logement) {
        this.proprietaire = proprietaire;
        this.locataire = locataire;
        this.logement = logement;
        this.sujet = logement != null ? "À propos de: " + logement.getTitre() : "Conversation";
        this.derniereActivite = LocalDateTime.now();
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSujet() { return sujet; }
    public void setSujet(String sujet) { this.sujet = sujet; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public LocalDateTime getDerniereActivite() { return derniereActivite; }
    public void setDerniereActivite(LocalDateTime derniereActivite) { 
        this.derniereActivite = derniereActivite; 
    }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateModification() { return dateModification; }
    public void setDateModification(LocalDateTime dateModification) { 
        this.dateModification = dateModification; 
    }

    public Logement getLogement() { return logement; }
    public void setLogement(Logement logement) { this.logement = logement; }

    public User getProprietaire() { return proprietaire; }
    public void setProprietaire(User proprietaire) { this.proprietaire = proprietaire; }

    public User getLocataire() { return locataire; }
    public void setLocataire(User locataire) { this.locataire = locataire; }

    public List<Message> getMessages() { return messages; }
    public void setMessages(List<Message> messages) { this.messages = messages; }

    // Méthodes utilitaires
    public boolean isParticipant(User user) {
        return user != null && (user.equals(proprietaire) || user.equals(locataire));
    }

    public User getAutreParticipant(User currentUser) {
        if (currentUser.equals(proprietaire)) {
            return locataire;
        } else if (currentUser.equals(locataire)) {
            return proprietaire;
        }
        return null;
    }

    public Message getDernierMessage() {
        if (messages.isEmpty()) {
            return null;
        }
        return messages.get(messages.size() - 1);
    }

    public long getNombreMessagesNonLus(User user) {
        return messages.stream()
                .mapToLong(m -> !m.getExpediteur().equals(user) && !m.getLu() ? 1 : 0)
                .sum();
    }

    public void updateDerniereActivite() {
        this.derniereActivite = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Conversation{" +
                "id=" + id +
                ", sujet='" + sujet + '\'' +
                ", proprietaire=" + (proprietaire != null ? proprietaire.getEmail() : null) +
                ", locataire=" + (locataire != null ? locataire.getEmail() : null) +
                ", logement=" + (logement != null ? logement.getTitre() : null) +
                '}';
    }
}
