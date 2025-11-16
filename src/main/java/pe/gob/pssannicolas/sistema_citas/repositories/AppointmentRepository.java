package pe.gob.pssannicolas.sistema_citas.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import pe.gob.pssannicolas.sistema_citas.models.AppointmentModel;

@Repository
public interface AppointmentRepository extends CrudRepository<AppointmentModel, Integer> {
    
}
