package pe.gob.pssannicolas.sistema_citas.models;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
@Table(name = "users")
public class UserModel implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(unique = true , nullable = false, updatable = false)
    private UUID uuid;
    @OneToOne
    @JoinColumn(name = "id_person", nullable = false, unique = true)
    @ToString.Exclude 
    private PersonModel person;
    @Column(nullable = false, unique = true)
    private String username;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ToString.Exclude
    @Column(nullable = false)
    private String password;
    private String email;
    private boolean verified;
    private int privilege;
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updateAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null){
            this.createdAt = LocalDateTime.now();
            this.updateAt = this.createdAt;
        }
        if (this.uuid == null) {this.uuid = UUID.randomUUID();}
    }

    @PreUpdate
    public void preUpdate() {
        this.updateAt = LocalDateTime.now();
    }

    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();

        // Asignar roles basados en el privilegio
        switch (this.privilege) {
            case Roles.SUPER_ADMIN: // Super Admin (admin)
                authorities.add(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN"));
                // Un Super Admin probablemente también es un Admin
                authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                authorities.add(new SimpleGrantedAuthority("ROLE_DOCTOR"));
                authorities.add(new SimpleGrantedAuthority("ROLE_NURSE"));
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                break;
            case Roles.ADMIN: // Admin/Técnico
                authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                break;
            case Roles.DOCTOR: // Doctor
                authorities.add(new SimpleGrantedAuthority("ROLE_DOCTOR"));
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                break;
            case Roles.NURSE: // Enfermera
                authorities.add(new SimpleGrantedAuthority("ROLE_NURSE"));
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                break;
            default:
                // Asumimos un rol de "usuario" o "paciente" por defecto (privilege 0 u otro)
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        }
        return authorities;
    }

    @Override
    public String getPassword() {
        return this.password; // Devuelve el campo password
    }

    @Override
    public String getUsername() {
        return this.username; // Devuelve el campo username
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // Asumimos que las cuentas no expiran
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // Asumimos que las cuentas no se bloquean
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Asumimos que las credenciales no expiran
    }

    @Override
    public boolean isEnabled() {
        return this.active; // Usamos tu campo 'active'
    }

    public String getNames() {
        return this.person.getNames();
    }

    public String getSurnames() {
        return this.person.getSurnames();
    }

    public String getDocumentType() {
        return this.person.getDocumentType();
    }

    public String getDocumentNumber() {
        return this.person.getDocumentNumber();
    }

    public String getGender() {
        return this.person.getGender();
    }

    public String getPhone() {
        return this.person.getPhone();
    }

}