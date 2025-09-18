package flightSearch.dao;

import flightSearch.model.Airline;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class AirlineDao extends BaseDao<Airline> {
    public AirlineDao() {
        super(Airline.class);
    }

    public List<Airline> findByName(String name) {
        Objects.requireNonNull(name);
        return em.createQuery("SELECT a FROM Airline a WHERE a.name LIKE :name", Airline.class)
                .setParameter("name","%"+ name + "%")
                .getResultList();
    }



}
