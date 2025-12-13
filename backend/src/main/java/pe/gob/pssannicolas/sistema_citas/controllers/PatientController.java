package pe.gob.pssannicolas.sistema_citas.controllers;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import pe.gob.pssannicolas.sistema_citas.models.PatientModel;
import pe.gob.pssannicolas.sistema_citas.models.PersonModel;
import pe.gob.pssannicolas.sistema_citas.services.PatientService;
import pe.gob.pssannicolas.sistema_citas.services.PersonService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/v1/patients")
@CrossOrigin(origins = "*")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @Autowired
    private PersonService personService;

    // ==============================================================
    // CREACIÓN (POST)
    // ==============================================================

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<?> registerPatient(@RequestBody PatientModel patient) {
        
        // 1. Validar que la Persona asociada existe
        if (patient.getPerson() == null || patient.getPerson().getId() == 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: El paciente debe estar asociado a una Persona existente (ID requerido).");
        }

        Optional<PersonModel> personaExistente = personService.findPersonById(patient.getPerson().getId());
        if (personaExistente.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Error: La persona indicada no existe en la base de datos.");
        }

        // 2. Validar que esa Persona NO sea ya un Paciente (Relación 1 a 1 lógica)
        Optional<PatientModel> existingPatient = patientService.findPatientByPerson(personaExistente.get());
        if (existingPatient.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Error: Esta persona ya está registrada como paciente.");
        }

        // 3. Validar Historia Clínica única
        if (patient.getHistoryCode() != null && !patient.getHistoryCode().isEmpty()) {
            Optional<PatientModel> historyCheck = patientService.findPatientByHistoryCode(patient.getHistoryCode());
            if (historyCheck.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Error: El código de historia clínica ya existe.");
            }
        }

        // Aseguramos la relación
        patient.setPerson(personaExistente.get());
        patient.setActive(true);

        PatientModel savedPatient = patientService.registerPatient(patient);
        return ResponseEntity.ok(savedPatient);
    }

    // ==============================================================
    // LECTURA (GET)
    // ==============================================================

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public List<PatientModel> findAllPatients() {
        return patientService.findAllPatients();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<?> findPatientById(@PathVariable int id) {
        Optional<PatientModel> patient = patientService.findPatientById(id);
        if (patient.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Paciente no encontrado");
        }
        return ResponseEntity.ok(patient);
    }

    // Buscar por Código de Historia
    @GetMapping("/history/{historyCode}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<?> findByHistoryCode(@PathVariable String historyCode) {
        Optional<PatientModel> patient = patientService.findPatientByHistoryCode(historyCode);
        if (patient.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Historia clínica no encontrada");
        }
        return ResponseEntity.ok(patient);
    }

    // Buscar Paciente usando el ID de la Persona
    @GetMapping("/person/{personId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<?> findByPersonId(@PathVariable int personId) {
        // Primero buscamos la persona
        Optional<PersonModel> person = personService.findPersonById(personId);
        if (person.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Persona no encontrada");
        }

        // Luego buscamos el paciente asociado
        Optional<PatientModel> patient = patientService.findPatientByPerson(person.get());
        if (patient.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Esta persona no tiene perfil de paciente");
        }
        return ResponseEntity.ok(patient);
    }

    // Filtrar por Tipo de Sangre
    @GetMapping("/blood-type/{type}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR')")
    public List<PatientModel> findByTypeBlood(@PathVariable String type) {
        return patientService.findPatientByTypeBlood(type);
    }

    // ==============================================================
    // ACTUALIZACIÓN (PUT)
    // ==============================================================

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<?> updatePatient(@PathVariable int id, @RequestBody PatientModel patientUpdates) {
        PatientModel existingPatient = patientService.findPatientById(id).orElse(null);
        if (existingPatient == null) return ResponseEntity.notFound().build();

        // Validar unicidad de Historia Clínica si intenta cambiarla
        if (patientUpdates.getHistoryCode() != null && 
            !patientUpdates.getHistoryCode().equals(existingPatient.getHistoryCode())) {
            
            Optional<PatientModel> checkHistory = patientService.findPatientByHistoryCode(patientUpdates.getHistoryCode());
            if (checkHistory.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Error: El código de historia ya pertenece a otro paciente.");
            }
        }

        // Copiar campos
        copyNonNullFields(patientUpdates, existingPatient);

        PatientModel updated = patientService.updatePatient(existingPatient);
        return ResponseEntity.ok(updated);
    }

    // ==============================================================
    // ELIMINACIÓN (DELETE)
    // ==============================================================

    @DeleteMapping("/{id}/soft")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')") // Doctores no borran, solo admins
    public ResponseEntity<?> softDeletePatient(@PathVariable int id) {
        PatientModel patient = patientService.findPatientById(id).orElse(null);
        if (patient == null) return ResponseEntity.notFound().build();

        boolean deleted = patientService.softDeletePatient(patient);
        return deleted ? ResponseEntity.ok("Paciente dado de baja") 
                       : ResponseEntity.internalServerError().build();
    }

    @DeleteMapping("/{id}/hard")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> hardDeletePatient(@PathVariable int id) {
        PatientModel patient = patientService.findPatientById(id).orElse(null);
        if (patient == null) return ResponseEntity.notFound().build();

        boolean deleted = patientService.hardDeletePatient(patient);
        if (deleted) return ResponseEntity.ok("Paciente eliminado físicamente");
        else return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("No se pudo eliminar. Verifique si tiene citas médicas asociadas.");
    }

    // ==============================================================
    // UTILITARIOS
    // ==============================================================

    private void copyNonNullFields(PatientModel source, PatientModel target) {
        // Ignoramos 'person' para no romper la relación accidentalmente al editar datos médicos
        // Ignoramos 'id'
        List<String> camposIgnorados = List.of("id", "person", "createdAt");

        for (Field field : PatientModel.class.getDeclaredFields()) {
            try {
                field.setAccessible(true);
                if (camposIgnorados.contains(field.getName())) continue;

                Object valor = field.get(source);
                if (valor != null) {
                    field.set(target, valor);
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Error actualizando campos de paciente", e);
            }
        }
    }
}