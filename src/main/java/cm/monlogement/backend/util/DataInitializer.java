package cm.monlogement.backend.util;

import cm.monlogement.backend.entity.*;
import cm.monlogement.backend.repository.LogementRepository;
import cm.monlogement.backend.repository.UserRepository;
import cm.monlogement.backend.repository.ConversationRepository;
import cm.monlogement.backend.repository.MessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

/**
 * Initialisation des données de développement
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LogementRepository logementRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            logger.info("Initialisation des données de développement...");
            initializeTestData();
            logger.info("Données de test créées avec succès !");
        } else {
            logger.info("Données existantes détectées, initialisation ignorée.");
        }
    }

    private void initializeTestData() {
        // Créer des utilisateurs de test
        User proprietaire1 = createTestUser(
            "Ngono", "Paul", "proprietaire@test.com", 
            "691234567", TypeUtilisateur.PROPRIETAIRE, TypeForfait.PREMIUM
        );

        User proprietaire2 = createTestUser(
            "Mballa", "Marie", "marie.proprietaire@test.com", 
            "691234568", TypeUtilisateur.PROPRIETAIRE, TypeForfait.GRATUIT
        );

        User locataire1 = createTestUser(
            "Kamga", "Jean", "locataire@test.com", 
            "691234569", TypeUtilisateur.LOCATAIRE, TypeForfait.GRATUIT
        );

        User locataire2 = createTestUser(
            "Fotso", "Claire", "claire.locataire@test.com", 
            "691234570", TypeUtilisateur.LOCATAIRE, TypeForfait.GRATUIT
        );

        // Créer des logements de test
        List<Logement> logements = createTestLogements(proprietaire1, proprietaire2);

        // Créer des conversations de test
        createTestConversations(proprietaire1, locataire1, locataire2, logements);

        logger.info("Utilisateurs créés : 2 propriétaires, 2 locataires");
        logger.info("Logements de test créés avec succès");
        logger.info("Conversations de test créées avec succès");
    }

    private User createTestUser(String nom, String prenom, String email, 
                               String telephone, TypeUtilisateur type, TypeForfait forfait) {
        User user = new User();
        user.setNom(nom);
        user.setPrenom(prenom);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode("password123"));
        user.setTelephone(telephone);
        user.setType(type);
        user.setForfait(forfait);
        user.setActif(true);
        user.setEmailVerifie(true);

        // Définir l'expiration du forfait
        if (forfait == TypeForfait.GRATUIT) {
            user.setForfaitExpiration(LocalDateTime.now().plusDays(30));
        } else {
            user.setForfaitExpiration(LocalDateTime.now().plusYears(1));
        }

        return userRepository.save(user);
    }

    private List<Logement> createTestLogements(User proprietaire1, User proprietaire2) {
        List<Logement> logements = new ArrayList<>();
        // Logements du propriétaire premium
        logements.add(createLogement(
            "Studio moderne à Bastos", 
            "Magnifique studio meublé dans le quartier résidentiel de Bastos. Proche de tous les services.",
            TypeLogement.STUDIO, new BigDecimal("75000"), 30, 1,
            "Bastos", null, "Yaoundé", proprietaire1
        ));

        logements.add(createLogement(
            "Appartement 2 pièces à Bonanjo", 
            "Bel appartement de 2 pièces dans le centre-ville de Douala, proche du port.",
            TypeLogement.APPARTEMENT, new BigDecimal("120000"), 55, 2,
            "Bonanjo", "Centre-ville", "Douala", proprietaire1
        ));

        logements.add(createLogement(
            "Maison 4 pièces à Nkol-Eton", 
            "Grande maison familiale avec jardin dans un quartier calme de Yaoundé.",
            TypeLogement.MAISON, new BigDecimal("250000"), 120, 4,
            "Nkol-Eton", null, "Yaoundé", proprietaire1
        ));

        // Logement du propriétaire gratuit
        logements.add(createLogement(
            "Chambre simple à Mvog-Ada", 
            "Chambre confortable dans une maison partagée, idéale pour étudiant.",
            TypeLogement.CHAMBRE, new BigDecimal("35000"), 15, 1,
            "Mvog-Ada", "Université", "Yaoundé", proprietaire2
        ));

        return logements;
    }

    private Logement createLogement(String titre, String description, TypeLogement type,
                               BigDecimal prix, Integer surface, Integer nombrePieces,
                               String quartier, String sousQuartier, String ville,
                               User proprietaire) {
        Logement logement = new Logement();
        logement.setTitre(titre);
        logement.setDescription(description);
        logement.setType(type);
        logement.setPrix(prix);
        logement.setSurface(surface);
        logement.setNombrePieces(nombrePieces);
        logement.setQuartier(quartier);
        logement.setSousQuartier(sousQuartier);
        logement.setVille(ville);
        logement.setProprietaire(proprietaire);
        logement.setForfait(proprietaire.getForfait());
        logement.setDisponible(true);
        logement.setActif(true);
        logement.setVues(0L);

        // Coordonnées GPS approximatives pour Yaoundé et Douala
        if ("Yaoundé".equals(ville)) {
            logement.setLatitude(new BigDecimal("3.848"));
            logement.setLongitude(new BigDecimal("11.502"));
        } else if ("Douala".equals(ville)) {
            logement.setLatitude(new BigDecimal("4.046"));
            logement.setLongitude(new BigDecimal("9.70"));
        }

        // Définir l'expiration selon le forfait
        if (proprietaire.getForfait() == TypeForfait.GRATUIT) {
            logement.setDateExpiration(LocalDateTime.now().plusDays(30));
        }

        return logementRepository.save(logement);
    }

    private void createTestConversations(User proprietaire1, User locataire1, User locataire2, List<Logement> logements) {
        if (logements.isEmpty()) return;

        // Conversation 1: Locataire1 intéressé par le studio de Bastos
        Logement studio = logements.get(0);
        Conversation conv1 = new Conversation(proprietaire1, locataire1, studio);
        conv1.setSujet("Intérêt pour le studio à Bastos");
        conv1 = conversationRepository.save(conv1);

        // Messages de la conversation 1
        Message msg1 = new Message("Bonjour, je suis intéressé par votre studio à Bastos. Est-il toujours disponible ?", 
                                  locataire1, conv1);
        messageRepository.save(msg1);

        Message msg2 = new Message("Bonjour ! Oui, le studio est toujours disponible. Souhaitez-vous organiser une visite ?", 
                                  proprietaire1, conv1);
        messageRepository.save(msg2);

        Message msg3 = new Message("Parfait ! Je suis libre ce week-end. Samedi matin vous conviendrait-il ?", 
                                  locataire1, conv1);
        messageRepository.save(msg3);

        conv1.updateDerniereActivite();
        conversationRepository.save(conv1);

        // Conversation 2: Locataire2 intéressé par l'appartement de Bonanjo
        if (logements.size() > 1) {
            Logement appartement = logements.get(1);
            Conversation conv2 = new Conversation(proprietaire1, locataire2, appartement);
            conv2.setSujet("Question sur l'appartement à Bonanjo");
            conv2 = conversationRepository.save(conv2);

            // Messages de la conversation 2
            Message msg4 = new Message("Bonsoir, j'aimerais avoir plus d'informations sur l'appartement à Bonanjo.", 
                                      locataire2, conv2);
            messageRepository.save(msg4);

            Message msg5 = new Message("Bonsoir ! Je serais ravi de vous renseigner. Que souhaitez-vous savoir exactement ?", 
                                      proprietaire1, conv2);
            messageRepository.save(msg5);

            conv2.updateDerniereActivite();
            conversationRepository.save(conv2);
        }
    }
}
