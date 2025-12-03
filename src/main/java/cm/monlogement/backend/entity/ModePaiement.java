package cm.monlogement.backend.entity;

/**
 * Énumération des modes de paiement
 */
public enum ModePaiement {
    MTN("MTN Mobile Money", "mtn"),
    ORANGE("Orange Money", "orange");

    private final String libelle;
    private final String code;

    ModePaiement(String libelle, String code) {
        this.libelle = libelle;
        this.code = code;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getCode() {
        return code;
    }

    public static ModePaiement fromCode(String code) {
        for (ModePaiement mode : values()) {
            if (mode.code.equalsIgnoreCase(code)) {
                return mode;
            }
        }
        return null;
    }
}
