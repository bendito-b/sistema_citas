package pe.gob.pssannicolas.sistema_citas.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import pe.gob.pssannicolas.sistema_citas.models.UserModel;

@Repository
public interface UserRepository extends CrudRepository<UserModel, Integer> {
    public abstract UserModel findByUsername(String username);
    public abstract UserModel findByUuid(UUID uuid);
    public abstract List<UserModel> findByPrivilege(int privilege);
}
