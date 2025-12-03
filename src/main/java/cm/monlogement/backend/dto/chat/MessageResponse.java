package cm.monlogement.backend.dto.chat;

import cm.monlogement.backend.entity.TypeMessage;

import java.time.LocalDateTime;

/**
 * DTO pour la réponse d'un message
 */
public class MessageResponse {

    private Long id;
    private String contenu;
    private TypeMessage type;
    private Boolean lu;
    private LocalDateTime dateEnvoi;
    private LocalDateTime dateLecture;
    private Long conversationId;
    private ExpediteurResponse expediteur;

    // Constructeurs
    public MessageResponse() {}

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

    public Long getConversationId() { return conversationId; }
    public void setConversationId(Long conversationId) { this.conversationId = conversationId; }

    public ExpediteurResponse getExpediteur() { return expediteur; }
    public void setExpediteur(ExpediteurResponse expediteur) { this.expediteur = expediteur; }

    // Classe interne pour l'expéditeur
    public static class ExpediteurResponse {
        private Long id;
        private String nom;
        private String prenom;
        private String email;
        private String avatarUrl;

        // Constructeurs
        public ExpediteurResponse() {}

        public ExpediteurResponse(Long id, String nom, String prenom, String email, String avatarUrl) {
            this.id = id;
            this.nom = nom;
            this.prenom = prenom;
            this.email = email;
            this.avatarUrl = avatarUrl;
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

        public String getNomComplet() {
            return prenom + " " + nom;
        }
    }

    @Override
    public String toString() {
        return "MessageResponse{" +
                "id=" + id +
                ", contenu='" + contenu + '\'' +
                ", type=" + type +
                ", lu=" + lu +
                ", dateEnvoi=" + dateEnvoi +
                ", expediteur=" + (expediteur != null ? expediteur.getNomComplet() : null) +
                '}';
    }
}
