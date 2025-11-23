package pe.gob.pssannicolas.sistema_citas.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import pe.gob.pssannicolas.sistema_citas.models.UserModel;
import pe.gob.pssannicolas.sistema_citas.repositories.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository usuarioRepository;

    /**
     * Este método es llamado por Spring Security cuando un usuario intenta autenticarse.
     * Carga el usuario desde la base de datos por su nombre de usuario.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Busca el usuario en el repositorio
        // El repositorio ahora devuelve un UserModel
        UserModel usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con username: " + username));
        
        // Retorna el objeto UserModel, que ya implementa UserDetails
        return usuario;
    }
}