package flightSearch.service;

import flightSearch.dao.*;
import flightSearch.model.*;
import flightSearch.exception.*;
import static flightSearch.util.Constants.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ReservationService {

    private final ReservationDao reservationDao;
    private final PaymentDao paymentDao;
    private final PassengerDao passengerDao;
    private final FlightService flightService;
    private final PaymentService paymentService;
    private final PricingService pricingService;

    @Autowired
    public ReservationService(ReservationDao reservationDao,
                              PaymentDao paymentDao,
                              PassengerDao passengerDao, FlightService flightService, PaymentService paymentService, PricingService pricingService) {
        this.reservationDao = reservationDao;
        this.paymentDao = paymentDao;
        this.passengerDao = passengerDao;
        this.flightService = flightService;
        this.paymentService = paymentService;
        this.pricingService = pricingService;
    }

    @Transactional
    public Reservation createReservation(User user, List<Flight> flights, TripType tripType, int passAmount, List<Passenger> passengers) {
        for (Flight flight : flights) {
            if (!flightService.hasAvailableSeats(flight.getId(), passAmount)) {
                throw new IllegalStateException("Not enough seats available for flight: " + flight.getId());
            }
        }

        Reservation reservation = new Reservation();
        for (Passenger passenger : passengers) {
            passenger.setReservation(reservation);
        }
        reservation.setUser(user);
        reservation.setFlights(flights);
        reservation.setTripType(tripType);
        reservation.setExpectedPassengerAmount(passAmount);
        reservation.setPassengers(passengers);
        reservation.setCreated(LocalDateTime.now());

        reservation.setSecureCode(generateReservationCode());

        validateReservation(reservation);

        double totalPrice = pricingService.calculateFlightPrice(flights, passAmount);
        reservationDao.persist(reservation);

        Payment payment = paymentService.createPayment(reservation, totalPrice);
        payment.setReservation(reservation);
        payment.setPrice(totalPrice);
        payment.setPaymentStatus(PaymentStatus.PENDING);
        paymentDao.persist(payment);

        for (Flight flight : flights) {
            flightService.updateSeatCount(flight.getId(), -passAmount); // Decrease seats
        }

        reservation.setPayment(payment);
        reservationDao.update(reservation);
        return reservation;
    }

    @Transactional
    public void cancelReservation(Integer reservationId) {
        Reservation reservation = reservationDao.findById(reservationId);
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation not found with id: " + reservationId);
        }

        boolean anyFlightWithin2Weeks = reservation.getFlights().stream()
                .anyMatch(flight -> flight.getDepartureTime()
                        .isBefore(LocalDateTime.now().plusWeeks(MINIMUM_WEEKS_BEFORE_CANCEL)));
        if (anyFlightWithin2Weeks) {
            throw new IllegalStateException("Cannot cancel reservation before less than 2 weeks.");
        }

        Payment payment = paymentDao.findByReservationId(reservationId).stream().findFirst().orElse(null);
        if (payment != null && payment.getPaymentStatus() == PaymentStatus.PAID) {
            paymentService.refundPayment(payment.getId());
        }

        for (Flight flight : reservation.getFlights()) {
            flightService.updateSeatCount(flight.getId(), reservation.getExpectedPassengerAmount());
        }

        reservationDao.remove(reservation);
    }

    @Transactional(readOnly = true)
    public Reservation getReservation(Integer reservationId) {
        Reservation reservation = reservationDao.findById(reservationId);
        if (reservation == null) {
            throw new ResourceNotFoundException("Reservation not found with id: " + reservationId);
        }
        return reservation;
    }


    @Transactional(readOnly = true)
    public Reservation findReservationByEmailAndCode(String email, String code) {
        Reservation reservation = reservationDao.findByEmailAndCode(email, code);
        if (reservation == null) {
            throw new ResourceNotFoundException("No matching reservation found for email + code.");
        }
        return reservation;
    }

    @Transactional
    public Passenger addLuggage(Integer passengerId, LuggageType luggageType) {
        Passenger passenger = passengerDao.findById(passengerId);
        if (passenger == null) {
            throw new IllegalArgumentException("Passenger not found with ID: " + passengerId);
        }

        Reservation reservation = passenger.getReservation();
        if (reservation == null || reservation.getPayment() == null) {
            throw new IllegalStateException("Reservation not found for this passenger.");
        }
        if (reservation.getPayment().getPaymentStatus() != PaymentStatus.PAID) {
            throw new IllegalStateException("Cannot add luggage; reservation not fully paid.");
        }

        double extraFee = pricingService.calculateLuggageFee(luggageType);
        if (extraFee > 0) {
            Payment payment = reservation.getPayment();
            double newPrice = payment.getPrice() + extraFee;
            paymentService.updatePaymentPrice(payment.getId(), newPrice);
        }

        passenger.setLuggageType(luggageType);
        passengerDao.update(passenger);
        return passenger;
    }

    @Transactional
    public void rescheduleReservation(Integer reservationId, List<Flight> newFlights)
            throws IllegalArgumentException, InsufficientSeatsException {

        // 1. Get existing reservation and validate
        Reservation reservation = getAndValidateExistingReservation(reservationId);

        // 2. Check new flights and trip type settings
        validateNewFlights(reservation, newFlights);

        // 3. Check if the rescheduling (both original flights and new flights) is more than 2 weeks in advance
        checkRescheduleTimeConstraints(reservation, newFlights);

        // 4. Check seat availability
        checkSeatAvailability(newFlights, reservation.getExpectedPassengerAmount());

        // 5. Release seats on old flights
        releaseOldFlightSeats(reservation);

        // 6. Reserve seats on new flights
        reserveNewFlightSeats(newFlights, reservation.getExpectedPassengerAmount());

        // 7. Update reservation
        updateReservationWithNewFlights(reservation, newFlights);

        // 8. Calculate price and set the refund or additional payment
        double newTotalPrice = pricingService.calculateFlightPrice(newFlights, reservation.getExpectedPassengerAmount());

        // 9. Delegate payment difference logic to PaymentService
        paymentService.adjustPaymentForReschedule(reservation, newTotalPrice);
    }


    private void validateReservation(Reservation reservation) {
        if (reservation.getFlights() == null || reservation.getFlights().isEmpty()) {
            throw new IllegalArgumentException("A reservation must have at least one flight.");
        }

        if (reservation.getTripType() == TripType.ONE_WAY && reservation.getFlights().size() != 1) {
            throw new IllegalArgumentException("A one-way reservation must have exactly one flight.");
        }

        if (reservation.getTripType() == TripType.ROUND_TRIP && reservation.getFlights().size() != 2) {
            throw new IllegalArgumentException("A round-trip reservation must have exactly two flights.");
        }
    }

    private String generateReservationCode() {
        return "R" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }


    private Reservation getAndValidateExistingReservation(Integer reservationId) {
        Reservation reservation = reservationDao.findById(reservationId);
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation not found with id: " + reservationId);
        }
        return reservation;
    }

    private void validateNewFlights(Reservation reservation, List<Flight> newFlights) {
        if (newFlights == null || newFlights.isEmpty()) {
            throw new IllegalArgumentException("New flights must include at least one flight.");
        }
        if (reservation.getTripType() == TripType.ROUND_TRIP && newFlights.size() != 2) {
            throw new IllegalArgumentException("Round-trip reschedule requires exactly two flights.");
        }
    }

    private void checkRescheduleTimeConstraints(Reservation reservation, List<Flight> newFlights) {
        LocalDateTime currentDate = LocalDateTime.now();

        for (Flight oldFlight : reservation.getFlights()) {
            if (!oldFlight.getDepartureTime().isAfter(currentDate.plusWeeks(MINIMUM_WEEKS_BEFORE_RESCHEDULE))) {
                throw new IllegalArgumentException("Cannot reschedule flights less than two weeks away (original flight).");
            }
        }

        for (Flight newFlight : newFlights) {
            if (!newFlight.getDepartureTime().isAfter(currentDate.plusWeeks(MINIMUM_WEEKS_BEFORE_RESCHEDULE))) {
                throw new IllegalArgumentException("New flights must be at least two weeks away from the reschedule date.");
            }
        }
    }

    private void checkSeatAvailability(List<Flight> newFlights, int passAmount) throws InsufficientSeatsException {
        for (Flight flight : newFlights) {
            if (!flightService.hasAvailableSeats(flight.getId(), passAmount)) {
                throw new IllegalStateException("Not enough seats available for flight: " + flight.getId());
            }
        }
    }

    private void releaseOldFlightSeats(Reservation reservation) {
        for (Flight oldFlight : reservation.getFlights()) {
            flightService.updateSeatCount(oldFlight.getId(), reservation.getExpectedPassengerAmount());
        }
    }

    private void reserveNewFlightSeats(List<Flight> newFlights, int passAmount) {
        for (Flight oldFlight : newFlights) {
            flightService.updateSeatCount(oldFlight.getId(), passAmount);
        }
    }

    private void updateReservationWithNewFlights(Reservation reservation, List<Flight> newFlights) {
        reservation.setFlights(newFlights);
        reservation.setCreated(LocalDateTime.now());
        reservationDao.update(reservation);
    }

    public Reservation findById(Integer reservationId) {
        Reservation reservation = reservationDao.findById(reservationId);
        if (reservation == null) {
            throw new ResourceNotFoundException("Payment not found with ID: " + reservationId);
        }
        return reservation;
    }

    public List<Reservation> getReservationsForUser(User user) {
        return reservationDao.findByCustomerId(user.getId());
    }
}
