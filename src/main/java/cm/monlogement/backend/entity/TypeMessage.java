package cm.monlogement.backend.entity;

/**
 * Énumération pour les types de messages
 */
public enum TypeMessage {
    TEXT("Message texte"),
    IMAGE("Image"),
    DOCUMENT("Document"),
    SYSTEM("Message système"),
    RESERVATION("Message de réservation"),
    VALIDATION("Message de validation");

    private final String description;

    TypeMessage(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return description;
    }
}
