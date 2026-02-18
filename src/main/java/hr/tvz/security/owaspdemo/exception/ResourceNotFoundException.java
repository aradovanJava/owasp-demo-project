package hr.tvz.security.owaspdemo.exception;

/**
 * Custom exception za slučajeve kad resurs nije pronađen
 * ✅ DOBRA PRAKSA A10: Specifične exception klase
 */
public class ResourceNotFoundException extends RuntimeException {
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
