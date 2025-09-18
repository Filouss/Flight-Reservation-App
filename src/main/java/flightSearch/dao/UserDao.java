package flightSearch.dao;

import flightSearch.model.User;
import flightSearch.model.UserRole;
import jakarta.persistence.NoResultException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class UserDao extends BaseDao<User> {

    private final PasswordEncoder passwordEncoder;

    public UserDao(PasswordEncoder passwordEncoder) {
        super(User.class);
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> findCustomers() {
        return em.createQuery("SELECT u FROM User u WHERE u.role = :role", User.class)
                .setParameter("role", UserRole.ROLE_CUSTOMER)
                .getResultList();
    }

    public User findByEmail(String email) {
        Objects.requireNonNull(email);
        try {
            return em.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public List<User> findByName(String name) {
        Objects.requireNonNull(name);
        return em.createQuery("SELECT u FROM User u WHERE u.name LIKE :name", User.class)
                .setParameter("name", "%" + name + "%")
                .getResultList();
    }

    @Override
    public void persist(User user) {
        if (user.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        super.persist(user);
    }
}
