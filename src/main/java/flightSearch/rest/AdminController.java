package flightSearch.rest;

import flightSearch.model.*;
import flightSearch.service.AdminService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ROLE_ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @Autowired
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PatchMapping("/users/{userId}/name")
    public ResponseEntity<Void> changeUserName(@PathVariable Integer userId,
                                               @RequestParam @NotBlank String newName) {
        adminService.changeUserName(userId, newName);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/users/{userId}/email")
    public ResponseEntity<Void> changeUserEmail(@PathVariable Integer userId,
                                                @RequestParam @NotBlank @Email String newEmail) {
        adminService.changeUserEmail(userId, newEmail);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/users/{userId}/password")
    public ResponseEntity<Void> changeUserPassword(@PathVariable Integer userId,
                                                   @RequestParam @NotBlank String newPassword) {
        adminService.changeUserPassword(userId, newPassword);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/users/{userId}/reservations")
    public ResponseEntity<List<Reservation>> getUserReservations(@PathVariable Integer userId) {
        List<Reservation> reservations = adminService.getUserReservations(userId);
        return ResponseEntity.ok(reservations);
    }

    @PostMapping("/flights")
    public ResponseEntity<Flight> addFlight(@Valid @RequestBody Flight flight) {
        Flight created = adminService.addFlight(flight);
        return ResponseEntity.ok(created);
    }

    @DeleteMapping("/flights/{flightId}")
    public ResponseEntity<Void> deleteFlight(@PathVariable @Min(1) Integer flightId) {
        adminService.deleteFlight(flightId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/flights/{flightId}/reservations")
    public ResponseEntity<List<Reservation>> getAllReservationsForFlight(@PathVariable Integer flightId) {
        List<Reservation> reservations = adminService.getAllReservationsForFlight(flightId);
        return ResponseEntity.ok(reservations);
    }

    @PostMapping("/airports")
    public ResponseEntity<Airport> addAirport(@Valid @RequestBody Airport airport) {
        Airport created = adminService.addAirport(airport);
        return ResponseEntity.ok(created);
    }

    @DeleteMapping("/airports/{airportId}")
    public ResponseEntity<Void> deleteAirport(@PathVariable @Min(1) Integer airportId) {
        adminService.deleteAirport(airportId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/airports/{airportId}")
    public ResponseEntity<Void> changeAirportData(@PathVariable Integer airportId,
                                                  @RequestParam @NotBlank String newName,
                                                  @RequestParam @NotBlank String newLoc) {
        adminService.changeAirportData(airportId, newName, newLoc);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/airlines")
    public ResponseEntity<Airline> addAirline(@Valid @RequestBody Airline airline) {
        Airline created = adminService.addAirline(airline);
        return ResponseEntity.ok(created);
    }

    @DeleteMapping("/airlines/{airlineId}")
    public ResponseEntity<Void> deleteAirline(@PathVariable @Min(1) Integer airlineId) {
        adminService.deleteAirline(airlineId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/airlines/{airlineId}")
    public ResponseEntity<Void> changeAirlineData(@PathVariable Integer airlineId,
                                                  @RequestParam @NotBlank String newName,
                                                  @RequestParam(required = false) String newCode) {
        adminService.changeAirlineData(airlineId, newName, newCode);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/airlines")
    public ResponseEntity<List<Airline>> getAllAirlines() {
        List<Airline> airlines = adminService.getAllAirlines();
        return ResponseEntity.ok(airlines);
    }

    @GetMapping("/airports")
    public ResponseEntity<List<Airport>> getAllAirports() {
        List<Airport> airports = adminService.getAllAirports();
        return ResponseEntity.ok(airports);
    }
}
