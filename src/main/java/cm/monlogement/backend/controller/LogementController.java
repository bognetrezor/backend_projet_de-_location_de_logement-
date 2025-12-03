package cm.monlogement.backend.controller;

import cm.monlogement.backend.dto.logement.*;
import cm.monlogement.backend.dto.common.ApiResponse;
import cm.monlogement.backend.dto.common.PageResponse;
import cm.monlogement.backend.service.LogementService;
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

/**
 * Contrôleur pour la gestion des logements
 */
@RestController
@RequestMapping("/api/logements")
@Tag(name = "Logements", description = "Endpoints pour la gestion des logements")
public class LogementController {

    private static final Logger logger = LoggerFactory.getLogger(LogementController.class);

    @Autowired
    private LogementService logementService;

    /**
     * Récupérer tous les logements avec pagination et filtres
     */
    @GetMapping
    @Operation(summary = "Liste des logements", description = "Récupérer tous les logements avec pagination et filtres")
    public ResponseEntity<ApiResponse<PageResponse<LogementResponse>>> getAllLogements(
            @Parameter(description = "Recherche textuelle") @RequestParam(required = false) String search,
            @Parameter(description = "Type de logement") @RequestParam(required = false) String type,
            @Parameter(description = "Prix minimum") @RequestParam(required = false) Double prixMin,
            @Parameter(description = "Prix maximum") @RequestParam(required = false) Double prixMax,
            @Parameter(description = "Surface minimum") @RequestParam(required = false) Integer surfaceMin,
            @Parameter(description = "Surface maximum") @RequestParam(required = false) Integer surfaceMax,
            @Parameter(description = "Nombre de pièces") @RequestParam(required = false) Integer nombrePieces,
            @Parameter(description = "Quartier") @RequestParam(required = false) String quartier,
            @Parameter(description = "Ville") @RequestParam(required = false) String ville,
            @Parameter(description = "Latitude") @RequestParam(required = false) Double latitude,
            @Parameter(description = "Longitude") @RequestParam(required = false) Double longitude,
            @Parameter(description = "Rayon en km") @RequestParam(required = false) Double rayon,
            @Parameter(description = "Tri par") @RequestParam(defaultValue = "datePublication") String sortBy,
            @Parameter(description = "Ordre de tri") @RequestParam(defaultValue = "desc") String sortOrder,
            @Parameter(description = "Page") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de page") @RequestParam(defaultValue = "20") int size) {

        logger.debug("Récupération des logements - page: {}, size: {}", page, size);

        // Créer l'objet de recherche
        LogementSearchRequest searchRequest = new LogementSearchRequest();
        searchRequest.setSearch(search);
        if (type != null) {
            try {
                searchRequest.setType(cm.monlogement.backend.entity.TypeLogement.valueOf(type.toUpperCase()));
            } catch (IllegalArgumentException e) {
                logger.warn("Type de logement invalide: {}", type);
            }
        }
        if (prixMin != null) searchRequest.setPrixMin(java.math.BigDecimal.valueOf(prixMin));
        if (prixMax != null) searchRequest.setPrixMax(java.math.BigDecimal.valueOf(prixMax));
        searchRequest.setSurfaceMin(surfaceMin);
        searchRequest.setSurfaceMax(surfaceMax);
        searchRequest.setNombrePieces(nombrePieces);
        searchRequest.setQuartier(quartier);
        searchRequest.setVille(ville);
        if (latitude != null) searchRequest.setLatitude(java.math.BigDecimal.valueOf(latitude));
        if (longitude != null) searchRequest.setLongitude(java.math.BigDecimal.valueOf(longitude));
        searchRequest.setRayon(rayon);
        searchRequest.setSortBy(sortBy);
        searchRequest.setSortOrder(sortOrder);
        searchRequest.setPage(page);
        searchRequest.setSize(size);

        PageResponse<LogementResponse> response = logementService.getAllLogements(searchRequest);

        ApiResponse<PageResponse<LogementResponse>> apiResponse = ApiResponse.success(
            "Logements récupérés avec succès", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Récupérer un logement par son ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Détail d'un logement", description = "Récupérer les détails d'un logement (incrémente les vues)")
    public ResponseEntity<ApiResponse<LogementResponse>> getLogementById(
            @Parameter(description = "ID du logement") @PathVariable Long id) {

        logger.debug("Récupération du logement: {}", id);

        LogementResponse response = logementService.getLogementById(id);

        ApiResponse<LogementResponse> apiResponse = ApiResponse.success(
            "Logement récupéré avec succès", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Créer un nouveau logement (propriétaires uniquement)
     */
    @PostMapping
    @PreAuthorize("hasAuthority('PROPRIETAIRE')")
    @Operation(summary = "Créer un logement", description = "Créer un nouveau logement (propriétaires uniquement)")
    public ResponseEntity<ApiResponse<LogementResponse>> createLogement(
            @Valid @RequestBody LogementRequest request) {

        logger.info("Création d'un nouveau logement");

        LogementResponse response = logementService.createLogement(request);

        ApiResponse<LogementResponse> apiResponse = ApiResponse.success(
            "Logement créé avec succès", response
        );

        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    /**
     * Mettre à jour un logement
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PROPRIETAIRE')")
    @Operation(summary = "Modifier un logement", description = "Mettre à jour les informations d'un logement")
    public ResponseEntity<ApiResponse<LogementResponse>> updateLogement(
            @Parameter(description = "ID du logement") @PathVariable Long id,
            @Valid @RequestBody LogementRequest request) {

        logger.info("Mise à jour du logement: {}", id);

        LogementResponse response = logementService.updateLogement(id, request);

        ApiResponse<LogementResponse> apiResponse = ApiResponse.success(
            "Logement mis à jour avec succès", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Supprimer un logement
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PROPRIETAIRE')")
    @Operation(summary = "Supprimer un logement", description = "Supprimer un logement définitivement")
    public ResponseEntity<ApiResponse<Object>> deleteLogement(
            @Parameter(description = "ID du logement") @PathVariable Long id) {

        logger.info("Suppression du logement: {}", id);

        logementService.deleteLogement(id);

        ApiResponse<Object> apiResponse = ApiResponse.success(
            "Logement supprimé avec succès", null
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Activer/désactiver un logement
     */
    @PatchMapping("/{id}/toggle-status")
    @PreAuthorize("hasAuthority('PROPRIETAIRE')")
    @Operation(summary = "Activer/désactiver", description = "Changer le statut actif d'un logement")
    public ResponseEntity<ApiResponse<LogementResponse>> toggleLogementStatus(
            @Parameter(description = "ID du logement") @PathVariable Long id) {

        logger.info("Changement du statut du logement: {}", id);

        LogementResponse response = logementService.toggleLogementStatus(id);

        ApiResponse<LogementResponse> apiResponse = ApiResponse.success(
            "Statut du logement modifié avec succès", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Récupérer les logements d'un propriétaire
     */
    @GetMapping("/mes-logements")
    @PreAuthorize("hasAuthority('PROPRIETAIRE')")
    @Operation(summary = "Mes logements", description = "Récupérer tous les logements du propriétaire connecté")
    public ResponseEntity<ApiResponse<PageResponse<LogementResponse>>> getMyLogements(
            @Parameter(description = "Page") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de page") @RequestParam(defaultValue = "20") int size) {

        logger.debug("Récupération des logements du propriétaire - page: {}, size: {}", page, size);

        PageResponse<LogementResponse> response = logementService.getLogementsByProprietaire(page, size);

        ApiResponse<PageResponse<LogementResponse>> apiResponse = ApiResponse.success(
            "Vos logements récupérés avec succès", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Récupérer les logements les plus vus
     */
    @GetMapping("/populaires")
    @Operation(summary = "Logements populaires", description = "Récupérer les logements les plus vus")
    public ResponseEntity<ApiResponse<PageResponse<LogementResponse>>> getMostViewedLogements(
            @Parameter(description = "Page") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de page") @RequestParam(defaultValue = "10") int size) {

        logger.debug("Récupération des logements populaires - page: {}, size: {}", page, size);

        PageResponse<LogementResponse> response = logementService.getMostViewedLogements(page, size);

        ApiResponse<PageResponse<LogementResponse>> apiResponse = ApiResponse.success(
            "Logements populaires récupérés avec succès", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Récupérer les logements récents
     */
    @GetMapping("/recents")
    @Operation(summary = "Logements récents", description = "Récupérer les logements publiés récemment")
    public ResponseEntity<ApiResponse<PageResponse<LogementResponse>>> getRecentLogements(
            @Parameter(description = "Page") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de page") @RequestParam(defaultValue = "10") int size) {

        logger.debug("Récupération des logements récents - page: {}, size: {}", page, size);

        PageResponse<LogementResponse> response = logementService.getRecentLogements(page, size);

        ApiResponse<PageResponse<LogementResponse>> apiResponse = ApiResponse.success(
            "Logements récents récupérés avec succès", response
        );

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Récupérer les logements premium
     */
    @GetMapping("/premium")
    @Operation(summary = "Logements premium", description = "Récupérer les logements avec forfait premium")
    public ResponseEntity<ApiResponse<PageResponse<LogementResponse>>> getPremiumLogements(
            @Parameter(description = "Page") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de page") @RequestParam(defaultValue = "10") int size) {

        logger.debug("Récupération des logements premium - page: {}, size: {}", page, size);

        PageResponse<LogementResponse> response = logementService.getPremiumLogements(page, size);

        ApiResponse<PageResponse<LogementResponse>> apiResponse = ApiResponse.success(
            "Logements premium récupérés avec succès", response
        );

        return ResponseEntity.ok(apiResponse);
    }
}
