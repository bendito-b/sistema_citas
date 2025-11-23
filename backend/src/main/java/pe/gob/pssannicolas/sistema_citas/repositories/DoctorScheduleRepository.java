package pe.gob.pssannicolas.sistema_citas.repositories;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.gob.pssannicolas.sistema_citas.models.DoctorModel;
import pe.gob.pssannicolas.sistema_citas.models.DoctorScheduleModel;

import java.util.List;
import java.time.DayOfWeek;


@Repository
public interface DoctorScheduleRepository extends JpaRepository <DoctorScheduleModel, Integer> {
    
    List<DoctorScheduleModel> findByDoctor(DoctorModel doctor);

    List<DoctorScheduleModel> findByDay(DayOfWeek day);

    List<DoctorScheduleModel> findByActive(boolean active);

}
