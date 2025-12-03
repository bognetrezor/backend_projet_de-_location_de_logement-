package cm.monlogement.backend.exception;

/**
 * Exception levée quand un utilisateur n'a pas les autorisations nécessaires
 */
public class UnauthorizedException extends RuntimeException {
    
    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}
