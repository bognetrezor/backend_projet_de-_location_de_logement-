package cm.monlogement.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Entité représentant une image/vidéo/gif d'un logement
 */
@Entity
@Table(name = "images_logement")
@EntityListeners(AuditingEntityListener.class)
public class ImageLogement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "L'URL est requise")
    @Column(nullable = false, length = 500)
    private String url;

    @Column(length = 200)
    private String alt;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Le type de média est requis")
    @Column(nullable = false)
    private TypeMedia type;

    @Column(name = "is_main", nullable = false)
    private Boolean isMain = false;

    @Column(name = "ordre_affichage")
    private Integer ordreAffichage = 0;

    @Column(name = "taille_fichier")
    private Long tailleFichier; // en bytes

    @Column(name = "nom_fichier_original", length = 200)
    private String nomFichierOriginal;

    @CreatedDate
    @Column(name = "date_upload", nullable = false, updatable = false)
    private LocalDateTime dateUpload;

    // Relation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logement_id", nullable = false)
    private Logement logement;

    // Constructeurs
    public ImageLogement() {}

    public ImageLogement(String url, String alt, TypeMedia type, Logement logement) {
        this.url = url;
        this.alt = alt;
        this.type = type;
        this.logement = logement;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getAlt() { return alt; }
    public void setAlt(String alt) { this.alt = alt; }

    public TypeMedia getType() { return type; }
    public void setType(TypeMedia type) { this.type = type; }

    public Boolean getIsMain() { return isMain; }
    public void setIsMain(Boolean isMain) { this.isMain = isMain; }
    
    public Boolean isMain() { return isMain; }

    public Integer getOrdreAffichage() { return ordreAffichage; }
    public void setOrdreAffichage(Integer ordreAffichage) { this.ordreAffichage = ordreAffichage; }

    public Long getTailleFichier() { return tailleFichier; }
    public void setTailleFichier(Long tailleFichier) { this.tailleFichier = tailleFichier; }

    public String getNomFichierOriginal() { return nomFichierOriginal; }
    public void setNomFichierOriginal(String nomFichierOriginal) { 
        this.nomFichierOriginal = nomFichierOriginal; 
    }

    public LocalDateTime getDateUpload() { return dateUpload; }
    public void setDateUpload(LocalDateTime dateUpload) { this.dateUpload = dateUpload; }

    public Logement getLogement() { return logement; }
    public void setLogement(Logement logement) { this.logement = logement; }

    // Méthodes utilitaires
    public String getTailleFormatee() {
        if (tailleFichier == null) return "Inconnu";
        
        if (tailleFichier < 1024) return tailleFichier + " B";
        if (tailleFichier < 1024 * 1024) return String.format("%.1f KB", tailleFichier / 1024.0);
        return String.format("%.1f MB", tailleFichier / (1024.0 * 1024.0));
    }

    @Override
    public String toString() {
        return "ImageLogement{" +
                "id=" + id +
                ", url='" + url + '\'' +
                ", type=" + type +
                ", isMain=" + isMain +
                ", logementId=" + (logement != null ? logement.getId() : null) +
                '}';
    }
}
