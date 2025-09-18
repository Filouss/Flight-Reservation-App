package flightSearch.dao;

import flightSearch.model.Airport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class AirportDao extends BaseDao<Airport> {
    public AirportDao() {
        super(Airport.class);
    }

    public List<Airport> findByLocation(String city) {
        Objects.requireNonNull(city);
        return em.createQuery("SELECT a FROM Airport a WHERE a.location = :city", Airport.class)
                .setParameter("city", city)
                .getResultList();
    }

    public List<Airport> findByName(String name) {
        Objects.requireNonNull(name);
        return em.createQuery("SELECT a FROM Airport a WHERE a.name LIKE :name", Airport.class)
                .setParameter("name", "%" + name + "%")
                .getResultList();
    }

    public List<Airport> findByFlight(Integer flightId) {
        Objects.requireNonNull(flightId);
        return em.createQuery(
                        "SELECT a FROM Airport a WHERE " +
                                "EXISTS (SELECT f FROM Flight f WHERE f.originAirport = a AND f.id = :flightId) " +
                                "OR EXISTS (SELECT f FROM Flight f WHERE f.destinationAirport = a AND f.id = :flightId)", Airport.class)
                .setParameter("flightId", flightId)
                .getResultList();
    }
}
