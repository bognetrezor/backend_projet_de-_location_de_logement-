package cm.monlogement.backend.service;

import cm.monlogement.backend.dto.chat.*;
import cm.monlogement.backend.dto.common.PageResponse;
import cm.monlogement.backend.entity.*;
import cm.monlogement.backend.exception.BadRequestException;
import cm.monlogement.backend.exception.ResourceNotFoundException;
import cm.monlogement.backend.exception.UnauthorizedException;
import cm.monlogement.backend.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service pour la gestion du chat et des conversations
 */
@Service
@Transactional
public class ChatService {

    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LogementRepository logementRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Créer ou récupérer une conversation
     */
    public ConversationResponse createOrGetConversation(ConversationRequest request) {
        User currentUser = authService.getCurrentUser();
        
        logger.info("Création/récupération de conversation pour logement: {} par user: {}", 
                   request.getLogementId(), currentUser.getEmail());

        // Récupérer le logement
        Logement logement = logementRepository.findById(request.getLogementId())
            .orElseThrow(() -> new ResourceNotFoundException("Logement", "id", request.getLogementId()));

        // Récupérer le destinataire
        User destinataire = userRepository.findById(request.getDestinataireId())
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "id", request.getDestinataireId()));

        // Vérifier que l'utilisateur actuel n'essaie pas de se parler à lui-même
        if (currentUser.getId().equals(destinataire.getId())) {
            throw new BadRequestException("Vous ne pouvez pas créer une conversation avec vous-même");
        }

        // Déterminer qui est le propriétaire et qui est le locataire
        User proprietaire = logement.getProprietaire();
        User locataire = currentUser.equals(proprietaire) ? destinataire : currentUser;

        // Vérifier les rôles
        if (!currentUser.equals(proprietaire) && !destinataire.equals(proprietaire)) {
            throw new BadRequestException("Au moins un participant doit être le propriétaire du logement");
        }

        // Chercher une conversation existante
        var conversationExistante = conversationRepository
            .findByParticipantsAndLogement(proprietaire, locataire, logement);

        Conversation conversation;
        if (conversationExistante.isPresent()) {
            conversation = conversationExistante.get();
            logger.info("Conversation existante trouvée: {}", conversation.getId());
        } else {
            // Créer une nouvelle conversation
            conversation = new Conversation(proprietaire, locataire, logement);
            if (request.getSujet() != null && !request.getSujet().trim().isEmpty()) {
                conversation.setSujet(request.getSujet());
            }
            conversation = conversationRepository.save(conversation);
            logger.info("Nouvelle conversation créée: {}", conversation.getId());
        }

        // Envoyer le message initial si fourni
        if (request.getMessageInitial() != null && !request.getMessageInitial().trim().isEmpty()) {
            Message messageInitial = new Message(request.getMessageInitial(), currentUser, conversation);
            messageRepository.save(messageInitial);
            conversation.updateDerniereActivite();
            conversationRepository.save(conversation);

            // Notifier via WebSocket
            notifyNewMessage(messageInitial);
        }

        return convertToConversationResponse(conversation, currentUser);
    }

    /**
     * Récupérer toutes les conversations d'un utilisateur
     */
    public PageResponse<ConversationResponse> getMyConversations(int page, int size) {
        User currentUser = authService.getCurrentUser();
        
        logger.debug("Récupération des conversations pour user: {} - page: {}, size: {}", 
                    currentUser.getEmail(), page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<Conversation> conversationsPage = conversationRepository.findByParticipant(currentUser, pageable);

        List<ConversationResponse> conversations = conversationsPage.getContent().stream()
            .map(conv -> convertToConversationResponse(conv, currentUser))
            .collect(Collectors.toList());

        PageResponse<ConversationResponse> response = new PageResponse<>(
            conversations,
            conversationsPage.getNumber(),
            conversationsPage.getSize(),
            conversationsPage.getTotalElements(),
            conversationsPage.getTotalPages()
        );
        
        // Définir explicitement first et last
        response.setFirst(conversationsPage.isFirst());
        response.setLast(conversationsPage.isLast());
        
        return response;
    }

    /**
     * Récupérer les détails d'une conversation avec ses messages
     */
    public ConversationResponse getConversationById(Long conversationId, int page, int size) {
        User currentUser = authService.getCurrentUser();
        
        logger.debug("Récupération de la conversation: {} par user: {}", conversationId, currentUser.getEmail());

        Conversation conversation = conversationRepository.findById(conversationId)
            .orElseThrow(() -> new ResourceNotFoundException("Conversation", "id", conversationId));

        // Vérifier que l'utilisateur participe à cette conversation
        if (!conversation.isParticipant(currentUser)) {
            throw new UnauthorizedException("Vous n'avez pas accès à cette conversation");
        }

        // Récupérer les messages avec pagination
        Pageable pageable = PageRequest.of(page, size);
        Page<Message> messagesPage = messageRepository.findByConversation(conversation, pageable);

        ConversationResponse response = convertToConversationResponse(conversation, currentUser);
        
        List<MessageResponse> messages = messagesPage.getContent().stream()
            .map(this::convertToMessageResponse)
            .collect(Collectors.toList());
        
        response.setMessages(messages);

        return response;
    }

    /**
     * Envoyer un message
     */
    public MessageResponse sendMessage(MessageRequest request) {
        User currentUser = authService.getCurrentUser();
        
        logger.info("Envoi de message dans conversation: {} par user: {}", 
                   request.getConversationId(), currentUser.getEmail());

        Conversation conversation = conversationRepository.findById(request.getConversationId())
            .orElseThrow(() -> new ResourceNotFoundException("Conversation", "id", request.getConversationId()));

        // Vérifier que l'utilisateur participe à cette conversation
        if (!conversation.isParticipant(currentUser)) {
            throw new UnauthorizedException("Vous n'avez pas accès à cette conversation");
        }

        // Créer le message
        Message message = new Message(request.getContenu(), request.getType(), currentUser, conversation);
        message = messageRepository.save(message);

        // Mettre à jour la dernière activité de la conversation
        conversation.updateDerniereActivite();
        conversationRepository.save(conversation);

        // Notifier via WebSocket
        notifyNewMessage(message);

        logger.info("Message envoyé avec succès: {}", message.getId());

        return convertToMessageResponse(message);
    }

    /**
     * Marquer les messages comme lus
     */
    public void markMessagesAsRead(Long conversationId) {
        User currentUser = authService.getCurrentUser();
        
        logger.debug("Marquage des messages comme lus dans conversation: {} par user: {}", 
                    conversationId, currentUser.getEmail());

        Conversation conversation = conversationRepository.findById(conversationId)
            .orElseThrow(() -> new ResourceNotFoundException("Conversation", "id", conversationId));

        // Vérifier que l'utilisateur participe à cette conversation
        if (!conversation.isParticipant(currentUser)) {
            throw new UnauthorizedException("Vous n'avez pas accès à cette conversation");
        }

        int messagesMarked = messageRepository.markAllAsRead(conversation, currentUser, LocalDateTime.now());
        
        if (messagesMarked > 0) {
            logger.info("{} messages marqués comme lus dans conversation: {}", messagesMarked, conversationId);
            
            // Notifier via WebSocket que les messages ont été lus
            notifyMessagesRead(conversation, currentUser);
        }
    }

    /**
     * Récupérer le nombre de messages non lus
     */
    public long getUnreadMessagesCount() {
        User currentUser = authService.getCurrentUser();
        return messageRepository.countAllUnreadMessages(currentUser);
    }

    /**
     * Rechercher dans les conversations
     */
    public List<ConversationResponse> searchConversations(String searchTerm) {
        User currentUser = authService.getCurrentUser();
        
        logger.debug("Recherche dans les conversations: '{}' par user: {}", searchTerm, currentUser.getEmail());

        List<Conversation> conversations = conversationRepository.findByParticipant(currentUser);

        return conversations.stream()
            .filter(conv -> matchesSearchTerm(conv, searchTerm))
            .map(conv -> convertToConversationResponse(conv, currentUser))
            .collect(Collectors.toList());
    }

    /**
     * Supprimer (désactiver) une conversation
     */
    public void deleteConversation(Long conversationId) {
        User currentUser = authService.getCurrentUser();
        
        logger.info("Suppression de la conversation: {} par user: {}", conversationId, currentUser.getEmail());

        Conversation conversation = conversationRepository.findById(conversationId)
            .orElseThrow(() -> new ResourceNotFoundException("Conversation", "id", conversationId));

        // Vérifier que l'utilisateur participe à cette conversation
        if (!conversation.isParticipant(currentUser)) {
            throw new UnauthorizedException("Vous n'avez pas accès à cette conversation");
        }

        // Marquer comme inactive plutôt que supprimer
        conversation.setActive(false);
        conversationRepository.save(conversation);

        logger.info("Conversation désactivée: {}", conversationId);
    }

    // Méthodes privées utilitaires

    private ConversationResponse convertToConversationResponse(Conversation conversation, User currentUser) {
        ConversationResponse response = new ConversationResponse();
        response.setId(conversation.getId());
        response.setSujet(conversation.getSujet());
        response.setActive(conversation.getActive());
        response.setDerniereActivite(conversation.getDerniereActivite());
        response.setDateCreation(conversation.getDateCreation());

        // Participants
        response.setProprietaire(convertToParticipantResponse(conversation.getProprietaire()));
        response.setLocataire(convertToParticipantResponse(conversation.getLocataire()));

        // Logement
        if (conversation.getLogement() != null) {
            response.setLogement(convertToLogementSummary(conversation.getLogement()));
        }

        // Dernier message
        Message dernierMessage = conversation.getDernierMessage();
        if (dernierMessage != null) {
            response.setDernierMessage(convertToMessageResponse(dernierMessage));
        }

        // Nombre de messages non lus
        response.setNombreMessagesNonLus(conversation.getNombreMessagesNonLus(currentUser));

        return response;
    }

    private MessageResponse convertToMessageResponse(Message message) {
        MessageResponse response = new MessageResponse();
        response.setId(message.getId());
        response.setContenu(message.getContenu());
        response.setType(message.getType());
        response.setLu(message.getLu());
        response.setDateEnvoi(message.getDateEnvoi());
        response.setDateLecture(message.getDateLecture());
        response.setConversationId(message.getConversation().getId());

        // Expéditeur
        User expediteur = message.getExpediteur();
        response.setExpediteur(new MessageResponse.ExpediteurResponse(
            expediteur.getId(),
            expediteur.getNom(),
            expediteur.getPrenom(),
            expediteur.getEmail(),
            expediteur.getAvatarUrl()
        ));

        return response;
    }

    private ConversationResponse.ParticipantResponse convertToParticipantResponse(User user) {
        return new ConversationResponse.ParticipantResponse(
            user.getId(),
            user.getNom(),
            user.getPrenom(),
            user.getEmail(),
            user.getAvatarUrl(),
            user.getTelephone()
        );
    }

    private ConversationResponse.LogementSummary convertToLogementSummary(Logement logement) {
        String imagePrincipale = null;
        if (logement.getImagePrincipale() != null) {
            imagePrincipale = logement.getImagePrincipale().getUrl();
        }

        return new ConversationResponse.LogementSummary(
            logement.getId(),
            logement.getTitre(),
            logement.getQuartier(),
            logement.getVille(),
            logement.getPrix().doubleValue(),
            imagePrincipale
        );
    }

    private boolean matchesSearchTerm(Conversation conversation, String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return true;
        }

        String term = searchTerm.toLowerCase();
        
        // Rechercher dans le sujet
        if (conversation.getSujet() != null && 
            conversation.getSujet().toLowerCase().contains(term)) {
            return true;
        }

        // Rechercher dans le titre du logement
        if (conversation.getLogement() != null && 
            conversation.getLogement().getTitre().toLowerCase().contains(term)) {
            return true;
        }

        // Rechercher dans les noms des participants
        if (conversation.getProprietaire().getNomComplet().toLowerCase().contains(term) ||
            conversation.getLocataire().getNomComplet().toLowerCase().contains(term)) {
            return true;
        }

        return false;
    }

    private void notifyNewMessage(Message message) {
        try {
            MessageResponse messageResponse = convertToMessageResponse(message);
            
            // Notifier tous les participants de la conversation
            String destination = "/topic/conversation/" + message.getConversation().getId();
            messagingTemplate.convertAndSend(destination, messageResponse);
            
            logger.debug("Notification WebSocket envoyée pour le message: {}", message.getId());
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de la notification WebSocket", e);
        }
    }

    private void notifyMessagesRead(Conversation conversation, User reader) {
        try {
            var notification = new Object() {
                public final String type = "MESSAGES_READ";
                public final Long conversationId = conversation.getId();
                public final Long readerId = reader.getId();
                public final LocalDateTime timestamp = LocalDateTime.now();
            };
            
            String destination = "/topic/conversation/" + conversation.getId();
            messagingTemplate.convertAndSend(destination, notification);
            
            logger.debug("Notification de lecture envoyée pour conversation: {}", conversation.getId());
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de la notification de lecture", e);
        }
    }
}
