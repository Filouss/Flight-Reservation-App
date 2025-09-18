package flightSearch.rest;

import flightSearch.dto.FlightSummaryDTO;
import flightSearch.model.Flight;
import flightSearch.service.FlightService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightService flightService;

    @Autowired
    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping("/{flightId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Flight getFlightById(@PathVariable Integer flightId) {
        return flightService.findById(flightId);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Flight>> searchFlights(
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false)@DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime departureFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime departureTo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime arrivalFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime arrivalTo,
            @RequestParam(required = false) @Min(0) Double minPrice,
            @RequestParam(required = false) @Min(0) Double maxPrice,
            @RequestParam(required = false) @Min(1) Integer seatAmount,
            @RequestParam(required = false) String sortBy) {

        List<Flight> flights = flightService.searchFlights(
                origin,
                destination,
                departureFrom,
                departureTo,
                arrivalFrom,
                arrivalTo,
                minPrice,
                maxPrice,
                seatAmount,
                sortBy
        );
        return ResponseEntity.ok(flights);
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Flight> createFlight(@Valid @RequestBody Flight flight) {
        Flight savedFlight = flightService.saveFlight(flight);
        return ResponseEntity.status(201).body(savedFlight); // HTTP 201 Created
    }

    @PutMapping("/{flightId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Flight> updateFlight(@PathVariable Integer flightId, @Valid @RequestBody Flight flight) {
        Flight existingFlight = flightService.findById(flightId);
        if (existingFlight == null) {
            return ResponseEntity.notFound().build();
        }
        flight.setId(flightId); // Ensure the ID matches the one being updated
        Flight updatedFlight = flightService.saveFlight(flight);
        return ResponseEntity.ok(updatedFlight);
    }

    @DeleteMapping("/{flightId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteFlight(@PathVariable Integer flightId) {
        Flight existingFlight = flightService.findById(flightId);
        if (existingFlight == null) {
            return ResponseEntity.notFound().build();
        }
        flightService.deleteFlight(flightId);
        return ResponseEntity.noContent().build(); // HTTP 204 No Content
    }

    @GetMapping("/summaries")
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_CUSTOMER')")
    public List<FlightSummaryDTO> getFlightSummaries() {
        return flightService.getFlightSummaries();
    }

}
