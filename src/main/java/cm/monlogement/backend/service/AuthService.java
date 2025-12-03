package cm.monlogement.backend.service;

import cm.monlogement.backend.dto.auth.*;
import cm.monlogement.backend.entity.User;
import cm.monlogement.backend.entity.TypeForfait;
import cm.monlogement.backend.exception.BadRequestException;
import cm.monlogement.backend.exception.ResourceNotFoundException;
import cm.monlogement.backend.repository.UserRepository;
import cm.monlogement.backend.security.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service pour la gestion de l'authentification
 */
@Service
@Transactional
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * Inscription d'un nouvel utilisateur
     */
    public AuthResponse register(RegisterRequest request) {
        logger.info("Tentative d'inscription pour l'email: {}", request.getEmail());

        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Un compte avec cet email existe déjà");
        }

        // Vérifier si le téléphone existe déjà
        if (userRepository.findByTelephone(request.getTelephone()).isPresent()) {
            throw new BadRequestException("Un compte avec ce numéro de téléphone existe déjà");
        }

        // Créer le nouvel utilisateur
        User user = new User();
        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setTelephone(request.getTelephone());
        user.setType(request.getType());
        user.setForfait(TypeForfait.GRATUIT);
        user.setActif(true);
        user.setEmailVerifie(false); // À implémenter plus tard

        // Définir l'expiration du forfait gratuit (30 jours)
        user.setForfaitExpiration(LocalDateTime.now().plusDays(30));

        user = userRepository.save(user);

        logger.info("Utilisateur créé avec succès: {}", user.getEmail());

        // Générer les tokens
        String token = jwtUtils.generateTokenFromEmail(user.getEmail());
        String refreshToken = jwtUtils.generateRefreshToken(user.getEmail());

        return createAuthResponse(user, token, refreshToken);
    }

    /**
     * Connexion d'un utilisateur
     */
    public AuthResponse login(LoginRequest request) {
        logger.info("Tentative de connexion pour l'email: {}", request.getEmail());

        // Authentifier l'utilisateur
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Récupérer l'utilisateur
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "email", request.getEmail()));

        // Vérifier si le compte est actif
        if (!user.getActif()) {
            throw new BadRequestException("Votre compte est désactivé. Contactez le support.");
        }

        logger.info("Connexion réussie pour l'utilisateur: {}", user.getEmail());

        // Générer les tokens
        String token = jwtUtils.generateJwtToken(authentication);
        String refreshToken = jwtUtils.generateRefreshToken(user.getEmail());

        return createAuthResponse(user, token, refreshToken);
    }

    /**
     * Rafraîchir le token d'accès
     */
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!jwtUtils.validateJwtToken(refreshToken)) {
            throw new BadRequestException("Refresh token invalide ou expiré");
        }

        String email = jwtUtils.getEmailFromJwtToken(refreshToken);
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "email", email));

        if (!user.getActif()) {
            throw new BadRequestException("Votre compte est désactivé");
        }

        // Générer un nouveau token d'accès
        String newToken = jwtUtils.generateTokenFromEmail(email);
        String newRefreshToken = jwtUtils.generateRefreshToken(email);

        logger.info("Token rafraîchi pour l'utilisateur: {}", email);

        return createAuthResponse(user, newToken, newRefreshToken);
    }

    /**
     * Créer une réponse d'authentification
     */
    private AuthResponse createAuthResponse(User user, String token, String refreshToken) {
        AuthResponse response = new AuthResponse();
        response.setToken(token);
        response.setRefreshToken(refreshToken);
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setNom(user.getNom());
        response.setPrenom(user.getPrenom());
        response.setTelephone(user.getTelephone());
        response.setTypeUtilisateur(user.getType());
        response.setForfait(user.getForfait());
        response.setForfaitExpiration(user.getForfaitExpiration());
        response.setAvatarUrl(user.getAvatarUrl());
        response.setDateCreation(user.getDateCreation());

        return response;
    }

    /**
     * Récupérer l'utilisateur actuellement connecté
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BadRequestException("Aucun utilisateur connecté");
        }

        String email = authentication.getName();
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "email", email));
    }

    /**
     * Vérifier si un utilisateur est le propriétaire d'une ressource
     */
    public boolean isOwner(Long userId) {
        User currentUser = getCurrentUser();
        return currentUser.getId().equals(userId);
    }

    /**
     * Vérifier si l'utilisateur actuel est un propriétaire
     */
    public boolean isProprietaire() {
        User currentUser = getCurrentUser();
        return currentUser.getType().name().equals("PROPRIETAIRE");
    }

    /**
     * Vérifier si l'utilisateur actuel a un forfait premium
     */
    public boolean isPremium() {
        User currentUser = getCurrentUser();
        return currentUser.isPremium();
    }
}
