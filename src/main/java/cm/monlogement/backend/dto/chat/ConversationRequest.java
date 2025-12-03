package cm.monlogement.backend.dto.chat;

import jakarta.validation.constraints.NotNull;

/**
 * DTO pour créer une nouvelle conversation
 */
public class ConversationRequest {

    @NotNull(message = "L'ID du logement est requis")
    private Long logementId;

    @NotNull(message = "L'ID du destinataire est requis")
    private Long destinataireId;

    private String messageInitial;

    private String sujet;

    // Constructeurs
    public ConversationRequest() {}

    public ConversationRequest(Long logementId, Long destinataireId, String messageInitial) {
        this.logementId = logementId;
        this.destinataireId = destinataireId;
        this.messageInitial = messageInitial;
    }

    // Getters et Setters
    public Long getLogementId() { return logementId; }
    public void setLogementId(Long logementId) { this.logementId = logementId; }

    public Long getDestinataireId() { return destinataireId; }
    public void setDestinataireId(Long destinataireId) { this.destinataireId = destinataireId; }

    public String getMessageInitial() { return messageInitial; }
    public void setMessageInitial(String messageInitial) { this.messageInitial = messageInitial; }

    public String getSujet() { return sujet; }
    public void setSujet(String sujet) { this.sujet = sujet; }

    @Override
    public String toString() {
        return "ConversationRequest{" +
                "logementId=" + logementId +
                ", destinataireId=" + destinataireId +
                ", messageInitial='" + messageInitial + '\'' +
                ", sujet='" + sujet + '\'' +
                '}';
    }
}
