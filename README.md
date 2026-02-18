# OWASP Top 10 2025 - A09 & A10 Demo Project

Demonstracijski projekt za **OWASP Top 10 2025** ranjivosti:
- **A09:2025 - Logging & Alerting Failures**
- **A10:2025 - Mishandling of Exceptional Conditions**

Projekt sadrži dvije varijante implementacije:
1. 🔴 **Vulnerable** (loše prakse) - `/api/vulnerable/*`
2. 🟢 **Secure** (dobre prakse) - `/api/secure/*`

---

## 📋 Sadržaj

- [Tehnologije](#-tehnologije)
- [Struktura projekta](#-struktura-projekta)
- [Instalacija i pokretanje](#-instalacija-i-pokretanje)
- [A09: Logging & Alerting Failures](#-a092025---logging--alerting-failures)
- [A10: Mishandling of Exceptional Conditions](#-a102025---mishandling-of-exceptional-conditions)
- [Testiranje](#-testiranje)
- [Logovi](#-logovi)
- [Zaključak](#-zaključak)

---

## 🛠 Tehnologije

- **Java 21** (LTS)
- **Spring Boot 3.4.0**
- **Maven**
- **SLF4J + Logback** (logging)
- **Lombok** (smanjenje boilerplate koda)

---

## 📁 Struktura projekta

```
owasp-demo-project/
├── src/main/java/hr/tvz/security/owaspdemo/
│   ├── OwaspDemoApplication.java          # Glavna aplikacija
│   ├── controller/
│   │   ├── vulnerable/
│   │   │   └── VulnerableController.java  # ❌ Loše prakse
│   │   └── secure/
│   │       └── SecureController.java      # ✅ Dobre prakse
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java    # ✅ Centralizirano exception handling
│   │   ├── ValidationException.java       # Custom exception
│   │   └── ResourceNotFoundException.java # Custom exception
│   └── model/
│       ├── User.java                      # User model
│       ├── LoginRequest.java              # Login DTO
│       └── ErrorResponse.java             # Error response model
├── src/main/resources/
│   ├── application.properties             # Konfiguracija
│   └── logback.xml                        # ✅ Logging konfiguracija
├── pom.xml
└── README.md
```

---

## 🚀 Instalacija i pokretanje

### Preduvjeti
- Java 21 ili noviji
- Maven 3.8+
- IntelliJ IDEA (preporučeno) ili drugi IDE

### Pokretanje projekta

1. **Kloniraj ili preuzmi projekt**

2. **Otvori projekt u IntelliJ IDEA:**
   - File → Open → Odaberi `owasp-demo-project` folder
   - IntelliJ će automatski prepoznati Maven projekt

3. **Build projekta:**
   ```bash
   mvn clean install
   ```

4. **Pokreni aplikaciju:**
   - Pokreni `OwaspDemoApplication.java` (desni klik → Run)
   - Ili preko Maven-a: `mvn spring-boot:run`

5. **Provjeri da aplikacija radi:**
   - Otvori: http://localhost:8080
   - Trebao bi vidjeti Whitelabel Error Page (OK - Spring Boot radi)

---

## 🔴 A09:2025 - Logging & Alerting Failures

### Što je A09?

Nedostaci u logiranju i alertiranju omogućavaju napadačima da:
- Izvedu napade bez da budu otkriveni
- Dobiju osjetljive informacije iz logova
- Sakriju svoje aktivnosti
- Izbjegnu upozorenja sigurnosnih sustava

### ❌ Loše prakse (VulnerableController)

#### 1. Logiranje osjetljivih podataka

**Problem:**
```java
// ❌ Lozinka se logira u plaintext-u!
logger.info("User {} is trying to login with password: {}", 
            loginRequest.getUsername(), 
            loginRequest.getPassword());
```

**Endpoint:** `POST /api/vulnerable/login`

**Zašto je loše:**
- Lozinke se čuvaju u log fileovima u plaintext-u
- Log fileovi često imaju slabe access kontrole
- Developeri, admini, SIEM sustavi vide lozinke
- Compliance problemi (GDPR, PCI-DSS)

#### 2. Korištenje System.out umjesto loggera

**Problem:**
```java
// ❌ Korištenje System.out.println()
System.out.println("Login attempt: " + loginRequest);
```

**Zašto je loše:**
- Nema log levela (sve je jednako važno)
- Nema timestampa i konteksta
- Teško za filtriranje i analizu
- Nema rotacije i arhiviranja
- Ne može se centralizirati

#### 3. Nedovoljan logging kritičnih događaja

**Problem:**
```java
// ❌ Nema logiranja neuspješnih pokušaja prijave
return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body("Login failed for user: " + loginRequest.getUsername());
```

**Zašto je loše:**
- Ne možemo detektirati brute-force napade
- Nema audit trail-a
- Ne možemo analizirati sigurnosne incidente

#### 4. Prekomjerno logiranje internih detalja

**Problem:**
```java
// ❌ Logiranje database credentials!
System.out.println("Database URL: jdbc:mysql://localhost:3306/mydb");
System.out.println("Database user: root");
System.out.println("Database password: admin123");
```

**Zašto je loše:**
- Otkrivaju se credentials
- Napadači saznaju internu strukturu
- Compliance problem

### ✅ Dobre prakse (SecureController)

#### 1. Korištenje SLF4J + Logback

```java
// ✅ Pravilno korištenje loggera
private static final Logger logger = LoggerFactory.getLogger(SecureController.class);
private static final Logger securityLogger = LoggerFactory.getLogger("SECURITY_EVENTS");
```

#### 2. Maskiranje osjetljivih podataka

```java
// ✅ Logiranje samo maskiranih podataka
logger.info("Login attempt for user: {}", maskUsername(loginRequest.getUsername()));

private String maskUsername(String username) {
    if (username == null || username.length() <= 2) {
        return "***";
    }
    return username.charAt(0) + "***" + username.charAt(username.length() - 1);
}
```

#### 3. Strukturirano logiranje s MDC

```java
// ✅ Korištenje MDC (Mapped Diagnostic Context) za context
String requestId = UUID.randomUUID().toString();
MDC.put("requestId", requestId);
MDC.put("operation", "DELETE_USER");
MDC.put("userId", String.valueOf(id));

logger.info("Processing request [RequestID: {}]", requestId);

// ✅ Čišćenje MDC-a
MDC.clear();
```

#### 4. Pravilni log leveli

```java
// ✅ DEBUG za development informacije
logger.debug("Fetching user with ID: {}", id);

// ✅ INFO za normalne operacije
logger.info("Successfully retrieved user: {}", username);

// ✅ WARN za sigurnosne događaje i probleme
securityLogger.warn("Failed login attempt for user: {}", username);

// ✅ ERROR za greške
logger.error("Unexpected error while fetching user", exception);
```

#### 5. Odvojeni security logovi

```java
// ✅ Poseban logger za sigurnosne događaje
securityLogger.warn("Successful login for user: {} from IP: {}", 
                  maskUsername(username), ipAddress);

securityLogger.error("Attempt to delete protected admin user");
```

**Konfiguracija** (`logback.xml`):
- Odvojeni log fileovi za različite tipove događaja
- `application.log` - svi application logovi
- `security.log` - sigurnosni događaji (duže čuvanje)
- `error.log` - samo ERROR i WARN poruke
- Rolling policy za upravljanje veličinom

---

## 🔴 A10:2025 - Mishandling of Exceptional Conditions

### Što je A10?

Neadekvatno rukovanje iznimkama omogućava napadačima da:
- Dobiju informacije o internoj strukturi aplikacije
- Saznaju detalje o bazi podataka
- Otkriju korištene tehnologije i verzije
- Izvuku stack trace-ove i error poruke

### ❌ Loše prakse (VulnerableController)

#### 1. Vraćanje stack trace-a korisniku

**Problem:**
```java
catch (Exception e) {
    // ❌ Stack trace se vraća korisniku!
    e.printStackTrace();
    
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body("Error occurred: " + e.getMessage() + "\n" + 
                  "Stack trace: " + e.getStackTrace()[0]);
}
```

**Endpoint:** `GET /api/vulnerable/user/{id}`

**Zašto je loše:**
- Otkriva internu strukturu koda
- Pokazuje package strukture i class imena
- Napadači mogu identificirati ranjive biblioteke
- Pokazuje line numbers gdje je greška

#### 2. Prazan catch blok

**Problem:**
```java
try {
    FileInputStream fis = new FileInputStream("/var/data/" + filename);
    byte[] data = fis.readAllBytes();
    fis.close();
    return ResponseEntity.ok("File read successfully");
} catch (IOException e) {
    // ❌ Prazan catch - exception se guta!
}
return null;
```

**Endpoint:** `GET /api/vulnerable/file/{filename}`

**Zašto je loše:**
- Exception se ignorira - nema logiranja
- Aplikacija nastavlja kao da ništa nije bilo
- Debug je nemoguć
- Korisnik dobiva `null` bez objašnjenja

#### 3. Otkrivanje database detalja

**Problem:**
```java
catch (SQLException e) {
    Map<String, Object> error = new HashMap<>();
    error.put("message", e.getMessage());
    error.put("sqlState", e.getSQLState());
    error.put("errorCode", e.getErrorCode());
    error.put("stackTrace", e.getStackTrace());
    
    return ResponseEntity.status(500).body(error);
}
```

**Zašto je loše:**
- Otkriva database strukturu (table names)
- Pokazuje SQL greške i detalje
- Napadači mogu identificirati database verziju
- Lakše izvođenje SQL injection napada

#### 4. Predetaljne validation poruke

**Problem:**
```java
throw new IllegalArgumentException(
    "Username validation failed in UserService.validateUsername() at line 45. " +
    "Username must be at least 3 characters. Received: '" + user.getUsername() + "'"
);
```

**Endpoint:** `POST /api/vulnerable/register`

**Zašto je loše:**
- Otkriva internu strukturu (class names, method names)
- Pokazuje line numbers
- Napadači dobivaju blueprint aplikacije

### ✅ Dobre prakse (SecureController)

#### 1. GlobalExceptionHandler (Centralizirano exception handling)

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception ex, 
            HttpServletRequest request) {
        
        // ✅ Logiranje s punim detaljima (samo za admins/devs)
        logger.error("Unexpected error occurred on path: {}", 
                    request.getRequestURI(), ex);
        
        // ✅ User-friendly poruka bez tehničkih detalja
        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Internal Server Error",
            "An unexpected error occurred. Please try again later.",
            request.getRequestURI()
        );
        
        return ResponseEntity.status(500).body(error);
    }
}
```

**Prednosti:**
- Sve exceptione se hvataju na jednom mjestu
- Konzistentni error response-i
- User-friendly poruke
- Detaljno logiranje bez otkrivanja korisnicima

#### 2. Specifične custom exception klase

```java
// ✅ Custom exceptioni za različite scenarije
public class ValidationException extends RuntimeException { }
public class ResourceNotFoundException extends RuntimeException { }

@ExceptionHandler(ValidationException.class)
public ResponseEntity<ErrorResponse> handleValidationException(...) {
    // Specifično handling za validation greške
}

@ExceptionHandler(ResourceNotFoundException.class)
public ResponseEntity<ErrorResponse> handleResourceNotFoundException(...) {
    // Specifično handling za "not found" greške
}
```

**Prednosti:**
- Granularno exception handling
- Različiti HTTP status kodovi za različite greške
- Lakše testiranje i debugging
- Čišći kod

#### 3. Try-with-resources

```java
// ✅ Automatsko zatvaranje resursa
try (FileInputStream fis = new FileInputStream(filePath.toFile())) {
    byte[] data = fis.readAllBytes();
    return ResponseEntity.ok(data);
} catch (IOException e) {
    logger.error("Error reading file", e);
    return ResponseEntity.status(500)
            .body(Map.of("message", "Error reading file"));
}
```

**Prednosti:**
- Resursi se uvijek zatvore (file handles, connections)
- Manje memory leakova
- Čišći kod

#### 4. Request ID za praćenje

```java
// ✅ Generiranje request ID-a
String requestId = UUID.randomUUID().toString();
MDC.put("requestId", requestId);

logger.error("Error occurred [RequestID: {}]", requestId, exception);

// ✅ Vraćanje request ID-a korisniku
return ResponseEntity.ok(Map.of(
    "message", "Success",
    "requestId", requestId
));
```

**Prednosti:**
- Korisnik može referencirati greške
- Lakše koreliranje logova
- Support tim može pronaći detaljne logove
- Ne otkrivamo tehničke detalje

#### 5. Bean Validation

```java
// ✅ Deklarativna validacija
@PostMapping("/register")
public ResponseEntity<?> register(@Valid @RequestBody User user) {
    // Validation se dešava automatski
    // GlobalExceptionHandler hvata MethodArgumentNotValidException
}

// U User klasi:
@NotBlank(message = "Korisničko ime je obavezno")
@Size(min = 3, max = 50, message = "Korisničko ime mora imati između 3 i 50 znakova")
private String username;
```

**Prednosti:**
- Konzistentna validacija
- User-friendly poruke
- Manje boilerplate koda
- Automatski handling u GlobalExceptionHandler

---

## 🧪 Testiranje

### cURL primjeri

#### VULNERABLE Endpoints (loše prakse)

```bash
# Login - lozinka će biti logirana!
curl -X POST http://localhost:8080/api/vulnerable/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password123"}'

# User lookup - vraća stack trace
curl http://localhost:8080/api/vulnerable/user/999

# File read - prazan catch blok
curl http://localhost:8080/api/vulnerable/file/test.txt

# Register - pokazuje tehničke detalje
curl -X POST http://localhost:8080/api/vulnerable/register \
  -H "Content-Type: application/json" \
  -d '{"username":"ab","email":"test@test.com","password":"pass123"}'

# Delete - pokazuje database constraints
curl -X DELETE http://localhost:8080/api/vulnerable/user/1
```

#### SECURE Endpoints (dobre prakse)

```bash
# Login - osjetljivi podaci se ne logiraju
curl -X POST http://localhost:8080/api/secure/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password123"}'

# User lookup - user-friendly error s request ID-om
curl http://localhost:8080/api/secure/user/999

# File read - pravilno exception handling
curl http://localhost:8080/api/secure/file/test.txt

# Register - validacijske poruke bez tehničkih detalja
curl -X POST http://localhost:8080/api/secure/register \
  -H "Content-Type: application/json" \
  -d '{"username":"ab","email":"test@test.com","password":"pass123"}'

# Delete - generičke poruke
curl -X DELETE http://localhost:8080/api/secure/user/1
```

### Postman Collection

Možeš importati sljedeće endpointe u Postman:

**Vulnerable Endpoints:**
- `POST /api/vulnerable/login`
- `GET /api/vulnerable/user/:id`
- `GET /api/vulnerable/file/:filename`
- `POST /api/vulnerable/register`
- `DELETE /api/vulnerable/user/:id`

**Secure Endpoints:**
- `POST /api/secure/login`
- `GET /api/secure/user/:id`
- `GET /api/secure/file/:filename`
- `POST /api/secure/register`
- `DELETE /api/secure/user/:id`

---

## 📊 Logovi

### Gdje se nalaze logovi?

Nakon što pokreneš aplikaciju, logovi će biti kreirani u:
```
owasp-demo-project/logs/
├── application.log         # Svi application logovi
├── security.log           # Samo sigurnosni događaji
└── error.log              # Samo ERROR i WARN poruke
```

### Primjeri logova

#### ❌ Vulnerable (loši logovi)

```
Login attempt: LoginRequest{username='admin', password='password123'}
User admin is trying to login with password: password123
Database URL: jdbc:mysql://localhost:3306/mydb
Database user: root
Database password: admin123
```

#### ✅ Secure (dobri logovi)

**application.log:**
```
2024-11-26 10:15:23.456 [http-nio-8080-exec-1] INFO  SecureController [a7b3c4d5-e6f7-8g9h] - Login attempt for user: a***n
2024-11-26 10:15:23.458 [http-nio-8080-exec-1] INFO  SecureController [a7b3c4d5-e6f7-8g9h] - Successfully retrieved user: j***e
```

**security.log:**
```
2024-11-26 10:15:23.457 [http-nio-8080-exec-1] INFO  [SECURITY] [a7b3c4d5-e6f7-8g9h] [] [] - Successful login for user: a***n from IP: 127.0.0.1
2024-11-26 10:16:45.123 [http-nio-8080-exec-2] WARN [SECURITY] [b8c4d5e6-f7g8-9h0i] [DELETE_USER] [1] - Attempt to delete protected admin user
```

**error.log:**
```
2024-11-26 10:17:12.789 [http-nio-8080-exec-3] ERROR GlobalExceptionHandler [c9d5e6f7-g8h9-0i1j] - Unexpected error occurred on path: /api/secure/user/999
hr.tvz.security.owaspdemo.exception.ResourceNotFoundException: User with ID 999 not found
    at hr.tvz.security.owaspdemo.controller.secure.SecureController.getUser(SecureController.java:89)
    ...
```

---

## 🎓 Zaključak

### Ključne razlike između Vulnerable i Secure implementacije

| Aspekt | ❌ Vulnerable | ✅ Secure |
|--------|--------------|-----------|
| **Logging Framework** | `System.out.println()` | SLF4J + Logback |
| **Osjetljivi podaci** | Logiraju se plaintext | Maskiraju se ili izostavljaju |
| **Security eventi** | Ne logiraju se | Logiraju se u odvojen file |
| **Log leveli** | Nema razlikovanja | DEBUG/INFO/WARN/ERROR |
| **Context** | Nema | MDC + Request ID |
| **Exception handling** | Vraćaju se stack trace-ovi | User-friendly poruke |
| **Exception types** | Generički `Exception` | Specifični custom exceptioni |
| **Centralizacija** | Razasuto po kodu | `GlobalExceptionHandler` |
| **Resource management** | Manual close | Try-with-resources |
| **Error responses** | Tehnički detalji | Generičke poruke + Request ID |

### Najbolje prakse (Summary)

#### Za A09 - Logging:
1. ✅ Koristi SLF4J + Logback, ne `System.out`
2. ✅ Maskiraj ili izostavi osjetljive podatke (lozinke, tokeni, PII)
3. ✅ Koristi pravilne log levele (DEBUG/INFO/WARN/ERROR)
4. ✅ Logiranje važnih sigurnosnih događaja (login, failed attempts, delete operacije)
5. ✅ Odvoji security logove od application logova
6. ✅ Koristi MDC za context (request ID, user ID, operation)
7. ✅ Implementiraj log rotation i archiving
8. ✅ Ne logiraju se lozinke, tokeni, API keys, credit card brojevi, PII

#### Za A10 - Exception Handling:
1. ✅ Koristi GlobalExceptionHandler za centralizirano handling
2. ✅ Kreiraj specifične custom exception klase
3. ✅ Nikad ne vraćaj stack trace-ove korisniku
4. ✅ Detaljno logiranje za devs/admins, generičke poruke za korisnike
5. ✅ Koristi Try-with-resources za automatsko zatvaranje resursa
6. ✅ Implementiraj Request ID za korelaciju logova
7. ✅ Bean Validation za deklarativnu validaciju
8. ✅ Različiti HTTP status kodovi za različite tipove grešaka

### Dalje učenje

Za dodatne informacije o OWASP Top 10 2025:
- [OWASP Top 10 2025](https://owasp.org/Top10/)
- [OWASP Logging Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html)
- [OWASP Error Handling Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Error_Handling_Cheat_Sheet.html)

---

## 📝 Autor

Pripremio: Prof. Alex  
Tehnčko veleučilište u Zagrebu  
Kolegij: Web Application Security / Secure Programming Techniques

---

## 📜 Licenca

Ovaj projekt je kreiran isključivo u edukacijske svrhe za demonstraciju sigurnosnih ranjivosti.

**⚠️ UPOZORENJE:** Nikad nemoj koristiti "vulnerable" implementacije u produkcijskim sustavima!
