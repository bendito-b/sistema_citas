package pe.gob.pssannicolas.sistema_citas.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.gob.pssannicolas.sistema_citas.models.DoctorModel;
import pe.gob.pssannicolas.sistema_citas.models.PersonModel;

@Repository
public interface DoctorRepository extends JpaRepository<DoctorModel, Integer> {

   Optional<DoctorModel> findByPerson(PersonModel person);
    
}
