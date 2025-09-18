package flightSearch.service;

import flightSearch.dao.*;
import flightSearch.model.*;
import flightSearch.exception.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@PreAuthorize("hasRole('ADMIN')")
@Transactional
public class AdminService {

    private final UserDao userDao;
    private final FlightDao flightDao;
    private final AirlineDao airlineDao;
    private final AirportDao airportDao;
    private final ReservationDao reservationDao;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AdminService(UserDao userDao, FlightDao flightDao, AirlineDao airlineDao, AirportDao airportDao, ReservationDao reservationDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.flightDao = flightDao;
        this.airlineDao = airlineDao;
        this.airportDao = airportDao;
        this.reservationDao = reservationDao;
        this.passwordEncoder = passwordEncoder;
    }

    public void changeUserName(Integer userId, String newName) {
        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty.");
        }
        User user = findUserById(userId);
        user.setName(newName);
        userDao.save(user);
    }

    public void changeUserEmail(Integer userId, String newEmail) {
        if (newEmail == null || newEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty.");
        }
        if (!newEmail.contains("@")) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        User user = findUserById(userId);
        user.setEmail(newEmail);
        userDao.save(user);
    }

    public void changeUserPassword(Integer userId, String newPassword) {
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty.");
        }
        User user = findUserById(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        userDao.save(user);
    }
    public List<Reservation> getUserReservations(Integer userId) {
        User user = findUserById(userId);
        return user.getReservations();
    }

    public Flight addFlight(Flight newFlight) {
        flightDao.persist(newFlight);
        return newFlight;
    }

    public void deleteFlight(Integer flightId) {
        Flight flight = flightDao.findById(flightId);
        if (flight == null) {
            throw new ResourceNotFoundException("Flight not found: " + flightId);
        }
        flightDao.remove(flight);
    }

    public Airport addAirport(Airport airport) {
        airportDao.persist(airport);
        return airport;
    }

    public void deleteAirport(Integer airportId) {
        Airport airport = airportDao.findById(airportId);
        if (airport == null) {
            throw new ResourceNotFoundException("Airport not found: " + airportId);
        }
        airportDao.remove(airport);
    }

    public void changeAirportData(Integer airportId, String newName, String newLoc) {
        Airport airport = airportDao.findById(airportId);
        if (airport == null) {
            throw new ResourceNotFoundException("Airport not found: " + airportId);
        }
        airport.changeAirportName(newName);
        airport.changeAirportLoc(newLoc);
        airportDao.update(airport);
    }

    public Airline addAirline(Airline airline) {
        airlineDao.persist(airline);
        return airline;
    }

    public void deleteAirline(Integer airlineId) {
        Airline airline = airlineDao.findById(airlineId);
        if (airline == null) {
            throw new ResourceNotFoundException("Airline not found: " + airlineId);
        }
        airlineDao.remove(airline);
    }

    public void changeAirlineData(Integer airlineId, String newName, String newCode) {
        Airline airline = airlineDao.findById(airlineId);
        if (airline == null) {
            throw new ResourceNotFoundException("Airline not found: " + airlineId);
        }
        airline.setName(newName);
        airlineDao.update(airline);
    }

    public List<Reservation> getAllReservationsForFlight(Integer flightId) {
        return reservationDao.findByFlightId(flightId);
    }

    private User findUserById(Integer userId) {
        User user = userDao.findById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("User not found: " + userId);
        }
        return user;
    }

    public List<Airline> getAllAirlines() {
        return airlineDao.findAll();
    }

    public List<Airport> getAllAirports() {
        return airportDao.findAll();
    }
}
