package flightSearch.dao;

import flightSearch.dto.FlightSummaryDTO;
import flightSearch.model.Flight;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Repository
public class FlightDao extends BaseDao<Flight> {
    public FlightDao() {
        super(Flight.class);
    }

    public List<Flight> findByOrigin(String city) {
        Objects.requireNonNull(city);
        return em.createNamedQuery("Flight.findByOrigin", Flight.class)
                .setParameter("city", "%" + city + "%")
                .getResultList();
    }

    public List<Flight> findByDestination(String city) {
        Objects.requireNonNull(city);
        return em.createNamedQuery("Flight.findByDestination", Flight.class)
                .setParameter("city", "%" + city + "%")
                .getResultList();
    }


    public List<Flight> findByReservation(String reservationId) {
        Objects.requireNonNull(reservationId);
        return em.createNamedQuery("Flight.findByReservation", Flight.class)
                .setParameter("reservationId", reservationId)
                .getResultList();
    }

    public List<Flight> findByArrivalInterval(LocalDateTime from, LocalDateTime to) {
        Objects.requireNonNull(from);
        Objects.requireNonNull(to);
        return em.createNamedQuery("Flight.findByArrivalInterval", Flight.class)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();
    }

    public List<Flight> findByDepartureInterval(LocalDateTime from, LocalDateTime to) {
        Objects.requireNonNull(from);
        Objects.requireNonNull(to);
        return em.createNamedQuery("Flight.findByDepartureInterval", Flight.class)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();
    }

    public List<Flight> findByPriceRange(Double min, Double max) {
        Objects.requireNonNull(min);
        Objects.requireNonNull(max);
        return em.createNamedQuery("Flight.findByPriceRange", Flight.class)
                .setParameter("min", min)
                .setParameter("max", max)
                .getResultList();
    }

    public List<Flight> findBySeatAvailibility(int seatAmount) {
        Objects.requireNonNull(seatAmount);
        return em.createNamedQuery("Flight.findBySeatAvailability", Flight.class)
                .setParameter("minSeats", seatAmount)
                .getResultList();
    }

    /**
     * Finds all Flight entities with the given list of IDs.
     *
     * @param flightIds List of Flight IDs to retrieve.
     * @return List of Flight entities.
     */
    public List<Flight> findAllById(List<Integer> flightIds) {
        Objects.requireNonNull(flightIds, "flightIds cannot be null");
        if (flightIds.isEmpty()) {
            return List.of();
        }

        return em.createNamedQuery("Flight.findAllById", Flight.class)
                .setParameter("ids", flightIds)
                .getResultList();
    }

    public List<FlightSummaryDTO> getFlightSummaries() {
        String sql = "SELECT f.id, f.price AS flight_price , a1.location AS origin, a2.location AS destination "+
                     "FROM flight f " +
                     "JOIN airport a1 ON f.origin_airport_id = a1.id " +
                     "JOIN airport a2 ON f.destination_airport_id = a2.id " +
                     "WHERE f.departure_time BETWEEN CURRENT_TIMESTAMP AND CURRENT_TIMESTAMP + INTERVAL '2' DAY";

        return em.createNativeQuery(sql, "FlightSummaryDtoMapping").getResultList();
    }
}
