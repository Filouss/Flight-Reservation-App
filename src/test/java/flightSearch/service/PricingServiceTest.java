package flightSearch.service;

import flightSearch.model.Flight;
import flightSearch.model.LuggageType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class PricingServiceTest {

    private PricingService pricingService;

    @BeforeEach
    void setUp() {
        pricingService = new PricingService();
    }

    /**
     * @test Verifies that the `calculateFlightPrice` method correctly calculates the total price
     * for a single flight based on the number of passengers.
     */
    @Test
    void calculateFlightPrice_SingleFlight() {
        Flight flight = new Flight();
        flight.setFlightPrice(100.0);

        double total = pricingService.calculateFlightPrice(List.of(flight), 2);
        assertEquals(200.0, total);
    }

    /**
     * @test Verifies that the `calculateFlightPrice` method correctly calculates the total price
     * for multiple flights based on the number of passengers.
     */
    @Test
    void calculateFlightPrice_MultipleFlights() {
        Flight f1 = new Flight(); f1.setFlightPrice(100.0);
        Flight f2 = new Flight(); f2.setFlightPrice(150.0);

        double total = pricingService.calculateFlightPrice(List.of(f1, f2), 2);
        assertEquals(500.0, total);
    }

    /**
     * @test Ensures that the `calculateLuggageFee` method correctly calculates the luggage fee
     * based on the type of luggage.
     */
    @Test
    void calculateLuggageFee_HandlesDifferentTypes() {
        assertEquals(0.0, pricingService.calculateLuggageFee(LuggageType.PERSONAL));
        assertEquals(10.0, pricingService.calculateLuggageFee(LuggageType.CABIN));
        assertEquals(25.0, pricingService.calculateLuggageFee(LuggageType.CHECKED));
        assertEquals(50.0, pricingService.calculateLuggageFee(LuggageType.OVERSIZED));
    }

    /**
     * @test Verifies that the `calculateTotalPrice` method correctly calculates the total price
     * including both flight costs and luggage fees.
     */
    @Test
    void calculateTotalPrice_BothFlightAndLuggage() {
        Flight f1 = new Flight(); f1.setFlightPrice(80.0);
        Flight f2 = new Flight(); f2.setFlightPrice(120.0);

        double total = pricingService.calculateTotalPrice(List.of(f1, f2), 1, LuggageType.CHECKED);
        assertEquals(225.0, total);
    }

}
