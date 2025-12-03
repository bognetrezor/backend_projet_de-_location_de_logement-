package cm.monlogement.backend.websocket;

import cm.monlogement.backend.dto.chat.MessageRequest;
import cm.monlogement.backend.dto.chat.MessageResponse;
import cm.monlogement.backend.service.ChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

/**
 * Contrôleur WebSocket pour le chat en temps réel
 */
@Controller
public class ChatWebSocketController {

    private static final Logger logger = LoggerFactory.getLogger(ChatWebSocketController.class);

    @Autowired
    private ChatService chatService;

    /**
     * Recevoir et diffuser un message via WebSocket
     */
    @MessageMapping("/chat.send")
    @SendTo("/topic/conversation/{conversationId}")
    public MessageResponse sendMessage(@Payload MessageRequest messageRequest,
                                     @DestinationVariable Long conversationId,
                                     SimpMessageHeaderAccessor headerAccessor) {
        
        logger.info("Message WebSocket reçu pour conversation: {}", conversationId);
        
        try {
            // Assurer que l'ID de conversation correspond
            messageRequest.setConversationId(conversationId);
            
            // Envoyer le message via le service
            MessageResponse response = chatService.sendMessage(messageRequest);
            
            logger.debug("Message WebSocket traité avec succès: {}", response.getId());
            return response;
            
        } catch (Exception e) {
            logger.error("Erreur lors du traitement du message WebSocket", e);
            throw e;
        }
    }

    /**
     * Marquer les messages comme lus via WebSocket
     */
    @MessageMapping("/chat.markRead")
    public void markMessagesAsRead(@Payload Long conversationId,
                                 SimpMessageHeaderAccessor headerAccessor) {
        
        logger.debug("Demande de marquage comme lu via WebSocket pour conversation: {}", conversationId);
        
        try {
            chatService.markMessagesAsRead(conversationId);
            logger.debug("Messages marqués comme lus via WebSocket: {}", conversationId);
            
        } catch (Exception e) {
            logger.error("Erreur lors du marquage comme lu via WebSocket", e);
        }
    }

    /**
     * Notification de frappe en cours (typing indicator)
     */
    @MessageMapping("/chat.typing")
    @SendTo("/topic/conversation/{conversationId}/typing")
    public TypingNotification handleTyping(@Payload TypingNotification notification,
                                         @DestinationVariable Long conversationId,
                                         SimpMessageHeaderAccessor headerAccessor) {
        
        logger.debug("Notification de frappe pour conversation: {}", conversationId);
        
        // Ajouter l'ID de conversation à la notification
        notification.setConversationId(conversationId);
        notification.setTimestamp(System.currentTimeMillis());
        
        return notification;
    }

    /**
     * Classe interne pour les notifications de frappe
     */
    public static class TypingNotification {
        private Long userId;
        private String userName;
        private boolean isTyping;
        private Long conversationId;
        private long timestamp;

        // Constructeurs
        public TypingNotification() {}

        public TypingNotification(Long userId, String userName, boolean isTyping) {
            this.userId = userId;
            this.userName = userName;
            this.isTyping = isTyping;
        }

        // Getters et Setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }

        public boolean isTyping() { return isTyping; }
        public void setTyping(boolean typing) { isTyping = typing; }

        public Long getConversationId() { return conversationId; }
        public void setConversationId(Long conversationId) { this.conversationId = conversationId; }

        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

        @Override
        public String toString() {
            return "TypingNotification{" +
                    "userId=" + userId +
                    ", userName='" + userName + '\'' +
                    ", isTyping=" + isTyping +
                    ", conversationId=" + conversationId +
                    '}';
        }
    }
}
