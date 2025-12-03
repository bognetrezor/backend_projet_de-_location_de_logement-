package cm.monlogement.backend.service;

import cm.monlogement.backend.dto.reservation.ReservationRequest;
import cm.monlogement.backend.dto.reservation.ReservationResponse;
import cm.monlogement.backend.dto.common.PageResponse;
import cm.monlogement.backend.entity.*;
import cm.monlogement.backend.exception.BadRequestException;
import cm.monlogement.backend.exception.ResourceNotFoundException;
import cm.monlogement.backend.exception.UnauthorizedException;
import cm.monlogement.backend.repository.ReservationAchatRepository;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service pour la gestion des réservations
 */
@Service
@Transactional
public class ReservationService {

    private static final Logger logger = LoggerFactory.getLogger(ReservationService.class);

    @Autowired
    private ReservationAchatRepository reservationRepository;

    @Autowired
    private LogementRepository logementRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private PaiementService paiementService;

    /**
     * Créer une nouvelle réservation
     */
    public ReservationResponse createReservation(ReservationRequest request) {
        User currentUser = authService.getCurrentUser();
        
        logger.info("Création d'une réservation par l'utilisateur: {}", currentUser.getEmail());

        // Récupérer le logement
        Logement logement = logementRepository.findById(request.getLogementId())
            .orElseThrow(() -> new ResourceNotFoundException("Logement", "id", request.getLogementId()));

        // Vérifications business
        validateReservationRequest(logement, request, currentUser);

        // Créer la réservation
        ReservationAchat reservation = new ReservationAchat();
        reservation.setNomComplet(request.getNomComplet());
        reservation.setNumeroPaiement(request.getNumeroPaiement());
        reservation.setTelephone(request.getTelephone());
        reservation.setDateReservation(request.getDateReservation());
        reservation.setDateReservationSouhaitee(request.getDateReservationSouhaitee());
        reservation.setDateDebutLocation(request.getDateDebutLocation());
        reservation.setDateFinLocation(request.getDateFinLocation());
        reservation.setDureeEnMois(request.getDureeEnMois());
        reservation.setModePaiement(request.getModePaiement());
        reservation.setMessageProprietaire(request.getMessageProprietaire());
        reservation.setAccepteReservation(request.getAccepteReservation());
        reservation.setAcheteur(currentUser);
        reservation.setLogement(logement);

        // Calculer le montant total
        BigDecimal montantTotal = logement.getPrix().multiply(BigDecimal.valueOf(request.getDureeEnMois()));
        reservation.setMontantTotal(montantTotal);

        reservation = reservationRepository.save(reservation);

        logger.info("Réservation créée avec succès: {} pour le logement {}", 
                   reservation.getId(), logement.getId());

        return convertToResponse(reservation);
    }

    /**
     * Récupérer toutes les réservations de l'utilisateur connecté
     */
    public PageResponse<ReservationResponse> getMyReservations(int page, int size) {
        User currentUser = authService.getCurrentUser();
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateCreation"));
        Page<ReservationAchat> reservations = reservationRepository.findByAcheteur(currentUser, pageable);

        List<ReservationResponse> content = reservations.getContent().stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());

