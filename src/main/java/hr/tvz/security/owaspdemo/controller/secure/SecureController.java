package hr.tvz.security.owaspdemo.controller.secure;

import hr.tvz.security.owaspdemo.exception.ResourceNotFoundException;
import hr.tvz.security.owaspdemo.exception.ValidationException;
import hr.tvz.security.owaspdemo.model.LoginRequest;
import hr.tvz.security.owaspdemo.model.User;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * ✅ SECURE CONTROLLER - DOBRE PRAKSE ✅
 * 
 * Ovaj controller demonstrira DOBRE PRAKSE za:
 * - A09:2025 Logging & Alerting Failures
 * - A10:2025 Mishandling of Exceptional Conditions
 * 
 * Ovaj kod pokazuje kako pravilno implementirati logging i exception handling.
 */
@RestController
@RequestMapping("/api/secure")
public class SecureController {

    // ✅ DOBRA PRAKSA A09: Korištenje SLF4J loggera
    private static final Logger logger = LoggerFactory.getLogger(SecureController.class);
    
    // ✅ DOBRA PRAKSA A09: Poseban security logger za sigurnosne događaje
    private static final Logger securityLogger = LoggerFactory.getLogger("SECURITY_EVENTS");

    /**
     * ✅ DOBRA PRAKSA A09: Pravilno logiranje bez osjetljivih podataka
     * ✅ DOBRA PRAKSA A10: Pravilno exception handling
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        // ✅ DOBRA PRAKSA A09: Generiranje request ID-a za praćenje
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        
        try {
            // ✅ DOBRA PRAKSA A09: Logiranje samo username-a, NE i lozinke
            logger.info("Login attempt for user: {}", maskUsername(loginRequest.getUsername()));
            
            // Simulacija autentifikacije
            if ("admin".equals(loginRequest.getUsername()) && 
                "password123".equals(loginRequest.getPassword())) {
                
                // ✅ DOBRA PRAKSA A09: Logiranje važnih sigurnosnih događaja
                securityLogger.info("Successful login for user: {} from IP: {} [RequestID: {}]", 
                                  maskUsername(loginRequest.getUsername()), 
                                  "127.0.0.1", // U produkciji: HttpServletRequest.getRemoteAddr()
                                  requestId);
                
                Map<String, String> response = new HashMap<>();
                response.put("token", "secret-jwt-token-12345"); // U produkciji: generiraj pravi JWT
                response.put("message", "Login successful");
                response.put("requestId", requestId);
                
                return ResponseEntity.ok(response);
                
            } else {
                // ✅ DOBRA PRAKSA A09: Logiranje neuspješnih pokušaja (security monitoring)
                securityLogger.warn("Failed login attempt for user: {} from IP: {} [RequestID: {}]", 
                                  maskUsername(loginRequest.getUsername()),
                                  "127.0.0.1",
                                  requestId);
                
                // ✅ DOBRA PRAKSA A10: Generička poruka greške koja ne otkriva detalje
                Map<String, String> error = new HashMap<>();
                error.put("message", "Invalid credentials");
                error.put("requestId", requestId);
                
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }
            
        } finally {
            // ✅ DOBRA PRAKSA A09: Čišćenje MDC konteksta
            MDC.clear();
        }
    }

    /**
     * ✅ DOBRA PRAKSA A10: Specifične custom exceptions umjesto generičkih
     * ✅ DOBRA PRAKSA A09: Strukturirano logiranje s kontekstom
     */
    @GetMapping("/user/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        
        try {
            // ✅ DOBRA PRAKSA A09: DEBUG level za razvojne informacije
            logger.debug("Fetching user with ID: {} [RequestID: {}]", id, requestId);
            
            // ✅ DOBRA PRAKSA A10: Validacija s specifičnim exceptionima
            if (id == null || id <= 0) {
                throw new ValidationException("User ID must be a positive number");
            }
            
            if (id == 999) {
                // ✅ DOBRA PRAKSA A10: Custom exception bez tehničkih detalja
                throw new ResourceNotFoundException("User with ID " + id + " not found");
            }
            
            // Simulacija pronalaska korisnika
            User user = new User(id, "john_doe", "john@example.com", "USER", true);
            
            // ✅ DOBRA PRAKSA A09: Logiranje bez osjetljivih podataka
            // User.toString() je već override-an da ne pokazuje password
            logger.info("Successfully retrieved user: {} [RequestID: {}]", 
                       maskUsername(user.getUsername()), requestId);
            
            // ✅ DOBRA PRAKSA: NE vraćaj lozinku u responsu
            User safeUser = new User(user.getId(), user.getUsername(), 
                                    user.getEmail(), user.getRole(), user.isActive());
            
            return ResponseEntity.ok(safeUser);
            
        } catch (ValidationException | ResourceNotFoundException e) {
            // ✅ DOBRA PRAKSA A09: Logiranje greške s kontekstom
            logger.warn("User fetch failed: {} [RequestID: {}]", e.getMessage(), requestId);
            
            // ✅ DOBRA PRAKSA A10: User-friendly poruka, bez stack trace-a
            // GlobalExceptionHandler će uhvatiti ove exceptione
            throw e;
            
        } catch (Exception e) {
            // ✅ DOBRA PRAKSA A09: Logiranje neočekivanih grešaka s detaljima
            logger.error("Unexpected error while fetching user ID: {} [RequestID: {}]", 
                        id, requestId, e);
            
            // ✅ DOBRA PRAKSA A10: Generička poruka za korisnika
            throw new RuntimeException("An unexpected error occurred. Please try again later.");
            
        } finally {
            MDC.clear();
        }
    }

