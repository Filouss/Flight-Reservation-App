package flightSearch.dao;

import flightSearch.model.Passenger;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Objects;

@Repository
public class PassengerDao extends BaseDao<Passenger> {

    public PassengerDao() {
        super(Passenger.class);
    }

    public List<Passenger> findByReservationId(Integer reservationId) {
        Objects.requireNonNull(reservationId);
        return em.createQuery("SELECT p FROM Passenger p WHERE p.reservation.id = :reservationId", Passenger.class)
                .setParameter("reservationId", reservationId)
                .getResultList();
    }

    public List<Passenger> findByFirstName(String firstName) {
        Objects.requireNonNull(firstName);
        return em.createQuery("SELECT p FROM Passenger p WHERE p.firstName LIKE :firstName", Passenger.class)
                .setParameter("firstName", "%"+ firstName + "%")
                .getResultList();
    }

    public List<Passenger> findByLastName(String lastName) {
        Objects.requireNonNull(lastName);
        return em.createQuery("SELECT p FROM Passenger p WHERE p.lastName LIKE :lastName", Passenger.class)
                .setParameter("lastName", "%"+ lastName + "%")
                .getResultList();
    }

}
