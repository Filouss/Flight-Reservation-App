package flightSearch.dao;

import flightSearch.model.Reservation;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class ReservationDao extends BaseDao<Reservation> {
    public ReservationDao() {
        super(Reservation.class);
    }

    public List<Reservation> findByCustomerId(Integer customerId) {
        Objects.requireNonNull(customerId);
        return em.createQuery("SELECT r FROM Reservation r WHERE r.user.id = :customerId", Reservation.class)
                .setParameter("customerId", customerId)
                .getResultList();
    }

    public List<Reservation> findByFlightId(Integer flightId) {
        Objects.requireNonNull(flightId);
        return em.createQuery("SELECT r FROM Reservation r JOIN r.flights f WHERE f.id = :flightId", Reservation.class)
                .setParameter("flightId", flightId)
                .getResultList();
    }

    public Reservation findByEmailAndCode(String email, String code) {
        Objects.requireNonNull(email, "Email cannot be null");
        Objects.requireNonNull(code, "Code cannot be null");

        return em.createQuery(
                        "SELECT r FROM Reservation r WHERE r.user.email = :email AND r.secureCode = :code",
                        Reservation.class
                )
                .setParameter("email", email)
                .setParameter("code", code)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }
}