    /**
     * ✅ DOBRA PRAKSA A09: Pravilno logiranje grešaka
     * ✅ DOBRA PRAKSA A10: Pravilno hvatanje specifičnih exceptiona
     */
    @GetMapping("/file/{filename}")
    public ResponseEntity<?> readFile(@PathVariable String filename) {
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        
        try {
            // ✅ DOBRA PRAKSA A09: INFO level za važne operacije
            logger.info("File read request: {} [RequestID: {}]", filename, requestId);
            
            // ✅ DOBRA PRAKSA: Validacija i sanitizacija input-a
            if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
                // ✅ DOBRA PRAKSA A09: Logiranje sigurnosnog incidenta
                securityLogger.warn("Path traversal attempt detected: {} [RequestID: {}]", 
                                  filename, requestId);
                throw new AccessDeniedException("Invalid file path");
            }
            
            // ✅ DOBRA PRAKSA: Korištenje sigurnog path handlinga
            Path basePath = Paths.get("/var/data");
            Path filePath = basePath.resolve(filename).normalize();
            
            // ✅ DOBRA PRAKSA: Provjera da file ostaje unutar dopuštenog direktorija
            if (!filePath.startsWith(basePath)) {
                securityLogger.warn("Path traversal attempt with normalized path: {} [RequestID: {}]", 
                                  filePath, requestId);
                throw new AccessDeniedException("Access denied");
            }
            
            // ✅ DOBRA PRAKSA A10: Try-with-resources za automatsko zatvaranje resursa
            try (FileInputStream fis = new FileInputStream(filePath.toFile())) {
                byte[] data = fis.readAllBytes();
                
                logger.info("File read successfully: {} bytes [RequestID: {}]", 
                          data.length, requestId);
                
                return ResponseEntity.ok(Map.of(
                    "message", "File read successfully",
                    "size", data.length,
                    "requestId", requestId
                ));
            }
            
        } catch (AccessDeniedException e) {
            // ✅ DOBRA PRAKSA A09: Logiranje security exceptiona
            securityLogger.warn("Access denied for file: {} [RequestID: {}]", 
                              filename, requestId);
            
            // ✅ DOBRA PRAKSA A10: User-friendly poruka
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                        "message", "Access denied",
                        "requestId", requestId
                    ));
            
        } catch (IOException e) {
            // ✅ DOBRA PRAKSA A09: Logiranje greške s potrebnim kontekstom
            logger.error("Error reading file: {} [RequestID: {}]", filename, requestId, e);
            
            // ✅ DOBRA PRAKSA A10: Generička poruka, stack trace samo u logovima
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                        "message", "Error reading file",
                        "requestId", requestId
                    ));
            
        } finally {
            MDC.clear();
        }
    }

    /**
     * ✅ DOBRA PRAKSA: Korištenje Bean Validation (@Valid)
     * ✅ DOBRA PRAKSA A09: Strukturirano logiranje
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody User user) {
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        
        try {
            // ✅ DOBRA PRAKSA A09: Logiranje s maskiranim osjetljivim podacima
            logger.info("User registration request for username: {} [RequestID: {}]", 
                       maskUsername(user.getUsername()), requestId);
            
            // Dodatna validacija
            if (user.getUsername() != null && user.getUsername().length() < 3) {
                // ✅ DOBRA PRAKSA A10: User-friendly validation message
                throw new ValidationException("Username must be at least 3 characters long");
            }
            
            // Simulacija registracije
            user.setId(123L);
            
            // ✅ DOBRA PRAKSA A09: Logiranje uspješnog događaja
            securityLogger.info("New user registered: {} [RequestID: {}]", 
                              maskUsername(user.getUsername()), requestId);
            
            // ✅ DOBRA PRAKSA: Vraćanje korisnika BEZ lozinke
            User safeUser = new User(user.getId(), user.getUsername(), 
                                    user.getEmail(), user.getRole(), user.isActive());
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                        "user", safeUser,
                        "message", "User registered successfully",
                        "requestId", requestId
                    ));
            
        } catch (ValidationException e) {
            logger.warn("Validation failed for user registration: {} [RequestID: {}]", 
                       e.getMessage(), requestId);
            throw e;
            
        } catch (Exception e) {
            logger.error("Error during user registration [RequestID: {}]", requestId, e);
            throw new RuntimeException("Registration failed. Please try again later.");
            
        } finally {
            MDC.clear();
        }
    }

    /**
     * ✅ DOBRA PRAKSA A09: Pravilno logiranje kritičnih sigurnosnih događaja
     * ✅ DOBRA PRAKSA A10: Specifično exception handling
     */
    @DeleteMapping("/user/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        MDC.put("operation", "DELETE_USER");
        MDC.put("userId", String.valueOf(id));
        
        try {
            // ✅ DOBRA PRAKSA A09: Kritične operacije se logiraju na WARN ili ERROR levelu
            securityLogger.warn("User deletion request for ID: {} [RequestID: {}]", id, requestId);
            
            // Validacija
            if (id == null || id <= 0) {
                throw new ValidationException("Invalid user ID");
            }
            
            // Provjera permission-a (simulacija)
            if (id == 1L) {
                // ✅ DOBRA PRAKSA A09: Logiranje pokušaja nedopuštene akcije
                securityLogger.error("Attempt to delete protected admin user (ID: 1) [RequestID: {}]", 
                                   requestId);
                
                // ✅ DOBRA PRAKSA A10: Specifična poruka bez tehničkih detalja
                throw new ValidationException("This user cannot be deleted");
            }
            
            // Simulacija uspješnog brisanja
            securityLogger.warn("User deleted successfully: ID={} [RequestID: {}]", id, requestId);
            
            return ResponseEntity.ok(Map.of(
                "message", "User deleted successfully",
                "requestId", requestId
            ));
            
        } catch (ValidationException e) {
            logger.warn("User deletion validation failed: {} [RequestID: {}]", 
                       e.getMessage(), requestId);
            throw e;
            
        } catch (Exception e) {
            logger.error("Error deleting user ID: {} [RequestID: {}]", id, requestId, e);
            throw new RuntimeException("Failed to delete user. Please try again later.");
            
        } finally {
            MDC.clear();
        }
    }

    /**
     * ✅ DOBRA PRAKSA A09: Helper metoda za maskiranje username-a u logovima
     */
    private String maskUsername(String username) {
        if (username == null || username.length() <= 2) {
            return "***";
        }
        return username.charAt(0) + "***" + username.charAt(username.length() - 1);
    }
}
