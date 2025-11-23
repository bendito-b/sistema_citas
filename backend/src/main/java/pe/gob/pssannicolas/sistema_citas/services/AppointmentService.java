package pe.gob.pssannicolas.sistema_citas.services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.gob.pssannicolas.sistema_citas.models.AppointmentModel;
import pe.gob.pssannicolas.sistema_citas.models.DoctorModel;
import pe.gob.pssannicolas.sistema_citas.models.PatientModel;
import pe.gob.pssannicolas.sistema_citas.repositories.AppointmentRepository;

@Service
public class AppointmentService {
    
    @Autowired
    private AppointmentRepository appointmentRepository;

    public AppointmentModel registerAppointment(AppointmentModel appointment) {
        return appointmentRepository.save(appointment);
    }

    public AppointmentModel updateAppointment(AppointmentModel appointment) {
        return appointmentRepository.save(appointment);
    }

    public boolean hardDeleteAppointment(AppointmentModel appointment) {
        try {
            appointmentRepository.delete(appointment);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean softDeleteAppointment(AppointmentModel appointment) {
        try {
            appointment.setActive(false);
            appointmentRepository.save(appointment);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public Optional<AppointmentModel> findAppointmentById(int id) {
        return appointmentRepository.findById(id);
    }

    public List<AppointmentModel> findAppointmentByDay(LocalDate day) {
        return appointmentRepository.findByDay(day);
    }

    public List<AppointmentModel> findAppointmentByDoctor(DoctorModel doctor) {
        return appointmentRepository.findByDoctor(doctor);
    }

    public List<AppointmentModel> findAppointmentByHour(LocalTime hour) {
        return appointmentRepository.findByHour(hour);
    }

    public List<AppointmentModel> findAllActiveAppointments() {
        return appointmentRepository.findByActive(true);
    }

    public List<AppointmentModel> findAppointmentByPatient(PatientModel patient) {
        return appointmentRepository.findByPatient(patient);
    }
}
