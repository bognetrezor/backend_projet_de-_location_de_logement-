package cm.monlogement.backend.controller;

import cm.monlogement.backend.dto.auth.*;
import cm.monlogement.backend.dto.common.ApiResponse;
import cm.monlogement.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Contrôleur pour l'authentification
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification", description = "Endpoints pour l'authentification des utilisateurs")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    /**
     * Inscription d'un nouvel utilisateur
     */
    @PostMapping("/register")
    @Operation(summary = "Inscription", description = "Créer un nouveau compte utilisateur")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        logger.info("Tentative d'inscription pour: {}", request.getEmail());
        
        AuthResponse response = authService.register(request);
        
        ApiResponse<AuthResponse> apiResponse = ApiResponse.success(
            "Inscription réussie. Bienvenue !", response
        );
        
        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    /**
     * Connexion d'un utilisateur
     */
    @PostMapping("/login")
    @Operation(summary = "Connexion", description = "Se connecter avec email et mot de passe")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        logger.info("Tentative de connexion pour: {}", request.getEmail());
        
        AuthResponse response = authService.login(request);
        
        ApiResponse<AuthResponse> apiResponse = ApiResponse.success(
            "Connexion réussie", response
        );
        
        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Rafraîchir le token d'accès
     */
    @PostMapping("/refresh")
    @Operation(summary = "Rafraîchir le token", description = "Générer un nouveau token d'accès")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        logger.info("Tentative de rafraîchissement de token");
        
        AuthResponse response = authService.refreshToken(request);
        
        ApiResponse<AuthResponse> apiResponse = ApiResponse.success(
            "Token rafraîchi avec succès", response
        );
        
        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Déconnexion (côté client principalement)
     */
    @PostMapping("/logout")
    @Operation(summary = "Déconnexion", description = "Se déconnecter (invalider le token côté client)")
    public ResponseEntity<ApiResponse<Object>> logout() {
        logger.info("Déconnexion utilisateur");
        
        // En JWT stateless, la déconnexion se fait principalement côté client
        // en supprimant le token. On peut ajouter une blacklist plus tard si nécessaire.
        
        ApiResponse<Object> apiResponse = ApiResponse.success("Déconnexion réussie", null);
        
        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Vérifier la validité du token (endpoint de test)
     */
    @GetMapping("/verify")
    @Operation(summary = "Vérifier le token", description = "Vérifier la validité du token d'authentification")
    public ResponseEntity<ApiResponse<Object>> verifyToken() {
        // Si ce endpoint est accessible, cela signifie que le token est valide
        // (grâce au filtre JWT)
        
        ApiResponse<Object> apiResponse = ApiResponse.success("Token valide", null);
        
        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Récupérer les informations de l'utilisateur connecté
     */
    @GetMapping("/me")
    @Operation(summary = "Profil utilisateur", description = "Récupérer les informations de l'utilisateur connecté")
    public ResponseEntity<ApiResponse<AuthResponse>> getCurrentUser() {
        logger.info("Récupération du profil utilisateur");
        
        // Récupérer l'utilisateur connecté et créer une réponse
        var currentUser = authService.getCurrentUser();
        
        AuthResponse response = new AuthResponse();
        response.setId(currentUser.getId());
        response.setEmail(currentUser.getEmail());
        response.setNom(currentUser.getNom());
        response.setPrenom(currentUser.getPrenom());
        response.setTelephone(currentUser.getTelephone());
        response.setTypeUtilisateur(currentUser.getType());
        response.setForfait(currentUser.getForfait());
        response.setForfaitExpiration(currentUser.getForfaitExpiration());
        response.setAvatarUrl(currentUser.getAvatarUrl());
        response.setDateCreation(currentUser.getDateCreation());
        
        ApiResponse<AuthResponse> apiResponse = ApiResponse.success(
            "Profil utilisateur récupéré", response
        );
        
        return ResponseEntity.ok(apiResponse);
    }
}
