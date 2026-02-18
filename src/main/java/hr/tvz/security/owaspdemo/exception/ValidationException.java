package hr.tvz.security.owaspdemo.exception;

/**
 * Custom exception za validacijske greške
 * ✅ DOBRA PRAKSA A10: Specifične exception klase za različite tipove grešaka
 */
public class ValidationException extends RuntimeException {
    
    public ValidationException(String message) {
        super(message);
    }
    
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
