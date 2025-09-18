package flightSearch.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
public class Airline extends AbstractEntity {

    @Column(name = "airline_name", unique = true, nullable = false)
    private String name;

}
