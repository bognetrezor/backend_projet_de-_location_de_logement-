package cm.monlogement.backend.entity;

/**
 * Énumération des statuts de paiement
 */
public enum StatutPaiement {
    PENDING("En attente", "warning"),
    SUCCESS("Succès", "success"),
    FAILED("Échec", "danger"),
    CANCELLED("Annulé", "secondary");

    private final String libelle;
    private final String cssClass;

    StatutPaiement(String libelle, String cssClass) {
        this.libelle = libelle;
        this.cssClass = cssClass;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getCssClass() {
        return cssClass;
    }

    public boolean isTerminal() {
        return this == SUCCESS || this == FAILED || this == CANCELLED;
    }

    public boolean isSuccess() {
        return this == SUCCESS;
    }
}
