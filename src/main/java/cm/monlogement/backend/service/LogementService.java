package cm.monlogement.backend.service;

import cm.monlogement.backend.dto.logement.*;
import cm.monlogement.backend.dto.common.PageResponse;
import cm.monlogement.backend.entity.*;
import cm.monlogement.backend.exception.BadRequestException;
import cm.monlogement.backend.exception.ResourceNotFoundException;
import cm.monlogement.backend.exception.UnauthorizedException;
import cm.monlogement.backend.repository.LogementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service pour la gestion des logements
 */
@Service
@Transactional
public class LogementService {

    private static final Logger logger = LoggerFactory.getLogger(LogementService.class);

    @Autowired
    private LogementRepository logementRepository;

    @Autowired
    private AuthService authService;

    /**
     * Créer un nouveau logement
     */
    public LogementResponse createLogement(LogementRequest request) {
        User currentUser = authService.getCurrentUser();
        
        logger.info("Création d'un logement par l'utilisateur: {}", currentUser.getEmail());

        // Vérifier si l'utilisateur est un propriétaire
        if (currentUser.getType() != TypeUtilisateur.PROPRIETAIRE) {
            throw new UnauthorizedException("Seuls les propriétaires peuvent créer des logements");
        }

        // Vérifier les limites du forfait gratuit
        if (currentUser.getForfait() == TypeForfait.GRATUIT) {
            long nombreLogements = logementRepository.countByProprietaire(currentUser);
            if (nombreLogements >= 1) {
                throw new BadRequestException("Limite atteinte pour le forfait gratuit (1 logement maximum). Passez au forfait premium.");
            }
        }

        // Créer le logement
        Logement logement = new Logement();
        logement.setTitre(request.getTitre());
        logement.setDescription(request.getDescription());
        logement.setType(request.getType());
        logement.setPrix(request.getPrix());
        logement.setSurface(request.getSurface());
        logement.setNombrePieces(request.getNombrePieces());
        logement.setQuartier(request.getQuartier());
        logement.setSousQuartier(request.getSousQuartier());
        logement.setVille(request.getVille());
        logement.setLatitude(request.getLatitude());
        logement.setLongitude(request.getLongitude());
        logement.setProprietaire(currentUser);
        logement.setForfait(currentUser.getForfait());

        // Définir la date d'expiration selon le forfait
        if (currentUser.getForfait() == TypeForfait.GRATUIT) {
            logement.setDateExpiration(LocalDateTime.now().plusDays(30));
        }
        // Les logements premium n'expirent pas

        logement = logementRepository.save(logement);

        logger.info("Logement créé avec succès: {}", logement.getId());

        return convertToResponse(logement);
    }

    /**
     * Récupérer un logement par son ID (avec incrémentation des vues)
     */
    @Transactional
    public LogementResponse getLogementById(Long id) {
        Logement logement = logementRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Logement", "id", id));

        // Incrémenter les vues
        logementRepository.incrementVues(id);
        logement.incrementerVues(); // Mettre à jour l'objet en mémoire

        logger.debug("Logement {} consulté, vues: {}", id, logement.getVues());

        return convertToResponse(logement);
    }

    /**
     * Récupérer tous les logements avec pagination et filtres
     */
    public PageResponse<LogementResponse> getAllLogements(LogementSearchRequest searchRequest) {
        Pageable pageable = createPageable(searchRequest);

        Page<Logement> logements;

        // Appliquer les filtres selon les critères
        if (hasSearchCriteria(searchRequest)) {
            logements = searchWithFilters(searchRequest, pageable);
        } else {
            // Par défaut, récupérer tous les logements actifs et disponibles
            logements = logementRepository.findByActifTrueAndDisponibleTrue(pageable);
        }

        List<LogementResponse> content = logements.getContent().stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());

