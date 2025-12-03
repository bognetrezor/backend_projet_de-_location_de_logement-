package cm.monlogement.backend.controller;

import cm.monlogement.backend.dto.chat.*;
import cm.monlogement.backend.dto.common.ApiResponse;
import cm.monlogement.backend.dto.common.PageResponse;
import cm.monlogement.backend.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Contrôleur pour la gestion du chat et des conversations
 */
@RestController
@RequestMapping("/api/chat")
@Tag(name = "Chat", description = "Endpoints pour la gestion du chat et des conversations")
public class ChatController {

    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    @Autowired
    private ChatService chatService;

    /**
     * Créer ou récupérer une conversation
     */
    @PostMapping("/conversations")
    @Operation(summary = "Créer une conversation", description = "Créer une nouvelle conversation ou récupérer une existante")
    public ResponseEntity<ApiResponse<ConversationResponse>> createOrGetConversation(
            @Valid @RequestBody ConversationRequest request) {

        logger.info("Création/récupération de conversation pour logement: {}", request.getLogementId());

        ConversationResponse response = chatService.createOrGetConversation(request);

        ApiResponse<ConversationResponse> apiResponse = ApiResponse.success(
            "Conversation récupérée avec succès", response
        );

        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    /**
     * Récupérer toutes mes conversations
     */
    @GetMapping("/conversations")
    @Operation(summary = "Mes conversations", description = "Récupérer toutes les conversations de l'utilisateur connecté")
    public ResponseEntity<ApiResponse<PageResponse<ConversationResponse>>> getMyConversations(
            @Parameter(description = "Page") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de page") @RequestParam(defaultValue = "20") int size) {

        logger.debug("Récupération des conversations - page: {}, size: {}", page, size);

        PageResponse<ConversationResponse> response = chatService.getMyConversations(page, size);

        ApiResponse<PageResponse<ConversationResponse>> apiResponse = ApiResponse.success(
            "Conversations récupérées avec succès", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Récupérer les détails d'une conversation avec ses messages
     */
    @GetMapping("/conversations/{id}")
    @Operation(summary = "Détails d'une conversation", description = "Récupérer les détails et messages d'une conversation")
    public ResponseEntity<ApiResponse<ConversationResponse>> getConversation(
            @Parameter(description = "ID de la conversation") @PathVariable Long id,
            @Parameter(description = "Page des messages") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de page") @RequestParam(defaultValue = "50") int size) {

        logger.debug("Récupération de la conversation: {}", id);

        ConversationResponse response = chatService.getConversationById(id, page, size);

        ApiResponse<ConversationResponse> apiResponse = ApiResponse.success(
            "Conversation récupérée avec succès", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Envoyer un message
     */
    @PostMapping("/messages")
    @Operation(summary = "Envoyer un message", description = "Envoyer un nouveau message dans une conversation")
    public ResponseEntity<ApiResponse<MessageResponse>> sendMessage(
            @Valid @RequestBody MessageRequest request) {

        logger.info("Envoi de message dans conversation: {}", request.getConversationId());

        MessageResponse response = chatService.sendMessage(request);

        ApiResponse<MessageResponse> apiResponse = ApiResponse.success(
            "Message envoyé avec succès", response
        );

        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    /**
     * Marquer les messages comme lus
     */
    @PatchMapping("/conversations/{id}/mark-read")
    @Operation(summary = "Marquer comme lu", description = "Marquer tous les messages d'une conversation comme lus")
    public ResponseEntity<ApiResponse<Object>> markMessagesAsRead(
            @Parameter(description = "ID de la conversation") @PathVariable Long id) {

        logger.debug("Marquage des messages comme lus dans conversation: {}", id);

        chatService.markMessagesAsRead(id);

        ApiResponse<Object> apiResponse = ApiResponse.success(
            "Messages marqués comme lus", null
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Récupérer le nombre de messages non lus
     */
    @GetMapping("/unread-count")
    @Operation(summary = "Messages non lus", description = "Récupérer le nombre total de messages non lus")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUnreadCount() {

        logger.debug("Récupération du nombre de messages non lus");

        long unreadCount = chatService.getUnreadMessagesCount();

        Map<String, Object> response = new HashMap<>();
        response.put("unreadCount", unreadCount);
        response.put("hasUnread", unreadCount > 0);

        ApiResponse<Map<String, Object>> apiResponse = ApiResponse.success(
            "Nombre de messages non lus récupéré", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Rechercher dans les conversations
     */
    @GetMapping("/conversations/search")
    @Operation(summary = "Rechercher conversations", description = "Rechercher dans les conversations par mot-clé")
    public ResponseEntity<ApiResponse<List<ConversationResponse>>> searchConversations(
            @Parameter(description = "Terme de recherche") @RequestParam String q) {

        logger.debug("Recherche dans les conversations: '{}'", q);

        List<ConversationResponse> response = chatService.searchConversations(q);

        ApiResponse<List<ConversationResponse>> apiResponse = ApiResponse.success(
            "Résultats de recherche récupérés", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Supprimer (désactiver) une conversation
     */
    @DeleteMapping("/conversations/{id}")
    @Operation(summary = "Supprimer conversation", description = "Supprimer (désactiver) une conversation")
    public ResponseEntity<ApiResponse<Object>> deleteConversation(
            @Parameter(description = "ID de la conversation") @PathVariable Long id) {

        logger.info("Suppression de la conversation: {}", id);

        chatService.deleteConversation(id);

        ApiResponse<Object> apiResponse = ApiResponse.success(
            "Conversation supprimée avec succès", null
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Statistiques du chat pour l'utilisateur
     */
    @GetMapping("/stats")
    @Operation(summary = "Statistiques chat", description = "Récupérer les statistiques du chat pour l'utilisateur")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getChatStats() {

        logger.debug("Récupération des statistiques du chat");

        long unreadCount = chatService.getUnreadMessagesCount();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUnreadMessages", unreadCount);
        stats.put("hasUnreadMessages", unreadCount > 0);
        // Peut être étendu avec d'autres statistiques

        ApiResponse<Map<String, Object>> apiResponse = ApiResponse.success(
            "Statistiques du chat récupérées", stats
        );

        return ResponseEntity.ok(apiResponse);
    }
}
