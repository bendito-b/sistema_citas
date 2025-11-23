package pe.gob.pssannicolas.sistema_citas.controllers;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import pe.gob.pssannicolas.sistema_citas.models.PersonModel;
import pe.gob.pssannicolas.sistema_citas.services.PersonService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/v1/persons")
@CrossOrigin(origins = "*")
public class PersonController {

    @Autowired
    private PersonService personService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public List<PersonModel> getPersons() {
        return personService.findAllPersons();
    }
    

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<?> registerPerson(@RequestBody PersonModel person) {
        // 1. Validación básica: Verificar si el DNI ya existe
        Optional<PersonModel> existing = personService.findPersonByDocumentNumber(person.getDocumentNumber());
        if (existing.isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: Ya existe una persona con ese número de documento.");
        }

        // 2. Forzamos activo por defecto al crear
        person.setActive(true);

        PersonModel savedPerson = personService.registerPerson(person);
        return ResponseEntity.ok(savedPerson);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE', 'AUDITOR')")
    public ResponseEntity<?> findPersonById(@PathVariable int id) {
        Optional<PersonModel> person = personService.findPersonById(id);
        if (person.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Persona no encontrada por ID");
        }
        return ResponseEntity.ok(person);
    }

    @GetMapping("/doc/{documentNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<?> findByDocumentNumber(@PathVariable String documentNumber) {
        Optional<PersonModel> person = personService.findPersonByDocumentNumber(documentNumber);
        if (person.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Persona no encontrada con ese documento");
        }
        return ResponseEntity.ok(person);
    }

    @GetMapping("/search/names/{names}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public List<PersonModel> findByNames(@PathVariable String names) {
        return personService.findPersonByNames(names);
    }

    @GetMapping("/search/surnames/{surnames}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public List<PersonModel> findBySurnames(@PathVariable String surnames) {
        return personService.findPersonBySurnames(surnames);
    }


    @GetMapping("/search/type/{docType}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public List<PersonModel> findByDocumentType(@PathVariable String docType) {
        return personService.findPersonByDocumentType(docType);
    }

    // ==============================================================
    // ACTUALIZACIÓN (PUT)
    // ==============================================================

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<?> updatePerson(@PathVariable int id, @RequestBody PersonModel personUpdates) {
        // 1. Buscar existente
        PersonModel existingPerson = personService.findPersonById(id).orElse(null);
        if (existingPerson == null) {
            return ResponseEntity.notFound().build();
        }

        // 2. Validar que no estemos duplicando el DNI de OTRA persona al editar
        if (personUpdates.getDocumentNumber() != null && 
            !personUpdates.getDocumentNumber().equals(existingPerson.getDocumentNumber())) {
            
            Optional<PersonModel> checkDni = personService.findPersonByDocumentNumber(personUpdates.getDocumentNumber());
            if (checkDni.isPresent()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Error: El nuevo número de documento ya pertenece a otra persona.");
            }
        }

        // 3. Copiar campos no nulos (Reflection)
        copyNonNullFields(personUpdates, existingPerson);

        // 4. Guardar
        PersonModel updated = personService.updatePerson(existingPerson);
        return ResponseEntity.ok(updated);
    }

    // ==============================================================
    // ELIMINACIÓN (DELETE)
    // ==============================================================

    @DeleteMapping("/{id}/soft")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')") // Solo admins deberían dar de baja
    public ResponseEntity<?> softDeletePerson(@PathVariable int id) {
        PersonModel person = personService.findPersonById(id).orElse(null);
        if (person == null) return ResponseEntity.notFound().build();

        boolean deleted = personService.softDeletePerson(person);
        return deleted ? ResponseEntity.ok("Persona desactivada correctamente") 
                       : ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }

    // Hard Delete: Borrar de BD
    @DeleteMapping("/{id}/hard")
    @PreAuthorize("hasRole('SUPER_ADMIN')") // Solo Super Admin
    public ResponseEntity<?> hardDeletePerson(@PathVariable int id) {
        PersonModel person = personService.findPersonById(id).orElse(null);
        if (person == null) return ResponseEntity.notFound().build();

        boolean deleted = personService.hardDeletePerson(person);
        
        if (deleted) return ResponseEntity.ok("Persona eliminada físicamente");
        else return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("No se pudo eliminar. Probablemente tenga usuarios, citas o historiales asociados.");
    }

    // ==============================================================
    // UTILITARIOS
    // ==============================================================

    /**
     * Copia los campos de source a target ignorando nulos e ID.
     * Útil para PATCH/PUT parcial.
     */
    private void copyNonNullFields(PersonModel source, PersonModel target) {
        // Lista de campos que NO se deben copiar automáticamente
        // id: es la PK
        // createdAt/audit: si los tuvieras
        List<String> camposIgnorados = List.of("id");

        for (Field field : PersonModel.class.getDeclaredFields()) {
            try {
                field.setAccessible(true);

                // Ignorar campos protegidos
                if (camposIgnorados.contains(field.getName())) continue;

                Object valor = field.get(source);

                // Copiar solo si NO es null
                if (valor != null) {
                    // Opcional: lógica extra (ej: si es String vacío no copiar)
                    field.set(target, valor);
                }

            } catch (IllegalAccessException e) {
                throw new RuntimeException("Error copiando campos en PersonModel", e);
            }
        }
    }
}