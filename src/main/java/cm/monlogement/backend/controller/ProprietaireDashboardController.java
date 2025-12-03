package cm.monlogement.backend.controller;

import cm.monlogement.backend.dto.common.ApiResponse;
import cm.monlogement.backend.service.AuthService;
import cm.monlogement.backend.repository.LogementRepository;
import cm.monlogement.backend.repository.ReservationAchatRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur pour le dashboard des propriétaires
 */
@RestController
@RequestMapping("/api/proprietaire")
@PreAuthorize("hasAuthority('PROPRIETAIRE')")
@Tag(name = "Dashboard Propriétaire", description = "Endpoints pour le tableau de bord des propriétaires")
public class ProprietaireDashboardController {

    private static final Logger logger = LoggerFactory.getLogger(ProprietaireDashboardController.class);

    @Autowired
    private AuthService authService;

    @Autowired
    private LogementRepository logementRepository;

    @Autowired
    private ReservationAchatRepository reservationRepository;

    /**
     * Tableau de bord avec métriques générales
     */
    @GetMapping("/dashboard")
    @Operation(summary = "Dashboard", description = "Récupérer les métriques générales du propriétaire")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard() {
        var currentUser = authService.getCurrentUser();
        
        logger.debug("Récupération du dashboard pour le propriétaire: {}", currentUser.getEmail());

        Map<String, Object> dashboard = new HashMap<>();

        // Statistiques des logements
        long totalLogements = logementRepository.countByProprietaire(currentUser);
        long logementsActifs = logementRepository.findByProprietaire(currentUser)
                .stream()
                .mapToLong(l -> l.getActif() ? 1 : 0)
                .sum();

        // Statistiques des réservations
        long totalReservations = reservationRepository.countByProprietaire(currentUser);
        long reservationsEnAttente = reservationRepository
                .findPendingForProprietaire(currentUser, 
                    cm.monlogement.backend.entity.StatutReservation.EN_ATTENTE)
                .size();

        // Revenus totaux (simulés)
        BigDecimal revenusTotal = reservationRepository.getTotalRevenueForProprietaire(currentUser);
        if (revenusTotal == null) revenusTotal = BigDecimal.ZERO;

        // Revenus du mois en cours
        LocalDateTime debutMois = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime finMois = debutMois.plusMonths(1).minusSeconds(1);
        BigDecimal revenusMois = reservationRepository.getRevenueForProprietaireBetween(
                currentUser, debutMois, finMois);
        if (revenusMois == null) revenusMois = BigDecimal.ZERO;

        // Statistiques détaillées des logements
        Object[] statsLogements = logementRepository.getStatsForProprietaire(currentUser);
        long vuesMoyennes = 0;
        long vuesMax = 0;
        if (statsLogements != null && statsLogements.length >= 3) {
            Double moyenneDouble = (Double) statsLogements[1];
            Long maxLong = (Long) statsLogements[2];
            vuesMoyennes = moyenneDouble != null ? moyenneDouble.longValue() : 0;
            vuesMax = maxLong != null ? maxLong : 0;
        }

        // Assembler les données
        Map<String, Object> logements = new HashMap<>();
        logements.put("total", totalLogements);
        logements.put("actifs", logementsActifs);
        logements.put("inactifs", totalLogements - logementsActifs);
        logements.put("vuesMoyennes", vuesMoyennes);
        logements.put("vuesMax", vuesMax);

        Map<String, Object> reservations = new HashMap<>();
        reservations.put("total", totalReservations);
        reservations.put("enAttente", reservationsEnAttente);

        Map<String, Object> revenus = new HashMap<>();
        revenus.put("total", revenusTotal);
        revenus.put("moisCourant", revenusMois);

        dashboard.put("logements", logements);
        dashboard.put("reservations", reservations);
        dashboard.put("revenus", revenus);
        dashboard.put("forfait", currentUser.getForfait());
        dashboard.put("forfaitExpiration", currentUser.getForfaitExpiration());
        dashboard.put("isPremium", currentUser.isPremium());

        ApiResponse<Map<String, Object>> apiResponse = ApiResponse.success(
            "Dashboard récupéré avec succès", dashboard
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Analytics détaillées
     */
    @GetMapping("/analytics")
    @Operation(summary = "Analytics", description = "Récupérer les analytics détaillées du propriétaire")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAnalytics(
            @RequestParam(defaultValue = "2024") int annee) {
        
        var currentUser = authService.getCurrentUser();
        
        logger.debug("Récupération des analytics pour le propriétaire: {} (année: {})", 
                    currentUser.getEmail(), annee);

        Map<String, Object> analytics = new HashMap<>();

        // Statistiques mensuelles des réservations
        var statsMenuelles = reservationRepository.getMonthlyStatsForProprietaire(currentUser, annee);
        
        Map<String, Object> statsMois = new HashMap<>();
        for (Object[] stat : statsMenuelles) {
            int mois = ((Number) stat[0]).intValue();
            long nombreReservations = ((Number) stat[1]).longValue();
            BigDecimal revenus = (BigDecimal) stat[2];
            
            Map<String, Object> statMois = new HashMap<>();
            statMois.put("reservations", nombreReservations);
            statMois.put("revenus", revenus);
            
            statsMois.put("mois_" + mois, statMois);
        }

        // Logements les plus performants
        var logementsPopulaires = logementRepository.findByProprietaire(currentUser)
                .stream()
                .sorted((l1, l2) -> Long.compare(l2.getVues(), l1.getVues()))
                .limit(5)
                .map(l -> {
                    Map<String, Object> logement = new HashMap<>();
                    logement.put("id", l.getId());
                    logement.put("titre", l.getTitre());
                    logement.put("vues", l.getVues());
                    logement.put("quartier", l.getQuartier());
                    return logement;
                })
                .toList();

        analytics.put("statistiquesMenuelles", statsMois);
        analytics.put("logementsPopulaires", logementsPopulaires);
        analytics.put("annee", annee);

        ApiResponse<Map<String, Object>> apiResponse = ApiResponse.success(
            "Analytics récupérées avec succès", analytics
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Résumé rapide pour notifications
     */
    @GetMapping("/resume")
    @Operation(summary = "Résumé", description = "Récupérer un résumé rapide de l'activité")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getResume() {
        var currentUser = authService.getCurrentUser();
        
        logger.debug("Récupération du résumé pour le propriétaire: {}", currentUser.getEmail());

        Map<String, Object> resume = new HashMap<>();

        // Nouvelles réservations (dernières 24h)
        LocalDateTime hier = LocalDateTime.now().minusDays(1);
        long nouvellesReservations = reservationRepository
                .findByProprietaire(currentUser)
                .stream()
                .mapToLong(r -> r.getDateCreation().isAfter(hier) ? 1 : 0)
                .sum();

        // Réservations nécessitant une action
        long reservationsEnAttente = reservationRepository
                .findPendingForProprietaire(currentUser, 
                    cm.monlogement.backend.entity.StatutReservation.EN_ATTENTE)
                .size();

        // Logements expirant bientôt (7 jours)
        LocalDateTime dans7Jours = LocalDateTime.now().plusDays(7);
        long logementsExpirants = logementRepository
                .findExpiringBetween(LocalDateTime.now(), dans7Jours)
                .stream()
                .mapToLong(l -> l.getProprietaire().getId().equals(currentUser.getId()) ? 1 : 0)
                .sum();

        resume.put("nouvellesReservations", nouvellesReservations);
        resume.put("reservationsEnAttente", reservationsEnAttente);
        resume.put("logementsExpirants", logementsExpirants);
        resume.put("dateUpdate", LocalDateTime.now());

        ApiResponse<Map<String, Object>> apiResponse = ApiResponse.success(
            "Résumé récupéré avec succès", resume
        );

        return ResponseEntity.ok(apiResponse);
    }
}
