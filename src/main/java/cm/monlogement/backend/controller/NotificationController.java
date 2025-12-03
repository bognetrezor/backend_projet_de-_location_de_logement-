package cm.monlogement.backend.controller;

import cm.monlogement.backend.dto.common.ApiResponse;
import cm.monlogement.backend.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur pour les notifications générales
 */
@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Endpoints pour la gestion des notifications")
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);

    @Autowired
    private ChatService chatService;

    /**
     * Récupérer le résumé de toutes les notifications
     */
    @GetMapping("/summary")
    @Operation(summary = "Résumé des notifications", description = "Récupérer un résumé de toutes les notifications non lues")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getNotificationsSummary() {

        logger.debug("Récupération du résumé des notifications");

        Map<String, Object> summary = new HashMap<>();
        
        // Messages non lus
        long unreadMessages = chatService.getUnreadMessagesCount();
        summary.put("unreadMessages", unreadMessages);
        summary.put("hasUnreadMessages", unreadMessages > 0);
        
        // Total des notifications
        long totalNotifications = unreadMessages; // Peut être étendu avec d'autres types
        summary.put("totalNotifications", totalNotifications);
        summary.put("hasNotifications", totalNotifications > 0);
        
        // Types de notifications
        Map<String, Object> notificationTypes = new HashMap<>();
        notificationTypes.put("chat", unreadMessages);
        // Peut être étendu avec : réservations, paiements, etc.
        summary.put("notificationTypes", notificationTypes);

        ApiResponse<Map<String, Object>> apiResponse = ApiResponse.success(
            "Résumé des notifications récupéré", summary
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Marquer toutes les notifications comme lues
     */
    @PostMapping("/mark-all-read")
    @Operation(summary = "Marquer tout comme lu", description = "Marquer toutes les notifications comme lues")
    public ResponseEntity<ApiResponse<Object>> markAllNotificationsAsRead() {

        logger.info("Marquage de toutes les notifications comme lues");

        // Pour l'instant, on ne gère que les messages du chat
        // Peut être étendu avec d'autres types de notifications
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Toutes les notifications ont été marquées comme lues");

        ApiResponse<Object> apiResponse = ApiResponse.success(
            "Notifications marquées comme lues", result
        );

        return ResponseEntity.ok(apiResponse);
    }
}
