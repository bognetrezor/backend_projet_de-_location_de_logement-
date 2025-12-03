package cm.monlogement.backend.dto.auth;

import cm.monlogement.backend.entity.TypeUtilisateur;
import cm.monlogement.backend.entity.TypeForfait;

import java.time.LocalDateTime;

/**
 * DTO pour la réponse d'authentification
 */
public class AuthResponse {
    
    private String token;
    private String refreshToken;
    private String type = "Bearer";
    private Long id;
    private String email;
    private String nom;
    private String prenom;
    private String telephone;
    private TypeUtilisateur typeUtilisateur;
    private TypeForfait forfait;
    private LocalDateTime forfaitExpiration;
    private String avatarUrl;
    private LocalDateTime dateCreation;

    public AuthResponse() {}

    public AuthResponse(String token, String refreshToken, Long id, String email, 
                       String nom, String prenom, String telephone, 
                       TypeUtilisateur typeUtilisateur, TypeForfait forfait) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.id = id;
        this.email = email;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.typeUtilisateur = typeUtilisateur;
        this.forfait = forfait;
    }

    // Getters et Setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public TypeUtilisateur getTypeUtilisateur() { return typeUtilisateur; }
    public void setTypeUtilisateur(TypeUtilisateur typeUtilisateur) { this.typeUtilisateur = typeUtilisateur; }

    public TypeForfait getForfait() { return forfait; }
    public void setForfait(TypeForfait forfait) { this.forfait = forfait; }

    public LocalDateTime getForfaitExpiration() { return forfaitExpiration; }
    public void setForfaitExpiration(LocalDateTime forfaitExpiration) { this.forfaitExpiration = forfaitExpiration; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    // Méthodes utilitaires
    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public boolean isPremium() {
        return forfait == TypeForfait.PREMIUM && 
               (forfaitExpiration == null || forfaitExpiration.isAfter(LocalDateTime.now()));
    }

    @Override
    public String toString() {
        return "AuthResponse{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", typeUtilisateur=" + typeUtilisateur +
                ", forfait=" + forfait +
                '}';
    }
}
