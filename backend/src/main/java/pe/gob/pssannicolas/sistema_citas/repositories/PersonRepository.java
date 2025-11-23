package pe.gob.pssannicolas.sistema_citas.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.gob.pssannicolas.sistema_citas.models.PersonModel;


@Repository
public interface PersonRepository extends JpaRepository<PersonModel, Integer> {
    
    Optional<PersonModel> findByDocumentNumber(String documentNumber);

    List<PersonModel> findByDocumentType(String documentNumber);

    List<PersonModel> findByGender(String gender);

    List<PersonModel> findByNames(String names);

    List<PersonModel> findBySurnames(String surnames);

}
