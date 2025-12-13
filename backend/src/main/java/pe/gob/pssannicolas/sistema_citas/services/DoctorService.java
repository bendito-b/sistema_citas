package pe.gob.pssannicolas.sistema_citas.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.gob.pssannicolas.sistema_citas.models.AppointmentModel;
import pe.gob.pssannicolas.sistema_citas.models.DoctorModel;
import pe.gob.pssannicolas.sistema_citas.models.DoctorScheduleModel;
import pe.gob.pssannicolas.sistema_citas.models.PersonModel;
import pe.gob.pssannicolas.sistema_citas.repositories.AppointmentRepository;
import pe.gob.pssannicolas.sistema_citas.repositories.DoctorRepository;
import pe.gob.pssannicolas.sistema_citas.repositories.DoctorScheduleRepository;

@Service
public class DoctorService {
    
    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private DoctorScheduleRepository doctorScheduleRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    public List<DoctorModel> findAllDoctors() {
        return doctorRepository.findAll();
    }

    public DoctorModel registerDoctor(DoctorModel doctor) {
        return doctorRepository.save(doctor);
    }

    public DoctorModel updateDoctor(DoctorModel doctor) {
        return doctorRepository.save(doctor);
    }

    public boolean hardDeleteDoctor(DoctorModel doctor) {
        try {
            doctorRepository.delete(doctor);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean softDeleteDoctor(DoctorModel doctor) {
        try {
            doctor.setActive(false);
            doctorRepository.save(doctor);
            List<AppointmentModel> appointments = appointmentRepository.findByDoctor(doctor);
            appointments.forEach(appointment -> appointment.setActive(false));
            List<DoctorScheduleModel> schedules = doctorScheduleRepository.findByDoctor(doctor);
            schedules.forEach(schedule -> schedule.setActive(false));
            appointmentRepository.saveAll(appointments);

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public Optional<DoctorModel> findDoctorById(int id) {
        return doctorRepository.findById(id);
    }

    public Optional<DoctorModel> findByPerson(PersonModel person) {
        return doctorRepository.findByPerson(person);
    }
}
