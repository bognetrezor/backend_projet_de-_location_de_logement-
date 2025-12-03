package cm.monlogement.backend.dto.logement;

import cm.monlogement.backend.entity.TypeLogement;
import cm.monlogement.backend.entity.TypeForfait;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO pour la réponse d'un logement
 */
public class LogementResponse {
    
    private Long id;
    private String titre;
    private String description;
    private TypeLogement type;
    private BigDecimal prix;
    private Integer surface;
    private Integer nombrePieces;
    private String quartier;
    private String sousQuartier;
    private String ville;
    private String localisation;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Boolean disponible;
    private Boolean actif;
    private Long vues;
    private TypeForfait forfait;
    private LocalDateTime datePublication;
    private LocalDateTime dateModification;
    private LocalDateTime dateExpiration;
    
    // Propriétaire
    private Long proprietaireId;
    private String proprietaireNom;
    private String proprietairePrenom;
    private String proprietaireTelephone;
    
    // Images
    private List<ImageLogementResponse> images;
    private String imagePrincipale;
    
    // Commodités
    private List<String> commodites;
    
    // Statistiques
    private Integer nombreReservations;
    private Boolean isExpire;
    private Boolean isPremium;

    public LogementResponse() {}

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

    public String getLocalisation() { return localisation; }
    public void setLocalisation(String localisation) { this.localisation = localisation; }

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

    public Long getProprietaireId() { return proprietaireId; }
    public void setProprietaireId(Long proprietaireId) { this.proprietaireId = proprietaireId; }

    public String getProprietaireNom() { return proprietaireNom; }
    public void setProprietaireNom(String proprietaireNom) { this.proprietaireNom = proprietaireNom; }

    public String getProprietairePrenom() { return proprietairePrenom; }
    public void setProprietairePrenom(String proprietairePrenom) { this.proprietairePrenom = proprietairePrenom; }

    public String getProprietaireTelephone() { return proprietaireTelephone; }
    public void setProprietaireTelephone(String proprietaireTelephone) { this.proprietaireTelephone = proprietaireTelephone; }

    public List<ImageLogementResponse> getImages() { return images; }
    public void setImages(List<ImageLogementResponse> images) { this.images = images; }

    public String getImagePrincipale() { return imagePrincipale; }
    public void setImagePrincipale(String imagePrincipale) { this.imagePrincipale = imagePrincipale; }

    public List<String> getCommodites() { return commodites; }
    public void setCommodites(List<String> commodites) { this.commodites = commodites; }

    public Integer getNombreReservations() { return nombreReservations; }
    public void setNombreReservations(Integer nombreReservations) { this.nombreReservations = nombreReservations; }

    public Boolean getIsExpire() { return isExpire; }
    public void setIsExpire(Boolean isExpire) { this.isExpire = isExpire; }

    public Boolean getIsPremium() { return isPremium; }
    public void setIsPremium(Boolean isPremium) { this.isPremium = isPremium; }

    // Méthodes utilitaires
    public String getProprietaireNomComplet() {
        return proprietairePrenom + " " + proprietaireNom;
    }

    @Override
    public String toString() {
        return "LogementResponse{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", type=" + type +
                ", prix=" + prix +
                ", quartier='" + quartier + '\'' +
                ", ville='" + ville + '\'' +
                ", vues=" + vues +
                '}';
    }
}
