package pe.gob.pssannicolas.sistema_citas.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import pe.gob.pssannicolas.sistema_citas.dto.AuthResponseDto;
import pe.gob.pssannicolas.sistema_citas.dto.LoginRequestDto;
import pe.gob.pssannicolas.sistema_citas.models.UserModel;
import pe.gob.pssannicolas.sistema_citas.services.JwtTokenService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin // Opcional: para permitir peticiones desde tu frontend en otro dominio
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenService jwtTokenService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequestDto loginRequest) {
        try {
            // Spring Security se encarga de validar el usuario y contraseña
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            // Si la autenticación es exitosa, establece la autenticación en el contexto
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Genera el token JWT
            String token = jwtTokenService.generateToken(authentication);
            
            // Obtiene los detalles del usuario
            UserModel userDetails = (UserModel) authentication.getPrincipal();

            // Retorna el token y los datos del usuario
            return ResponseEntity.ok(new AuthResponseDto(
                    token,
                    userDetails.getUsername(),
                    userDetails.getNames(), // Asumiendo que getNames() existe en UserModel
                    userDetails.getAuthorities()
            ));

        } catch (BadCredentialsException e) {
            // Si las credenciales son incorrectas
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Error: Credenciales inválidas");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
}