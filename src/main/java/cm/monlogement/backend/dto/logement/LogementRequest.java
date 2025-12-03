package cm.monlogement.backend.dto.logement;

import cm.monlogement.backend.entity.TypeLogement;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO pour la création/modification d'un logement
 */
public class LogementRequest {
    
    @NotBlank(message = "Le titre est requis")
    @Size(min = 5, max = 200, message = "Le titre doit contenir entre 5 et 200 caractères")
    private String titre;

    @NotBlank(message = "La description est requise")
    @Size(min = 10, max = 2000, message = "La description doit contenir entre 10 et 2000 caractères")
    private String description;

    @NotNull(message = "Le type de logement est requis")
    private TypeLogement type;

    @NotNull(message = "Le prix est requis")
    @DecimalMin(value = "1000", message = "Le prix minimum est de 1000 FCFA")
    private BigDecimal prix;

    @NotNull(message = "La surface est requise")
    @Min(value = 5, message = "La surface minimum est de 5 m²")
    private Integer surface;

    @NotNull(message = "Le nombre de pièces est requis")
    @Min(value = 1, message = "Le nombre de pièces minimum est de 1")
    private Integer nombrePieces;

    @NotBlank(message = "Le quartier est requis")
    private String quartier;

    private String sousQuartier;

    @NotBlank(message = "La ville est requise")
    private String ville = "Yaoundé";

    private BigDecimal latitude;
    private BigDecimal longitude;

    public LogementRequest() {}

    // Getters et Setters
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

    @Override
    public String toString() {
        return "LogementRequest{" +
                "titre='" + titre + '\'' +
                ", type=" + type +
                ", prix=" + prix +
                ", surface=" + surface +
                ", nombrePieces=" + nombrePieces +
                ", quartier='" + quartier + '\'' +
                ", ville='" + ville + '\'' +
                '}';
    }
}
