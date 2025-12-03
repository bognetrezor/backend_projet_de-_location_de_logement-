package cm.monlogement.backend.repository;

import cm.monlogement.backend.entity.Message;
import cm.monlogement.backend.entity.Conversation;
import cm.monlogement.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository pour les messages
 */
@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    /**
     * Trouver les messages d'une conversation avec pagination
     */
    @Query("SELECT m FROM Message m WHERE m.conversation = :conversation " +
           "ORDER BY m.dateEnvoi ASC")
    Page<Message> findByConversation(@Param("conversation") Conversation conversation, Pageable pageable);

    /**
     * Trouver les messages d'une conversation (liste)
     */
    @Query("SELECT m FROM Message m WHERE m.conversation = :conversation " +
           "ORDER BY m.dateEnvoi ASC")
    List<Message> findByConversation(@Param("conversation") Conversation conversation);

    /**
     * Trouver les messages non lus d'une conversation pour un utilisateur
     */
    @Query("SELECT m FROM Message m WHERE m.conversation = :conversation AND " +
           "m.expediteur != :user AND m.lu = false " +
           "ORDER BY m.dateEnvoi ASC")
    List<Message> findUnreadMessages(@Param("conversation") Conversation conversation, 
                                   @Param("user") User user);

    /**
     * Compter les messages non lus d'une conversation pour un utilisateur
     */
    @Query("SELECT COUNT(m) FROM Message m WHERE m.conversation = :conversation AND " +
           "m.expediteur != :user AND m.lu = false")
    long countUnreadMessages(@Param("conversation") Conversation conversation, 
                           @Param("user") User user);

    /**
     * Compter tous les messages non lus pour un utilisateur
     */
    @Query("SELECT COUNT(m) FROM Message m WHERE m.expediteur != :user AND m.lu = false AND " +
           "m.conversation IN (SELECT c FROM Conversation c WHERE " +
           "(c.proprietaire = :user OR c.locataire = :user) AND c.active = true)")
    long countAllUnreadMessages(@Param("user") User user);

    /**
     * Marquer tous les messages d'une conversation comme lus pour un utilisateur
     */
    @Modifying
    @Query("UPDATE Message m SET m.lu = true, m.dateLecture = :dateLecture WHERE " +
           "m.conversation = :conversation AND m.expediteur != :user AND m.lu = false")
    int markAllAsRead(@Param("conversation") Conversation conversation, 
                     @Param("user") User user, 
                     @Param("dateLecture") LocalDateTime dateLecture);

    /**
     * Trouver le dernier message d'une conversation
     */
    @Query("SELECT m FROM Message m WHERE m.conversation = :conversation " +
           "ORDER BY m.dateEnvoi DESC")
    Page<Message> findLastMessage(@Param("conversation") Conversation conversation, Pageable pageable);

    /**
     * Trouver les messages récents (dernières 24h)
     */
    @Query("SELECT m FROM Message m WHERE m.dateEnvoi >= :depuis " +
           "ORDER BY m.dateEnvoi DESC")
    List<Message> findRecentMessages(@Param("depuis") LocalDateTime depuis);

    /**
     * Rechercher dans les messages d'une conversation
     */
    @Query("SELECT m FROM Message m WHERE m.conversation = :conversation AND " +
           "LOWER(m.contenu) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "ORDER BY m.dateEnvoi DESC")
    List<Message> searchInConversation(@Param("conversation") Conversation conversation, 
                                     @Param("searchTerm") String searchTerm);

    /**
     * Supprimer les anciens messages (plus de X jours)
     */
    @Modifying
    @Query("DELETE FROM Message m WHERE m.dateEnvoi < :dateLimit")
    int deleteOldMessages(@Param("dateLimit") LocalDateTime dateLimit);
}
