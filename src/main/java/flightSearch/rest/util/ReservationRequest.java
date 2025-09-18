package flightSearch.rest.util;

import flightSearch.model.Passenger;
import flightSearch.model.TripType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ReservationRequest {
    private List<Integer> flightIds;
    private TripType tripType;
    private int passAmount;
    private List<Passenger> passengers;

}