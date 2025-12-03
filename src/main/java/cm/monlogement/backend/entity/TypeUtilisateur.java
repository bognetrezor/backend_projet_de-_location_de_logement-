package cm.monlogement.backend.entity;

/**
 * Énumération des types d'utilisateurs
 */
public enum TypeUtilisateur {
    PROPRIETAIRE("Propriétaire"),
    LOCATAIRE("Locataire");

    private final String libelle;

    TypeUtilisateur(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
