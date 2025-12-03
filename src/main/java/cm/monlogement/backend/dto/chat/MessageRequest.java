package cm.monlogement.backend.dto.chat;

import cm.monlogement.backend.entity.TypeMessage;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO pour l'envoi d'un message
 */
public class MessageRequest {

    @NotBlank(message = "Le contenu du message est requis")
    @Size(max = 1000, message = "Le message ne peut pas dépasser 1000 caractères")
    private String contenu;

    private TypeMessage type = TypeMessage.TEXT;

    @NotNull(message = "L'ID de la conversation est requis")
    private Long conversationId;

    // Constructeurs
    public MessageRequest() {}

    public MessageRequest(String contenu, TypeMessage type, Long conversationId) {
        this.contenu = contenu;
        this.type = type;
        this.conversationId = conversationId;
    }

    // Getters et Setters
    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public TypeMessage getType() { return type; }
    public void setType(TypeMessage type) { this.type = type; }

    public Long getConversationId() { return conversationId; }
    public void setConversationId(Long conversationId) { this.conversationId = conversationId; }

    @Override
    public String toString() {
        return "MessageRequest{" +
                "contenu='" + contenu + '\'' +
                ", type=" + type +
                ", conversationId=" + conversationId +
                '}';
    }
}
