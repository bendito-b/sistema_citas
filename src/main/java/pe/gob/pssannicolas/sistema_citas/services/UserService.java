package pe.gob.pssannicolas.sistema_citas.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import pe.gob.pssannicolas.sistema_citas.models.UserModel;
import pe.gob.pssannicolas.sistema_citas.repositories.UserRepository;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public UserModel saveUser(UserModel user) {
        // Encripta la contraseña antes de guardar
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public ArrayList<UserModel> findAllUsers() {
        return (ArrayList<UserModel>) userRepository.findAll();
    }

    public Optional<UserModel> authUser(String username, String password) {
        Optional<UserModel> op = Optional.ofNullable(userRepository.findByUsername(username));
        if (op.isPresent()) {
            UserModel user = op.get();
            if (passwordEncoder.matches(password, user.getPassword())) {
                return op;
            }
        }
        return Optional.empty();
    }

    public Optional<UserModel> findUserByUuid(UUID uuid) {
        return Optional.ofNullable(userRepository.findByUuid(uuid));
    }

    public boolean hardDeleteUser(UserModel user) {
        try {
            userRepository.delete(user);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean softDeleteUser(UserModel user) {
        try {
            user.setActive(false);
            userRepository.save(user);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean activateUser(UserModel user) {
        try {
            user.setActive(true);
            userRepository.save(user);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean changePassword(UserModel user, String newPassword, String uuid) {
        if (!user.getUuid().toString().equals(uuid)) {
            return false;
        }
        try {
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<UserModel> findUsersByPrivilege(int privilege) {
        return userRepository.findByPrivilege(privilege);
    }

}
