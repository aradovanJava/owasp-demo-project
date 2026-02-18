package hr.tvz.security.owaspdemo.exception;

import hr.tvz.security.owaspdemo.model.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * ✅ DOBRA PRAKSA A10: Centralizirano exception handling
 * 
 * GlobalExceptionHandler hvata sve exceptione na jednom mjestu i osigurava:
 * - Konzistentne error response-e
 * - User-friendly poruke (bez tehničkih detalja)
 * - Pravilno logiranje grešaka
 * - Bez stack trace-ova u produkciji
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final Logger securityLogger = LoggerFactory.getLogger("SECURITY_EVENTS");

    /**
     * ✅ DOBRA PRAKSA A10: Hvatanje validation exceptiona
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            ValidationException ex, 
            HttpServletRequest request) {
        
        // ✅ DOBRA PRAKSA A09: Logiranje na odgovarajućem levelu
        logger.warn("Validation error: {} on path: {}", ex.getMessage(), request.getRequestURI());
        
        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            "Bad Request",
            ex.getMessage(), // User-friendly poruka
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * ✅ DOBRA PRAKSA A10: Hvatanje resource not found exceptiona
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(
            ResourceNotFoundException ex, 
            HttpServletRequest request) {
        
        logger.warn("Resource not found: {} on path: {}", ex.getMessage(), request.getRequestURI());
        
        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.NOT_FOUND.value(),
            "Not Found",
            ex.getMessage(),
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * ✅ DOBRA PRAKSA A10: Hvatanje Bean Validation grešaka
     * Ovo hvata greške od @Valid anotacije
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        
        logger.warn("Validation errors on path: {}", request.getRequestURI());
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
            
            // ✅ DOBRA PRAKSA A09: Logiranje svih validation errora
            logger.debug("Field '{}' validation failed: {}", fieldName, errorMessage);
        });
        
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Validation Failed");
        response.put("message", "Invalid input data");
        response.put("errors", errors);
        response.put("path", request.getRequestURI());
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * ✅ DOBRA PRAKSA A10: Hvatanje svih ostalih neočekivanih exceptiona
     * Ovo je "safety net" koji hvata sve što nije specifično obrađeno
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception ex, 
            HttpServletRequest request) {
        
        // ✅ DOBRA PRAKSA A09: Logiranje na ERROR levelu s cijelim stack trace-om
        logger.error("Unexpected error occurred on path: {}", request.getRequestURI(), ex);
        
        // ✅ DOBRA PRAKSA A09: Logiranje u security log ako je ozbiljna greška
        securityLogger.error("System error on path: {} - {}", 
                           request.getRequestURI(), 
                           ex.getClass().getSimpleName());
        
        // ✅ DOBRA PRAKSA A10: Generička poruka za korisnika (BEZ stack trace-a!)
        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Internal Server Error",
            "An unexpected error occurred. Please try again later.",
            request.getRequestURI()
        );
        
        // ⚠️ VAŽNO: U development modu možemo dodati detalje, ali NE u produkciji!
        // Ovo bi trebalo biti konfigurirano preko application properties
        // if (isDevelopmentMode) {
        //     error.setDetails(ex.getMessage());
        // }
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    /**
     * ✅ DOBRA PRAKSA A10: Specifično hvatanje Runtime exceptiona
     * Za greške koje očekujemo mogu biti bacane
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(
            RuntimeException ex, 
            HttpServletRequest request) {
        
        // ✅ DOBRA PRAKSA A09: Različiti logging level ovisno o tipu greške
        if (ex instanceof IllegalArgumentException) {
            logger.warn("Runtime error (IllegalArgument): {} on path: {}", 
                       ex.getMessage(), request.getRequestURI());
        } else {
            logger.error("Runtime error on path: {}", request.getRequestURI(), ex);
        }
        
        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Internal Server Error",
            ex.getMessage() != null && !ex.getMessage().isEmpty() 
                ? ex.getMessage() 
                : "An error occurred while processing your request",
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
