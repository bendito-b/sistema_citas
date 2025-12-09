package pe.gob.pssannicolas.sistema_citas.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.hibernate.validator.internal.util.stereotypes.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.gob.pssannicolas.sistema_citas.models.AppointmentModel;
import pe.gob.pssannicolas.sistema_citas.models.PatientModel;
import pe.gob.pssannicolas.sistema_citas.models.PersonModel;
import pe.gob.pssannicolas.sistema_citas.repositories.PatientRepository;

@Service
public class PatientService {
    
    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    @Lazy
    private AppointmentService appointmentService;

    public Optional<PatientModel> findPatientById(int id) {
        return patientRepository.findById(id);
    }

    public List<PatientModel> findAllPatients() {
        return patientRepository.findAll();
    }

    public PatientModel registerPatient(PatientModel patient) {
        return patientRepository.save(patient);
    }

    public PatientModel updatePatient(PatientModel patient) {
        return patientRepository.save(patient);
    }

    @Transactional
    public boolean hardDeletePatient(PatientModel patient) {
        try {
            patientRepository.delete(patient);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Transactional
    public boolean softDeletePatient(PatientModel patient) {
        try {
            patient.setActive(false);
            patientRepository.save(patient);
            List<AppointmentModel> appointments = appointmentService.findAppointmentByPatient(patient);
            //appointments.forEach(appointment -> appointment.setActive(false));
            for (AppointmentModel appointment : appointments) {
                appointmentService.softDeleteAppointment(appointment);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Busca un paciente por su historial de citas
    public Optional<PatientModel> findPatientByHistoryCode(String historyCode) {
        return patientRepository.findByHistoryCode(historyCode);
    }

    public Optional<PatientModel> findPatientByPerson(PersonModel person) {
        return patientRepository.findByPerson(person);
    }

    public List<PatientModel> findPatientByTypeBlood(String typeBlood) {
        return patientRepository.findByTypeBlood(typeBlood);
    }

    public List<PatientModel> findPatientByUpdatedAt(LocalDateTime updatedAt) {
        return patientRepository.findByUpdatedAt(updatedAt);
    }

    public List<PatientModel> findPatientByActive(Boolean active) {
        return patientRepository.findByActive(active);
    }

    public List<PatientModel> findPatientByCreatedAt(LocalDateTime createdAt) {
        return patientRepository.findByCreatedAt(createdAt);
    }
}
