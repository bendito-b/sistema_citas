package pe.gob.pssannicolas.sistema_citas.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.gob.pssannicolas.sistema_citas.models.PersonCacheModel;


@Repository
public interface PersonCacheRepository extends JpaRepository<PersonCacheModel, Integer> {
    
    Optional<PersonCacheModel> findByDocumentNumber(String documentNumber);

    List<PersonCacheModel> findByDocumentType(String documentNumber);

    List<PersonCacheModel> findByGender(String gender);

    List<PersonCacheModel> findByNames(String names);

    List<PersonCacheModel> findBySurnames(String surnames);

    List<PersonCacheModel> findByLastConsult(LocalDateTime lastConsult);

}
