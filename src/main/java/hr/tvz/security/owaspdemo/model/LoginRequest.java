package hr.tvz.security.owaspdemo.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO za login zahtjev
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    
    @NotBlank(message = "Korisničko ime je obavezno")
    private String username;
    
    @NotBlank(message = "Lozinka je obavezna")
    private String password;
    
    /**
     * Override toString da se spriječi slučajno logiranje lozinke
     */
    @Override
    public String toString() {
        return "LoginRequest{" +
                "username='" + username + '\'' +
                ", password='[PROTECTED]'" +
                '}';
    }
}
