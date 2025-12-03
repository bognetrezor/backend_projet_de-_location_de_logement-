package cm.monlogement.backend.entity;

/**
 * Énumération des types de forfaits
 */
public enum TypeForfait {
    GRATUIT("Gratuit", 0, 1, 3, 30),
    PREMIUM("Premium", 5000, -1, -1, -1);

    private final String libelle;
    private final int prix; // Prix en FCFA
    private final int maxLogements; // -1 = illimité
    private final int maxPhotos; // -1 = illimité
    private final int dureeLimitee; // Durée en jours, -1 = illimité

    TypeForfait(String libelle, int prix, int maxLogements, int maxPhotos, int dureeLimitee) {
        this.libelle = libelle;
        this.prix = prix;
        this.maxLogements = maxLogements;
        this.maxPhotos = maxPhotos;
        this.dureeLimitee = dureeLimitee;
    }

    public String getLibelle() { return libelle; }
    public int getPrix() { return prix; }
    public int getMaxLogements() { return maxLogements; }
    public int getMaxPhotos() { return maxPhotos; }
    public int getDureeLimitee() { return dureeLimitee; }

    public boolean isIllimite() {
        return this == PREMIUM;
    }

    public boolean hasLimitationLogements() {
        return maxLogements > 0;
    }

    public boolean hasLimitationPhotos() {
        return maxPhotos > 0;
    }
}
