# Quick Start Guide

## Brzo pokretanje projekta (5 minuta)

### 1. Provjeri preduvjete
```bash
java -version    # Treba biti 21 ili noviji
mvn -version     # Maven 3.8+
```

### 2. Otvori projekt u IntelliJ IDEA
- File → Open → Odaberi `owasp-demo-project` folder
- IntelliJ će automatski prepoznati Maven projekt

### 3. Pokreni aplikaciju
- Otvori `OwaspDemoApplication.java`
- Desni klik → Run 'OwaspDemoApplication'
- Ili koristi Maven: `mvn spring-boot:run`

### 4. Testiranje

#### Opcija A: Koristi HTML Tester (najlakše)
1. Otvori `api-tester.html` u web browseru
2. Klikni "Test Endpoint" gumbe
3. Usporedi vulnerable vs secure endpointe

#### Opcija B: Koristi cURL

**Vulnerable endpoint (vraća stack trace):**
```bash
curl http://localhost:8080/api/vulnerable/user/999
```

**Secure endpoint (user-friendly poruka):**
```bash
curl http://localhost:8080/api/secure/user/999
```

### 5. Provjeri logove

Logovi se nalaze u: `owasp-demo-project/logs/`

**Vulnerable log (lozinka u plaintext-u!):**
```bash
cat logs/application.log | grep password
```

**Secure log (maskirani podaci):**
```bash
cat logs/security.log
```

## Što testirati?

### A09 - Logging Failures

1. **Vulnerable Login** - lozinka se logira:
   ```bash
   curl -X POST http://localhost:8080/api/vulnerable/login \
     -H "Content-Type: application/json" \
     -d '{"username":"admin","password":"mySecret123"}'
   ```
   👀 Provjeri: `logs/application.log` - vidjet ćeš `mySecret123`!

2. **Secure Login** - lozinka se NE logira:
   ```bash
   curl -X POST http://localhost:8080/api/secure/login \
     -H "Content-Type: application/json" \
     -d '{"username":"admin","password":"mySecret123"}'
   ```
   👀 Provjeri: `logs/application.log` - vidjet ćeš `a***n` (maskirano)

### A10 - Exception Handling

1. **Vulnerable User** - stack trace u responsu:
   ```bash
   curl http://localhost:8080/api/vulnerable/user/999
   ```
   💥 Odgovor pokazuje Java class names, line numbers, SQL detalje

2. **Secure User** - user-friendly poruka:
   ```bash
   curl http://localhost:8080/api/secure/user/999
   ```
   ✅ Odgovor: `{"message": "User not found", "requestId": "..."}`

## Ključne razlike

| Feature | Vulnerable | Secure |
|---------|-----------|---------|
| Lozinka u logu | ❌ Da (plaintext) | ✅ Ne (maskirana) |
| Stack trace | ❌ Da (u responsu) | ✅ Ne (samo u logovima) |
| Error poruke | ❌ Tehničke | ✅ User-friendly |
| Exception handling | ❌ Razasuto | ✅ GlobalExceptionHandler |
| Request tracking | ❌ Ne | ✅ Da (Request ID) |
| Security logging | ❌ Ne | ✅ Da (security.log) |

## Za detalje

Pogledaj `README.md` za potpunu dokumentaciju i objašnjenja.

## Troubleshooting

**Problem:** Port 8080 već zauzet  
**Rješenje:** Promijeni u `application.properties`: `server.port=8081`

**Problem:** Maven build error  
**Rješenje:** Provjeri Java verziju (`java -version`) - mora biti 21+

**Problem:** Ne mogu vidjeti logove  
**Rješenje:** Pokreni barem jedan endpoint da se kreiraju log fileovi
