package flightSearch.dto;

import lombok.Getter;

@Getter
public class FlightSummaryDTO {
    private Integer id;
    private String origin;
    private String destination;
    private Double flightPrice;

    public FlightSummaryDTO(Integer id, String origin, String destination, Double flightPrice) {
        this.id = id;
        this.origin = origin;
        this.destination = destination;
        this.flightPrice = flightPrice;
    }
}
