package cm.monlogement.backend.repository;

import cm.monlogement.backend.entity.User;
import cm.monlogement.backend.entity.TypeUtilisateur;
import cm.monlogement.backend.entity.TypeForfait;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des utilisateurs
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Recherche par email
    Optional<User> findByEmail(String email);
    
    // Vérifier l'existence par email
    boolean existsByEmail(String email);
    
    // Recherche par téléphone
    Optional<User> findByTelephone(String telephone);
    
    // Recherche par type d'utilisateur
    List<User> findByType(TypeUtilisateur type);
    Page<User> findByType(TypeUtilisateur type, Pageable pageable);
    
    // Recherche par forfait
    List<User> findByForfait(TypeForfait forfait);
    Page<User> findByForfait(TypeForfait forfait, Pageable pageable);
    
    // Utilisateurs actifs
    List<User> findByActifTrue();
    Page<User> findByActifTrue(Pageable pageable);
    
    // Utilisateurs avec email vérifié
    List<User> findByEmailVerifieTrue();
    
    // Propriétaires actifs avec forfait premium
    @Query("SELECT u FROM User u WHERE u.type = :type AND u.forfait = :forfait AND u.actif = true")
    List<User> findProprietairesPremium(@Param("type") TypeUtilisateur type, @Param("forfait") TypeForfait forfait);
    
    // Utilisateurs avec forfait expiré
    @Query("SELECT u FROM User u WHERE u.forfaitExpiration IS NOT NULL AND u.forfaitExpiration < :now")
    List<User> findUsersWithExpiredForfait(@Param("now") LocalDateTime now);
    
    // Recherche par nom ou prénom
    @Query("SELECT u FROM User u WHERE LOWER(u.nom) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(u.prenom) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<User> findByNomOrPrenomContainingIgnoreCase(@Param("search") String search, Pageable pageable);
    
    // Compter les utilisateurs par type
    long countByType(TypeUtilisateur type);
    
    // Compter les utilisateurs actifs
    long countByActifTrue();
    
    // Utilisateurs inscrits dans une période
    @Query("SELECT u FROM User u WHERE u.dateCreation BETWEEN :startDate AND :endDate")
    List<User> findUsersCreatedBetween(@Param("startDate") LocalDateTime startDate, 
                                      @Param("endDate") LocalDateTime endDate);
    
    // Recherche avancée
    @Query("SELECT u FROM User u WHERE " +
           "(:email IS NULL OR u.email = :email) AND " +
           "(:type IS NULL OR u.type = :type) AND " +
           "(:forfait IS NULL OR u.forfait = :forfait) AND " +
           "(:actif IS NULL OR u.actif = :actif)")
    Page<User> findWithCriteria(@Param("email") String email,
                               @Param("type") TypeUtilisateur type,
                               @Param("forfait") TypeForfait forfait,
                               @Param("actif") Boolean actif,
                               Pageable pageable);
}
