package cm.monlogement.backend.controller;

import cm.monlogement.backend.dto.common.ApiResponse;
import cm.monlogement.backend.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur pour les tests et la santé de l'application
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Système", description = "Endpoints pour tester et vérifier l'état de l'application")
public class SystemController {

    @Value("${spring.application.name:MonLogement Backend}")
    private String applicationName;

    @Autowired
    private UserRepository userRepository;

    /**
     * Test de base de l'API
     */
    @GetMapping("/health")
    @Operation(summary = "Santé de l'API", description = "Vérifier que l'API fonctionne correctement")
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("application", applicationName);
        health.put("timestamp", LocalDateTime.now());
        health.put("version", "1.0.0");

        ApiResponse<Map<String, Object>> response = ApiResponse.success(
            "API en fonctionnement", health
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Informations sur l'API
     */
    @GetMapping("/info")
    @Operation(summary = "Informations de l'API", description = "Récupérer les informations générales de l'API")
    public ResponseEntity<ApiResponse<Map<String, Object>>> info() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "MonLogement.cm API");
        info.put("description", "API Backend pour l'application MonLogement.cm");
        info.put("version", "1.0.0");
        info.put("environment", "development");
        
        Map<String, Object> features = new HashMap<>();
        features.put("authentication", "JWT");
        features.put("paiements", "Simulation Mobile Money");
        features.put("chat", "WebSocket");
        features.put("upload", "Images/Vidéos");
        features.put("search", "Filtres avancés");
        
        info.put("features", features);

        Map<String, Object> endpoints = new HashMap<>();
        endpoints.put("authentication", "/api/auth");
        endpoints.put("logements", "/api/logements");
        endpoints.put("reservations", "/api/reservations");
        endpoints.put("paiements", "/api/paiements");
        endpoints.put("dashboard", "/api/proprietaire");
        endpoints.put("documentation", "/swagger-ui.html");
        
        info.put("endpoints", endpoints);

        ApiResponse<Map<String, Object>> response = ApiResponse.success(
            "Informations de l'API récupérées", info
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Test de connectivité base de données
     */
    @GetMapping("/db-test")
    @Operation(summary = "Test base de données", description = "Tester la connectivité à la base de données")
    public ResponseEntity<ApiResponse<Map<String, Object>>> testDatabase() {
        Map<String, Object> dbTest = new HashMap<>();
        
        try {
            // Test simple de connectivité
            long userCount = userRepository.count();
            
            dbTest.put("status", "CONNECTED");
            dbTest.put("userCount", userCount);
            dbTest.put("timestamp", LocalDateTime.now());
            
            ApiResponse<Map<String, Object>> response = ApiResponse.success(
                "Base de données connectée", dbTest
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            dbTest.put("status", "ERROR");
            dbTest.put("error", e.getMessage());
            dbTest.put("timestamp", LocalDateTime.now());
            
            ApiResponse<Map<String, Object>> response = ApiResponse.error(
                "Erreur de connexion à la base de données", dbTest
            );
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Statistiques générales de l'application
     */
    @GetMapping("/stats")
    @Operation(summary = "Statistiques", description = "Récupérer les statistiques générales de l'application")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // Statistiques basiques (sans authentification requise)
            long totalUsers = userRepository.count();
            long totalProprietaires = userRepository.countByType(
                cm.monlogement.backend.entity.TypeUtilisateur.PROPRIETAIRE
            );
            long totalLocataires = userRepository.countByType(
                cm.monlogement.backend.entity.TypeUtilisateur.LOCATAIRE
            );
            long usersActifs = userRepository.countByActifTrue();
            
            stats.put("utilisateurs", Map.of(
                "total", totalUsers,
                "proprietaires", totalProprietaires,
                "locataires", totalLocataires,
                "actifs", usersActifs
            ));
            
            stats.put("timestamp", LocalDateTime.now());
            
            ApiResponse<Map<String, Object>> response = ApiResponse.success(
                "Statistiques récupérées", stats
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            ApiResponse<Map<String, Object>> response = ApiResponse.error(
                "Erreur lors de la récupération des statistiques"
            );
            
            return ResponseEntity.status(500).body(response);
        }
    }
}
