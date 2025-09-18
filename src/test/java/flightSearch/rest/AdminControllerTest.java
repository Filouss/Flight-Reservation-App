package flightSearch.rest;

import flightSearch.model.*;
import flightSearch.service.AdminService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminService adminService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void changeUserName_ShouldCallServiceAndReturnOk() throws Exception {
        mockMvc.perform(patch("/api/admin/users/101/name").with(csrf())
                        .param("newName", "UpdatedName"))
                .andExpect(status().isOk());

        verify(adminService).changeUserName(101, "UpdatedName");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void changeUserEmail_ShouldCallServiceAndReturnOk() throws Exception {
        mockMvc.perform(patch("/api/admin/users/50/email").with(csrf())
                        .param("newEmail", "test@example.com"))
                .andExpect(status().isOk());

        verify(adminService).changeUserEmail(50, "test@example.com");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void changeUserPassword_ShouldCallServiceAndReturnOk() throws Exception {
        mockMvc.perform(patch("/api/admin/users/20/password").with(csrf())
                        .param("newPassword", "secret123"))
                .andExpect(status().isOk());

        verify(adminService).changeUserPassword(20, "secret123");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUserReservations_ShouldReturnJsonList() throws Exception {
        Reservation r1 = new Reservation();
        r1.setId(999);
        List<Reservation> mockList = List.of(r1);
        when(adminService.getUserReservations(30)).thenReturn(mockList);

        mockMvc.perform(get("/api/admin/users/30/reservations").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].id").value(999));

        verify(adminService).getUserReservations(30);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addFlight_ShouldReturnOkAndFlight() throws Exception {
        Flight newFlight = new Flight();
        newFlight.setId(99);
        when(adminService.addFlight(any(Flight.class))).thenReturn(newFlight);

        mockMvc.perform(post("/api/admin/flights").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                  {
                    "departureTime": "2025-01-01T10:00:00",
                    "arrivalTime":   "2025-01-01T12:00:00",
                    "seatCount": 120,
                    "flightPrice": 300.0
                  }
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(99));

        verify(adminService).addFlight(any(Flight.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteFlight_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/admin/flights/5").with(csrf()))
                .andExpect(status().isNoContent());

        verify(adminService).deleteFlight(5);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllReservationsForFlight_ShouldReturnOk() throws Exception {
        Reservation r = new Reservation();
        r.setId(10);
        when(adminService.getAllReservationsForFlight(70)).thenReturn(List.of(r));

        mockMvc.perform(get("/api/admin/flights/70/reservations").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].id").value(10));

        verify(adminService).getAllReservationsForFlight(70);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addAirport_ShouldReturnOkAndAirport() throws Exception {
        Airport saved = new Airport();
        saved.setId(77);
        when(adminService.addAirport(any(Airport.class))).thenReturn(saved);

        mockMvc.perform(post("/api/admin/airports").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                  {
                    "name": "Test Airport",
                    "location": "Test City"
                  }
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(77));

        verify(adminService).addAirport(any(Airport.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteAirport_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/admin/airports/90").with(csrf()))
                .andExpect(status().isNoContent());

        verify(adminService).deleteAirport(90);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void changeAirportData_ShouldReturnOk() throws Exception {
        mockMvc.perform(patch("/api/admin/airports/10").with(csrf())
                        .param("newName", "UpdatedName")
                        .param("newLoc", "UpdatedLoc"))
                .andExpect(status().isOk());

        verify(adminService).changeAirportData(10, "UpdatedName", "UpdatedLoc");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addAirline_ShouldReturnOkAndAirline() throws Exception {
        Airline airline = new Airline();
        airline.setId(555);
        when(adminService.addAirline(any(Airline.class))).thenReturn(airline);

        mockMvc.perform(post("/api/admin/airlines").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                  {
                     "name": "TestAirline"
                  }
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(555));

        verify(adminService).addAirline(any(Airline.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteAirline_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/admin/airlines/333").with(csrf()))
                .andExpect(status().isNoContent());

        verify(adminService).deleteAirline(333);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void changeAirlineData_ShouldReturnOk() throws Exception {
        mockMvc.perform(patch("/api/admin/airlines/44").with(csrf())
                        .param("newName", "UpdatedAir")
                        .param("newCode", "UA123"))
                .andExpect(status().isOk());

        verify(adminService).changeAirlineData(44, "UpdatedAir", "UA123");
    }
}
