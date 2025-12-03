package cm.monlogement.backend.entity;

/**
 * Énumération des statuts de réservation
 */
public enum StatutReservation {
    EN_ATTENTE("En attente", "warning"),
    CONFIRME("Confirmé", "success"),
    ANNULE("Annulé", "danger"),
    TERMINEE("Terminée", "info");

    private final String libelle;
    private final String cssClass;

    StatutReservation(String libelle, String cssClass) {
        this.libelle = libelle;
        this.cssClass = cssClass;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getCssClass() {
        return cssClass;
    }

    public boolean isActif() {
        return this == EN_ATTENTE || this == CONFIRME;
    }

    public boolean isTerminal() {
        return this == ANNULE || this == TERMINEE;
    }
}