        return new PageResponse<>(
            content,
            reservations.getNumber(),
            reservations.getSize(),
            reservations.getTotalElements(),
            reservations.getTotalPages()
        );
    }

    /**
     * Récupérer les réservations reçues par un propriétaire
     */
    public PageResponse<ReservationResponse> getReservationsReceived(int page, int size) {
        User currentUser = authService.getCurrentUser();
        
        // Vérifier que l'utilisateur est un propriétaire
        if (currentUser.getType() != TypeUtilisateur.PROPRIETAIRE) {
            throw new UnauthorizedException("Seuls les propriétaires peuvent voir leurs réservations reçues");
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateCreation"));
        Page<ReservationAchat> reservations = reservationRepository.findByProprietaire(currentUser, pageable);

        List<ReservationResponse> content = reservations.getContent().stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());

        return new PageResponse<>(
            content,
            reservations.getNumber(),
            reservations.getSize(),
            reservations.getTotalElements(),
            reservations.getTotalPages()
        );
    }

    /**
     * Récupérer une réservation par son ID
     */
    public ReservationResponse getReservationById(Long id) {
        User currentUser = authService.getCurrentUser();
        
        ReservationAchat reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Réservation", "id", id));

        // Vérifier les autorisations
        if (!canAccessReservation(reservation, currentUser)) {
            throw new UnauthorizedException("Vous n'êtes pas autorisé à voir cette réservation");
        }

        return convertToResponse(reservation);
    }

    /**
     * Valider une réservation par le propriétaire
     */
    public ReservationResponse validateReservation(Long id, String commentaire) {
        User currentUser = authService.getCurrentUser();
        
        ReservationAchat reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Réservation", "id", id));

        // Vérifier que l'utilisateur est le propriétaire du logement
        if (!reservation.getLogement().getProprietaire().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("Vous n'êtes pas autorisé à valider cette réservation");
        }

        // Vérifier que la réservation est en attente
        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new BadRequestException("Cette réservation ne peut plus être validée");
        }

        // Valider la réservation
        reservation.validerParProprietaire(commentaire);
        reservation = reservationRepository.save(reservation);

        logger.info("Réservation {} validée par le propriétaire {}", id, currentUser.getEmail());

        return convertToResponse(reservation);
    }

    /**
     * Refuser une réservation par le propriétaire
     */
    public ReservationResponse refuseReservation(Long id, String motif) {
        User currentUser = authService.getCurrentUser();
        
        ReservationAchat reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Réservation", "id", id));

        // Vérifier que l'utilisateur est le propriétaire du logement
        if (!reservation.getLogement().getProprietaire().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("Vous n'êtes pas autorisé à refuser cette réservation");
        }

        // Vérifier que la réservation est en attente
        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new BadRequestException("Cette réservation ne peut plus être refusée");
        }

        // Refuser la réservation
        reservation.refuserParProprietaire(motif);
        reservation = reservationRepository.save(reservation);

        logger.info("Réservation {} refusée par le propriétaire {}", id, currentUser.getEmail());

        return convertToResponse(reservation);
    }

    /**
     * Annuler une réservation par l'acheteur
     */
    public ReservationResponse cancelReservation(Long id) {
        User currentUser = authService.getCurrentUser();
        
        ReservationAchat reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Réservation", "id", id));

        // Vérifier que l'utilisateur est l'acheteur
        if (!reservation.getAcheteur().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("Vous n'êtes pas autorisé à annuler cette réservation");
        }

        // Vérifier que la réservation peut être annulée
        if (reservation.getStatut() == StatutReservation.TERMINEE) {
            throw new BadRequestException("Cette réservation est terminée et ne peut pas être annulée");
        }

        reservation.setStatut(StatutReservation.ANNULE);
        reservation = reservationRepository.save(reservation);

        logger.info("Réservation {} annulée par l'acheteur {}", id, currentUser.getEmail());

        return convertToResponse(reservation);
    }

    /**
     * Récupérer les réservations en attente pour un propriétaire
     */
    public List<ReservationResponse> getPendingReservations() {
        User currentUser = authService.getCurrentUser();
        
        if (currentUser.getType() != TypeUtilisateur.PROPRIETAIRE) {
            throw new UnauthorizedException("Seuls les propriétaires peuvent voir leurs réservations en attente");
        }

        List<ReservationAchat> reservations = reservationRepository
            .findPendingForProprietaire(currentUser, StatutReservation.EN_ATTENTE);

        return reservations.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }

    // Méthodes utilitaires privées

    private void validateReservationRequest(Logement logement, ReservationRequest request, User user) {
        // Vérifier que le logement est disponible
        if (!logement.getDisponible() || !logement.getActif()) {
            throw new BadRequestException("Ce logement n'est pas disponible");
        }

        // Vérifier que l'utilisateur n'est pas le propriétaire
        if (logement.getProprietaire().getId().equals(user.getId())) {
            throw new BadRequestException("Vous ne pouvez pas réserver votre propre logement");
        }

        // Vérifier que le logement n'est pas expiré
        if (logement.isExpire()) {
            throw new BadRequestException("Ce logement a expiré");
        }

        // Valider les dates si fournies
        if (request.getDateDebutLocation() != null && request.getDateFinLocation() != null) {
            if (request.getDateFinLocation().isBefore(request.getDateDebutLocation())) {
                throw new BadRequestException("La date de fin doit être après la date de début");
            }
        }

        // Vérifier qu'il n'y a pas déjà une réservation active pour ce logement
        List<ReservationAchat> existingReservations = reservationRepository
            .findByLogementAndStatut(logement, StatutReservation.CONFIRME);
        
        if (!existingReservations.isEmpty()) {
            throw new BadRequestException("Ce logement a déjà une réservation confirmée");
        }
    }

    private boolean canAccessReservation(ReservationAchat reservation, User user) {
        return reservation.getAcheteur().getId().equals(user.getId()) ||
               reservation.getLogement().getProprietaire().getId().equals(user.getId());
    }

    /**
     * Convertir une ReservationAchat en ReservationResponse
     */
    private ReservationResponse convertToResponse(ReservationAchat reservation) {
        ReservationResponse response = new ReservationResponse();
        
        // Informations de base
        response.setId(reservation.getId());
        response.setCodeReservation(reservation.getCodeReservation());
        response.setNomComplet(reservation.getNomComplet());
        response.setNumeroPaiement(reservation.getNumeroPaiement());
        response.setTelephone(reservation.getTelephone());
        response.setDateReservation(reservation.getDateReservation());
        response.setDateReservationSouhaitee(reservation.getDateReservationSouhaitee());
        response.setDateDebutLocation(reservation.getDateDebutLocation());
        response.setDateFinLocation(reservation.getDateFinLocation());
        response.setDureeEnMois(reservation.getDureeEnMois());
        response.setModePaiement(reservation.getModePaiement());
        response.setMontantTotal(reservation.getMontantTotal());
        response.setMessageProprietaire(reservation.getMessageProprietaire());
        response.setAccepteReservation(reservation.getAccepteReservation());
        response.setStatut(reservation.getStatut());
        response.setValideeParProprietaire(reservation.getValideeParProprietaire());
        response.setDateValidationProprietaire(reservation.getDateValidationProprietaire());
        response.setCommentaireProprietaire(reservation.getCommentaireProprietaire());
        response.setDateCreation(reservation.getDateCreation());
        response.setDateModification(reservation.getDateModification());
        
        // Informations acheteur
        User acheteur = reservation.getAcheteur();
        response.setAcheteurId(acheteur.getId());
        response.setAcheteurNom(acheteur.getNom());
        response.setAcheteurPrenom(acheteur.getPrenom());
        response.setAcheteurEmail(acheteur.getEmail());
        
        // Informations logement
        Logement logement = reservation.getLogement();
        response.setLogementId(logement.getId());
        response.setLogementTitre(logement.getTitre());
        response.setLogementQuartier(logement.getQuartier());
        response.setLogementVille(logement.getVille());
        response.setLogementPrix(logement.getPrix());
        
        ImageLogement imagePrincipale = logement.getImagePrincipale();
        if (imagePrincipale != null) {
            response.setLogementImagePrincipale(imagePrincipale.getUrl());
        }
        
        // Informations propriétaire
        User proprietaire = logement.getProprietaire();
        response.setProprietaireId(proprietaire.getId());
        response.setProprietaireNom(proprietaire.getNom());
        response.setProprietairePrenom(proprietaire.getPrenom());
        response.setProprietaireTelephone(proprietaire.getTelephone());
        
        // Informations paiement
        PaiementSimule paiement = reservation.getPaiement();
        if (paiement != null) {
            response.setPaiementId(paiement.getId());
            response.setStatutPaiement(paiement.getStatut());
            response.setCodeTransaction(paiement.getCodeTransaction());
            response.setMessageStatutPaiement(paiement.getMessageStatut());
        }

        return response;
    }
}
