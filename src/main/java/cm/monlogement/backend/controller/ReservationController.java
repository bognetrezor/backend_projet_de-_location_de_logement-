package cm.monlogement.backend.controller;

import cm.monlogement.backend.dto.reservation.ReservationRequest;
import cm.monlogement.backend.dto.reservation.ReservationResponse;
import cm.monlogement.backend.dto.common.ApiResponse;
import cm.monlogement.backend.dto.common.PageResponse;
import cm.monlogement.backend.service.ReservationService;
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

import java.util.List;

/**
 * Contrôleur pour la gestion des réservations
 */
@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Réservations", description = "Endpoints pour la gestion des réservations")
public class ReservationController {

    private static final Logger logger = LoggerFactory.getLogger(ReservationController.class);

    @Autowired
    private ReservationService reservationService;

    /**
     * Créer une nouvelle réservation
     */
    @PostMapping
    @Operation(summary = "Créer une réservation", description = "Créer une nouvelle réservation pour un logement")
    public ResponseEntity<ApiResponse<ReservationResponse>> createReservation(
            @Valid @RequestBody ReservationRequest request) {

        logger.info("Création d'une nouvelle réservation pour le logement: {}", request.getLogementId());

        ReservationResponse response = reservationService.createReservation(request);

        ApiResponse<ReservationResponse> apiResponse = ApiResponse.success(
            "Réservation créée avec succès", response
        );

        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    /**
     * Récupérer mes réservations (en tant qu'acheteur/locataire)
     */
    @GetMapping("/mes-reservations")
    @Operation(summary = "Mes réservations", description = "Récupérer toutes mes réservations en tant qu'acheteur")
    public ResponseEntity<ApiResponse<PageResponse<ReservationResponse>>> getMyReservations(
            @Parameter(description = "Page") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de page") @RequestParam(defaultValue = "20") int size) {

        logger.debug("Récupération des réservations utilisateur - page: {}, size: {}", page, size);

        PageResponse<ReservationResponse> response = reservationService.getMyReservations(page, size);

        ApiResponse<PageResponse<ReservationResponse>> apiResponse = ApiResponse.success(
            "Vos réservations récupérées avec succès", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Récupérer les réservations reçues (en tant que propriétaire)
     */
    @GetMapping("/recues")
    @PreAuthorize("hasAuthority('PROPRIETAIRE')")
    @Operation(summary = "Réservations reçues", description = "Récupérer toutes les réservations reçues en tant que propriétaire")
    public ResponseEntity<ApiResponse<PageResponse<ReservationResponse>>> getReservationsReceived(
            @Parameter(description = "Page") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de page") @RequestParam(defaultValue = "20") int size) {

        logger.debug("Récupération des réservations reçues - page: {}, size: {}", page, size);

        PageResponse<ReservationResponse> response = reservationService.getReservationsReceived(page, size);

        ApiResponse<PageResponse<ReservationResponse>> apiResponse = ApiResponse.success(
            "Réservations reçues récupérées avec succès", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Récupérer une réservation par son ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Détail d'une réservation", description = "Récupérer les détails d'une réservation")
    public ResponseEntity<ApiResponse<ReservationResponse>> getReservationById(
            @Parameter(description = "ID de la réservation") @PathVariable Long id) {

        logger.debug("Récupération de la réservation: {}", id);

        ReservationResponse response = reservationService.getReservationById(id);

        ApiResponse<ReservationResponse> apiResponse = ApiResponse.success(
            "Réservation récupérée avec succès", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Valider une réservation (propriétaire uniquement)
     */
    @PatchMapping("/{id}/valider")
    @PreAuthorize("hasAuthority('PROPRIETAIRE')")
    @Operation(summary = "Valider une réservation", description = "Valider une réservation en tant que propriétaire")
    public ResponseEntity<ApiResponse<ReservationResponse>> validateReservation(
            @Parameter(description = "ID de la réservation") @PathVariable Long id,
            @Parameter(description = "Commentaire de validation") @RequestParam(required = false) String commentaire) {

        logger.info("Validation de la réservation: {}", id);

        ReservationResponse response = reservationService.validateReservation(id, commentaire);

        ApiResponse<ReservationResponse> apiResponse = ApiResponse.success(
            "Réservation validée avec succès", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Refuser une réservation (propriétaire uniquement)
     */
    @PatchMapping("/{id}/refuser")
    @PreAuthorize("hasAuthority('PROPRIETAIRE')")
    @Operation(summary = "Refuser une réservation", description = "Refuser une réservation en tant que propriétaire")
    public ResponseEntity<ApiResponse<ReservationResponse>> refuseReservation(
            @Parameter(description = "ID de la réservation") @PathVariable Long id,
            @Parameter(description = "Motif du refus") @RequestParam String motif) {

        logger.info("Refus de la réservation: {}", id);

        ReservationResponse response = reservationService.refuseReservation(id, motif);

        ApiResponse<ReservationResponse> apiResponse = ApiResponse.success(
            "Réservation refusée", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Annuler une réservation (acheteur uniquement)
     */
    @PatchMapping("/{id}/annuler")
    @Operation(summary = "Annuler une réservation", description = "Annuler une réservation en tant qu'acheteur")
    public ResponseEntity<ApiResponse<ReservationResponse>> cancelReservation(
            @Parameter(description = "ID de la réservation") @PathVariable Long id) {

        logger.info("Annulation de la réservation: {}", id);

        ReservationResponse response = reservationService.cancelReservation(id);

        ApiResponse<ReservationResponse> apiResponse = ApiResponse.success(
            "Réservation annulée", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Récupérer les réservations en attente (propriétaire uniquement)
     */
    @GetMapping("/en-attente")
    @PreAuthorize("hasAuthority('PROPRIETAIRE')")
    @Operation(summary = "Réservations en attente", description = "Récupérer toutes les réservations en attente de validation")
    public ResponseEntity<ApiResponse<List<ReservationResponse>>> getPendingReservations() {

        logger.debug("Récupération des réservations en attente");

        List<ReservationResponse> response = reservationService.getPendingReservations();

        ApiResponse<List<ReservationResponse>> apiResponse = ApiResponse.success(
            "Réservations en attente récupérées", response
        );

        return ResponseEntity.ok(apiResponse);
    }
}
