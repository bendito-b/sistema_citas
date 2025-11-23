package pe.gob.pssannicolas.sistema_citas.controllers;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import pe.gob.pssannicolas.sistema_citas.models.AppointmentModel;
import pe.gob.pssannicolas.sistema_citas.models.DoctorModel;
import pe.gob.pssannicolas.sistema_citas.models.PatientModel;
import pe.gob.pssannicolas.sistema_citas.services.AppointmentService;
import pe.gob.pssannicolas.sistema_citas.services.DoctorService;
import pe.gob.pssannicolas.sistema_citas.services.PatientService;

@RestController
@RequestMapping("/api/v1/appointments")
@CrossOrigin(origins = "*")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private PatientService patientService;

    // ==============================================================
    // CREACIÓN (POST) - RESERVAR CITA
    // ==============================================================

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE', 'USER')")
    public ResponseEntity<?> registerAppointment(@RequestBody AppointmentModel appointment) {
        
        // 1. Validar existencia del Paciente
        if (appointment.getPatient() == null || appointment.getPatient().getId() == 0) {
            return ResponseEntity.badRequest().body("Error: ID del paciente es obligatorio.");
        }
        Optional<PatientModel> patientOpt = patientService.findPatientById(appointment.getPatient().getId());
        if (patientOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: Paciente no encontrado.");
        }

        // 2. Validar existencia del Doctor
        if (appointment.getDoctor() == null || appointment.getDoctor().getId() == 0) {
            return ResponseEntity.badRequest().body("Error: ID del doctor es obligatorio.");
        }
        Optional<DoctorModel> doctorOpt = doctorService.findDoctorById(appointment.getDoctor().getId());
        if (doctorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: Doctor no encontrado.");
        }

        // 3. Validar Fechas básicas
        if (appointment.getDay() == null || appointment.getHour() == null) {
            return ResponseEntity.badRequest().body("Error: Debe especificar Día y Hora.");
        }

        // 4. LOGICA DE NEGOCIO: Evitar cruce de horarios (Double Booking)
        // Buscamos todas las citas de ESE doctor
        List<AppointmentModel> doctorAppointments = appointmentService.findAppointmentByDoctor(doctorOpt.get());
        
        // Filtramos para ver si ya tiene algo ocupado y activo en ese dia y hora
        boolean isOccupied = doctorAppointments.stream().anyMatch(a -> 
            a.isActive() && // Solo cuenta si la cita no está cancelada/borrada soft
            a.getDay().equals(appointment.getDay()) &&
            a.getHour().equals(appointment.getHour())
        );

        if (isOccupied) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Error: El doctor ya tiene una cita reservada en ese horario.");
        }

        // 5. Asignar entidades completas y guardar
        appointment.setPatient(patientOpt.get());
        appointment.setDoctor(doctorOpt.get());
        appointment.setActive(true); // Cita activa por defecto
        
        // Aquí podrías setear estado inicial si tienes un Enum (ej: SCHEDULED)
        // appointment.setStatus("PROGRAMADA"); 

        AppointmentModel saved = appointmentService.registerAppointment(appointment);
        return ResponseEntity.ok(saved);
    }

    // ==============================================================
    // LECTURA (GET)
    // ==============================================================

    // Listar TODAS las citas activas (Admin / Enfermería)
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'NURSE')")
    public List<AppointmentModel> findAllActive() {
        return appointmentService.findAllActiveAppointments();
    }

    // Ver detalle de una cita
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE', 'USER')")
    public ResponseEntity<?> findById(@PathVariable int id) {
        Optional<AppointmentModel> app = appointmentService.findAppointmentById(id);
        if (app.isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(app);
    }

    // Ver citas de un DOCTOR (Agenda del médico)
    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<?> findByDoctor(@PathVariable int doctorId) {
        Optional<DoctorModel> doc = doctorService.findDoctorById(doctorId);
        if (doc.isEmpty()) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(appointmentService.findAppointmentByDoctor(doc.get()));
    }

    // Ver citas de un PACIENTE (Historial del paciente)
    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE', 'USER')")
    public ResponseEntity<?> findByPatient(@PathVariable int patientId) {
        Optional<PatientModel> pat = patientService.findPatientById(patientId);
        if (pat.isEmpty()) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(appointmentService.findAppointmentByPatient(pat.get()));
    }

    // Ver citas por DIA (Para la recepcionista/enfermera ver la agenda del día)
    // Formato URL: /api/v1/appointments/day/2023-10-25
    @GetMapping("/day/{date}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public List<AppointmentModel> findByDay(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return appointmentService.findAppointmentByDay(date);
    }

    // ==============================================================
    // ACTUALIZACIÓN (PUT)
    // ==============================================================

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<?> updateAppointment(@PathVariable int id, @RequestBody AppointmentModel updates) {
        AppointmentModel existing = appointmentService.findAppointmentById(id).orElse(null);
        if (existing == null) return ResponseEntity.notFound().build();

        // Si se intenta cambiar la fecha u hora, hay que re-validar disponibilidad
        if ((updates.getDay() != null && !updates.getDay().equals(existing.getDay())) || 
            (updates.getHour() != null && !updates.getHour().equals(existing.getHour()))) {
            
            // Usamos el doctor actual (o el nuevo si se actualizó, aunque raramente se cambia de doctor en un update)
            DoctorModel doctor = existing.getDoctor(); 

            // Verificar colisión
            List<AppointmentModel> doctorAppointments = appointmentService.findAppointmentByDoctor(doctor);
            LocalDate checkDay = updates.getDay() != null ? updates.getDay() : existing.getDay();
            java.time.LocalTime checkHour = updates.getHour() != null ? updates.getHour() : existing.getHour();

            boolean isOccupied = doctorAppointments.stream().anyMatch(a -> 
                a.getId() != existing.getId() && // No compararse consigo mismo
                a.isActive() &&
                a.getDay().equals(checkDay) &&
                a.getHour().equals(checkHour)
            );

            if (isOccupied) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Error: El horario al que intenta reprogramar ya está ocupado.");
            }
        }

        copyNonNullFields(updates, existing);
        return ResponseEntity.ok(appointmentService.updateAppointment(existing));
    }

    // ==============================================================
    // ELIMINACIÓN (DELETE)
    // ==============================================================

    // Cancelar Cita (Soft Delete)
    @DeleteMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'DOCTOR', 'NURSE', 'USER')")
    public ResponseEntity<?> cancelAppointment(@PathVariable int id) {
        AppointmentModel app = appointmentService.findAppointmentById(id).orElse(null);
        if (app == null) return ResponseEntity.notFound().build();

        // TODO: Aquí podrías validar que si es USER, sea EL MISMO usuario dueño de la cita

        boolean canceled = appointmentService.softDeleteAppointment(app);
        return canceled ? ResponseEntity.ok("Cita cancelada correctamente") 
                        : ResponseEntity.internalServerError().build();
    }

    // Borrado Físico (Solo Admin)
    @DeleteMapping("/{id}/hard")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> hardDelete(@PathVariable int id) {
        AppointmentModel app = appointmentService.findAppointmentById(id).orElse(null);
        if (app == null) return ResponseEntity.notFound().build();

        boolean deleted = appointmentService.hardDeleteAppointment(app);
        return deleted ? ResponseEntity.ok("Cita eliminada de la base de datos") 
                       : ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }

    // ==============================================================
    // UTILITARIOS
    // ==============================================================

    private void copyNonNullFields(AppointmentModel source, AppointmentModel target) {
        // Bloqueamos cambiar IDs de relaciones críticas por simple PUT.
        // Si quieres cambiar el paciente, mejor cancela y crea otra cita.
        List<String> camposIgnorados = List.of("id", "patient", "doctor", "createdAt");

        for (Field field : AppointmentModel.class.getDeclaredFields()) {
            try {
                field.setAccessible(true);
                if (camposIgnorados.contains(field.getName())) continue;

                Object valor = field.get(source);
                if (valor != null) {
                    field.set(target, valor);
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Error copiando campos de cita", e);
            }
        }
    }
}