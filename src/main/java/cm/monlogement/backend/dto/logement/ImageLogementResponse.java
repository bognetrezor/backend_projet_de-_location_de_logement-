package cm.monlogement.backend.dto.logement;

import cm.monlogement.backend.entity.TypeMedia;

/**
 * DTO pour les images de logement
 */
public class ImageLogementResponse {
    
    private Long id;
    private String url;
    private String fileName;
    private TypeMedia type;
    private Boolean isMain;
    private String description;

    public ImageLogementResponse() {}

    public ImageLogementResponse(Long id, String url, String fileName, 
                               TypeMedia type, Boolean isMain, String description) {
        this.id = id;
        this.url = url;
        this.fileName = fileName;
        this.type = type;
        this.isMain = isMain;
        this.description = description;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public TypeMedia getType() { return type; }
    public void setType(TypeMedia type) { this.type = type; }

    public Boolean getIsMain() { return isMain; }
    public void setIsMain(Boolean isMain) { this.isMain = isMain; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return "ImageLogementResponse{" +
                "id=" + id +
                ", fileName='" + fileName + '\'' +
                ", type=" + type +
                ", isMain=" + isMain +
                '}';
    }
}
