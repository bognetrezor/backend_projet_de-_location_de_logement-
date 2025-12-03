package cm.monlogement.backend.repository;

import cm.monlogement.backend.entity.Conversation;
import cm.monlogement.backend.entity.User;
import cm.monlogement.backend.entity.Logement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour les conversations
 */
@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    /**
     * Trouver une conversation entre deux utilisateurs pour un logement
     */
    @Query("SELECT c FROM Conversation c WHERE " +
           "((c.proprietaire = :user1 AND c.locataire = :user2) OR " +
           " (c.proprietaire = :user2 AND c.locataire = :user1)) AND " +
           "c.logement = :logement")
    Optional<Conversation> findByParticipantsAndLogement(@Param("user1") User user1, 
                                                        @Param("user2") User user2, 
                                                        @Param("logement") Logement logement);

    /**
     * Trouver toutes les conversations d'un utilisateur
     */
    @Query("SELECT c FROM Conversation c WHERE " +
           "(c.proprietaire = :user OR c.locataire = :user) AND c.active = true " +
           "ORDER BY c.derniereActivite DESC")
    Page<Conversation> findByParticipant(@Param("user") User user, Pageable pageable);

    /**
     * Trouver toutes les conversations d'un utilisateur (liste)
     */
    @Query("SELECT c FROM Conversation c WHERE " +
           "(c.proprietaire = :user OR c.locataire = :user) AND c.active = true " +
           "ORDER BY c.derniereActivite DESC")
    List<Conversation> findByParticipant(@Param("user") User user);

    /**
     * Compter les conversations avec messages non lus pour un utilisateur
     */
    @Query("SELECT COUNT(DISTINCT c) FROM Conversation c " +
           "JOIN c.messages m WHERE " +
           "(c.proprietaire = :user OR c.locataire = :user) AND " +
           "m.expediteur != :user AND m.lu = false AND c.active = true")
    long countConversationsWithUnreadMessages(@Param("user") User user);

    /**
     * Trouver les conversations liées à un logement
     */
    @Query("SELECT c FROM Conversation c WHERE c.logement = :logement AND c.active = true " +
           "ORDER BY c.derniereActivite DESC")
    List<Conversation> findByLogement(@Param("logement") Logement logement);

    /**
     * Trouver les conversations du propriétaire
     */
    @Query("SELECT c FROM Conversation c WHERE c.proprietaire = :proprietaire AND c.active = true " +
           "ORDER BY c.derniereActivite DESC")
    Page<Conversation> findByProprietaire(@Param("proprietaire") User proprietaire, Pageable pageable);

    /**
     * Trouver les conversations du locataire
     */
    @Query("SELECT c FROM Conversation c WHERE c.locataire = :locataire AND c.active = true " +
           "ORDER BY c.derniereActivite DESC")
    Page<Conversation> findByLocataire(@Param("locataire") User locataire, Pageable pageable);

    /**
     * Vérifier si un utilisateur participe à une conversation
     */
    @Query("SELECT COUNT(c) > 0 FROM Conversation c WHERE c.id = :conversationId AND " +
           "(c.proprietaire = :user OR c.locataire = :user)")
    boolean isParticipant(@Param("conversationId") Long conversationId, @Param("user") User user);
}
