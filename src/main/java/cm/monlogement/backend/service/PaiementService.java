package cm.monlogement.backend.service;

import cm.monlogement.backend.dto.paiement.PaiementRequest;
import cm.monlogement.backend.dto.paiement.PaiementResponse;
import cm.monlogement.backend.entity.*;
import cm.monlogement.backend.exception.BadRequestException;
import cm.monlogement.backend.exception.ResourceNotFoundException;
import cm.monlogement.backend.repository.PaiementSimuleRepository;
import cm.monlogement.backend.repository.ReservationAchatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Random;
import java.util.concurrent.CompletableFuture;

/**
 * Service pour la simulation des paiements Mobile Money
 */
@Service
@Transactional
public class PaiementService {

    private static final Logger logger = LoggerFactory.getLogger(PaiementService.class);

    @Autowired
    private PaiementSimuleRepository paiementRepository;

    @Autowired
    private ReservationAchatRepository reservationRepository;

    @Autowired
    private AuthService authService;

    @Value("${app.paiement.simulation:true}")
    private boolean simulationMode;

    @Value("${app.paiement.success-rate:0.9}")
    private double successRate;

    @Value("${app.paiement.delay-simulation:2000}")
    private int delaySimulation;

    private final Random random = new Random();

    /**
     * Simuler un paiement Mobile Money
     */
    public PaiementResponse simulerPaiement(PaiementRequest request) {
        logger.info("Simulation de paiement pour la réservation: {}", request.getReservationId());

        // Récupérer la réservation
        ReservationAchat reservation = reservationRepository.findById(request.getReservationId())
            .orElseThrow(() -> new ResourceNotFoundException("Réservation", "id", request.getReservationId()));

        // Vérifier que l'utilisateur connecté est l'acheteur
        User currentUser = authService.getCurrentUser();
        if (!reservation.getAcheteur().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Vous n'êtes pas autorisé à payer pour cette réservation");
        }

        // Vérifier qu'il n'y a pas déjà un paiement pour cette réservation
        if (reservation.getPaiement() != null) {
            throw new BadRequestException("Un paiement existe déjà pour cette réservation");
        }

        // Vérifier que les montants correspondent
        if (request.getMontant().compareTo(reservation.getMontantTotal()) != 0) {
            throw new BadRequestException("Le montant du paiement ne correspond pas au montant de la réservation");
        }

        // Créer le paiement simulé
        PaiementSimule paiement = new PaiementSimule();
        paiement.setNumeroPaiement(request.getNumeroPaiement());
        paiement.setOperateur(request.getOperateur());
        paiement.setMontant(request.getMontant());
        paiement.setReservation(reservation);
        paiement.setSimulationMode(simulationMode);

        // Déterminer le résultat de la simulation selon les règles
        SimulationResult result = determineSimulationResult(request.getNumeroPaiement());
        paiement.setDelaiSimulation(result.delai);

        paiement = paiementRepository.save(paiement);

        // Lier le paiement à la réservation
        reservation.setPaiement(paiement);
        reservationRepository.save(reservation);

        // Traiter le paiement de manière asynchrone
        final Long paiementId = paiement.getId();
        CompletableFuture.runAsync(() -> processPaiementAsynchrone(paiementId, result));

        logger.info("Paiement simulé créé: {} pour la réservation: {}", 
                   paiement.getId(), reservation.getId());

        return convertToResponse(paiement);
    }

    /**
     * Vérifier le statut d'un paiement
     */
    public PaiementResponse getStatutPaiement(Long paiementId) {
        PaiementSimule paiement = paiementRepository.findById(paiementId)
            .orElseThrow(() -> new ResourceNotFoundException("Paiement", "id", paiementId));

        // Vérifier que l'utilisateur connecté peut accéder à ce paiement
        User currentUser = authService.getCurrentUser();
        if (!canAccessPaiement(paiement, currentUser)) {
            throw new BadRequestException("Vous n'êtes pas autorisé à voir ce paiement");
        }

        return convertToResponse(paiement);
    }

