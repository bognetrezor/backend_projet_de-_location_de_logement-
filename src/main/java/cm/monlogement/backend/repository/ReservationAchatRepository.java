package cm.monlogement.backend.repository;

import cm.monlogement.backend.entity.ReservationAchat;
import cm.monlogement.backend.entity.StatutReservation;
import cm.monlogement.backend.entity.User;
import cm.monlogement.backend.entity.Logement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository pour la gestion des réservations d'achat
 */
@Repository
public interface ReservationAchatRepository extends JpaRepository<ReservationAchat, Long> {
    
    // Recherche par acheteur
    List<ReservationAchat> findByAcheteur(User acheteur);
    Page<ReservationAchat> findByAcheteur(User acheteur, Pageable pageable);
    
    // Recherche par logement
    List<ReservationAchat> findByLogement(Logement logement);
    Page<ReservationAchat> findByLogement(Logement logement, Pageable pageable);
    
    // Recherche par propriétaire (via logement)
    @Query("SELECT r FROM ReservationAchat r WHERE r.logement.proprietaire = :proprietaire")
    List<ReservationAchat> findByProprietaire(@Param("proprietaire") User proprietaire);
    
    @Query("SELECT r FROM ReservationAchat r WHERE r.logement.proprietaire = :proprietaire")
    Page<ReservationAchat> findByProprietaire(@Param("proprietaire") User proprietaire, Pageable pageable);
    
    // Recherche par statut
    List<ReservationAchat> findByStatut(StatutReservation statut);
    Page<ReservationAchat> findByStatut(StatutReservation statut, Pageable pageable);
    
    // Réservations en attente
    List<ReservationAchat> findByStatutOrderByDateCreationDesc(StatutReservation statut);
    
    // Réservations en attente pour un propriétaire
    @Query("SELECT r FROM ReservationAchat r WHERE " +
           "r.logement.proprietaire = :proprietaire AND r.statut = :statut " +
           "ORDER BY r.dateCreation DESC")
    List<ReservationAchat> findPendingForProprietaire(@Param("proprietaire") User proprietaire,
                                                      @Param("statut") StatutReservation statut);
    
    // Réservations confirmées avec dates de location
    @Query("SELECT r FROM ReservationAchat r WHERE " +
           "r.statut = 'CONFIRME' AND " +
           "r.dateDebutLocation <= :date AND r.dateFinLocation >= :date")
    List<ReservationAchat> findActiveLocationsAt(@Param("date") LocalDateTime date);
    
    // Réservations par période de création
    @Query("SELECT r FROM ReservationAchat r WHERE " +
           "r.dateCreation BETWEEN :startDate AND :endDate")
    List<ReservationAchat> findCreatedBetween(@Param("startDate") LocalDateTime startDate,
                                            @Param("endDate") LocalDateTime endDate);
    
    // Réservations par période de début de location
    @Query("SELECT r FROM ReservationAchat r WHERE " +
           "r.dateDebutLocation BETWEEN :startDate AND :endDate AND " +
           "r.statut = 'CONFIRME'")
    List<ReservationAchat> findLocationStartingBetween(@Param("startDate") LocalDateTime startDate,
                                                      @Param("endDate") LocalDateTime endDate);
    
    // Réservations se terminant bientôt
    @Query("SELECT r FROM ReservationAchat r WHERE " +
           "r.dateFinLocation BETWEEN :now AND :futureDate AND " +
           "r.statut = 'CONFIRME'")
    List<ReservationAchat> findEndingSoon(@Param("now") LocalDateTime now,
                                         @Param("futureDate") LocalDateTime futureDate);
    
    // Statistiques financières par propriétaire
    @Query("SELECT SUM(r.montantTotal) FROM ReservationAchat r WHERE " +
           "r.logement.proprietaire = :proprietaire AND " +
           "r.statut = 'CONFIRME'")
    BigDecimal getTotalRevenueForProprietaire(@Param("proprietaire") User proprietaire);
    
    // Statistiques financières par période
    @Query("SELECT SUM(r.montantTotal) FROM ReservationAchat r WHERE " +
           "r.logement.proprietaire = :proprietaire AND " +
           "r.statut = 'CONFIRME' AND " +
           "r.dateCreation BETWEEN :startDate AND :endDate")
    BigDecimal getRevenueForProprietaireBetween(@Param("proprietaire") User proprietaire,
                                               @Param("startDate") LocalDateTime startDate,
                                               @Param("endDate") LocalDateTime endDate);
    
    // Compter les réservations par statut
    long countByStatut(StatutReservation statut);
    
    // Compter les réservations pour un propriétaire
    @Query("SELECT COUNT(r) FROM ReservationAchat r WHERE r.logement.proprietaire = :proprietaire")
    long countByProprietaire(@Param("proprietaire") User proprietaire);
    
    // Compter les réservations confirmées pour un logement
    long countByLogementAndStatut(Logement logement, StatutReservation statut);
    
    // Alias pour compatibilité
    default List<ReservationAchat> findByLogementAndStatut(Logement logement, StatutReservation statut) {
        return findByLogement(logement).stream()
            .filter(r -> r.getStatut() == statut)
            .toList();
    }
    
    // Réservations par numéro de téléphone
    List<ReservationAchat> findByTelephone(String telephone);
    
    // Réservations par numéro de paiement
    List<ReservationAchat> findByNumeroPaiement(String numeroPaiement);
    
    // Dashboard propriétaire - réservations récentes
    @Query("SELECT r FROM ReservationAchat r WHERE " +
           "r.logement.proprietaire = :proprietaire " +
           "ORDER BY r.dateCreation DESC")
    List<ReservationAchat> findRecentForProprietaire(@Param("proprietaire") User proprietaire,
                                                    Pageable pageable);
    
    // Recherche par nom complet (approximative)
    @Query("SELECT r FROM ReservationAchat r WHERE " +
           "LOWER(r.nomComplet) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<ReservationAchat> findByNomCompletContaining(@Param("name") String name);
    
    // Réservations avec paiement réussi
    @Query("SELECT r FROM ReservationAchat r JOIN r.paiement p WHERE " +
           "p.statut = 'SUCCESS'")
    List<ReservationAchat> findWithSuccessfulPayment();
    
    // Statistiques mensuelles pour propriétaire
    @Query("SELECT EXTRACT(MONTH FROM r.dateCreation), COUNT(r), SUM(r.montantTotal) " +
           "FROM ReservationAchat r WHERE " +
           "r.logement.proprietaire = :proprietaire AND " +
           "EXTRACT(YEAR FROM r.dateCreation) = :year AND " +
           "r.statut = 'CONFIRME' " +
           "GROUP BY EXTRACT(MONTH FROM r.dateCreation) " +
           "ORDER BY EXTRACT(MONTH FROM r.dateCreation)")
    List<Object[]> getMonthlyStatsForProprietaire(@Param("proprietaire") User proprietaire,
                                                 @Param("year") int year);
    
    // Logements les plus réservés
    @Query("SELECT r.logement, COUNT(r) FROM ReservationAchat r WHERE " +
           "r.statut = 'CONFIRME' " +
           "GROUP BY r.logement " +
           "ORDER BY COUNT(r) DESC")
    List<Object[]> getMostReservedLogements(Pageable pageable);
}
