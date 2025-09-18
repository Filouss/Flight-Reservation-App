package flightSearch.service;

import flightSearch.dao.UserDao;
import flightSearch.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

class UserServiceTest {

    @Mock
    private UserDao userDao;
    @Mock
    private ReservationService reservationService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private Authentication mockAuth;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * @test Verifies that the `exists` method returns true if a user is found by email.
     */
    @Test
    void exists_ReturnsTrueIfUserFound() {
        User user = new User();
        when(userDao.findByEmail("test@example.com")).thenReturn(user);

        assertTrue(userService.exists("test@example.com"));
    }

    /**
     * @test Verifies that the `exists` method returns false if a user is not found by email.
     */
    @Test
    void exists_ReturnsFalseIfMissing() {
        when(userDao.findByEmail("nope@example.com")).thenReturn(null);

        assertFalse(userService.exists("nope@example.com"));
    }

    /**
     * @test Ensures that the `getCurrentUserReservations` method throws a SecurityException
     * if no authentication context is present.
     */
    @Test
    void getCurrentUserReservations_ThrowsIfNoAuth() {
        SecurityContextHolder.clearContext();

        assertThrows(SecurityException.class, () -> userService.getCurrentUserReservations());
    }

    /**
     * @test Ensures that the `getCurrentUserReservations` method returns a list of reservations
     * when the user is authenticated.
     */
    @Test
    void getCurrentUserReservations_ReturnsListIfLoggedIn() {
        User user = new User();
        user.setReservations(new ArrayList<>());

        when(mockAuth.isAuthenticated()).thenReturn(true);
        when(mockAuth.getName()).thenReturn("bob@example.com");
        SecurityContextHolder.getContext().setAuthentication(mockAuth);

        when(userDao.findByEmail("bob@example.com")).thenReturn(user);

        List<Reservation> res = userService.getCurrentUserReservations();
        assertNotNull(res);
        assertEquals(0, res.size());
    }

    /**
     * @test Ensures that the `createReservation` method throws a SecurityException if the user
     * is not authenticated.
     */
    @Test
    void createReservation_ThrowsIfNotAuthenticated() {
        SecurityContextHolder.clearContext();

        List<Flight> flights = List.of(new Flight());
        List<Passenger> passengers = List.of(new Passenger());

        assertThrows(SecurityException.class, () -> userService.createReservation(flights, TripType.ONE_WAY, 1, passengers));
        verify(reservationService, never()).createReservation(any(), anyList(), any(), anyInt(), any());
    }

    /**
     * @test Ensures that the `createReservation` method delegates the reservation creation to
     * the `ReservationService` when the user is authenticated.
     */
    @Test
    void createReservation_DelegatesToReservationService() {
        when(mockAuth.isAuthenticated()).thenReturn(true);
        when(mockAuth.getName()).thenReturn("user@example.com");
        SecurityContextHolder.getContext().setAuthentication(mockAuth);

        User user = new User();
        when(userDao.findByEmail("user@example.com")).thenReturn(user);

        List<Flight> flights = List.of(new Flight());
        List<Passenger> passengers = List.of(new Passenger());

        userService.createReservation(flights, TripType.ONE_WAY, 2, passengers);
        verify(reservationService).createReservation(eq(user), eq(flights), eq(TripType.ONE_WAY), eq(2), eq(passengers));
    }

    /**
     * @test Verifies that the `changeUsername` method sets a new username for the authenticated user
     * and persists the change.
     */
    @Test
    void changeUsername_SetsNewName() {
        when(mockAuth.isAuthenticated()).thenReturn(true);
        when(mockAuth.getName()).thenReturn("admin@example.com");
        SecurityContextHolder.getContext().setAuthentication(mockAuth);

        User user = new User();
        user.setName("OldName");
        when(userDao.findByEmail("admin@example.com")).thenReturn(user);
        when(userDao.findById(101)).thenReturn(user);

        userService.changeUsername(101,"NewName");
        assertEquals("NewName", user.getName());
        verify(userDao).save(user);
    }

    /**
     * @test Ensures that the `changeEmail` method updates the email of the user identified by ID.
     */
    @Test
    void changeEmail_UpdatesEmailOfUserById() {
        User user = new User();
        when(userDao.findById(101)).thenReturn(user);

        userService.changeEmail(101, "new@eml");
        assertEquals("new@eml", user.getEmail());
        verify(userDao).save(user);
    }

    /**
     * @test Ensures that the `changeEmail` method throws an IllegalArgumentException when
     * the provided email is invalid.
     */
    @Test
    void changeEmail_ThrowsIfInvalid() {
        assertThrows(IllegalArgumentException.class, () -> userService.changeEmail(1, "invalidEmailWithoutAt"));
    }

    /**
     * @test Ensures that the `changePassword` method encodes the password before persisting it.
     */
    @Test
    void changePassword_EncodesBeforeSave() {
        User user = new User();
        user.setPassword("oldencoded");
        when(userDao.findById(202)).thenReturn(user);
        when(passwordEncoder.encode("rawPassword")).thenReturn("newencoded");

        userService.changePassword(202, "rawPassword");
        assertEquals("newencoded", user.getPassword());
        verify(userDao).save(user);
    }

    /**
     * @test Ensures that the `getAuthenticatedUser` method throws a SecurityException if no
     * authentication context is present.
     */
    @Test
    void getAuthenticatedUser_ThrowsIfAuthNull() {
        SecurityContextHolder.clearContext();
        assertThrows(SecurityException.class, () -> userService.getAuthenticatedUser());
    }

    /**
     * @test Ensures that the `getAuthenticatedUser` method throws a SecurityException if the
     * authenticated user is not found in the database.
     */
    @Test
    void getAuthenticatedUser_ThrowsIfUserNotInDB() {
        when(mockAuth.isAuthenticated()).thenReturn(true);
        when(mockAuth.getName()).thenReturn("someone@eml");
        SecurityContextHolder.getContext().setAuthentication(mockAuth);

        when(userDao.findByEmail("someone@eml")).thenReturn(null);

        assertThrows(SecurityException.class, () -> userService.getAuthenticatedUser());
    }

}
