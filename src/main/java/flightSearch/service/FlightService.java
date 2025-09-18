package flightSearch.service;

import flightSearch.dao.FlightDao;
import flightSearch.dto.FlightSummaryDTO;
import flightSearch.model.Flight;
import flightSearch.exception.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class FlightService {
    private final FlightDao flightDao;

    @Autowired
    public FlightService(FlightDao flightDao) {
        this.flightDao = flightDao;
    }

    @Transactional
    public Flight saveFlight(Flight flight) {
        if (flight.getId() == null) {
            flightDao.persist(flight);
        } else {
            flightDao.update(flight);
        }
        return flight;
    }

    @Transactional
    public void deleteFlight(Integer flightId) {
        Flight flight = flightDao.findById(flightId);
        if (flight == null) {
            throw new IllegalArgumentException("Flight not found with id: " + flightId);
        }
        flightDao.remove(flight);
    }

    @Transactional(readOnly = true)
    public Flight findById(Integer flightId) {
        Flight flight = flightDao.findById(flightId);
        if (flight == null) {
            throw new ResourceNotFoundException("Flight not found with id: " + flightId);
        }
        return flight;
    }

    @Transactional(readOnly = true)
    public List<Flight> findFlightsByIds(List<Integer> flightIds) {
        List<Flight> flights = flightDao.findAllById(flightIds);
        if (flights.size() != flightIds.size()) {
            List<Integer> foundIds = flights.stream()
                    .map(Flight::getId)
                    .toList();
            List<Integer> missingIds = flightIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .toList();
            throw new ResourceNotFoundException("Flights not found with IDs: " + missingIds);
        }
        return flights;
    }

    @Transactional
    public boolean hasAvailableSeats(Integer flightId, int requiredSeats) {
        Flight flight = flightDao.findById(flightId);
        if (flight == null) {
            throw new IllegalArgumentException("Flight not found with id: " + flightId);
        }
        return flight.getSeatCount() >= requiredSeats;
    }

    @Transactional
    public void updateSeatCount(Integer flightId, int deltaSeats) {
        Flight flight = flightDao.findById(flightId);
        if (flight == null) {
            throw new IllegalArgumentException("Flight not found with id: " + flightId);
        }
        flight.setSeatCount(flight.getSeatCount() + deltaSeats);
        flightDao.update(flight);
    }
    @Transactional(readOnly = true)
    public List<Flight> searchFlights(String origin,
                                      String destination,
                                      LocalDateTime departureFrom,
                                      LocalDateTime departureTo,
                                      LocalDateTime arrivalFrom,
                                      LocalDateTime arrivalTo,
                                      Double minPrice,
                                      Double maxPrice,
                                      Integer seatAmount,
                                      String sortBy) {


        List<Flight> results = flightDao.findAll();

        if (origin != null && !origin.trim().isEmpty()) {
            List<Flight> byOrigin = flightDao.findByOrigin(origin);
            results.retainAll(byOrigin);
        }

        if (destination != null && !destination.trim().isEmpty()) {
            List<Flight> byDest = flightDao.findByDestination(destination);
            results.retainAll(byDest);
        }

        if (departureFrom != null && departureTo != null) {
            List<Flight> byDeparture = flightDao.findByDepartureInterval(departureFrom, departureTo);
            results.retainAll(byDeparture);
        }

        if (arrivalFrom != null && arrivalTo != null) {
            List<Flight> byArrival = flightDao.findByArrivalInterval(arrivalFrom, arrivalTo);
            results.retainAll(byArrival);
        }

        if (minPrice != null || maxPrice != null) {
            if (maxPrice == null) {maxPrice = Double.MAX_VALUE;}
            if (minPrice == null) {minPrice = (double) 0;}
            List<Flight> byPriceRange = flightDao.findByPriceRange(minPrice, maxPrice);
            results.retainAll(byPriceRange);
        }

        if (seatAmount != null) {
            List<Flight> bySeat = flightDao.findBySeatAvailibility(seatAmount);
            results.retainAll(bySeat);
        }

        if (sortBy != null && !sortBy.isEmpty()) {
            results.sort(getComparator(sortBy));
        }
        return List.copyOf(results);
    }

    private Comparator<Flight> getComparator(String sortBy){
        switch (sortBy) {
            case "price":
                return Comparator.comparing(Flight::getFlightPrice);
            case "arrivalTime":
                return Comparator.comparing(Flight::getArrivalTime);
            case "seatCount":
                return Comparator.comparing(Flight::getSeatCount);
            case "destinationAirportName":
                return Comparator.comparing(flight -> flight.getDestinationAirport().getName());
            case "originAirportName":
                return Comparator.comparing(flight -> flight.getOriginAirport().getName());
            case "destinationAirportLocation":
                return Comparator.comparing(flight -> flight.getDestinationAirport().getLocation());
            case "originAirportLocation":
                return Comparator.comparing(flight -> flight.getOriginAirport().getLocation());
            default:
                return Comparator.comparing(Flight::getDepartureTime);
        }
    }

    @Transactional(readOnly = true)
    public List<FlightSummaryDTO> getFlightSummaries() {
        return flightDao.getFlightSummaries();
    }
}

