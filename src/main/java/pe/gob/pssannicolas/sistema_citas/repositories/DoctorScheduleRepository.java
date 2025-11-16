package pe.gob.pssannicolas.sistema_citas.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import pe.gob.pssannicolas.sistema_citas.models.DoctorScheduleModel;

@Repository
public interface DoctorScheduleRepository extends CrudRepository<DoctorScheduleModel, Integer> {
    
}
