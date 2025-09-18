package flightSearch.service;

import flightSearch.dao.*;
import flightSearch.exception.InsufficientSeatsException;
import flightSearch.exception.ResourceNotFoundException;
import flightSearch.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Transactional
class ReservationServiceTest {

    @Mock
    private ReservationDao reservationDao;

    @Mock
    private PaymentDao paymentDao;

    @Mock
    private PassengerDao passengerDao;

    @Mock
    private FlightService flightService;

    @Mock
    private PaymentService paymentService;

    @Mock
    private PricingService pricingService;

    @InjectMocks
    private ReservationService reservationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * @test Verifies that the `createReservation` method persists the reservation and payment
     * and updates the seat count when there are enough seats available.
     */
    @Test
    void createReservation_ShouldPersistReservationAndPayment() {
        User user = mock(User.class);
        Flight flight = mock(Flight.class);
        Passenger passenger = mock(Passenger.class);
        when(flightService.hasAvailableSeats(anyInt(), anyInt())).thenReturn(true);
        when(pricingService.calculateFlightPrice(anyList(), anyInt())).thenReturn(300.0);

        Payment mockPayment = new Payment();
        mockPayment.setId(999);
        mockPayment.setPaymentStatus(PaymentStatus.PENDING);
        when(paymentService.createPayment(any(Reservation.class), eq(300.0))).thenReturn(mockPayment);

        List<Flight> flights = Collections.singletonList(flight);
        List<Passenger> passengers = Collections.singletonList(passenger);

        assertDoesNotThrow(() -> reservationService.createReservation(user, flights, TripType.ONE_WAY, 2, passengers));

        verify(reservationDao).persist(any(Reservation.class));
        verify(paymentDao).persist(any(Payment.class));
        verify(paymentService).createPayment(any(Reservation.class), eq(300.0));
        verify(flightService).updateSeatCount(anyInt(), eq(-2));
    }

    /**
     * @test Ensures that the `createReservation` method throws an `IllegalStateException`
     * when there are not enough seats available.
     */
    @Test
    void createReservation_ThrowsWhenSeatsNotAvailable() {
        User user = mock(User.class);
        Flight flight = mock(Flight.class);
        Passenger passenger = mock(Passenger.class);
        when(flightService.hasAvailableSeats(anyInt(), anyInt())).thenReturn(false);

        List<Flight> flights = Collections.singletonList(flight);
        List<Passenger> passengers = Collections.singletonList(passenger);

        assertThrows(IllegalStateException.class, () -> reservationService.createReservation(user, flights, TripType.ONE_WAY, 3, passengers));
        verify(reservationDao, never()).persist((Reservation) any());
        verify(paymentDao, never()).persist((Payment) any());
    }

    /**
     * @test Ensures that the `cancelReservation` method throws an `IllegalArgumentException`
     * when the reservation is not found.
     */
    @Test
    void cancelReservation_ShouldRefundPaymentAndRemoveReservation() {
        Reservation reservation = mock(Reservation.class);
        when(reservationDao.findById(eq(100))).thenReturn(reservation);
        Flight flight = mock(Flight.class);
        when(reservation.getFlights()).thenReturn(List.of(flight));
        when(flight.getId()).thenReturn(777);
        when(flight.getDepartureTime()).thenReturn(LocalDateTime.now().plusWeeks(3));

        Payment payment = mock(Payment.class);
        when(payment.getPaymentStatus()).thenReturn(PaymentStatus.PAID);
        when(paymentDao.findByReservationId(eq(100))).thenReturn(List.of(payment));

        when(reservation.getExpectedPassengerAmount()).thenReturn(4);

        assertDoesNotThrow(() -> reservationService.cancelReservation(100));

        verify(paymentService).refundPayment(payment.getId());
        verify(flightService).updateSeatCount(777, 4);
        verify(reservationDao).remove(reservation);
    }

