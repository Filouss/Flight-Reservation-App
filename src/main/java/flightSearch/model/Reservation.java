package flightSearch.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@JsonIgnoreProperties({"flights"})
public class Reservation extends AbstractEntity {

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Column(name = "date", nullable = false)
    private LocalDateTime created;

    @Column(name = "secure_code", unique = true, nullable = false)
    private String secureCode;

    @Column(name = "pass_amount", nullable = false)
    private int expectedPassengerAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TripType tripType;

    @ManyToMany
    @JoinTable(
            name = "reservation_flight",
            joinColumns = @JoinColumn(name = "reservation_id"),
            inverseJoinColumns = @JoinColumn(name = "flight_id")
    )
    @OrderBy("departureTime ASC")
    private List<Flight> flights;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "reservation",
                cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lastName ASC ")
    private List<Passenger> passengers;

    @OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private Payment payment;

    @PrePersist
    @PreUpdate
    private void validateFlights() {
        if (flights == null || flights.isEmpty()) {
            throw new IllegalArgumentException("A reservation must have at least one flight.");
        }

        if (tripType == TripType.ONE_WAY && flights.size() != 1) {
            throw new IllegalArgumentException("A one-way reservation must have exactly one flight.");
        } else if (tripType == TripType.ROUND_TRIP && flights.size() != 2) {
            throw new IllegalArgumentException("A round-trip reservation must have exactly two flights.");
        }
    }


}
