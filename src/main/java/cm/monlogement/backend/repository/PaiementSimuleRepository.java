package cm.monlogement.backend.repository;

import cm.monlogement.backend.entity.PaiementSimule;
import cm.monlogement.backend.entity.StatutPaiement;
import cm.monlogement.backend.entity.ModePaiement;
import cm.monlogement.backend.entity.ReservationAchat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des paiements simulés
 */
@Repository
public interface PaiementSimuleRepository extends JpaRepository<PaiementSimule, Long> {
    
    // Recherche par numéro de paiement
    Optional<PaiementSimule> findByNumeroPaiement(String numeroPaiement);
    List<PaiementSimule> findByNumeroPaiementContaining(String numeroPaiement);
    
    // Recherche par code de transaction
    Optional<PaiementSimule> findByCodeTransaction(String codeTransaction);
    
    // Recherche par référence externe
    Optional<PaiementSimule> findByReferenceExterne(String referenceExterne);
    
    // Recherche par statut
    List<PaiementSimule> findByStatut(StatutPaiement statut);
    Page<PaiementSimule> findByStatut(StatutPaiement statut, Pageable pageable);
    
    // Recherche par opérateur
    List<PaiementSimule> findByOperateur(ModePaiement operateur);
    Page<PaiementSimule> findByOperateur(ModePaiement operateur, Pageable pageable);
    
    // Recherche par réservation
    Optional<PaiementSimule> findByReservation(ReservationAchat reservation);
    
    // Paiements en cours
    List<PaiementSimule> findByStatutOrderByDateCreationDesc(StatutPaiement statut);
    
    // Paiements par période
    @Query("SELECT p FROM PaiementSimule p WHERE " +
           "p.dateCreation BETWEEN :startDate AND :endDate")
    List<PaiementSimule> findCreatedBetween(@Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate);
    
    // Paiements traités dans une période
    @Query("SELECT p FROM PaiementSimule p WHERE " +
           "p.dateTraitement BETWEEN :startDate AND :endDate AND " +
           "p.dateTraitement IS NOT NULL")
    List<PaiementSimule> findProcessedBetween(@Param("startDate") LocalDateTime startDate,
                                            @Param("endDate") LocalDateTime endDate);
    
    // Paiements par montant
    List<PaiementSimule> findByMontantBetween(BigDecimal montantMin, BigDecimal montantMax);
    
    // Paiements réussis
    @Query("SELECT p FROM PaiementSimule p WHERE p.statut = 'SUCCESS' ORDER BY p.dateTraitement DESC")
    List<PaiementSimule> findSuccessfulPayments();
    
    // Paiements échoués
    @Query("SELECT p FROM PaiementSimule p WHERE p.statut = 'FAILED' ORDER BY p.dateTraitement DESC")
    List<PaiementSimule> findFailedPayments();
    
    // Paiements en simulation
    List<PaiementSimule> findBySimulationModeTrue();
    
    // Statistiques par opérateur
    @Query("SELECT p.operateur, COUNT(p), SUM(p.montant) FROM PaiementSimule p " +
           "WHERE p.statut = 'SUCCESS' " +
           "GROUP BY p.operateur")
    List<Object[]> getStatsByOperateur();
    
    // Statistiques par statut
    @Query("SELECT p.statut, COUNT(p) FROM PaiementSimule p GROUP BY p.statut")
    List<Object[]> getStatsByStatut();
    
    // Compter les paiements par statut
    long countByStatut(StatutPaiement statut);
    
    // Compter les paiements par opérateur
    long countByOperateur(ModePaiement operateur);
    
    // Total des montants par statut
    @Query("SELECT SUM(p.montant) FROM PaiementSimule p WHERE p.statut = :statut")
    BigDecimal getTotalAmountByStatut(@Param("statut") StatutPaiement statut);
    
    // Total des montants par opérateur
    @Query("SELECT SUM(p.montant) FROM PaiementSimule p WHERE " +
           "p.operateur = :operateur AND p.statut = 'SUCCESS'")
    BigDecimal getTotalAmountByOperateur(@Param("operateur") ModePaiement operateur);
    
    // Paiements avec délai de simulation
    List<PaiementSimule> findByDelaiSimulationIsNotNull();
    
    // Paiements récents pour dashboard
    @Query("SELECT p FROM PaiementSimule p ORDER BY p.dateCreation DESC")
    List<PaiementSimule> findRecentPayments(Pageable pageable);
    
    // Recherche multicritères
    @Query("SELECT p FROM PaiementSimule p WHERE " +
           "(:statut IS NULL OR p.statut = :statut) AND " +
           "(:operateur IS NULL OR p.operateur = :operateur) AND " +
           "(:simulationMode IS NULL OR p.simulationMode = :simulationMode) AND " +
           "(:startDate IS NULL OR p.dateCreation >= :startDate) AND " +
           "(:endDate IS NULL OR p.dateCreation <= :endDate)")
    Page<PaiementSimule> findWithCriteria(@Param("statut") StatutPaiement statut,
                                         @Param("operateur") ModePaiement operateur,
                                         @Param("simulationMode") Boolean simulationMode,
                                         @Param("startDate") LocalDateTime startDate,
                                         @Param("endDate") LocalDateTime endDate,
                                         Pageable pageable);
    
    // Taux de réussite global
    @Query("SELECT " +
           "(CAST(COUNT(CASE WHEN p.statut = 'SUCCESS' THEN 1 END) AS double) / COUNT(p)) * 100 " +
           "FROM PaiementSimule p")
    Double getGlobalSuccessRate();
    
    // Taux de réussite par opérateur
    @Query("SELECT p.operateur, " +
           "(CAST(COUNT(CASE WHEN p.statut = 'SUCCESS' THEN 1 END) AS double) / COUNT(p)) * 100 " +
           "FROM PaiementSimule p " +
           "GROUP BY p.operateur")
    List<Object[]> getSuccessRateByOperateur();
    
    // Paiements suspects (montants anormalement élevés)
    @Query("SELECT p FROM PaiementSimule p WHERE " +
           "p.montant > (SELECT AVG(p2.montant) * 5 FROM PaiementSimule p2)")
    List<PaiementSimule> findSuspiciousPayments();
    
    // Paiements traités avec succès
    @Query("SELECT p FROM PaiementSimule p WHERE " +
           "p.dateTraitement IS NOT NULL AND p.statut = 'SUCCESS'")
    List<PaiementSimule> findProcessedSuccessfulPayments();
    
    // Paiements récents (utilisant paramètre pour éviter les fonctions SQL natives)
    @Query("SELECT p FROM PaiementSimule p WHERE " +
           "p.dateCreation >= :dateLimit")
    List<PaiementSimule> findCreatedAfter(@Param("dateLimit") LocalDateTime dateLimit);
    
    // Paiements par période de temps (plus flexible)
    @Query("SELECT p FROM PaiementSimule p WHERE " +
           "p.dateCreation >= :startDate AND p.dateCreation <= :endDate")
    List<PaiementSimule> findInDateRange(@Param("startDate") LocalDateTime startDate,
                                        @Param("endDate") LocalDateTime endDate);
}
