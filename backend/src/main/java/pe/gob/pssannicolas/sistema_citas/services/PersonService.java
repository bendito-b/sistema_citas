package pe.gob.pssannicolas.sistema_citas.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.gob.pssannicolas.sistema_citas.models.PersonModel;
import pe.gob.pssannicolas.sistema_citas.repositories.PersonRepository;

@Service
public class PersonService {
    @Autowired
    private PersonRepository personaRepository; // Usamos el JpaRepository

    public Optional<PersonModel> findPersonById(int id) {
        return personaRepository.findById(id);
    }

    public PersonModel registerPerson(PersonModel person) {
        return personaRepository.save(person);
    }

    public PersonModel updatePerson(PersonModel person) {
        return personaRepository.save(person);
    }

    public boolean hardDeletePerson(PersonModel person) {
        try {
            personaRepository.delete(person);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean softDeletePerson(PersonModel person) {
        try {
            person.setActive(false);
            personaRepository.save(person);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public Optional<PersonModel> findPersonByDocumentNumber(String documentNumber) {
        return personaRepository.findByDocumentNumber(documentNumber);
    }

    public List<PersonModel> findPersonByDocumentType(String documentType) {
        return personaRepository.findByDocumentType(documentType);
    }

    public List<PersonModel> findPersonByGender(String gender) {
        return personaRepository.findByGender(gender);
    }

    public List<PersonModel> findPersonByNames(String names) {
        return personaRepository.findByNames(names);
    }

    public List<PersonModel> findPersonBySurnames(String surnames) {
        return personaRepository.findBySurnames(surnames);
    }
    
    public List<PersonModel> findAllPersons() {
        return personaRepository.findAll();
    }
}