    /**
     * @test Ensures that the `getReservation` method throws a `ResourceNotFoundException`
     * when the reservation is not found.
     */
    @Test
    void cancelReservation_ThrowsWhenReservationNotFound() {
        when(reservationDao.findById(eq(999))).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> reservationService.cancelReservation(999));
        verify(reservationDao, never()).remove(any());
    }

    /**
     * @test Ensures that the `addLuggage` method throws an `IllegalArgumentException`
     * when the passenger is not found.
     */
    @Test
    void getReservation_ThrowsIfNotFound() {
        when(reservationDao.findById(eq(999))).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> reservationService.getReservation(999));
    }

    /**
     * @test Ensures that the `addLuggage` method throws an `IllegalStateException`
     * when the reservation's payment status is not PAID.
     */
    @Test
    void addLuggage_ThrowsIfPassengerNotFound() {
        when(passengerDao.findById(eq(123))).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> reservationService.addLuggage(123, LuggageType.CABIN));
    }

    /**
     * @test Verifies that the `addLuggage` method updates the payment price
     * and adds the luggage to the passenger.
     */
    @Test
    void addLuggage_ThrowsIfReservationNotPaid() {
        Passenger passenger = mock(Passenger.class);
        Reservation reservation = mock(Reservation.class);
        Payment payment = mock(Payment.class);

        when(passenger.getReservation()).thenReturn(reservation);
        when(passengerDao.findById(eq(123))).thenReturn(passenger);
        when(reservation.getPayment()).thenReturn(payment);
        when(payment.getPaymentStatus()).thenReturn(PaymentStatus.PENDING);

        assertThrows(IllegalStateException.class, () -> reservationService.addLuggage(123, LuggageType.CHECKED));
    }

    @Test
    void addLuggage_AddsFeeAndUpdatesPaymentPrice() {
        Passenger passenger = mock(Passenger.class);
        Reservation reservation = mock(Reservation.class);
        Payment payment = mock(Payment.class);

        when(passengerDao.findById(eq(123))).thenReturn(passenger);
        when(passenger.getReservation()).thenReturn(reservation);
        when(reservation.getPayment()).thenReturn(payment);
        when(payment.getPaymentStatus()).thenReturn(PaymentStatus.PAID);
        when(pricingService.calculateLuggageFee(eq(LuggageType.CHECKED))).thenReturn(25.0);
        when(payment.getPrice()).thenReturn(100.0);

        assertDoesNotThrow(() -> reservationService.addLuggage(123, LuggageType.CHECKED));
        verify(paymentService).updatePaymentPrice(eq(payment.getId()), eq(125.0));
        verify(passengerDao).update(passenger);
    }

    /**
     * @test Verifies that the `rescheduleReservation` method updates the flights,
     * adjusts the payment, and updates the seat count accordingly.
     */
    @Test
    void rescheduleReservation_ShouldUpdateFlightsAndAdjustPayment() throws InsufficientSeatsException {
        Reservation reservation = mock(Reservation.class);
        when(reservationDao.findById(eq(555))).thenReturn(reservation);
        when(reservation.getTripType()).thenReturn(TripType.ONE_WAY);
        when(reservation.getExpectedPassengerAmount()).thenReturn(2);

        Flight oldFlight = mock(Flight.class);
        when(oldFlight.getId()).thenReturn(101);
        when(oldFlight.getDepartureTime()).thenReturn(LocalDateTime.now().plusWeeks(3));
        when(reservation.getFlights()).thenReturn(List.of(oldFlight));

        Payment payment = mock(Payment.class);
        when(payment.getPaymentStatus()).thenReturn(PaymentStatus.PAID);
        when(reservation.getPayment()).thenReturn(payment);

        Flight newFlight = mock(Flight.class);
        when(newFlight.getId()).thenReturn(202);
        when(newFlight.getDepartureTime()).thenReturn(LocalDateTime.now().plusWeeks(4));
        when(flightService.hasAvailableSeats(eq(202), eq(2))).thenReturn(true);
        when(pricingService.calculateFlightPrice(anyList(), eq(2))).thenReturn(500.0);

        List<Flight> newFlights = List.of(newFlight);

        assertDoesNotThrow(() -> reservationService.rescheduleReservation(555, newFlights));

        verify(flightService).updateSeatCount(101, 2);
        verify(flightService).updateSeatCount(202, 2);
        verify(paymentService).adjustPaymentForReschedule(eq(reservation), eq(500.0));
        verify(reservationDao).update(reservation);
    }

    /**
     * @test Ensures that the `rescheduleReservation` method throws an `IllegalArgumentException`
     * when the reservation is not found.
     */
    @Test
    void rescheduleReservation_ThrowsIfReservationNotFound() {
        when(reservationDao.findById(eq(999))).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () ->
                reservationService.rescheduleReservation(999, Collections.emptyList())
        );
    }
}
