package cm.monlogement.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un logement
 */
@Entity
@Table(name = "logements")
@EntityListeners(AuditingEntityListener.class)
public class Logement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre est requis")
    @Size(min = 5, max = 200, message = "Le titre doit contenir entre 5 et 200 caractères")
    @Column(nullable = false, length = 200)
    private String titre;

    @NotBlank(message = "La description est requise")
    @Size(min = 10, max = 2000, message = "La description doit contenir entre 10 et 2000 caractères")
    @Column(nullable = false, length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Le type de logement est requis")
    @Column(nullable = false)
    private TypeLogement type;

    @NotNull(message = "Le prix est requis")
    @DecimalMin(value = "1000", message = "Le prix minimum est de 1000 FCFA")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    @NotNull(message = "La surface est requise")
    @Min(value = 5, message = "La surface minimum est de 5 m²")
    @Column(nullable = false)
    private Integer surface;

    @NotNull(message = "Le nombre de pièces est requis")
    @Min(value = 1, message = "Le nombre de pièces minimum est de 1")
    @Column(name = "nombre_pieces", nullable = false)
    private Integer nombrePieces;

    // Localisation
    @NotBlank(message = "Le quartier est requis")
    @Column(nullable = false, length = 100)
    private String quartier;

    @Column(name = "sous_quartier", length = 100)
    private String sousQuartier;

    @NotBlank(message = "La ville est requise")
    @Column(nullable = false, length = 50)
    private String ville = "Yaoundé";

    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(precision = 10, scale = 7)
    private BigDecimal longitude;

    // État et visibilité
    @Column(nullable = false)
    private Boolean disponible = true;

    @Column(nullable = false)
    private Boolean actif = true;

    @Column(nullable = false)
    private Long vues = 0L;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeForfait forfait = TypeForfait.GRATUIT;

    @CreatedDate
    @Column(name = "date_publication", nullable = false, updatable = false)
    private LocalDateTime datePublication;

    @LastModifiedDate
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Column(name = "date_expiration")
    private LocalDateTime dateExpiration;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proprietaire_id", nullable = false)
    private User proprietaire;

    @OneToMany(mappedBy = "logement", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ImageLogement> images = new ArrayList<>();

    @OneToMany(mappedBy = "logement", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CommoditeLogement> commodites = new ArrayList<>();

    @OneToMany(mappedBy = "logement", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ReservationAchat> reservations = new ArrayList<>();

    // Constructeurs
    public Logement() {}

    public Logement(String titre, String description, TypeLogement type, 
                   BigDecimal prix, Integer surface, Integer nombrePieces,
                   String quartier, String ville, User proprietaire) {
        this.titre = titre;
        this.description = description;
        this.type = type;
        this.prix = prix;
        this.surface = surface;
        this.nombrePieces = nombrePieces;
        this.quartier = quartier;
        this.ville = ville;
        this.proprietaire = proprietaire;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TypeLogement getType() { return type; }
    public void setType(TypeLogement type) { this.type = type; }

    public BigDecimal getPrix() { return prix; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }

    public Integer getSurface() { return surface; }
    public void setSurface(Integer surface) { this.surface = surface; }

    public Integer getNombrePieces() { return nombrePieces; }
    public void setNombrePieces(Integer nombrePieces) { this.nombrePieces = nombrePieces; }

    public String getQuartier() { return quartier; }
    public void setQuartier(String quartier) { this.quartier = quartier; }

    public String getSousQuartier() { return sousQuartier; }
    public void setSousQuartier(String sousQuartier) { this.sousQuartier = sousQuartier; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }

    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }

    public Boolean getDisponible() { return disponible; }
    public void setDisponible(Boolean disponible) { this.disponible = disponible; }

    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }

    public Long getVues() { return vues; }
    public void setVues(Long vues) { this.vues = vues; }

    public TypeForfait getForfait() { return forfait; }
    public void setForfait(TypeForfait forfait) { this.forfait = forfait; }

    public LocalDateTime getDatePublication() { return datePublication; }
    public void setDatePublication(LocalDateTime datePublication) { this.datePublication = datePublication; }

    public LocalDateTime getDateModification() { return dateModification; }
    public void setDateModification(LocalDateTime dateModification) { this.dateModification = dateModification; }

    public LocalDateTime getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDateTime dateExpiration) { this.dateExpiration = dateExpiration; }

    public User getProprietaire() { return proprietaire; }
    public void setProprietaire(User proprietaire) { this.proprietaire = proprietaire; }

    public List<ImageLogement> getImages() { return images; }
    public void setImages(List<ImageLogement> images) { this.images = images; }

    public List<CommoditeLogement> getCommodites() { return commodites; }
    public void setCommodites(List<CommoditeLogement> commodites) { this.commodites = commodites; }

    public List<ReservationAchat> getReservations() { return reservations; }
    public void setReservations(List<ReservationAchat> reservations) { this.reservations = reservations; }

    // Méthodes utilitaires
    public void incrementerVues() {
        this.vues = (this.vues == null ? 0 : this.vues) + 1;
    }

    public String getLocalisation() {
        StringBuilder sb = new StringBuilder();
        if (sousQuartier != null && !sousQuartier.trim().isEmpty()) {
            sb.append(sousQuartier).append(", ");
        }
        sb.append(quartier).append(", ").append(ville);
        return sb.toString();
    }

    public boolean isExpire() {
        return dateExpiration != null && dateExpiration.isBefore(LocalDateTime.now());
    }

    public boolean isPremium() {
        return forfait == TypeForfait.PREMIUM;
    }

    public ImageLogement getImagePrincipale() {
        return images.stream()
                .filter(ImageLogement::isMain)
                .findFirst()
                .orElse(images.isEmpty() ? null : images.get(0));
    }

    @Override
    public String toString() {
        return "Logement{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", type=" + type +
                ", prix=" + prix +
                ", quartier='" + quartier + '\'' +
                ", ville='" + ville + '\'' +
                ", disponible=" + disponible +
                '}';
    }
}