    /**
     * Traiter le paiement de manière asynchrone
     */
    private void processPaiementAsynchrone(Long paiementId, SimulationResult result) {
        try {
            // Simuler le délai de traitement
            Thread.sleep(result.delai);

            // Récupérer le paiement et mettre à jour son statut
            PaiementSimule paiement = paiementRepository.findById(paiementId).orElse(null);
            if (paiement == null) {
                logger.error("Paiement {} non trouvé lors du traitement asynchrone", paiementId);
                return;
            }

            if (result.success) {
                paiement.marquerCommeSucces();
                logger.info("Paiement {} traité avec succès", paiementId);
                
                // Mettre à jour le statut de la réservation
                ReservationAchat reservation = paiement.getReservation();
                if (reservation.getStatut() == StatutReservation.EN_ATTENTE) {
                    reservation.setStatut(StatutReservation.CONFIRME);
                    reservationRepository.save(reservation);
                    logger.info("Réservation {} confirmée suite au paiement réussi", reservation.getId());
                }
            } else {
                paiement.marquerCommeEchec(result.motifEchec);
                logger.info("Paiement {} échoué: {}", paiementId, result.motifEchec);
            }

            paiementRepository.save(paiement);

        } catch (InterruptedException e) {
            logger.error("Interruption lors du traitement du paiement {}", paiementId, e);
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            logger.error("Erreur lors du traitement du paiement {}", paiementId, e);
        }
    }

    /**
     * Déterminer le résultat de la simulation selon les règles prédéfinies
     */
    private SimulationResult determineSimulationResult(String numeroPaiement) {
        SimulationResult result = new SimulationResult();

        // Règles de simulation basées sur les derniers chiffres du numéro
        String lastTwoDigits = numeroPaiement.length() >= 2 ? 
            numeroPaiement.substring(numeroPaiement.length() - 2) : numeroPaiement;

        switch (lastTwoDigits) {
            case "00":
                // Succès garanti
                result.success = true;
                result.delai = delaySimulation;
                break;
                
            case "99":
                // Échec garanti
                result.success = false;
                result.motifEchec = "Solde insuffisant";
                result.delai = delaySimulation;
                break;
                
            case "77":
                // Délai prolongé mais succès
                result.success = true;
                result.delai = delaySimulation * 3; // 5 secondes
                break;
                
            case "88":
                // Échec technique
                result.success = false;
                result.motifEchec = "Erreur technique de l'opérateur";
                result.delai = delaySimulation;
                break;
                
            case "55":
                // Numéro invalide
                result.success = false;
                result.motifEchec = "Numéro de téléphone invalide";
                result.delai = 1000; // Rapide
                break;
                
            default:
                // Succès aléatoire selon le taux configuré
                result.success = random.nextDouble() < successRate;
                result.delai = delaySimulation + random.nextInt(2000); // Variation de délai
                
                if (!result.success) {
                    String[] motifsEchec = {
                        "Solde insuffisant",
                        "Code PIN incorrect",
                        "Transaction refusée par l'opérateur",
                        "Limite quotidienne atteinte"
                    };
                    result.motifEchec = motifsEchec[random.nextInt(motifsEchec.length)];
                }
                break;
        }

        return result;
    }

    /**
     * Vérifier si un utilisateur peut accéder aux informations d'un paiement
     */
    private boolean canAccessPaiement(PaiementSimule paiement, User user) {
        ReservationAchat reservation = paiement.getReservation();
        return reservation.getAcheteur().getId().equals(user.getId()) ||
               reservation.getLogement().getProprietaire().getId().equals(user.getId());
    }

    /**
     * Convertir un PaiementSimule en PaiementResponse
     */
    private PaiementResponse convertToResponse(PaiementSimule paiement) {
        PaiementResponse response = new PaiementResponse();
        
        response.setId(paiement.getId());
        response.setNumeroPaiement(paiement.getNumeroPaiement());
        response.setOperateur(paiement.getOperateur());
        response.setMontant(paiement.getMontant());
        response.setStatut(paiement.getStatut());
        response.setCodeTransaction(paiement.getCodeTransaction());
        response.setReferenceExterne(paiement.getReferenceExterne());
        response.setSimulationReussie(paiement.getSimulationReussie());
        response.setMotifEchec(paiement.getMotifEchec());
        response.setDelaiSimulation(paiement.getDelaiSimulation());
        response.setSimulationMode(paiement.getSimulationMode());
        response.setDateCreation(paiement.getDateCreation());
        response.setDateTraitement(paiement.getDateTraitement());
        response.setMessageStatut(paiement.getMessageStatut());
        
        // Informations de la réservation
        ReservationAchat reservation = paiement.getReservation();
        if (reservation != null) {
            response.setReservationId(reservation.getId());
            response.setCodeReservation(reservation.getCodeReservation());
        }

        return response;
    }

    /**
     * Classe interne pour le résultat de simulation
     */
    private static class SimulationResult {
        boolean success;
        String motifEchec;
        int delai;
    }
}
