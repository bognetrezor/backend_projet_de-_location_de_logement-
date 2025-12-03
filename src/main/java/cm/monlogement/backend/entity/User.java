package cm.monlogement.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un utilisateur de l'application
 */
@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est requis")
    @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    @Column(nullable = false, length = 50)
    private String nom;

    @NotBlank(message = "Le prénom est requis")
    @Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
    @Column(nullable = false, length = 50)
    private String prenom;

    @Email(message = "Format d'email invalide")
    @NotBlank(message = "L'email est requis")
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @NotBlank(message = "Le mot de passe est requis")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
    @Column(nullable = false)
    private String password;

    @NotBlank(message = "Le téléphone est requis")
    @Column(nullable = false, length = 20)
    private String telephone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeUtilisateur type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeForfait forfait = TypeForfait.GRATUIT;

    @Column(name = "forfait_expiration")
    private LocalDateTime forfaitExpiration;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(nullable = false)
    private Boolean actif = true;

    @Column(name = "email_verifie")
    private Boolean emailVerifie = false;

    @Column(name = "code_verification")
    private String codeVerification;

    @CreatedDate
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    // Relations
    @OneToMany(mappedBy = "proprietaire", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Logement> logements = new ArrayList<>();

    @OneToMany(mappedBy = "acheteur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ReservationAchat> reservations = new ArrayList<>();

    // Constructeurs
    public User() {}

    public User(String nom, String prenom, String email, String password, 
                String telephone, TypeUtilisateur type) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.password = password;
        this.telephone = telephone;
        this.type = type;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public TypeUtilisateur getType() { return type; }
    public void setType(TypeUtilisateur type) { this.type = type; }

    public TypeForfait getForfait() { return forfait; }
    public void setForfait(TypeForfait forfait) { this.forfait = forfait; }

    public LocalDateTime getForfaitExpiration() { return forfaitExpiration; }
    public void setForfaitExpiration(LocalDateTime forfaitExpiration) { 
        this.forfaitExpiration = forfaitExpiration; 
    }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }

    public Boolean getEmailVerifie() { return emailVerifie; }
    public void setEmailVerifie(Boolean emailVerifie) { this.emailVerifie = emailVerifie; }

    public String getCodeVerification() { return codeVerification; }
    public void setCodeVerification(String codeVerification) { 
        this.codeVerification = codeVerification; 
    }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateModification() { return dateModification; }
    public void setDateModification(LocalDateTime dateModification) { 
        this.dateModification = dateModification; 
    }

    public List<Logement> getLogements() { return logements; }
    public void setLogements(List<Logement> logements) { this.logements = logements; }

    public List<ReservationAchat> getReservations() { return reservations; }
    public void setReservations(List<ReservationAchat> reservations) { 
        this.reservations = reservations; 
    }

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
        return "User{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", email='" + email + '\'' +
                ", type=" + type +
                ", forfait=" + forfait +
                '}';
    }
}
