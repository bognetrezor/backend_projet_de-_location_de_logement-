package cm.monlogement.backend.controller;

import cm.monlogement.backend.dto.paiement.PaiementRequest;
import cm.monlogement.backend.dto.paiement.PaiementResponse;
import cm.monlogement.backend.dto.common.ApiResponse;
import cm.monlogement.backend.service.PaiementService;
import cm.monlogement.backend.service.PaiementStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur pour la simulation des paiements
 */
@RestController
@RequestMapping("/api/paiements")
@Tag(name = "Paiements", description = "Endpoints pour la simulation des paiements Mobile Money")
public class PaiementController {

    private static final Logger logger = LoggerFactory.getLogger(PaiementController.class);

    @Autowired
    private PaiementService paiementService;

    @Autowired
    private PaiementStatisticsService statisticsService;

    /**
     * Simuler un paiement Mobile Money
     */
    @PostMapping("/simuler")
    @Operation(
        summary = "Simuler un paiement", 
        description = "Simuler un paiement Mobile Money (MTN/Orange) avec règles prédéfinies"
    )
    public ResponseEntity<ApiResponse<PaiementResponse>> simulerPaiement(
            @Valid @RequestBody PaiementRequest request) {

        logger.info("Simulation de paiement pour la réservation: {}", request.getReservationId());

        PaiementResponse response = paiementService.simulerPaiement(request);

        ApiResponse<PaiementResponse> apiResponse = ApiResponse.success(
            "Paiement en cours de traitement", response
        );

        return new ResponseEntity<>(apiResponse, HttpStatus.ACCEPTED);
    }

    /**
     * Vérifier le statut d'un paiement
     */
    @GetMapping("/{id}/statut")
    @Operation(summary = "Statut du paiement", description = "Vérifier le statut d'un paiement simulé")
    public ResponseEntity<ApiResponse<PaiementResponse>> getStatutPaiement(
            @Parameter(description = "ID du paiement") @PathVariable Long id) {

        logger.debug("Vérification du statut du paiement: {}", id);

        PaiementResponse response = paiementService.getStatutPaiement(id);

        String message;
        if (response.isSuccess()) {
            message = "Paiement traité avec succès";
        } else if (response.isFailed()) {
            message = "Échec du paiement";
        } else {
            message = "Paiement en cours de traitement";
        }

        ApiResponse<PaiementResponse> apiResponse = ApiResponse.success(message, response);

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Statistiques des paiements (admin/proprietaire)
     */
    @GetMapping("/statistiques")
    @PreAuthorize("hasAuthority('PROPRIETAIRE')")
    @Operation(summary = "Statistiques paiements", description = "Obtenir les statistiques des paiements")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatistiques() {

        logger.debug("Récupération des statistiques de paiements");

        Map<String, Object> stats = new HashMap<>();
        
        // Temps moyen de traitement
        Double avgProcessingTime = statisticsService.getAverageProcessingTimeInSeconds();
        stats.put("tempsTraitementMoyen", avgProcessingTime);
        
        // Paiements récents
        var paiements24h = statisticsService.getPaiementsLast24Hours();
        stats.put("paiements24h", paiements24h.size());
        
        var paiementsWeek = statisticsService.getPaiementsLastWeek();
        stats.put("paiementsSemaine", paiementsWeek.size());
        
        // Volume quotidien des 7 derniers jours
        var volumeDaily = statisticsService.getDailyTransactionVolume(7);
        stats.put("volumeQuotidien", volumeDaily);
        
        // Performance par opérateur
        var operatorPerf = statisticsService.getOperatorPerformance();
        stats.put("performanceOperateurs", operatorPerf);

        ApiResponse<Map<String, Object>> apiResponse = ApiResponse.success(
            "Statistiques récupérées avec succès", stats
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Statistiques mensuelles (admin/proprietaire)
     */
    @GetMapping("/statistiques/mensuelles")
    @PreAuthorize("hasAuthority('PROPRIETAIRE')")
    @Operation(summary = "Statistiques mensuelles", description = "Obtenir les statistiques mensuelles")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatistiquesMensuelles(
            @RequestParam(defaultValue = "2024") int annee) {

        logger.debug("Récupération des statistiques mensuelles pour l'année: {}", annee);

        // CORRECTION: Récupération des statistiques mensuelles avec le bon type
        Map<Integer, Map<String, Object>> monthlyStatsRaw = statisticsService.getMonthlyStats(annee);
        
        // Conversion pour compatibilité avec le type de retour attendu
        Map<String, Object> stats = new HashMap<>();
        stats.put("annee", annee);
        stats.put("statistiquesMensuelles", monthlyStatsRaw);
        stats.put("totalMois", monthlyStatsRaw.size());

        ApiResponse<Map<String, Object>> apiResponse = ApiResponse.success(
            "Statistiques mensuelles récupérées", stats
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Informations sur les règles de simulation
     */
    @GetMapping("/simulation-rules")
    @Operation(
        summary = "Règles de simulation", 
        description = "Obtenir les règles de simulation des paiements pour les tests"
    )
    public ResponseEntity<ApiResponse<Object>> getSimulationRules() {

        logger.debug("Récupération des règles de simulation");

        var rules = new HashMap<String, Object>();
        rules.put("description", "Règles de simulation des paiements Mobile Money");
        
        var examples = new HashMap<String, String>();
        examples.put("6XXXXXXX00", "✅ Succès garanti");
        examples.put("6XXXXXXX99", "❌ Échec garanti (solde insuffisant)");
        examples.put("6XXXXXXX77", "⏳ Délai prolongé mais succès");
        examples.put("6XXXXXXX88", "❌ Erreur technique");
        examples.put("6XXXXXXX55", "❌ Numéro invalide");
        examples.put("Autres", "✅ Succès aléatoire (90% de réussite)");
        
        rules.put("exemples", examples);
        rules.put("operateurs", new String[]{"MTN_MONEY", "ORANGE_MONEY"});
        rules.put("delai_moyen", "2-5 secondes");

        ApiResponse<Object> apiResponse = ApiResponse.success(
            "Règles de simulation récupérées", rules
        );

        return ResponseEntity.ok(apiResponse);
    }
}
