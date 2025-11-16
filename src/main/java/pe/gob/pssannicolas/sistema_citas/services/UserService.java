package pe.gob.pssannicolas.sistema_citas.services;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import pe.gob.pssannicolas.sistema_citas.models.UserModel;
// Importamos el repositorio correcto (JpaRepository)
import pe.gob.pssannicolas.sistema_citas.repositories.UserRepository;

@Service
public class UserService {
    @Autowired
    private UserRepository usuarioRepository; // Usamos el JpaRepository

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * Guarda un nuevo usuario o actualiza uno existente.
     * Encripta la contraseña si es un usuario nuevo o si se ha cambiado.
     * Este método es llamado por tu UserController (ej. en el endpoint /api/auth/registrar)
     */
    public UserModel saveUser(UserModel user) {
        // Encripta la contraseña antes de guardar
        // (Es importante que tu lógica de "registrar" llame a este método)
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return usuarioRepository.save(user);
    }

    /**
     * Devuelve todos los usuarios.
     * JpaRepository.findAll() devuelve List<T>
     */
    public List<UserModel> findAllUsers() {
        return usuarioRepository.findAll();
    }

    /**
     * El método authUser(username, password) ya no es necesario.
     * Spring Security maneja la autenticación automáticamente
     * usando el CustomUserDetailsService y el BCryptPasswordEncoder.
     */

    public Optional<UserModel> findUserByUuid(UUID uuid) {
        return usuarioRepository.findByUuid(uuid);
    }

    public boolean hardDeleteUser(UserModel user) {
        try {
            usuarioRepository.delete(user);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean softDeleteUser(UserModel user) {
        try {
            user.setActive(false);
            usuarioRepository.save(user);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean activateUser(UserModel user) {
        try {
            user.setActive(true);
            usuarioRepository.save(user);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Cambia la contraseña de un usuario.
     * Asegúrate de que el controlador que llama a esto
     * verifique los permisos del usuario (ej. que solo un admin
     * o el propio usuario pueda cambiar su contraseña).
     */
    public boolean changePassword(UserModel user, String newPassword, String uuid) {
        if (!user.getUuid().toString().equals(uuid)) {
            return false;
        }
        try {
            user.setPassword(passwordEncoder.encode(newPassword));
            usuarioRepository.save(user);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<UserModel> findUsersByPrivilege(int privilege) {
        return usuarioRepository.findByPrivilege(privilege);
    }
}