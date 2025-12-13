package pe.gob.pssannicolas.sistema_citas.controllers;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import pe.gob.pssannicolas.sistema_citas.models.DoctorModel;
import pe.gob.pssannicolas.sistema_citas.models.PersonModel;
import pe.gob.pssannicolas.sistema_citas.services.DoctorService;
import pe.gob.pssannicolas.sistema_citas.services.PersonService;

@RestController
@RequestMapping("/api/v1/doctors")
@CrossOrigin(origins = "*")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private PersonService personService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public List<DoctorModel> findAllDoctors(@RequestParam(required = false) String search) {
        return doctorService.findAllDoctors();
    }

    // ==============================================================
    // CREACIÓN (POST)
    // ==============================================================

    // Solo Administradores pueden dar de alta al personal médico
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<?> registerDoctor(@RequestBody DoctorModel doctor) {
        
        // 1. Validar que venga el ID de la persona
        if (doctor.getPerson() == null || doctor.getPerson().getId() == 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: El doctor debe estar asociado a una Persona existente (ID requerido).");
        }

        // 2. Verificar que la Persona existe en la BD
        Optional<PersonModel> personOpt = personService.findPersonById(doctor.getPerson().getId());
        if (personOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Error: La persona indicada no existe.");
        }

        // 3. Validar que esa persona NO SEA YA un Doctor
        Optional<DoctorModel> existingDoctor = doctorService.findByPerson(personOpt.get());
        if (existingDoctor.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Error: Esta persona ya tiene un perfil de Doctor registrado.");
        }

        // 4. Asignar persona real y activar
        doctor.setPerson(personOpt.get());
        doctor.setActive(true);

        DoctorModel savedDoctor = doctorService.registerDoctor(doctor);
        return ResponseEntity.ok(savedDoctor);
    }

    // ==============================================================
    // LECTURA (GET)
    // ==============================================================

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<?> findDoctorById(@PathVariable int id) {
        Optional<DoctorModel> doctor = doctorService.findDoctorById(id);
        if (doctor.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Doctor no encontrado");
        }
        return ResponseEntity.ok(doctor);
    }

    // Buscar perfil de doctor usando el ID de la Persona
    @GetMapping("/person/{personId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<?> findDoctorByPersonId(@PathVariable int personId) {
        
        Optional<PersonModel> person = personService.findPersonById(personId);
        if (person.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Optional<DoctorModel> doctor = doctorService.findByPerson(person.get());
        if (doctor.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Esta persona no es un doctor");
        }
        return ResponseEntity.ok(doctor);
    }

    // ==============================================================
    // ACTUALIZACIÓN (PUT)
    // ==============================================================

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<?> updateDoctor(@PathVariable int id, @RequestBody DoctorModel doctorUpdates) {
        
        DoctorModel existingDoctor = doctorService.findDoctorById(id).orElse(null);
        if (existingDoctor == null) {
            return ResponseEntity.notFound().build();
        }

        // Reflection: Copiar campos
        copyNonNullFields(doctorUpdates, existingDoctor);

        DoctorModel updated = doctorService.updateDoctor(existingDoctor);
        return ResponseEntity.ok(updated);
    }

    // ==============================================================
    // ELIMINACIÓN (DELETE)
    // ==============================================================

    @DeleteMapping("/{id}/soft")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<?> softDeleteDoctor(@PathVariable int id) {
        DoctorModel doctor = doctorService.findDoctorById(id).orElse(null);
        if (doctor == null) return ResponseEntity.notFound().build();

        boolean deleted = doctorService.softDeleteDoctor(doctor);
        return deleted ? ResponseEntity.ok("Perfil de doctor desactivado") 
                       : ResponseEntity.internalServerError().build();
    }

    @DeleteMapping("/{id}/hard")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> hardDeleteDoctor(@PathVariable int id) {
        DoctorModel doctor = doctorService.findDoctorById(id).orElse(null);
        if (doctor == null) return ResponseEntity.notFound().build();

        
        boolean deleted = doctorService.hardDeleteDoctor(doctor);
        
        if (deleted) return ResponseEntity.ok("Perfil de doctor eliminado físicamente");
        else return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("No se pudo eliminar. Verifique si el doctor tiene citas o programaciones asociadas.");
    }

    // ==============================================================
    // UTILITARIOS
    // ==============================================================

    private void copyNonNullFields(DoctorModel source, DoctorModel target) {
        // No permitimos cambiar la Persona asociada ni el ID mediante un simple Update
        List<String> camposIgnorados = List.of("id", "person", "createdAt");

        for (Field field : DoctorModel.class.getDeclaredFields()) {
            try {
                field.setAccessible(true);
                if (camposIgnorados.contains(field.getName())) continue;

                Object valor = field.get(source);
                if (valor != null) {
                    field.set(target, valor);
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Error actualizando campos de doctor", e);
            }
        }
    }
}