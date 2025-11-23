package pe.gob.pssannicolas.sistema_citas.models;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
@Table(name = "patients")
public class PatientModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // RELACIÓN: pacients.id_person -> persons_cache.id
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_person", nullable = false, unique = true)
    private PersonModel person;

    @Column(name = "history", unique = true, nullable = false, length = 20)
    private String historyCode;

    @Column(name = "type_blood", length = 5)
    private String typeBlood;

    // Campos adicionales útiles (opcional)
    private Boolean active = true;

    @Column(name = "created_at", updatable = false)
    private java.time.LocalDateTime createdAt;

    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = java.time.LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = java.time.LocalDateTime.now();
    }

    @JsonIgnore
    @ToString.Exclude
    @OneToMany(mappedBy = "patient", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<AppointmentModel> appointments = new ArrayList<>();
}
