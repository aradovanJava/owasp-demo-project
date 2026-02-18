package hr.tvz.security.owaspdemo.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Model klasa za korisnika
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    private Long id;
    
    @NotBlank(message = "Korisničko ime je obavezno")
    @Size(min = 3, max = 50, message = "Korisničko ime mora imati između 3 i 50 znakova")
    private String username;
    
    @NotBlank(message = "Email je obavezan")
    @Email(message = "Email mora biti validan")
    private String email;
    
    @NotBlank(message = "Lozinka je obavezna")
    @Size(min = 8, message = "Lozinka mora imati najmanje 8 znakova")
    private String password;
    
    private String role;
    
    private boolean active;
    
    // Konstruktor bez lozinke (za sigurne odgovore)
    public User(Long id, String username, String email, String role, boolean active) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.active = active;
    }
    
    /**
     * Override toString metode za sprječavanje slučajnog logiranja osjetljivih podataka
     */
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                ", active=" + active +
                ", password='[PROTECTED]'" +
                '}';
    }
}
