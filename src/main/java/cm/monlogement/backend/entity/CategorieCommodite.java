package cm.monlogement.backend.entity;

/**
 * Énumération des catégories de commodités
 */
public enum CategorieCommodite {
    EQUIPEMENTS("Équipements", "home"),
    SECURITE("Sécurité", "shield"),
    CONFORT("Confort", "heart"),
    SERVICES("Services", "settings"),
    PROXIMITE("Proximité", "map-pin");

    private final String libelle;
    private final String icon;

    CategorieCommodite(String libelle, String icon) {
        this.libelle = libelle;
        this.icon = icon;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getIcon() {
        return icon;
    }
}
