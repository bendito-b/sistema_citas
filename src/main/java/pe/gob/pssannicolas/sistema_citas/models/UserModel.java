package pe.gob.pssannicolas.sistema_citas.models;


import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
@Table(name = "users")
public class UserModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(unique = true , nullable = false, updatable = false)
    @ToString.Exclude
    private UUID uuid;
    @Column(nullable = false, unique = true)
    private String username;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ToString.Exclude
    @Column(nullable = false)
    private String password;
    private String names;
    private String surnames;
    private String documentType;
    private String documentNumber;
    private String gender;
    private String phone;
    private String email;
    private boolean verified;
    private int privilege;
    @Column(nullable = false)
    private boolean active = true;
    @Column(updatable = false)
    private LocalDateTime userCreatedAt;
    private LocalDateTime userLastModified;

    @PrePersist
    public void prePersist() {
        if (this.userCreatedAt == null){
            this.userCreatedAt = LocalDateTime.now();
            this.userLastModified = this.userCreatedAt;
        }
        if (this.uuid == null) {this.uuid = UUID.randomUUID();}
    }

    @PreUpdate
    public void preUpdate() {
        this.userLastModified = LocalDateTime.now();
    }
}
