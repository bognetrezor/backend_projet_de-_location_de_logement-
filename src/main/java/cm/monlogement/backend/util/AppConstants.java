package cm.monlogement.backend.util;

/**
 * Constantes de l'application
 */
public final class AppConstants {

    private AppConstants() {
        // Classe utilitaire - constructeur privé
    }

    // Pagination
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    public static final String DEFAULT_SORT_BY = "dateCreation";
    public static final String DEFAULT_SORT_DIRECTION = "desc";

    // JWT
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String HEADER_STRING = "Authorization";
    
    // Upload de fichiers
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    public static final String[] ALLOWED_IMAGE_EXTENSIONS = {"jpg", "jpeg", "png", "webp"};
    public static final String[] ALLOWED_VIDEO_EXTENSIONS = {"mp4", "avi", "mov"};
    
    // Forfaits
    public static final int FORFAIT_GRATUIT_MAX_LOGEMENTS = 1;
    public static final int FORFAIT_GRATUIT_MAX_PHOTOS = 3;
    public static final int FORFAIT_GRATUIT_DUREE_JOURS = 30;
    
    // Simulation paiements
    public static final String NUMERO_SUCCES_GARANTI = "00";
    public static final String NUMERO_ECHEC_GARANTI = "99";
    public static final String NUMERO_DELAI_PROLONGE = "77";
    public static final String NUMERO_ERREUR_TECHNIQUE = "88";
    public static final String NUMERO_INVALIDE = "55";
    
    // Messages
    public static final String MESSAGE_UNAUTHORIZED = "Accès non autorisé";
    public static final String MESSAGE_FORBIDDEN = "Accès interdit";
    public static final String MESSAGE_NOT_FOUND = "Ressource non trouvée";
    public static final String MESSAGE_BAD_REQUEST = "Requête invalide";
    public static final String MESSAGE_INTERNAL_ERROR = "Erreur interne du serveur";
    
    // Validation
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MAX_PASSWORD_LENGTH = 100;
    public static final int MIN_TITLE_LENGTH = 5;
    public static final int MAX_TITLE_LENGTH = 200;
    public static final int MIN_DESCRIPTION_LENGTH = 10;
    public static final int MAX_DESCRIPTION_LENGTH = 2000;
    
    // Formats de date
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String TIMESTAMP_FORMAT = "yyyyMMdd_HHmmss";
    
    // Cache
    public static final String CACHE_LOGEMENTS = "logements";
    public static final String CACHE_USERS = "users";
    public static final String CACHE_STATS = "stats";
    
    // Patterns de validation
    public static final String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$";
    public static final String PHONE_PATTERN = "^6[0-9]{8}$"; // Format camerounais
    public static final String PASSWORD_PATTERN = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d@$!%*?&]{6,}$";
    
    // Codes d'erreur business
    public static final String ERROR_USER_EXISTS = "USER_EXISTS";
    public static final String ERROR_INVALID_CREDENTIALS = "INVALID_CREDENTIALS";
    public static final String ERROR_EXPIRED_TOKEN = "EXPIRED_TOKEN";
    public static final String ERROR_FORFAIT_LIMIT = "FORFAIT_LIMIT";
    public static final String ERROR_LOGEMENT_UNAVAILABLE = "LOGEMENT_UNAVAILABLE";
    public static final String ERROR_PAYMENT_FAILED = "PAYMENT_FAILED";
    
    // URLs et chemins
    public static final String UPLOADS_PATH = "uploads/";
    public static final String LOGEMENTS_IMAGES_PATH = "uploads/logements/";
    public static final String USERS_IMAGES_PATH = "uploads/users/";
    
    // Limites métier
    public static final int MIN_PRICE = 1000; // FCFA
    public static final int MAX_PRICE = 10000000; // FCFA
    public static final int MIN_SURFACE = 5; // m²
    public static final int MAX_SURFACE = 1000; // m²
    public static final int MIN_PIECES = 1;
    public static final int MAX_PIECES = 20;
    public static final int MIN_DUREE_LOCATION = 1; // mois
    public static final int MAX_DUREE_LOCATION = 60; // mois
    
    // Configuration géographique
    public static final double CAMEROUN_LAT_MIN = 1.0;
    public static final double CAMEROUN_LAT_MAX = 13.0;
    public static final double CAMEROUN_LNG_MIN = 8.0;
    public static final double CAMEROUN_LNG_MAX = 16.0;
    public static final double DEFAULT_SEARCH_RADIUS = 10.0; // km
    
    // Statuts HTTP personnalisés
    public static final int HTTP_UNPROCESSABLE_ENTITY = 422;
    public static final int HTTP_TOO_MANY_REQUESTS = 429;
    
    // Messages de succès
    public static final String SUCCESS_USER_CREATED = "Utilisateur créé avec succès";
    public static final String SUCCESS_USER_UPDATED = "Utilisateur mis à jour avec succès";
    public static final String SUCCESS_LOGEMENT_CREATED = "Logement créé avec succès";
    public static final String SUCCESS_LOGEMENT_UPDATED = "Logement mis à jour avec succès";
    public static final String SUCCESS_RESERVATION_CREATED = "Réservation créée avec succès";
    public static final String SUCCESS_PAYMENT_PROCESSED = "Paiement traité avec succès";
    
    // Configuration par défaut
    public static final String DEFAULT_VILLE = "Yaoundé";
    public static final String DEFAULT_COUNTRY = "Cameroun";
    public static final String DEFAULT_CURRENCY = "FCFA";
    public static final String DEFAULT_TIMEZONE = "Africa/Douala";
    
    // Régex utiles
    public static final String UUID_REGEX = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";
    public static final String NUMERIC_REGEX = "^[0-9]+$";
    public static final String ALPHA_NUMERIC_REGEX = "^[a-zA-Z0-9]+$";
    
    // Headers HTTP personnalisés
    public static final String HEADER_TOTAL_COUNT = "X-Total-Count";
    public static final String HEADER_PAGE_NUMBER = "X-Page-Number";
    public static final String HEADER_PAGE_SIZE = "X-Page-Size";
    public static final String HEADER_REQUEST_ID = "X-Request-ID";
}
