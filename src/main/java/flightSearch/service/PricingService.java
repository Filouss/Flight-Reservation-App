package flightSearch.service;

import flightSearch.model.Flight;
import flightSearch.model.LuggageType;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PricingService {

    public double calculateFlightPrice(List<Flight> flights, int passAmount) {
        return flights.stream()
                .mapToDouble(flight -> flight.getFlightPrice() * passAmount)
                .sum();
    }

    public double calculateLuggageFee(LuggageType luggageType) {
        switch (luggageType) {
            case PERSONAL:
                return 0.0;
            case CABIN:
                return 10.0;
            case CHECKED:
                return 25.0;
            case OVERSIZED:
                return 50.0;
            default:
                return 0.0;
        }
    }

    public double calculateTotalPrice(List<Flight> flights, int passAmount, LuggageType luggageType) {
        double flightCost = calculateFlightPrice(flights, passAmount);
        double luggageCost = calculateLuggageFee(luggageType);
        return flightCost + luggageCost;
    }
}
