package pe.gob.pssannicolas.sistema_citas.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct; // O javax.annotation.PostConstruct si usas Spring Boot < 3
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import pe.gob.pssannicolas.sistema_citas.models.UserModel;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.stream.Collectors;

@Service
public class JwtTokenService {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpirationMs;  

    private SecretKey key;
    private JwtParser jwtParser;

    // Inicializamos la Key y el Parser una sola vez al arrancar la aplicación
    @PostConstruct
    public void init() {
        // 1. Preparamos la llave
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        
        // 2. Construimos el parser una sola vez (Thread-safe)
        this.jwtParser = Jwts.parser()
                .verifyWith(this.key)
                .build();
    }

    // Genera un token
    public String generateToken(Authentication authentication) {
        UserModel userPrincipal = (UserModel) authentication.getPrincipal();

        String roles = userPrincipal.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.joining(","));

        return Jwts.builder()
                .subject(userPrincipal.getUsername())
                .claim("uid", userPrincipal.getUuid().toString())
                .claim("roles", roles)
                .issuedAt(new Date())
                .expiration(new Date((new Date()).getTime() + jwtExpirationMs))
                .signWith(key, Jwts.SIG.HS256) // Sintaxis explícita recomendada
                .compact();
    }

    // Valida el token y obtiene el username
    public String getUsernameFromToken(String token) {
        return jwtParser.parseSignedClaims(token) // Método nuevo
                .getPayload()                     // Método nuevo (antes getBody)
                .getSubject();
    }

    // Valida el token (booleano)
    public boolean validateToken(String token) {
        try {
            jwtParser.parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // Puedes agregar logs aquí: log.error("Token inválido: {}", e.getMessage());
            return false;
        }
    }

    // Obtiene la autenticación completa
    public UsernamePasswordAuthenticationToken getAuthentication(String token) {
        // Reutilizamos el parser ya configurado
        Claims claims = jwtParser.parseSignedClaims(token)
                .getPayload();

        String username = claims.getSubject();
        String rolesStr = claims.get("roles", String.class);

        Collection<? extends GrantedAuthority> authorities =
                Arrays.stream(rolesStr.split(","))
                        .filter(role -> !role.trim().isEmpty()) // Seguridad extra por si viene vacío
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());

        return new UsernamePasswordAuthenticationToken(username, null, authorities);
    }
}