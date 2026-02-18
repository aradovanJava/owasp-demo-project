package hr.tvz.security.owaspdemo.controller.vulnerable;

import hr.tvz.security.owaspdemo.model.LoginRequest;
import hr.tvz.security.owaspdemo.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * ⚠️ VULNERABLE CONTROLLER - LOŠE PRAKSE ⚠️
 * 
 * Ovaj controller demonstrira LOŠE PRAKSE za:
 * - A09:2025 Logging & Alerting Failures
 * - A10:2025 Mishandling of Exceptional Conditions
 * 
 * NE KORISTITI OVAJ KOD U PRODUKCIJI!
 */
@RestController
@RequestMapping("/api/vulnerable")
public class VulnerableController {

    // ❌ LOŠA PRAKSA A09: Korištenje System.out umjesto loggera
    // private static final Logger logger = LoggerFactory.getLogger(VulnerableController.class);
    
    private static final Logger logger = LoggerFactory.getLogger(VulnerableController.class);

    /**
     * ❌ LOŠA PRAKSA A09: Logiranje osjetljivih podataka
     * - Lozinka se logira u plaintext-u
     * - Email i username se logiraju bez maskiranja
     * - Nema pravilnog security event logginga
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        // ❌ LOŠA PRAKSA A09: Logiranje cijelog request objekta s lozinkom!
        System.out.println("Login attempt: " + loginRequest);
        
        // ❌ LOŠA PRAKSA A09: Direktno logiranje lozinke
        logger.info("User {} is trying to login with password: {}", 
                    loginRequest.getUsername(), 
                    loginRequest.getPassword());
        
        // Simulacija autentifikacije
        if ("admin".equals(loginRequest.getUsername()) && 
            "password123".equals(loginRequest.getPassword())) {
            
            // ❌ LOŠA PRAKSA A09: Nedovoljan logging važnog sigurnosnog događaja
            System.out.println("Login successful");
            
            Map<String, String> response = new HashMap<>();
            response.put("token", "secret-jwt-token-12345");
            response.put("message", "Login successful");
            return ResponseEntity.ok(response);
        } else {
            // ❌ LOŠA PRAKSA A09: Nema logiranja neuspješnih pokušaja prijave
            // ❌ LOŠA PRAKSA A10: Previše detaljne poruke greške
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Login failed for user: " + loginRequest.getUsername() + 
                          " with password: " + loginRequest.getPassword());
        }
    }

    /**
     * ❌ LOŠA PRAKSA A10: Neadekvatno exception handling
     * - Stack trace se vraća korisniku
     * - Otkrivaju se detalji implementacije
     * - Prazan catch blok
     */
    @GetMapping("/user/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        try {
            // ❌ LOŠA PRAKSA A09: Prekomjerno logiranje bez razine važnosti
            System.out.println("Getting user with ID: " + id);
            System.out.println("Connecting to database...");
            System.out.println("Database URL: jdbc:mysql://localhost:3306/mydb");
            System.out.println("Database user: root");
            System.out.println("Database password: admin123");
            
            // Simulacija database operacije koja baca exception
            if (id == null || id <= 0) {
                // ❌ LOŠA PRAKSA A10: Bacanje generičkog exceptiona
                throw new Exception("Invalid user ID: " + id);
            }
            
            if (id == 999) {
                // ❌ LOŠA PRAKSA A10: Bacanje SQL exceptiona koji otkriva strukturu baze
                throw new SQLException("Table 'users' doesn't exist in database 'mydb'");
            }
            
            // Simulacija korisnika
            User user = new User(id, "john_doe", "john@example.com", "password123", "USER", true);
            
            // ❌ LOŠA PRAKSA A09: Logiranje cijelog objekta s lozinkom
            logger.info("Retrieved user: {}", user);
            
            return ResponseEntity.ok(user);
            
        } catch (SQLException e) {
            // ❌ LOŠA PRAKSA A10: Vraćanje cijelog stack trace-a korisniku
            e.printStackTrace(); // ❌ Ispis u System.err
            
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Database Error");
            error.put("message", e.getMessage());
            error.put("sqlState", e.getSQLState());
            error.put("errorCode", e.getErrorCode());
            error.put("stackTrace", e.getStackTrace());
            
            // ❌ Otkrivanje detaljne greške korisniku
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            
        } catch (Exception e) {
            // ❌ LOŠA PRAKSA A10: Hvatanje generičkog exceptiona
            // ❌ LOŠA PRAKSA A10: Vraćanje stack trace-a
            e.printStackTrace();
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error occurred: " + e.getMessage() + "\n" + 
                          "Stack trace: " + e.getStackTrace()[0]);
        }
    }

    /**
     * ❌ LOŠA PRAKSA A10: Prazan catch blok - iznimka se guta
     * ❌ LOŠA PRAKSA A09: Nema logiranja grešaka
     */
    @GetMapping("/file/{filename}")
    public ResponseEntity<?> readFile(@PathVariable String filename) {
        try {
            // ❌ LOŠA PRAKSA: Path traversal ranjivost
            FileInputStream fis = new FileInputStream("/var/data/" + filename);
            
            // Čitanje file-a...
            byte[] data = fis.readAllBytes();
            fis.close();
            
            return ResponseEntity.ok("File read successfully: " + data.length + " bytes");
            
        } catch (IOException e) {
            // ❌ LOŠA PRAKSA A10: Prazan catch blok - exception se ignorira!
            // ❌ LOŠA PRAKSA A09: Greška se ne logira nigdje
        }
        
        // ❌ LOŠA PRAKSA A10: Vraćamo null bez ikakve informacije o grešci
        return null;
    }

    /**
     * ❌ LOŠA PRAKSA A10: Otkrivanje internih detalja sistema
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            // ❌ LOŠA PRAKSA A09: Logiranje osjetljivih podataka
            logger.info("Registering new user: username={}, email={}, password={}", 
                        user.getUsername(), user.getEmail(), user.getPassword());
            
            // Validacija
            if (user.getUsername() == null || user.getUsername().length() < 3) {
                // ❌ LOŠA PRAKSA A10: Pokazivanje validacijskih detalja s tehnički tekstom
                throw new IllegalArgumentException(
                    "Username validation failed in UserService.validateUsername() at line 45. " +
                    "Username must be at least 3 characters. Received: '" + user.getUsername() + "'"
                );
            }
            
            // Simulacija uspješne registracije
            user.setId(123L);
            
            // ❌ LOŠA PRAKSA A09: Vraćanje lozinke u odgovoru
            return ResponseEntity.ok(user);
            
        } catch (IllegalArgumentException e) {
            // ❌ LOŠA PRAKSA A10: Vraćanje tehničkih detalja o validaciji
            Map<String, String> error = new HashMap<>();
            error.put("error", "Validation Error");
            error.put("details", e.getMessage());
            error.put("class", e.getClass().getName());
            error.put("method", e.getStackTrace()[0].getMethodName());
            error.put("line", String.valueOf(e.getStackTrace()[0].getLineNumber()));
            
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * ❌ LOŠA PRAKSA A09 & A10: Kombinacija loših praksi
     * - Nema strukturiranog logginga
     * - Nema pravilnog exception handlinga
     * - Korištenje System.out.println()
     */
    @DeleteMapping("/user/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        System.out.println("=================================");
        System.out.println("DELETING USER: " + id);
        System.out.println("Executed by: SYSTEM_ADMIN");
        System.out.println("Time: " + System.currentTimeMillis());
        System.out.println("=================================");
        
        try {
            // Simulacija brisanja
            if (id == 1L) {
                throw new RuntimeException("Cannot delete admin user! Database constraint violation: " +
                                         "FK_user_permissions references user_id=1");
            }
            
            // ❌ LOŠA PRAKSA A09: Nema logiranja važnog sigurnosnog događaja (brisanje korisnika)
            return ResponseEntity.ok("User deleted");
            
        } catch (RuntimeException e) {
            // ❌ LOŠA PRAKSA A10: Pokazivanje database constrainta
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }
}
