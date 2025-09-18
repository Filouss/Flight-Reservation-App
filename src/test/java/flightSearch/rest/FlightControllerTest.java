package flightSearch.rest;

import flightSearch.dto.FlightSummaryDTO;
import flightSearch.model.Flight;
import flightSearch.service.FlightService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FlightController.class)
@WithMockUser(roles = "ADMIN")
class FlightControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FlightService flightService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getFlightById_ReturnsFlight() throws Exception {
        Flight flight = new Flight();
        flight.setId(10);
        flight.setSeatCount(150);
        when(flightService.findById(10)).thenReturn(flight);

        mockMvc.perform(get("/api/flights/10").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.seatCount").value(150));
    }

    @Test
    void searchFlights_ReturnsList() throws Exception {
        Flight f1 = new Flight(); f1.setId(1);
        Flight f2 = new Flight(); f2.setId(2);
        when(flightService.searchFlights(
                any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any()
        )).thenReturn(List.of(f1, f2));

        mockMvc.perform(get("/api/flights/search").with(csrf())
                        .param("origin", "New York"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void createFlight_Returns201AndFlight() throws Exception {
        Flight saved = new Flight();
        saved.setId(99);
        when(flightService.saveFlight(any(Flight.class))).thenReturn(saved);

        mockMvc.perform(post("/api/flights").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                  {
                    "departureTime": "2025-01-01T10:00:00",
                    "arrivalTime":   "2025-01-01T12:00:00",
                    "seatCount": 150,
                    "flightPrice": 200.0
                  }
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(99));

        verify(flightService).saveFlight(any(Flight.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateFlight_ReturnsOkIfFound() throws Exception {
        Flight existing = new Flight();
        existing.setId(10);
        when(flightService.findById(10)).thenReturn(existing);

        Flight updated = new Flight();
        updated.setId(10);
        updated.setSeatCount(200);
        when(flightService.saveFlight(any(Flight.class))).thenReturn(updated);

        mockMvc.perform(put("/api/flights/10").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                  {
                    "departureTime": "2025-05-01T10:00:00",
                    "arrivalTime":   "2025-05-01T16:00:00",
                    "seatCount": 200,
                    "flightPrice": 250.0
                  }
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.seatCount").value(200));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateFlight_ReturnsNotFoundIfMissing() throws Exception {
        when(flightService.findById(999)).thenReturn(null);

        mockMvc.perform(put("/api/flights/999").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound());

        verify(flightService, never()).saveFlight(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteFlight_Returns204IfFound() throws Exception {
        Flight existing = new Flight();
        existing.setId(5);
        when(flightService.findById(5)).thenReturn(existing);

        mockMvc.perform(delete("/api/flights/5").with(csrf()))
                .andExpect(status().isNoContent());

        verify(flightService).deleteFlight(5);
    }

    @Test
    void deleteFlight_Returns404IfMissing() throws Exception {
        when(flightService.findById(777)).thenReturn(null);

        mockMvc.perform(delete("/api/flights/777").with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void getFlightSummaries_ReturnsList() throws Exception {
        FlightSummaryDTO dto1 = new FlightSummaryDTO(1, "NYC", "LAX", 300.0);
        FlightSummaryDTO dto2 = new FlightSummaryDTO(2, "LAX", "Tokyo", 600.0);

        when(flightService.getFlightSummaries()).thenReturn(List.of(dto1, dto2));

        mockMvc.perform(get("/api/flights/summaries").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
