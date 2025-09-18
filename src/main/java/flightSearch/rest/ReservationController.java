package flightSearch.rest;

import flightSearch.model.*;
import flightSearch.rest.util.ReservationRequest;
import flightSearch.security.model.UserDetails;
import flightSearch.service.FlightService;
import flightSearch.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.*;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@PreAuthorize("isAuthenticated()")
public class ReservationController {

    private final ReservationService reservationService;
    private final FlightService flightService;

    @Autowired
    public ReservationController(ReservationService reservationService, FlightService flightService) {
        this.reservationService = reservationService;
        this.flightService = flightService;
    }

    @PostMapping
    public ResponseEntity<Reservation> createReservation(
            @RequestBody ReservationRequest reservationRequest,
            @AuthenticationPrincipal UserDetails userPrincipal) {
        List<Flight> flights = flightService.findFlightsByIds(reservationRequest.getFlightIds());
        Reservation reservation = reservationService.createReservation(
                userPrincipal.getUser(),
                flights,
                reservationRequest.getTripType(),
                reservationRequest.getPassAmount(),
                reservationRequest.getPassengers()
        );
        return new ResponseEntity<>(reservation, HttpStatus.CREATED);
    }

    @GetMapping("/{reservationId}")
    public ResponseEntity<Reservation> getReservation(@PathVariable Integer reservationId, @AuthenticationPrincipal UserDetails userPrincipal) {

        Reservation reservation = reservationService.getReservation(reservationId);
        if (!isAdminOrOwner(userPrincipal.getUser(), reservation.getUser())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(reservation);
    }

    @DeleteMapping("/{reservationId}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Integer reservationId, @AuthenticationPrincipal UserDetails userPrincipal) {

        Reservation reservation = reservationService.getReservation(reservationId);
        if (!isAdminOrOwner(userPrincipal.getUser(), reservation.getUser())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        reservationService.cancelReservation(reservationId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{reservationId}/reschedule")
    public ResponseEntity<Void> rescheduleReservation(
            @PathVariable Integer reservationId,
            @RequestParam @NotEmpty(message = "New flight IDs list cannot be empty.") List<Integer> newFlightIds,
            @AuthenticationPrincipal UserDetails userPrincipal) {

        Reservation reservation = reservationService.getReservation(reservationId);
        if (!isAdminOrOwner(userPrincipal.getUser(), reservation.getUser())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        List<Flight> newFlights = flightService.findFlightsByIds(newFlightIds);

        reservationService.rescheduleReservation(reservationId, newFlights);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{reservationId}/passengers/{passengerId}/luggage")
    public ResponseEntity<Passenger> addLuggage(
            @PathVariable Integer reservationId,
            @PathVariable Integer passengerId,
            @RequestParam @NotNull(message = "Luggage type must be specified.") LuggageType luggageType,
            @AuthenticationPrincipal UserDetails userPrincipal) {

        Reservation reservation = reservationService.getReservation(reservationId);
        boolean isInReservation = false;
        for (Passenger passenger : reservation.getPassengers()){
            if (passenger.getId() == passengerId){isInReservation = true; break;}
        }
        if (!isAdminOrOwner(userPrincipal.getUser(), reservation.getUser()) || !isInReservation) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); // 403 Forbidden
        }
        Passenger updatedPassenger = reservationService.addLuggage(passengerId, luggageType);
        return ResponseEntity.ok(updatedPassenger);
    }

    @GetMapping("/public-lookup")
    @PreAuthorize("permitAll()")
    public ResponseEntity<Reservation> findReservationPublic(
            @RequestParam @NotNull(message = "Email must be provided.") String email,
            @RequestParam @NotNull(message = "Reservation code must be provided.") String code) {

        Reservation reservation = reservationService.findReservationByEmailAndCode(email, code);
        return ResponseEntity.ok(reservation);
    }

    @GetMapping
    public ResponseEntity<List<Reservation>> getAllReservations(
            @AuthenticationPrincipal UserDetails userPrincipal) {

        List<Reservation> reservations = reservationService.getReservationsForUser(userPrincipal.getUser());
        return ResponseEntity.ok(reservations);
    }

    private boolean isAdminOrOwner(User userPrincipal, User reservationOwner) {
        return userPrincipal.getRole() == (UserRole.ROLE_ADMIN) || userPrincipal.getId().equals(reservationOwner.getId());
    }
}
