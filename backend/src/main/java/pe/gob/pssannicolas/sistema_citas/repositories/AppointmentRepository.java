package pe.gob.pssannicolas.sistema_citas.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.gob.pssannicolas.sistema_citas.models.AppointmentModel;
import pe.gob.pssannicolas.sistema_citas.models.DoctorModel;
import pe.gob.pssannicolas.sistema_citas.models.PatientModel;

import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;




@Repository
public interface AppointmentRepository extends JpaRepository<AppointmentModel, Integer> {
    List<AppointmentModel> findByActive(boolean active);

    List<AppointmentModel> findByDay(LocalDate day);

    List<AppointmentModel> findByDoctor(DoctorModel doctor);

    List<AppointmentModel> findByHour(LocalTime hour);

    List<AppointmentModel> findByPatient(PatientModel patient);

}
