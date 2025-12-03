package cm.monlogement.backend.entity;

/**
 * Énumération des types de médias
 */
public enum TypeMedia {
    IMAGE("Image", new String[]{"jpg", "jpeg", "png", "webp"}),
    VIDEO("Vidéo", new String[]{"mp4", "avi", "mov"}),
    GIF("GIF", new String[]{"gif"});

    private final String libelle;
    private final String[] extensions;

    TypeMedia(String libelle, String[] extensions) {
        this.libelle = libelle;
        this.extensions = extensions;
    }

    public String getLibelle() {
        return libelle;
    }

    public String[] getExtensions() {
        return extensions;
    }

    public boolean isValidExtension(String extension) {
        if (extension == null) return false;
        String ext = extension.toLowerCase();
        for (String validExt : extensions) {
            if (validExt.equals(ext)) {
                return true;
            }
        }
        return false;
    }

    public static TypeMedia fromExtension(String extension) {
        if (extension == null) return null;
        String ext = extension.toLowerCase();
        
        for (TypeMedia type : values()) {
            if (type.isValidExtension(ext)) {
                return type;
            }
        }
        return null;
    }
}
