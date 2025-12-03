package cm.monlogement.backend.repository;

import cm.monlogement.backend.entity.Logement;
import cm.monlogement.backend.entity.TypeLogement;
import cm.monlogement.backend.entity.TypeForfait;
import cm.monlogement.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des logements
 */
@Repository
public interface LogementRepository extends JpaRepository<Logement, Long> {
    
    // Recherche par propriétaire
    List<Logement> findByProprietaire(User proprietaire);
    Page<Logement> findByProprietaire(User proprietaire, Pageable pageable);
    
    // Logements actifs et disponibles
    List<Logement> findByActifTrueAndDisponibleTrue();
    Page<Logement> findByActifTrueAndDisponibleTrue(Pageable pageable);
    
    // Recherche par type
    Page<Logement> findByTypeAndActifTrueAndDisponibleTrue(TypeLogement type, Pageable pageable);
    
    // Recherche par forfait
    Page<Logement> findByForfaitAndActifTrueAndDisponibleTrue(TypeForfait forfait, Pageable pageable);
    
    // Recherche par localisation
    @Query("SELECT l FROM Logement l WHERE " +
           "l.actif = true AND l.disponible = true AND " +
           "(LOWER(l.quartier) LIKE LOWER(CONCAT('%', :location, '%')) OR " +
           "LOWER(l.sousQuartier) LIKE LOWER(CONCAT('%', :location, '%')) OR " +
           "LOWER(l.ville) LIKE LOWER(CONCAT('%', :location, '%')))")
    Page<Logement> findByLocationContaining(@Param("location") String location, Pageable pageable);
    
    // Recherche par prix
    Page<Logement> findByPrixBetweenAndActifTrueAndDisponibleTrue(
        BigDecimal prixMin, BigDecimal prixMax, Pageable pageable);
    
    // Recherche par surface
    Page<Logement> findBySurfaceBetweenAndActifTrueAndDisponibleTrue(
        Integer surfaceMin, Integer surfaceMax, Pageable pageable);
    
    // Recherche par nombre de pièces
    Page<Logement> findByNombrePiecesAndActifTrueAndDisponibleTrue(
        Integer nombrePieces, Pageable pageable);
    
    // Recherche textuelle avancée
    @Query("SELECT l FROM Logement l WHERE " +
           "l.actif = true AND l.disponible = true AND " +
           "(LOWER(l.titre) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(l.description) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(l.quartier) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(l.sousQuartier) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Logement> findBySearchText(@Param("search") String search, Pageable pageable);
    
    // Recherche multicritères
    @Query("SELECT l FROM Logement l WHERE " +
           "l.actif = true AND l.disponible = true AND " +
           "(:type IS NULL OR l.type = :type) AND " +
           "(:prixMin IS NULL OR l.prix >= :prixMin) AND " +
           "(:prixMax IS NULL OR l.prix <= :prixMax) AND " +
           "(:surfaceMin IS NULL OR l.surface >= :surfaceMin) AND " +
           "(:surfaceMax IS NULL OR l.surface <= :surfaceMax) AND " +
           "(:nombrePieces IS NULL OR l.nombrePieces = :nombrePieces) AND " +
           "(:quartier IS NULL OR LOWER(l.quartier) LIKE LOWER(CONCAT('%', :quartier, '%')))")
    Page<Logement> findWithFilters(@Param("type") TypeLogement type,
                                  @Param("prixMin") BigDecimal prixMin,
                                  @Param("prixMax") BigDecimal prixMax,
                                  @Param("surfaceMin") Integer surfaceMin,
                                  @Param("surfaceMax") Integer surfaceMax,
                                  @Param("nombrePieces") Integer nombrePieces,
                                  @Param("quartier") String quartier,
                                  Pageable pageable);
    
    // Logements les plus vus
    @Query("SELECT l FROM Logement l WHERE l.actif = true AND l.disponible = true ORDER BY l.vues DESC")
    Page<Logement> findMostViewed(Pageable pageable);
    
    // Logements récents
    @Query("SELECT l FROM Logement l WHERE l.actif = true AND l.disponible = true ORDER BY l.datePublication DESC")
    Page<Logement> findMostRecent(Pageable pageable);
    
    // Logements premium
    @Query("SELECT l FROM Logement l WHERE l.actif = true AND l.disponible = true AND l.forfait = 'PREMIUM' ORDER BY l.datePublication DESC")
    Page<Logement> findPremiumLogements(Pageable pageable);
    
    // Incrémenter les vues
    @Modifying
    @Query("UPDATE Logement l SET l.vues = l.vues + 1 WHERE l.id = :id")
    void incrementVues(@Param("id") Long id);
    
    // Compter les logements par propriétaire
    long countByProprietaire(User proprietaire);
    
    // Compter les logements actifs
    long countByActifTrue();
    
    // Compter les logements disponibles
    long countByDisponibleTrue();
    
    // Logements par ville
    @Query("SELECT l.ville, COUNT(l) FROM Logement l WHERE l.actif = true GROUP BY l.ville")
    List<Object[]> countLogementsByVille();
    
    // Logements par type
    @Query("SELECT l.type, COUNT(l) FROM Logement l WHERE l.actif = true GROUP BY l.type")
    List<Object[]> countLogementsByType();
    
    // Recherche géographique (dans un rayon)
    @Query("SELECT l FROM Logement l WHERE " +
           "l.actif = true AND l.disponible = true AND " +
           "l.latitude IS NOT NULL AND l.longitude IS NOT NULL AND " +
           "(6371 * ACOS(COS(RADIANS(:lat)) * COS(RADIANS(l.latitude)) * " +
           "COS(RADIANS(l.longitude) - RADIANS(:lng)) + " +
           "SIN(RADIANS(:lat)) * SIN(RADIANS(l.latitude)))) <= :radius")
    Page<Logement> findWithinRadius(@Param("lat") BigDecimal latitude,
                                   @Param("lng") BigDecimal longitude,
                                   @Param("radius") Double radiusKm,
                                   Pageable pageable);
    
    // Logements expirant bientôt
    @Query("SELECT l FROM Logement l WHERE " +
           "l.dateExpiration IS NOT NULL AND " +
           "l.dateExpiration BETWEEN :now AND :futureDate AND " +
           "l.actif = true")
    List<Logement> findExpiringBetween(@Param("now") LocalDateTime now, 
                                      @Param("futureDate") LocalDateTime futureDate);
    
    // Statistiques pour propriétaire
    @Query("SELECT COUNT(l), AVG(l.vues), MAX(l.vues) FROM Logement l WHERE l.proprietaire = :proprietaire AND l.actif = true")
    Object[] getStatsForProprietaire(@Param("proprietaire") User proprietaire);
}
