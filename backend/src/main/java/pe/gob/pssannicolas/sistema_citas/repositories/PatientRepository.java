package pe.gob.pssannicolas.sistema_citas.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.gob.pssannicolas.sistema_citas.models.PatientModel;
import pe.gob.pssannicolas.sistema_citas.models.PersonModel;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;



@Repository
public interface PatientRepository extends JpaRepository<PatientModel, Integer> {

    List<PatientModel> findByActive(Boolean active);
    List<PatientModel> findByCreatedAt(LocalDateTime createdAt);
    Optional<PatientModel> findByHistoryCode(String historyCode);
    Optional<PatientModel> findByPerson(PersonModel person);
    List<PatientModel> findByTypeBlood(String typeBlood);
    List<PatientModel> findByUpdatedAt(LocalDateTime updatedAt);
}
