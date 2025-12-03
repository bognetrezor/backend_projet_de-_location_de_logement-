package cm.monlogement.backend.entity;

/**
 * Énumération des types de logements
 */
public enum TypeLogement {
    CHAMBRE("Chambre"),
    STUDIO("Studio"),
    APPARTEMENT("Appartement"),
    MAISON("Maison");

    private final String libelle;

    TypeLogement(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
