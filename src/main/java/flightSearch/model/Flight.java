package flightSearch.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import flightSearch.dto.FlightSummaryDTO;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@SqlResultSetMapping(
        name = "FlightSummaryDtoMapping",
        classes = @ConstructorResult(
                targetClass = FlightSummaryDTO.class,
                columns = {
                        @ColumnResult(name = "id", type = Integer.class),
                        @ColumnResult(name = "origin", type = String.class),
                        @ColumnResult(name = "destination", type = String.class),
                        @ColumnResult(name = "flight_price", type = Double.class)
                }
        )
)
@NamedQueries({
        @NamedQuery(name = "Flight.findByOrigin", query = "SELECT f FROM Flight f WHERE f.originAirport.location LIKE :city"),
        @NamedQuery(name = "Flight.findByDestination", query = "SELECT f FROM Flight f WHERE f.destinationAirport.location LIKE :city"),
        @NamedQuery(name = "Flight.findByReservation", query = "SELECT f FROM Flight f JOIN f.reservations r WHERE r.id = :reservationId"),
        @NamedQuery(name = "Flight.findByArrivalInterval", query = "SELECT f FROM Flight f WHERE f.arrivalTime BETWEEN :from AND :to"),
        @NamedQuery(name = "Flight.findByDepartureInterval", query = "SELECT f FROM Flight f WHERE f.departureTime BETWEEN :from AND :to"),
        @NamedQuery(name = "Flight.findByPriceRange", query = "SELECT f FROM Flight f WHERE f.flightPrice BETWEEN :min AND :max"),
        @NamedQuery(name = "Flight.findBySeatAvailability", query = "SELECT f FROM Flight f WHERE f.seatCount >= :minSeats"),
        @NamedQuery(name = "Flight.findAllById", query = "SELECT f FROM Flight f WHERE f.id IN :ids")
})
@Entity
public class Flight extends AbstractEntity {

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Column(name = "departure_time", nullable = false)
    private LocalDateTime departureTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Column(name = "arrival_time", nullable = false)
    private LocalDateTime arrivalTime;

    @Column(name = "seat_count", nullable = false)
    private int seatCount;

    @Column(name = "price",nullable = false)
    private Double flightPrice;

    @ManyToOne(cascade = CascadeType.MERGE)
    @JoinColumn(name = "origin_airport_id", nullable = false)
    private Airport originAirport;

    @ManyToOne(cascade = CascadeType.MERGE)
    @JoinColumn(name = "destination_airport_id", nullable = false)
    private Airport destinationAirport;

    @ManyToMany(mappedBy = "flights", cascade = CascadeType.ALL)
    private List<Reservation> reservations;

}
