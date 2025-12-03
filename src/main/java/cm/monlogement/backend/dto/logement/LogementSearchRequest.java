package cm.monlogement.backend.dto.logement;

import cm.monlogement.backend.entity.TypeLogement;

import java.math.BigDecimal;

/**
 * DTO pour la recherche de logements avec filtres
 */
public class LogementSearchRequest {
    
    private String search; // Recherche textuelle
    private TypeLogement type;
    private BigDecimal prixMin;
    private BigDecimal prixMax;
    private Integer surfaceMin;
    private Integer surfaceMax;
    private Integer nombrePieces;
    private String quartier;
    private String ville;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Double rayon; // en kilomètres
    private String sortBy = "datePublication"; // datePublication, prix, vues, pertinence
    private String sortOrder = "desc"; // asc, desc
    private Integer page = 0;
    private Integer size = 20;

    public LogementSearchRequest() {}

    // Getters et Setters
    public String getSearch() { return search; }
    public void setSearch(String search) { this.search = search; }

    public TypeLogement getType() { return type; }
    public void setType(TypeLogement type) { this.type = type; }

    public BigDecimal getPrixMin() { return prixMin; }
    public void setPrixMin(BigDecimal prixMin) { this.prixMin = prixMin; }

    public BigDecimal getPrixMax() { return prixMax; }
    public void setPrixMax(BigDecimal prixMax) { this.prixMax = prixMax; }

    public Integer getSurfaceMin() { return surfaceMin; }
    public void setSurfaceMin(Integer surfaceMin) { this.surfaceMin = surfaceMin; }

    public Integer getSurfaceMax() { return surfaceMax; }
    public void setSurfaceMax(Integer surfaceMax) { this.surfaceMax = surfaceMax; }

    public Integer getNombrePieces() { return nombrePieces; }
    public void setNombrePieces(Integer nombrePieces) { this.nombrePieces = nombrePieces; }

    public String getQuartier() { return quartier; }
    public void setQuartier(String quartier) { this.quartier = quartier; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }

    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }

    public Double getRayon() { return rayon; }
    public void setRayon(Double rayon) { this.rayon = rayon; }

    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }

    public String getSortOrder() { return sortOrder; }
    public void setSortOrder(String sortOrder) { this.sortOrder = sortOrder; }

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }

    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }

    // Méthodes utilitaires
    public boolean hasLocationFilter() {
        return latitude != null && longitude != null && rayon != null;
    }

    public boolean hasPriceFilter() {
        return prixMin != null || prixMax != null;
    }

    public boolean hasSurfaceFilter() {
        return surfaceMin != null || surfaceMax != null;
    }

    @Override
    public String toString() {
        return "LogementSearchRequest{" +
                "search='" + search + '\'' +
                ", type=" + type +
                ", prixMin=" + prixMin +
                ", prixMax=" + prixMax +
                ", quartier='" + quartier + '\'' +
                ", ville='" + ville + '\'' +
                ", sortBy='" + sortBy + '\'' +
                ", page=" + page +
                ", size=" + size +
                '}';
    }
}
