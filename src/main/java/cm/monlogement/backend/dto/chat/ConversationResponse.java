package cm.monlogement.backend.dto.chat;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO pour la réponse d'une conversation
 */
public class ConversationResponse {

    private Long id;
    private String sujet;
    private Boolean active;
    private LocalDateTime derniereActivite;
    private LocalDateTime dateCreation;
    private ParticipantResponse proprietaire;
    private ParticipantResponse locataire;
    private LogementSummary logement;
    private MessageResponse dernierMessage;
    private long nombreMessagesNonLus;
    private List<MessageResponse> messages;

    // Constructeurs
    public ConversationResponse() {}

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

    public ParticipantResponse getProprietaire() { return proprietaire; }
    public void setProprietaire(ParticipantResponse proprietaire) { this.proprietaire = proprietaire; }

    public ParticipantResponse getLocataire() { return locataire; }
    public void setLocataire(ParticipantResponse locataire) { this.locataire = locataire; }

    public LogementSummary getLogement() { return logement; }
    public void setLogement(LogementSummary logement) { this.logement = logement; }

    public MessageResponse getDernierMessage() { return dernierMessage; }
    public void setDernierMessage(MessageResponse dernierMessage) { this.dernierMessage = dernierMessage; }

    public long getNombreMessagesNonLus() { return nombreMessagesNonLus; }
    public void setNombreMessagesNonLus(long nombreMessagesNonLus) { 
        this.nombreMessagesNonLus = nombreMessagesNonLus; 
    }

    public List<MessageResponse> getMessages() { return messages; }
    public void setMessages(List<MessageResponse> messages) { this.messages = messages; }

    // Classes internes
    public static class ParticipantResponse {
        private Long id;
        private String nom;
        private String prenom;
        private String email;
        private String avatarUrl;
        private String telephone;

        // Constructeurs
        public ParticipantResponse() {}

        public ParticipantResponse(Long id, String nom, String prenom, String email, 
                                 String avatarUrl, String telephone) {
            this.id = id;
            this.nom = nom;
            this.prenom = prenom;
            this.email = email;
            this.avatarUrl = avatarUrl;
            this.telephone = telephone;
        }

        // Getters et Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getNom() { return nom; }
        public void setNom(String nom) { this.nom = nom; }

        public String getPrenom() { return prenom; }
        public void setPrenom(String prenom) { this.prenom = prenom; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getAvatarUrl() { return avatarUrl; }
        public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

        public String getTelephone() { return telephone; }
        public void setTelephone(String telephone) { this.telephone = telephone; }

        public String getNomComplet() {
            return prenom + " " + nom;
        }
    }

    public static class LogementSummary {
        private Long id;
        private String titre;
        private String quartier;
        private String ville;
        private Double prix;
        private String imagePrincipale;

        // Constructeurs
        public LogementSummary() {}

        public LogementSummary(Long id, String titre, String quartier, String ville, 
                             Double prix, String imagePrincipale) {
            this.id = id;
            this.titre = titre;
            this.quartier = quartier;
            this.ville = ville;
            this.prix = prix;
            this.imagePrincipale = imagePrincipale;
        }

        // Getters et Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getTitre() { return titre; }
        public void setTitre(String titre) { this.titre = titre; }

        public String getQuartier() { return quartier; }
        public void setQuartier(String quartier) { this.quartier = quartier; }

        public String getVille() { return ville; }
        public void setVille(String ville) { this.ville = ville; }

        public Double getPrix() { return prix; }
        public void setPrix(Double prix) { this.prix = prix; }

        public String getImagePrincipale() { return imagePrincipale; }
        public void setImagePrincipale(String imagePrincipale) { this.imagePrincipale = imagePrincipale; }

        public String getLocalisation() {
            return quartier + ", " + ville;
        }
    }

    @Override
    public String toString() {
        return "ConversationResponse{" +
                "id=" + id +
                ", sujet='" + sujet + '\'' +
                ", active=" + active +
                ", nombreMessagesNonLus=" + nombreMessagesNonLus +
                ", logement=" + (logement != null ? logement.getTitre() : null) +
                '}';
    }
}
