package flightSearch.rest;

import flightSearch.config.WithCustomMockUser;
import flightSearch.model.*;
import flightSearch.service.FlightService;
import flightSearch.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationService reservationService;
    @MockBean
    private FlightService flightService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @WithCustomMockUser(email = "ad@fs.com", role = UserRole.ROLE_ADMIN)
    void getReservation_ReturnsReservation() throws Exception {
        Reservation res = new Reservation();
        res.setId(55);
        when(reservationService.getReservation(55)).thenReturn(res);

        mockMvc.perform(get("/api/reservations/55").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(55));
    }

    @Test
    @WithCustomMockUser(email = "ad@fs.com", role = UserRole.ROLE_ADMIN)
    void cancelReservation_Returns204() throws Exception {
        Reservation reservation = new Reservation();
        reservation.setId(10);

        User owner = new User();
        owner.setId(200);         // arbitrary
        owner.setRole(UserRole.ROLE_CUSTOMER);
        reservation.setUser(owner);

        when(reservationService.getReservation(10)).thenReturn(reservation);

        mockMvc.perform(delete("/api/reservations/10").with(csrf()))
                .andExpect(status().isNoContent());

        verify(reservationService).cancelReservation(10);
    }

    @Test
    @WithCustomMockUser(email = "ad@fs.com", role = UserRole.ROLE_ADMIN)
    void rescheduleReservation_ReturnsOk() throws Exception {
        Flight newFlight = new Flight();
        newFlight.setId(2);
        when(flightService.findFlightsByIds(List.of(2))).thenReturn(List.of(newFlight));

        Reservation reservation = new Reservation();
        reservation.setId(99);

        User owner = new User();
        owner.setId(200);
        owner.setRole(UserRole.ROLE_CUSTOMER);
        reservation.setUser(owner);

        when(reservationService.getReservation(99)).thenReturn(reservation);

        mockMvc.perform(patch("/api/reservations/99/reschedule").with(csrf())
                        .param("newFlightIds", "2"))
                .andExpect(status().isOk());

        verify(reservationService).rescheduleReservation(99, List.of(newFlight));
    }

    @Test
    @WithCustomMockUser(email = "ad@fs.com", role = UserRole.ROLE_ADMIN)
    void addLuggage_ReturnsUpdatedPassenger() throws Exception {
        Passenger passenger = new Passenger();
        passenger.setId(123);
        passenger.setLuggageType(LuggageType.CHECKED);
        when(reservationService.addLuggage(eq(123), eq(LuggageType.CHECKED))).thenReturn(passenger);

        Reservation reservation = new Reservation();
        reservation.setId(10);

        User owner = new User();
        owner.setId(200);
        reservation.setUser(owner);

        Passenger pInReservation = new Passenger();
        pInReservation.setId(123);
        pInReservation.setLuggageType(LuggageType.PERSONAL);
        reservation.setPassengers(List.of(pInReservation));

        when(reservationService.getReservation(99)).thenReturn(reservation);

        mockMvc.perform(post("/api/reservations/99/passengers/123/luggage").with(csrf())
                        .param("luggageType", "CHECKED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(123));
    }

}
