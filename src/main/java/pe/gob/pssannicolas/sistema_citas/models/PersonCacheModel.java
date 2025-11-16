package pe.gob.pssannicolas.sistema_citas.models;

import java.time.Duration;
import java.time.LocalDateTime;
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
@Table(name = "persons_cache")
public class PersonCacheModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false, updatable = false)
    private String documentNumber;
    private String gender;
    @Column(nullable = false, updatable = false)
    private String documentType;
    private String names;
    private String surnames;
    @ToString.Exclude
    private LocalDateTime lastConsult;

    public PersonCacheModel(String documentNumber, String gender, String documentType, String names, String surnames) {
        this.documentNumber = documentNumber;
        this.gender = gender;
        this.documentType = documentType;
        this.names = names;
        this.surnames = surnames;
        this.lastConsult = LocalDateTime.now();
    }

    public int getDaysSinceLastConsult(){
        if (this.lastConsult == null) return 30;
        return (int) Duration.between(this.lastConsult, LocalDateTime.now()).toDays();
    }

    @JsonIgnore
    @ToString.Exclude
    @OneToMany(mappedBy = "person", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AppointmentModel> appointments = new ArrayList<>();
}
