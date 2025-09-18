package flightSearch.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "users")
@JsonIgnoreProperties({"reservations"})
public class User extends AbstractEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private UserRole role;

    @Basic(optional = false)
    @Column(name="user_name", nullable = false)
    private String name;

    @Basic(optional = false)
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Basic(optional = false)
    @Column(name="password", nullable = false)
    private String password;

    @Basic(optional = true)
    @Column(name = "phone", nullable = true)
    private String phone;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = false)
    @OrderBy("created ASC")
    private List<Reservation> reservations;

    public void encodePassword(PasswordEncoder encoder) {
        if (this.password != null && !this.password.isBlank()) {
            this.password = encoder.encode(this.password);
        }
    }

    public void erasePassword() {
        this.password = null;
    }

}