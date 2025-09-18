package flightSearch.service;

import flightSearch.dao.FlightDao;
import flightSearch.exception.ResourceNotFoundException;
import flightSearch.model.Flight;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FlightServiceTest {

    @Mock
    private FlightDao flightDao;

    @InjectMocks
    private FlightService flightService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * @test Verifies that the `saveFlight` method persists the flight if its ID is null.
     */
    @Test
    void saveFlight_ShouldPersistIfIdNull() {
        Flight flight = new Flight();
        flight.setId(null);

        flightService.saveFlight(flight);

        verify(flightDao).persist(flight);
        verify(flightDao, never()).update(any());
    }

    /**
     * @test Verifies that the `saveFlight` method updates the flight if its ID is not null.
     */
    @Test
    void saveFlight_ShouldUpdateIfIdNotNull() {
        Flight flight = new Flight();
        flight.setId(10);

        flightService.saveFlight(flight);

        verify(flightDao).update(flight);
        verify(flightDao, never()).persist((Flight) any());
    }

    /**
     * @test Ensures that the `deleteFlight` method removes the flight if it exists.
     */
    @Test
    void deleteFlight_RemovesFlightIfExists() {
        Flight flight = mock(Flight.class);
        when(flightDao.findById(99)).thenReturn(flight);

        assertDoesNotThrow(() -> flightService.deleteFlight(99));
        verify(flightDao).remove(flight);
    }

    /**
     * @test Ensures that the `deleteFlight` method throws an IllegalArgumentException
     * if the flight is not found.
     */
    @Test
    void deleteFlight_ThrowsIfNotFound() {
        when(flightDao.findById(123)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () ->
                flightService.deleteFlight(123)
        );
        verify(flightDao, never()).remove(any());
    }

    /**
     * @test Verifies that the `findById` method returns the flight if it is found.
     */
    @Test
    void findById_ReturnsFlightIfFound() {
        Flight flight = new Flight();
        flight.setId(77);
        when(flightDao.findById(77)).thenReturn(flight);

        Flight found = flightService.findById(77);
        assertEquals(77, found.getId());
    }

    /**
     * @test Ensures that the `findById` method throws a `ResourceNotFoundException`
     * if the flight is not found.
     */
    @Test
    void findById_ThrowsIfNotFound() {
        when(flightDao.findById(888)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () ->
                flightService.findById(888)
        );
    }

    /**
     * @test Verifies that the `findFlightsByIds` method returns all flights if they are found.
     */
    @Test
    void findFlightsByIds_ReturnsAllIfFound() {
        Flight f1 = new Flight(); f1.setId(1);
        Flight f2 = new Flight(); f2.setId(2);
        List<Flight> found = List.of(f1, f2);

        when(flightDao.findAllById(List.of(1,2))).thenReturn(found);

        List<Flight> flights = flightService.findFlightsByIds(List.of(1,2));
        assertEquals(2, flights.size());
    }

    /**
     * @test Ensures that the `findFlightsByIds` method throws a `ResourceNotFoundException`
     * if any of the requested flights are missing.
     */
    @Test
    void findFlightsByIds_ThrowsIfMissingAny() {
        Flight f1 = new Flight(); f1.setId(1);
        when(flightDao.findAllById(List.of(1,2))).thenReturn(List.of(f1));

        assertThrows(ResourceNotFoundException.class, () ->
                flightService.findFlightsByIds(List.of(1,2))
        );
    }

    /**
     * @test Verifies that the `hasAvailableSeats` method returns true if the flight has enough seats.
     */
    @Test
    void hasAvailableSeats_TrueIfEnoughSeats() {
        Flight flight = new Flight();
        flight.setSeatCount(50);
        when(flightDao.findById(10)).thenReturn(flight);

        boolean result = flightService.hasAvailableSeats(10, 30);
        assertTrue(result);
    }

    /**
     * @test Ensures that the `hasAvailableSeats` method returns false if the flight does not have enough seats.
     */
    @Test
    void hasAvailableSeats_FalseIfNotEnough() {
        Flight flight = new Flight();
        flight.setSeatCount(10);
        when(flightDao.findById(10)).thenReturn(flight);

        assertFalse(flightService.hasAvailableSeats(10, 30));
    }

    /**
     * @test Ensures that the `hasAvailableSeats` method throws an IllegalArgumentException
     * if the flight is not found.
     */
    @Test
    void hasAvailableSeats_ThrowsIfFlightMissing() {
        when(flightDao.findById(99)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () ->
                flightService.hasAvailableSeats(99, 5)
        );
    }

    /**
     * @test Verifies that the `updateSeatCount` method increases the number of available seats
     * and persists the updated flight.
     */
    @Test
    void updateSeatCount_IncreasesSeats() {
        Flight flight = new Flight();
        flight.setSeatCount(10);
        when(flightDao.findById(5)).thenReturn(flight);

        flightService.updateSeatCount(5, 5);

        verify(flightDao).update(flight);
        assertEquals(15, flight.getSeatCount());
    }

    /**
     * @test Verifies the `searchFlights` method returns all flights when no filters are applied.
     */
    @Test
    void searchFlights_BasicScenario() {
        Flight f1 = new Flight(); f1.setId(1);
        Flight f2 = new Flight(); f2.setId(2);
        when(flightDao.findAll()).thenReturn(List.of(f1,f2));

        List<Flight> results = flightService.searchFlights(null,null,null,null,null,null,null,null,null,null);
        // With no filters, it should return all
        assertEquals(2, results.size());
    }

}
