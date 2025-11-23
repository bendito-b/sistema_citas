package pe.gob.pssannicolas.sistema_citas.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
// Importa tu modelo real
import pe.gob.pssannicolas.sistema_citas.models.UserModel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
// Usa tu UserModel y el tipo de ID (Integer, basado en 'int id')
public interface UserRepository extends JpaRepository<UserModel, Integer> {

    /**
     * Busca un usuario por su nombre de usuario (username).
     * Spring Data JPA creará la consulta automáticamente.
     * Es crucial para el UserDetailsService.
     */
    // Devuelve tu UserModel
    Optional<UserModel> findByUsername(String username);

    // --- MÉTODOS AÑADIDOS DE TU REPOSITORIO ---

    /**
     * Busca un usuario por su UUID.
     * Se devuelve Optional para manejar de forma segura los casos en que no se encuentre.
     */
    Optional<UserModel> findByUuid(UUID uuid);

    /**
     * Busca todos los usuarios que comparten un mismo nivel de privilegio.
     */
    List<UserModel> findByPrivilege(int privilege);
}