package flightSearch.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.*;

@Entity
@JsonIgnoreProperties({"flights","schedule"})
public class Airport extends AbstractEntity {

    @Getter
    @Setter
    @Column(name = "airport_name", nullable = false)
    private String name;

    @Getter
    @Setter
    @Column(name = "location", nullable = false)
    private String location;

    @OneToMany(mappedBy = "originAirport",
                cascade = CascadeType.REMOVE)
    @OrderBy("departureTime ASC")
    private List<Flight> departingFlights;

    @OneToMany(mappedBy = "destinationAirport",
                cascade = CascadeType.REMOVE)
    @OrderBy("arrivalTime DESC")
    private List<Flight> arrivingFlights;

    public List<Flight> getFlights() {
        return Stream.concat(departingFlights.stream(),arrivingFlights.stream()).toList();
    }

    public void changeAirportLoc(String newLocation) {
        this.location = newLocation;
    }

    public void changeAirportName(String newName) {
        this.name = newName;
    }

    public List<Flight> getSchedule() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next12Hours = now.plusHours(12);

        List<Flight> upcomingDepartures = departingFlights.stream()
                .filter(flight -> flight.getDepartureTime().isAfter(now) && flight.getDepartureTime().isBefore(next12Hours))
                .collect(Collectors.toList());

        List<Flight> upcomingArrivals = arrivingFlights.stream()
                .filter(flight -> flight.getArrivalTime().isAfter(now) && flight.getArrivalTime().isBefore(next12Hours))
                .collect(Collectors.toList());

        System.out.println("Departing Flights:");
        upcomingDepartures.forEach(flight -> System.out.println("Flight ID: " + flight.getId()));

        System.out.println("Arriving Flights:");
        upcomingArrivals.forEach(flight -> System.out.println("Flight ID: " + flight.getId()));

        return Stream.concat(upcomingDepartures.stream(), upcomingArrivals.stream())
                .collect(Collectors.toList());
    }
}
