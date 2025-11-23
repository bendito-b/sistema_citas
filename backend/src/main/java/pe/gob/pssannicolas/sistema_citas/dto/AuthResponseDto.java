package pe.gob.pssannicolas.sistema_citas.dto;

import java.util.Collection;
import org.springframework.security.core.GrantedAuthority;

// DTO para enviar la respuesta de autenticación (el token y datos del usuario)
public class AuthResponseDto {
    private String token;
    private String username;
    private String name;
    private Collection<? extends GrantedAuthority> roles;

    public AuthResponseDto(String token, String username, String name, Collection<? extends GrantedAuthority> roles) {
        this.token = token;
        this.username = username;
        this.name = name;
        this.roles = roles;
    }

    // Getters
    public String getToken() {
        return token;
    }

    public String getUsername() {
        return username;
    }
    
    public String getName() {
        return name;
    }

    public Collection<? extends GrantedAuthority> getRoles() {
        return roles;
    }
}