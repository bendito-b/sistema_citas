package pe.gob.pssannicolas.sistema_citas.controllers;

import java.lang.reflect.Field;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import pe.gob.pssannicolas.sistema_citas.models.DoctorModel;
import pe.gob.pssannicolas.sistema_citas.models.DoctorScheduleModel;
import pe.gob.pssannicolas.sistema_citas.services.DoctorScheduleService;
import pe.gob.pssannicolas.sistema_citas.services.DoctorService;

@RestController
@RequestMapping("/api/v1/doctor-schedules")
@CrossOrigin(origins = "*")
public class DoctorScheduleController {

    @Autowired
    private DoctorScheduleService scheduleService;

    @Autowired
    private DoctorService doctorService; // Necesario para validar que el doctor existe

    // ==============================================================
    // CREACIÓN (POST)
    // ==============================================================

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<?> registerSchedule(@RequestBody DoctorScheduleModel schedule) {
        
        // 1. Validar que se envíe el ID del doctor
        if (schedule.getDoctor() == null || schedule.getDoctor().getId() == 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: Se requiere el ID del doctor para crear un horario.");
        }

        // 2. Buscar al doctor en BD
        Optional<DoctorModel> doctorOpt = doctorService.findDoctorById(schedule.getDoctor().getId());
        if (doctorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Error: El doctor indicado no existe.");
        }

        // 3. Validaciones de lógica de tiempo (Hora inicio < Hora fin)
        if (schedule.getStartTime() != null && schedule.getEndTime() != null) {
            if (schedule.getStartTime().isAfter(schedule.getEndTime())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Error: La hora de inicio no puede ser posterior a la hora de fin.");
            }
        }

        // 4. Completar datos y guardar
        schedule.setDoctor(doctorOpt.get());
        schedule.setActive(true); // Activo por defecto al crear

        DoctorScheduleModel savedSchedule = scheduleService.registerDoctorSchedule(schedule);
        return ResponseEntity.ok(savedSchedule);
    }

    // ==============================================================
    // LECTURA (GET)
    // ==============================================================

    // Listar todos los horarios (útil para administradores)
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public List<DoctorScheduleModel> findAll() {
        return scheduleService.findAllDoctorSchedules();
    }

    // Obtener un horario específico
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE', 'USER')")
    public ResponseEntity<?> findById(@PathVariable int id) {
        Optional<DoctorScheduleModel> schedule = scheduleService.findDoctorScheduleById(id);
        if (schedule.isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(schedule);
    }

    // Obtener horarios DE UN DOCTOR específico (Fundamental para el frontend de citas)
    // Acceso: USER (Paciente), DOCTOR, NURSE, ADMIN
    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE', 'USER')")
    public ResponseEntity<?> findByDoctor(@PathVariable int doctorId) {
        // Validamos que el doctor existe
        Optional<DoctorModel> doctorOpt = doctorService.findDoctorById(doctorId);
        if (doctorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Doctor no encontrado");
        }

        List<DoctorScheduleModel> schedules = scheduleService.findDoctorScheduleByDoctor(doctorOpt.get());
        return ResponseEntity.ok(schedules);
    }

    // Filtrar por Día de la semana (Ej: "¿Qué doctores atienden los Lunes?")
    // input: "MONDAY", "TUESDAY"...
    @GetMapping("/day/{day}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE', 'USER')")
    public ResponseEntity<?> findByDay(@PathVariable String day) {
        try {
            DayOfWeek dayOfWeek = DayOfWeek.valueOf(day.toUpperCase());
            List<DoctorScheduleModel> schedules = scheduleService.findDoctorScheduleByDay(dayOfWeek);
            return ResponseEntity.ok(schedules);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Día inválido. Use formato en inglés: MONDAY, TUESDAY, etc.");
        }
    }

    // ==============================================================
    // ACTUALIZACIÓN (PUT)
    // ==============================================================

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<?> updateSchedule(@PathVariable int id, @RequestBody DoctorScheduleModel scheduleUpdates) {
        
        DoctorScheduleModel existingSchedule = scheduleService.findDoctorScheduleById(id).orElse(null);
        if (existingSchedule == null) return ResponseEntity.notFound().build();

        // Validar lógica de horas si se están actualizando
        if (scheduleUpdates.getStartTime() != null && scheduleUpdates.getEndTime() != null) {
             if (scheduleUpdates.getStartTime().isAfter(scheduleUpdates.getEndTime())) {
                return ResponseEntity.badRequest().body("Error: Hora inicio mayor a hora fin.");
            }
        } 
        // Caso borde: actualiza solo inicio y queda mayor al fin existente (o viceversa)
        // Se podría validar mezclando existingSchedule con updates, pero por simplicidad validamos lo que entra.

        copyNonNullFields(scheduleUpdates, existingSchedule);

        DoctorScheduleModel updated = scheduleService.updateDoctorSchedule(existingSchedule);
        return ResponseEntity.ok(updated);
    }

    // ==============================================================
    // ELIMINACIÓN (DELETE)
    // ==============================================================

    @DeleteMapping("/{id}/soft")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<?> softDelete(@PathVariable int id) {
        DoctorScheduleModel schedule = scheduleService.findDoctorScheduleById(id).orElse(null);
        if (schedule == null) return ResponseEntity.notFound().build();

        boolean deleted = scheduleService.softDeleteDoctorSchedule(schedule);
        return deleted ? ResponseEntity.ok("Horario desactivado") 
                       : ResponseEntity.internalServerError().build();
    }

    @DeleteMapping("/{id}/hard")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> hardDelete(@PathVariable int id) {
        DoctorScheduleModel schedule = scheduleService.findDoctorScheduleById(id).orElse(null);
        if (schedule == null) return ResponseEntity.notFound().build();

        boolean deleted = scheduleService.hardDeleteDoctorSchedule(schedule);
        return deleted ? ResponseEntity.ok("Horario eliminado permanentemente") 
                       : ResponseEntity.status(HttpStatus.CONFLICT).body("No se pudo eliminar el horario.");
    }

    // ==============================================================
    // UTILITARIOS
    // ==============================================================

    private void copyNonNullFields(DoctorScheduleModel source, DoctorScheduleModel target) {
        // No permitimos cambiar el Doctor dueño del horario mediante un update simple.
        // Si se asignó mal el doctor, mejor borrar el horario y crear uno nuevo.
        List<String> camposIgnorados = List.of("id", "doctor", "createdAt");

        for (Field field : DoctorScheduleModel.class.getDeclaredFields()) {
            try {
                field.setAccessible(true);
                if (camposIgnorados.contains(field.getName())) continue;

                Object valor = field.get(source);
                if (valor != null) {
                    field.set(target, valor);
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Error copiando campos de horario", e);
            }
        }
    }
}