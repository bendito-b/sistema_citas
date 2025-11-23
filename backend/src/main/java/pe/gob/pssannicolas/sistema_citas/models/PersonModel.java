package pe.gob.pssannicolas.sistema_citas.models;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
@Entity
@Table(name = "persons")
public class PersonModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "document_number", nullable = false, updatable = false)
    private String documentNumber;

    private String gender;

    @Column( name = "document_type", nullable = false, updatable = false)
    private String documentType;

    private String names;
    private String surnames;
    private String phone;
    private boolean active = true;

    public PersonModel(String documentNumber, String gender, String documentType, String names, String surnames, String phone) {
        this.documentNumber = documentNumber;
        this.gender = gender;
        this.documentType = documentType;
        this.names = names;
        this.surnames = surnames;
        this.phone = phone;
        this.active = true;
    }

    @JsonIgnore
    @ToString.Exclude
    @OneToMany(mappedBy = "person", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AppointmentModel> appointments = new ArrayList<>();
}
