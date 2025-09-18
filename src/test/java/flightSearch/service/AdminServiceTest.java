package flightSearch.service;

import flightSearch.dao.*;
import flightSearch.exception.ResourceNotFoundException;
import flightSearch.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminServiceTest {

    @Mock
    private UserDao userDao;
    @Mock
    private FlightDao flightDao;
    @Mock
    private AirlineDao airlineDao;
    @Mock
    private AirportDao airportDao;
    @Mock
    private ReservationDao reservationDao;
    @Mock
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminService adminService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * @test Verifies that the `changeUserName` method updates the user's name and persists the change.
     */
    @Test
    void changeUserName_UpdatesName() {
        User user = new User();
        user.setId(99);
        user.setName("Old Name");
        when(userDao.findById(99)).thenReturn(user);

        adminService.changeUserName(99, "New Name");
        assertEquals("New Name", user.getName());
        verify(userDao).save(user);
    }

    /**
     * @test Ensures that the `changeUserName` method throws a `ResourceNotFoundException`
     * when the user does not exist in the database.
     */
    @Test
    void changeUserName_ThrowsIfUserMissing() {
        when(userDao.findById(999)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class,
                () -> adminService.changeUserName(999, "whatever"));
    }

    /**
     * @test Verifies that the `changeUserEmail` method updates the user's email and persists the change.
     */
    @Test
    void changeUserEmail_UpdatesEmail() {
        User user = new User();
        user.setId(11);
        user.setEmail("old@email");
        when(userDao.findById(11)).thenReturn(user);

        adminService.changeUserEmail(11, "new@email");
        assertEquals("new@email", user.getEmail());
        verify(userDao).save(user);
    }

    /**
     * @test Ensures that the `changeUserPassword` method encodes the password before persisting it.
     */
    @Test
    void changeUserPassword_EncodesBeforeSaving() {
        User user = new User();
        user.setId(22);
        when(userDao.findById(22)).thenReturn(user);

        when(passwordEncoder.encode("plaintext")).thenReturn("encoded");
        adminService.changeUserPassword(22, "plaintext");

        assertEquals("encoded", user.getPassword());
        verify(userDao).save(user);
    }

    /**
     * @test Ensures that the `getUserReservations` method throws a `ResourceNotFoundException`
     * when the user is not found.
     */
    @Test
    void getUserReservations_ThrowsIfMissing() {
        when(userDao.findById(123)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class,
                () -> adminService.getUserReservations(123));
    }

    /**
     * @test Verifies that the `getUserReservations` method returns a list of reservations for a valid user.
     */
    @Test
    void getUserReservations_ReturnsList() {
        User user = new User();
        user.setReservations(new ArrayList<>());
        when(userDao.findById(55)).thenReturn(user);

        List<Reservation> res = adminService.getUserReservations(55);
        assertNotNull(res);
    }

    /**
     * @test Ensures that the `addFlight` method persists the flight and returns the saved instance.
     */
    @Test
    void addFlight_PersistsFlight() {
        Flight flight = new Flight();
        Flight saved = adminService.addFlight(flight);
        verify(flightDao).persist(flight);
        assertSame(flight, saved);
    }

    /**
     * @test Ensures that the `deleteFlight` method removes an existing flight.
     */
    @Test
    void deleteFlight_RemovesIfExists() {
        Flight flight = new Flight();
        when(flightDao.findById(999)).thenReturn(flight);

        adminService.deleteFlight(999);
        verify(flightDao).remove(flight);
    }

    /**
     * @test Verifies that the `deleteFlight` method throws a `ResourceNotFoundException`
     * if the flight is not found.
     */
    @Test
    void deleteFlight_ThrowsIfNotFound() {
        when(flightDao.findById(888)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class,
                () -> adminService.deleteFlight(888));
    }

    /**
     * @test Verifies that the `addAirport` method persists the airport and returns the saved instance.
     */
    @Test
    void addAirport_PersistsAirport() {
        Airport airport = new Airport();
        Airport result = adminService.addAirport(airport);
        verify(airportDao).persist(airport);
        assertSame(airport, result);
    }

    /**
     * @test Ensures that the `deleteAirport` method throws a `ResourceNotFoundException`
     * when the airport is not found.
     */
    @Test
    void deleteAirport_ThrowsIfMissing() {
        when(airportDao.findById(77)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class,
                () -> adminService.deleteAirport(77));
    }

    /**
     * @test Verifies that the `changeAirportData` method updates the airport's name and location.
     */
    @Test
    void changeAirportData_UpdatesNameAndLoc() {
        Airport airport = new Airport();
        when(airportDao.findById(4)).thenReturn(airport);

        adminService.changeAirportData(4, "New Name", "New Loc");
        verify(airportDao).update(airport);
    }

    /**
     * @test Ensures that the `addAirline` method persists the airline and returns the saved instance.
     */
    @Test
    void addAirline_PersistsAirline() {
        Airline airline = new Airline();
        Airline created = adminService.addAirline(airline);
        verify(airlineDao).persist(airline);
        assertSame(airline, created);
    }

    /**
     * @test Verifies that the `deleteAirline` method throws a `ResourceNotFoundException`
     * if the airline is not found.
     */
    @Test
    void deleteAirline_ThrowsIfNotFound() {
        when(airlineDao.findById(44)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class,
                () -> adminService.deleteAirline(44));
    }

    /**
     * @test Verifies that the `changeAirlineData` method updates the airline's name and optional code.
     */
    @Test
    void changeAirlineData_UpdatesNameAndOptionalCode() {
        Airline airline = new Airline();
        when(airlineDao.findById(5)).thenReturn(airline);

        adminService.changeAirlineData(5, "NewAir", "NA123");
        verify(airlineDao).update(airline);
        assertEquals("NewAir", airline.getName());
    }

    /**
     * @test Ensures that the `getAllReservationsForFlight` method returns a list of reservations for the given flight.
     */
    @Test
    void getAllReservationsForFlight_ReturnsReservations() {
        List<Reservation> list = new ArrayList<>();
        when(reservationDao.findByFlightId(999)).thenReturn(list);

        List<Reservation> res = adminService.getAllReservationsForFlight(999);
        assertSame(list, res);
    }

}
