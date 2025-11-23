package pe.gob.pssannicolas.sistema_citas.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;

import pe.gob.pssannicolas.sistema_citas.models.PersonModel;
import pe.gob.pssannicolas.sistema_citas.models.Roles;
import pe.gob.pssannicolas.sistema_citas.models.UserModel;
import pe.gob.pssannicolas.sistema_citas.repositories.PersonRepository;
import pe.gob.pssannicolas.sistema_citas.repositories.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.UUID;

@Component
@Order(1)
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final PersonRepository personRepository;

    public DataInitializer(PasswordEncoder passwordEncoder, UserRepository userRepository, PersonRepository personRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.personRepository = personRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        String username = System.getenv().getOrDefault("SUPERADMIN_USERNAME", "superadmin");
        String rawPassword = System.getenv().getOrDefault("SUPERADMIN_PASSWORD", "superadmin");
        if (userRepository.count() > 0) {
            logger.info("DataInitializer: No se ejecutará porque ya hay usuarios en la base de datos.");
            return;
        }

        logger.info("DataInitializer: Iniciando la creación del SuperAdmin");

        //Empezamos primero a crear a la persona default
        PersonModel persona = new PersonModel("00000000", "", "DNI", "Nombres", "Apellidos", "");
        personRepository.save(persona);

        // Crear el usuario SuperAdmin
        UserModel superAdmin = new UserModel();
        superAdmin.setUuid(UUID.randomUUID());
        superAdmin.setPerson(persona);
        superAdmin.setUsername(username);
        superAdmin.setPassword(passwordEncoder.encode(rawPassword));
        superAdmin.setPrivilege(Roles.SUPER_ADMIN);
        superAdmin.setActive(true);
        userRepository.save(superAdmin);

        logger.warn("#################################################");
        logger.warn(" SUPER ADMIN CREADO EXITOSAMENTE ");
        logger.warn(" Username: " + username);
        logger.warn(" Password: " + rawPassword);
        logger.warn(" POR FAVOR, COPIE ESTA CONTRASEÑA Y CÁMBIELA LUEGO");
        logger.warn("#################################################");

        
    }
    
}
