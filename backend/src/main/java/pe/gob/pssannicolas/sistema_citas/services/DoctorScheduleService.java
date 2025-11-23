package pe.gob.pssannicolas.sistema_citas.services;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.gob.pssannicolas.sistema_citas.models.DoctorModel;
import pe.gob.pssannicolas.sistema_citas.models.DoctorScheduleModel;
import pe.gob.pssannicolas.sistema_citas.repositories.DoctorScheduleRepository;

@Service
public class DoctorScheduleService {
    
    @Autowired
    private DoctorScheduleRepository doctorScheduleRepository;

    public DoctorScheduleModel registerDoctorSchedule(DoctorScheduleModel doctorSchedule) {
        return doctorScheduleRepository.save(doctorSchedule);
    }

    public DoctorScheduleModel updateDoctorSchedule(DoctorScheduleModel doctorSchedule) {
        return doctorScheduleRepository.save(doctorSchedule);
    }

    public boolean hardDeleteDoctorSchedule(DoctorScheduleModel doctorSchedule) {
        try {
            doctorScheduleRepository.delete(doctorSchedule);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean softDeleteDoctorSchedule(DoctorScheduleModel doctorSchedule) {
        try {
            doctorSchedule.setActive(false);
            doctorScheduleRepository.save(doctorSchedule);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public Optional<DoctorScheduleModel> findDoctorScheduleById(int id) {
        return doctorScheduleRepository.findById(id);
    }

    public List<DoctorScheduleModel> findDoctorScheduleByDoctor(DoctorModel doctor) {
        return doctorScheduleRepository.findByDoctor(doctor);
    }

    public List<DoctorScheduleModel> findDoctorScheduleByDay(DayOfWeek day) {
        return doctorScheduleRepository.findByDay(day);
    }

    public List<DoctorScheduleModel> findDoctorScheduleByActive(boolean active) {
        return doctorScheduleRepository.findByActive(active);
    }

    public List<DoctorScheduleModel> findAllDoctorSchedules() {
        return doctorScheduleRepository.findAll();
    }
    
}