        return new PageResponse<>(
            content,
            logements.getNumber(),
            logements.getSize(),
            logements.getTotalElements(),
            logements.getTotalPages()
        );
    }

    /**
     * Rechercher des logements avec filtres
     */
    private Page<Logement> searchWithFilters(LogementSearchRequest request, Pageable pageable) {
        // Si recherche géographique
        if (request.hasLocationFilter()) {
            return logementRepository.findWithinRadius(
                request.getLatitude(),
                request.getLongitude(),
                request.getRayon(),
                pageable
            );
        }
        
        // Si recherche textuelle
        if (request.getSearch() != null && !request.getSearch().trim().isEmpty()) {
            return logementRepository.findBySearchText(request.getSearch().trim(), pageable);
        }
        
        // Si filtres multiples
        return logementRepository.findWithFilters(
            request.getType(),
            request.getPrixMin(),
            request.getPrixMax(),
            request.getSurfaceMin(),
            request.getSurfaceMax(),
            request.getNombrePieces(),
            request.getQuartier(),
            pageable
        );
    }

    /**
     * Mettre à jour un logement
     */
    public LogementResponse updateLogement(Long id, LogementRequest request) {
        User currentUser = authService.getCurrentUser();
        
        Logement logement = logementRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Logement", "id", id));

        // Vérifier que l'utilisateur est le propriétaire
        if (!logement.getProprietaire().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("Vous n'êtes pas autorisé à modifier ce logement");
        }

        // Mettre à jour les champs
        logement.setTitre(request.getTitre());
        logement.setDescription(request.getDescription());
        logement.setType(request.getType());
        logement.setPrix(request.getPrix());
        logement.setSurface(request.getSurface());
        logement.setNombrePieces(request.getNombrePieces());
        logement.setQuartier(request.getQuartier());
        logement.setSousQuartier(request.getSousQuartier());
        logement.setVille(request.getVille());
        logement.setLatitude(request.getLatitude());
        logement.setLongitude(request.getLongitude());

        logement = logementRepository.save(logement);

        logger.info("Logement {} mis à jour par {}", id, currentUser.getEmail());

        return convertToResponse(logement);
    }

    /**
     * Supprimer un logement
     */
    public void deleteLogement(Long id) {
        User currentUser = authService.getCurrentUser();
        
        Logement logement = logementRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Logement", "id", id));

        // Vérifier que l'utilisateur est le propriétaire
        if (!logement.getProprietaire().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("Vous n'êtes pas autorisé à supprimer ce logement");
        }

        logementRepository.delete(logement);

        logger.info("Logement {} supprimé par {}", id, currentUser.getEmail());
    }

    /**
     * Récupérer les logements d'un propriétaire
     */
    public PageResponse<LogementResponse> getLogementsByProprietaire(int page, int size) {
        User currentUser = authService.getCurrentUser();
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "datePublication"));
        Page<Logement> logements = logementRepository.findByProprietaire(currentUser, pageable);

        List<LogementResponse> content = logements.getContent().stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());

        return new PageResponse<>(
            content,
            logements.getNumber(),
            logements.getSize(),
            logements.getTotalElements(),
            logements.getTotalPages()
        );
    }

    /**
     * Activer/désactiver un logement
     */
    public LogementResponse toggleLogementStatus(Long id) {
        User currentUser = authService.getCurrentUser();
        
        Logement logement = logementRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Logement", "id", id));

        if (!logement.getProprietaire().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("Vous n'êtes pas autorisé à modifier ce logement");
        }

        logement.setActif(!logement.getActif());
        logement = logementRepository.save(logement);

        logger.info("Statut du logement {} modifié: {}", id, logement.getActif() ? "activé" : "désactivé");

        return convertToResponse(logement);
    }

    /**
     * Récupérer les logements les plus vus
     */
    public PageResponse<LogementResponse> getMostViewedLogements(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "vues"));
        Page<Logement> logements = logementRepository.findByActifTrueAndDisponibleTrue(pageable);

        List<LogementResponse> content = logements.getContent().stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());

        return new PageResponse<>(
            content,
            logements.getNumber(),
            logements.getSize(),
            logements.getTotalElements(),
            logements.getTotalPages()
        );
    }

    /**
     * Récupérer les logements récents
     */
    public PageResponse<LogementResponse> getRecentLogements(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "datePublication"));
        Page<Logement> logements = logementRepository.findByActifTrueAndDisponibleTrue(pageable);

        List<LogementResponse> content = logements.getContent().stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());

        return new PageResponse<>(
            content,
            logements.getNumber(),
            logements.getSize(),
            logements.getTotalElements(),
            logements.getTotalPages()
        );
    }

    /**
     * Récupérer les logements premium
     */
    public PageResponse<LogementResponse> getPremiumLogements(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "datePublication"));
        Page<Logement> logements = logementRepository.findByForfaitAndActifTrueAndDisponibleTrue(
            TypeForfait.PREMIUM, pageable);

        List<LogementResponse> content = logements.getContent().stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());

        return new PageResponse<>(
            content,
            logements.getNumber(),
            logements.getSize(),
            logements.getTotalElements(),
            logements.getTotalPages()
        );
    }

    private Pageable createPageable(LogementSearchRequest request) {
        Sort sort = createSort(request.getSortBy(), request.getSortOrder());
        return PageRequest.of(request.getPage(), request.getSize(), sort);
    }

    private Sort createSort(String sortBy, String sortOrder) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortOrder) ? 
            Sort.Direction.DESC : Sort.Direction.ASC;

        return switch (sortBy.toLowerCase()) {
            case "prix" -> Sort.by(direction, "prix");
            case "vues" -> Sort.by(direction, "vues");
            case "surface" -> Sort.by(direction, "surface");
            default -> Sort.by(direction, "datePublication");
        };
    }

    private boolean hasSearchCriteria(LogementSearchRequest request) {
        return request.getSearch() != null ||
               request.getType() != null ||
               request.getPrixMin() != null ||
               request.getPrixMax() != null ||
               request.getSurfaceMin() != null ||
               request.getSurfaceMax() != null ||
               request.getNombrePieces() != null ||
               request.getQuartier() != null ||
               request.hasLocationFilter();
    }

    /**
     * Convertir un Logement en LogementResponse
     */
    private LogementResponse convertToResponse(Logement logement) {
        LogementResponse response = new LogementResponse();
        
        // Informations de base
        response.setId(logement.getId());
        response.setTitre(logement.getTitre());
        response.setDescription(logement.getDescription());
        response.setType(logement.getType());
        response.setPrix(logement.getPrix());
        response.setSurface(logement.getSurface());
        response.setNombrePieces(logement.getNombrePieces());
        response.setQuartier(logement.getQuartier());
        response.setSousQuartier(logement.getSousQuartier());
        response.setVille(logement.getVille());
        response.setLocalisation(logement.getLocalisation());
        response.setLatitude(logement.getLatitude());
        response.setLongitude(logement.getLongitude());
        response.setDisponible(logement.getDisponible());
        response.setActif(logement.getActif());
        response.setVues(logement.getVues());
        response.setForfait(logement.getForfait());
        response.setDatePublication(logement.getDatePublication());
        response.setDateModification(logement.getDateModification());
        response.setDateExpiration(logement.getDateExpiration());
        
        // Informations propriétaire
        User proprietaire = logement.getProprietaire();
        response.setProprietaireId(proprietaire.getId());
        response.setProprietaireNom(proprietaire.getNom());
        response.setProprietairePrenom(proprietaire.getPrenom());
        response.setProprietaireTelephone(proprietaire.getTelephone());
        
        // Images (à implémenter avec le service d'images)
        // TODO: Implémenter la conversion des images
        
        // Commodités (à implémenter avec le service des commodités)
        // TODO: Implémenter la conversion des commodités
        
        // Statistiques
        response.setIsExpire(logement.isExpire());
        response.setIsPremium(logement.isPremium());
        
        // Image principale
        ImageLogement imagePrincipale = logement.getImagePrincipale();
        if (imagePrincipale != null) {
            response.setImagePrincipale(imagePrincipale.getUrl());
        }

        return response;
    }
}
