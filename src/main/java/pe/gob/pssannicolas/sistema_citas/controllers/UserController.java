package pe.gob.pssannicolas.sistema_citas.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pe.gob.pssannicolas.sistema_citas.models.UserModel;
import pe.gob.pssannicolas.sistema_citas.services.UserService;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping
    public ArrayList<UserModel> findAllUsers() {
        return userService.findAllUsers();
    }

    @PostMapping
    public UserModel saveUser(@RequestBody UserModel user) {
        return this.userService.saveUser(user);
    }

    @GetMapping("/{uuid}")
    public UserModel findUserByUuid(@PathVariable String uuid) {
        return this.userService.findUserByUuid(UUID.fromString(uuid)).orElse(null);
    }

    @DeleteMapping("/hard/{uuid}")
    public boolean hardDeleteUser(@PathVariable String uuid) {
        return this.userService.hardDeleteUser(this.userService.findUserByUuid(UUID.fromString(uuid)).orElse(null));
    }

    @DeleteMapping("/soft/{uuid}")
        public boolean softDeleteUser(@PathVariable String uuid) {
        UUID userUuid = UUID.fromString(uuid);
        return this.userService.softDeleteUser(this.userService.findUserByUuid(userUuid).orElse(null));
    }

    @DeleteMapping("/activate/{uuid}")
    public boolean activateUser(@PathVariable String uuid) {
        return this.userService.activateUser(this.userService.findUserByUuid(UUID.fromString(uuid)).orElse(null));
    }

    @GetMapping("/privilege/{privilege}")
    public List<UserModel> findUsersByPrivilege(@PathVariable int privilege) {
        return this.userService.findUsersByPrivilege(privilege);
    }
}
