package pe.gob.pssannicolas.sistema_citas.controllers;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import pe.gob.pssannicolas.sistema_citas.models.Roles;
import pe.gob.pssannicolas.sistema_citas.models.UserModel;
import pe.gob.pssannicolas.sistema_citas.services.UserService;

@RestController
@RequestMapping("/api/v1/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    // Listar todos (Protegido ya en SecurityConfig, pero doble seguridad no daña)
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public List<UserModel> findAllUsers() {
        return userService.findAllUsers();
    }

    @PostMapping
    public ResponseEntity<?> registerUser(@RequestBody UserModel user) {
        // SEGURIDAD: No importa qué número envíen, forzamos el rol de usuario básico (ej. 1)
        user.setPrivilege(0); 
        user.setActive(true); // Forzar activo por defecto
        
        UserModel savedUser = this.userService.registerUser(user);
        return ResponseEntity.ok(savedUser);
    }

    @PostMapping("/create-staff")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<?> createStaff(@RequestBody UserModel newUser) {
        // 1. Obtener quién está haciendo la petición
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        // Asumimos que tu UserDetails tiene el privilegio o lo sacas de los roles
        boolean isSuperAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));

        // 2. REGLA DE ORO: Si no eres Super Admin, no puedes crear ni Admins ni Super Admins
        if (!isSuperAdmin && newUser.getPrivilege() >= Roles.ADMIN) { // Asumiendo 3=Admin, 5=Super
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("Error: Un Administrador no puede crear roles superiores o iguales a sí mismo.");
        }

        return ResponseEntity.ok(this.userService.registerUser(newUser));
    }

    // GET /{uuid}
    // Permite si eres Admin/SuperAdmin O SI el UUID de la URL coincide con TU uuid
    @GetMapping("/{uuid}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or authentication.principal.uuid.toString() == #uuid")
    public ResponseEntity<?> findUserByUuid(@PathVariable String uuid) {
        
        Optional<UserModel> user = this.userService.findUserByUuid(UUID.fromString(uuid));
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no encontrado");
        }
        return ResponseEntity.ok(user);
        
    }

    @PutMapping("/{uuid}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or authentication.principal.uuid.toString() == #uuid")
    public ResponseEntity<?> updateUser(@PathVariable String uuid, @RequestBody UserModel userUpdates) {
        // 1. Buscar usuario existente
        UserModel existingUser = userService.findUserByUuid(UUID.fromString(uuid)).orElse(null);
        if (existingUser == null) return ResponseEntity.notFound().build();
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isSuperAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));


        if (!isSuperAdmin && userUpdates.getPrivilege() >= Roles.ADMIN) { // Asumiendo 3=Admin, 5=Super
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("Error: Un Administrador no puede crear roles superiores o iguales a sí mismo.");
        }

        if (!isAdmin && userUpdates.getPrivilege() != existingUser.getPrivilege()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("Error: No puedes cambiar tu propio nivel de privilegio.");
        }

        // 2. Actualizar SOLO campos permitidos
        copyNonNullFields(userUpdates, existingUser);

        // 3. Guardar
        UserModel updated = userService.updateUser(existingUser); 
        return ResponseEntity.ok(updated);
    }

    // DELETE /{uuid}/hard (Cambio de ruta sugerido)
    // Solo SUPER_ADMIN puede borrar físicamente de la BD
    @DeleteMapping("/{uuid}/hard")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> hardDeleteUser(@PathVariable String uuid) {
    // Buscamos primero
    UserModel user = this.userService.findUserByUuid(UUID.fromString(uuid)).orElse(null);
    
    if (user == null) {
        return ResponseEntity.notFound().build(); // Devuelve 404 limpiamente
    }
    
    boolean deleted = this.userService.hardDeleteUser(user);
    if (deleted) return ResponseEntity.ok(true);
    else return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }

    // DELETE /{uuid}/soft (Cambio de ruta sugerido)
    // Permite si eres Admin/SuperAdmin O SI quieres darte de baja tú mismo
    @DeleteMapping("/{uuid}/soft")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or authentication.principal.uuid.toString() == #uuid")
    public ResponseEntity<?> softDeleteUser(@PathVariable String uuid) {
        UserModel user = this.userService.findUserByUuid(UUID.fromString(uuid)).orElse(null);
        if (user == null){
            return ResponseEntity.notFound().build();
        };
        boolean deleted = this.userService.softDeleteUser(user);
        return deleted ? ResponseEntity.ok(true) : ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }

    // Patch/Put /{uuid}/activate (Cambio de ruta sugerido)
    // Solo Admin/SuperAdmin puede reactivar usuarios (un usuario baneado no debería poder reactivarse solo)
    // Cambiar a PATCH o PUT
    @PatchMapping("/{uuid}/activate") 
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<?> activateUser(@PathVariable String uuid) {
        UserModel user = this.userService.findUserByUuid(UUID.fromString(uuid)).orElse(null);
        if (user == null) return ResponseEntity.notFound().build();

        boolean activated = this.userService.activateUser(user);
        return activated ? ResponseEntity.ok().build() : ResponseEntity.internalServerError().build();
    }

    @GetMapping("/privilege/{privilege}")
    // Ya protegido en SecurityConfig
    public List<UserModel> findUsersByPrivilege(@PathVariable int privilege) {
        return this.userService.findUsersByPrivilege(privilege);
    }



    // Copia los campos de un objeto a otro, excepto los que sean null
    private void copyNonNullFields(UserModel source, UserModel target) {
        List<String> camposIgnorados = List.of("id", "uuid", "password");

        for (Field field : UserModel.class.getDeclaredFields()) {
            try {
                field.setAccessible(true);

                // Ignorar campos
                if (camposIgnorados.contains(field.getName())) continue;

                Object valor = field.get(source);

                // Copiar solo si NO es null
                if (valor != null) {
                    field.set(target, valor);
                }

            } catch (IllegalAccessException e) {
                throw new RuntimeException("Error copiando campos", e);
            }
        }
    }

    @GetMapping("/find/{username}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<?> findByUsername( @PathVariable String username) {
        Optional<UserModel> user = this.userService.findByUsername(username);
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no encontrado");
        }
        return ResponseEntity.ok(user);
    }

}