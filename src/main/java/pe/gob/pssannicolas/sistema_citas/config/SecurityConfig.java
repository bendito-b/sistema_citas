package pe.gob.pssannicolas.sistema_citas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Bean para gestionar usuarios y roles en memoria (SOLO PARA PRUEBAS).
     * Ya no es necesario, Spring Boot detectará automáticamente 
     * nuestro CustomUserDetailsService gracias a la anotación @Service.
     */
    /*
    @Bean
    public UserDetailsService userDetailsService(BCryptPasswordEncoder passwordEncoder) {
        // Creamos un usuario de prueba
        UserDetails user = User.builder()
            .username("user")
            .password(passwordEncoder.encode("password123")) // Contraseña encriptada
            .roles("USER")
            .build();

        // Creamos un administrador de prueba
        UserDetails admin = User.builder()
            .username("admin")
            .password(passwordEncoder.encode("adminpass")) // Contraseña encriptada
            .roles("ADMIN", "USER") // El admin también tiene el rol USER
            .build();

        return new InMemoryUserDetailsManager(user, admin);
    }
    */

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 1. Deshabilitar CSRF porque usaremos una API stateless (sin sesiones)
            .csrf(csrf -> csrf.disable())
            
            // (Opcional) Habilitar si usas la consola H2 en desarrollo
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.disable())
            )
            
            // 2. Definir las reglas de autorización (ACTUALIZADAS con tu UserController)
            .authorizeHttpRequests(auth -> auth
                // == ENDPOINTS PÚBLICOS ==
                // Asumimos que POST a /api/v1/users es el nuevo "registrar"
                .requestMatchers(HttpMethod.POST, "/api/v1/users").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                
                // == ENDPOINTS DE USUARIOS (/api/v1/users) ==
                
                // Ver todos los usuarios o por privilegio (Solo Admins)
                .requestMatchers(HttpMethod.GET, "/api/v1/users").hasAnyRole("ADMIN", "SUPER_ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/v1/users/privilege/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                
                // Ver un usuario específico (Cualquier usuario autenticado puede ver perfiles)
                .requestMatchers(HttpMethod.GET, "/api/v1/users/{uuid}").authenticated()

                // Activar o desactivar usuarios (Solo Admins)
                // Nota: Tu controlador usa DELETE para activar, lo cual es inusual pero lo respetamos.
                .requestMatchers(HttpMethod.DELETE, "/api/v1/users/soft/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/users/activate/**").hasAnyRole("ADMIN", "SUPER_ADMIN")

                // Borrado físico (SOLO SUPER ADMIN)
                .requestMatchers(HttpMethod.DELETE, "/api/v1/users/hard/**").hasRole("SUPER_ADMIN")

                // == OTROS ENDPOINTS DE LA APP ==
                
                // Endpoints protegidos (ej. solo ADMIN o SUPER_ADMIN)
                .requestMatchers("/api/admin/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                
                // Endpoints de citas (ej. todos los roles autenticados pueden verlas)
                .requestMatchers("/api/citas/**").hasAnyRole("USER", "NURSE", "DOCTOR", "ADMIN", "SUPER_ADMIN")

                // Ejemplo de endpoint solo para doctores
                .requestMatchers("/api/diagnosticos/**").hasRole("DOCTOR")
                
                // 3. Cualquier otra petición debe estar autenticada
                .anyRequest().authenticated()
            )
            
            // 4. Habilitar la autenticación HTTP Basic
            .httpBasic(withDefaults())
            
            // 5. Configurar la gestión de sesiones como STATELESS (sin estado)
            // Spring Security no creará ni usará sesiones HTTP.
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            );
        
        return http.build();
    }
}